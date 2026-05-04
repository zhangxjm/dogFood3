from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List
from ..database import get_db
from ..models import Cart, Product, User
from ..schemas import CartCreate, CartUpdate, CartResponse, ResponseModel
from ..utils.auth import get_current_user

router = APIRouter(prefix="/api/carts", tags=["购物车"])

@router.get("", response_model=ResponseModel[List[dict]])
def get_cart(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    carts = db.query(Cart).filter(Cart.user_id == current_user.id).all()
    
    result = []
    for cart in carts:
        product = db.query(Product).filter(Product.id == cart.product_id).first()
        if product:
            result.append({
                "id": cart.id,
                "user_id": cart.user_id,
                "product_id": cart.product_id,
                "quantity": cart.quantity,
                "created_at": cart.created_at,
                "updated_at": cart.updated_at,
                "product_name": product.name,
                "product_image": product.image,
                "product_price": product.price,
                "product_unit": product.unit,
                "is_on_sale": product.is_on_sale
            })
    
    return ResponseModel(data=result)

@router.post("", response_model=ResponseModel[CartResponse])
def add_to_cart(
    cart_data: CartCreate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    product = db.query(Product).filter(Product.id == cart_data.product_id).first()
    if not product:
        raise HTTPException(status_code=404, detail="商品不存在")
    
    if not product.is_on_sale:
        raise HTTPException(status_code=400, detail="商品已下架")
    
    if product.stock < cart_data.quantity:
        raise HTTPException(status_code=400, detail="库存不足")
    
    existing_cart = db.query(Cart).filter(
        Cart.user_id == current_user.id,
        Cart.product_id == cart_data.product_id
    ).first()
    
    if existing_cart:
        existing_cart.quantity += cart_data.quantity
        db.commit()
        db.refresh(existing_cart)
        return ResponseModel(data=CartResponse.from_orm(existing_cart))
    
    new_cart = Cart(
        user_id=current_user.id,
        product_id=cart_data.product_id,
        quantity=cart_data.quantity
    )
    
    db.add(new_cart)
    db.commit()
    db.refresh(new_cart)
    
    return ResponseModel(data=CartResponse.from_orm(new_cart))

@router.put("/{cart_id}", response_model=ResponseModel[CartResponse])
def update_cart(
    cart_id: int,
    update_data: CartUpdate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    cart = db.query(Cart).filter(Cart.id == cart_id).first()
    
    if not cart:
        raise HTTPException(status_code=404, detail="购物车项不存在")
    
    if cart.user_id != current_user.id:
        raise HTTPException(status_code=403, detail="无权操作")
    
    product = db.query(Product).filter(Product.id == cart.product_id).first()
    if product and product.stock < update_data.quantity:
        raise HTTPException(status_code=400, detail="库存不足")
    
    cart.quantity = update_data.quantity
    db.commit()
    db.refresh(cart)
    
    return ResponseModel(data=CartResponse.from_orm(cart))

@router.delete("/{cart_id}", response_model=ResponseModel)
def remove_from_cart(
    cart_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    cart = db.query(Cart).filter(Cart.id == cart_id).first()
    
    if not cart:
        raise HTTPException(status_code=404, detail="购物车项不存在")
    
    if cart.user_id != current_user.id:
        raise HTTPException(status_code=403, detail="无权操作")
    
    db.delete(cart)
    db.commit()
    
    return ResponseModel(message="移除成功")

@router.delete("", response_model=ResponseModel)
def clear_cart(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    db.query(Cart).filter(Cart.user_id == current_user.id).delete()
    db.commit()
    
    return ResponseModel(message="清空成功")
