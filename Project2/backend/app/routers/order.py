from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from typing import List, Optional
import uuid
from datetime import datetime
import math
from ..database import get_db
from ..models import Order, OrderItem, Cart, Product, Address, User
from ..schemas import (
    OrderCreate, OrderResponse, OrderUpdate, OrderStatusUpdate,
    ResponseModel, PaginatedResponse
)
from ..utils.auth import get_current_user, get_current_admin

router = APIRouter(prefix="/api/orders", tags=["订单"])

def generate_order_no() -> str:
    timestamp = datetime.now().strftime("%Y%m%d%H%M%S")
    random_str = uuid.uuid4().hex[:6].upper()
    return f"SN{timestamp}{random_str}"

@router.get("", response_model=ResponseModel[PaginatedResponse[OrderResponse]])
def get_orders(
    page: int = Query(1, ge=1),
    page_size: int = Query(10, ge=1, le=100),
    status: Optional[str] = None,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    query = db.query(Order).filter(Order.user_id == current_user.id)
    
    if status:
        query = query.filter(Order.status == status)
    
    total = query.count()
    total_pages = math.ceil(total / page_size) if total > 0 else 1
    
    orders = query.order_by(Order.created_at.desc()).offset((page - 1) * page_size).limit(page_size).all()
    
    return ResponseModel(
        data=PaginatedResponse(
            total=total,
            page=page,
            page_size=page_size,
            total_pages=total_pages,
            items=[OrderResponse.from_orm(o) for o in orders]
        )
    )

@router.get("/admin", response_model=ResponseModel[PaginatedResponse[OrderResponse]])
def get_orders_admin(
    page: int = Query(1, ge=1),
    page_size: int = Query(10, ge=1, le=100),
    status: Optional[str] = None,
    order_no: Optional[str] = None,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    query = db.query(Order)
    
    if status:
        query = query.filter(Order.status == status)
    
    if order_no:
        query = query.filter(Order.order_no.contains(order_no))
    
    total = query.count()
    total_pages = math.ceil(total / page_size) if total > 0 else 1
    
    orders = query.order_by(Order.created_at.desc()).offset((page - 1) * page_size).limit(page_size).all()
    
    return ResponseModel(
        data=PaginatedResponse(
            total=total,
            page=page,
            page_size=page_size,
            total_pages=total_pages,
            items=[OrderResponse.from_orm(o) for o in orders]
        )
    )

@router.get("/{order_id}", response_model=ResponseModel[OrderResponse])
def get_order(
    order_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    order = db.query(Order).filter(Order.id == order_id).first()
    
    if not order:
        raise HTTPException(status_code=404, detail="订单不存在")
    
    if order.user_id != current_user.id and current_user.role != "admin":
        raise HTTPException(status_code=403, detail="无权查看")
    
    return ResponseModel(data=OrderResponse.from_orm(order))

@router.post("", response_model=ResponseModel[OrderResponse])
def create_order(
    order_data: OrderCreate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    carts = db.query(Cart).filter(
        Cart.id.in_(order_data.cart_ids),
        Cart.user_id == current_user.id
    ).all()
    
    if not carts:
        raise HTTPException(status_code=400, detail="购物车为空或无效")
    
    address = db.query(Address).filter(
        Address.id == order_data.address_id,
        Address.user_id == current_user.id
    ).first()
    
    if not address:
        raise HTTPException(status_code=404, detail="地址不存在")
    
    total_amount = 0
    order_items = []
    
    for cart in carts:
        product = db.query(Product).filter(Product.id == cart.product_id).first()
        if not product:
            raise HTTPException(status_code=404, detail=f"商品 {cart.product_id} 不存在")
        
        if not product.is_on_sale:
            raise HTTPException(status_code=400, detail=f"商品 {product.name} 已下架")
        
        if product.stock < cart.quantity:
            raise HTTPException(status_code=400, detail=f"商品 {product.name} 库存不足")
        
        item_total = product.price * cart.quantity
        total_amount += item_total
        
        order_items.append({
            "product_id": product.id,
            "product_name": product.name,
            "product_image": product.image,
            "price": product.price,
            "quantity": cart.quantity,
            "total_price": item_total,
            "unit": product.unit
        })
    
    order_no = generate_order_no()
    
    new_order = Order(
        order_no=order_no,
        user_id=current_user.id,
        address_id=address.id,
        total_amount=total_amount,
        status="pending",
        remark=order_data.remark,
        receiver_name=address.name,
        receiver_phone=address.phone,
        receiver_address=address.full_address
    )
    
    db.add(new_order)
    db.flush()
    
    for item_data in order_items:
        order_item = OrderItem(
            order_id=new_order.id,
            **item_data
        )
        db.add(order_item)
        
        product = db.query(Product).filter(Product.id == item_data["product_id"]).first()
        product.stock -= item_data["quantity"]
        product.sales += item_data["quantity"]
    
    for cart in carts:
        db.delete(cart)
    
    db.commit()
    db.refresh(new_order)
    
    return ResponseModel(data=OrderResponse.from_orm(new_order))

@router.put("/{order_id}/status", response_model=ResponseModel[OrderResponse])
def update_order_status(
    order_id: int,
    status_data: OrderStatusUpdate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    order = db.query(Order).filter(Order.id == order_id).first()
    
    if not order:
        raise HTTPException(status_code=404, detail="订单不存在")
    
    if current_user.role != "admin" and order.user_id != current_user.id:
        raise HTTPException(status_code=403, detail="无权操作")
    
    valid_statuses = ["pending", "paid", "shipped", "delivered", "cancelled"]
    if status_data.status not in valid_statuses:
        raise HTTPException(status_code=400, detail="无效的订单状态")
    
    if current_user.role != "admin":
        if status_data.status not in ["cancelled", "delivered"]:
            raise HTTPException(status_code=403, detail="无权修改此状态")
        
        if status_data.status == "cancelled" and order.status != "pending":
            raise HTTPException(status_code=400, detail="只能取消待付款订单")
        
        if status_data.status == "delivered" and order.status != "shipped":
            raise HTTPException(status_code=400, detail="只能确认已发货订单")
    
    order.status = status_data.status
    db.commit()
    db.refresh(order)
    
    return ResponseModel(data=OrderResponse.from_orm(order))

@router.post("/{order_id}/pay", response_model=ResponseModel[OrderResponse])
def simulate_payment(
    order_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    order = db.query(Order).filter(
        Order.id == order_id,
        Order.user_id == current_user.id
    ).first()
    
    if not order:
        raise HTTPException(status_code=404, detail="订单不存在")
    
    if order.status != "pending":
        raise HTTPException(status_code=400, detail="订单状态不正确")
    
    order.status = "paid"
    db.commit()
    db.refresh(order)
    
    return ResponseModel(data=OrderResponse.from_orm(order))
