from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from sqlalchemy import or_
from typing import List, Optional
import math
from ..database import get_db
from ..models import Product, Category
from ..schemas import (
    ProductCreate, ProductResponse, ProductUpdate, 
    ResponseModel, PaginatedResponse
)
from ..utils.auth import get_current_admin

router = APIRouter(prefix="/api/products", tags=["商品"])

@router.get("", response_model=ResponseModel[PaginatedResponse[ProductResponse]])
def get_products(
    page: int = Query(1, ge=1),
    page_size: int = Query(10, ge=1, le=100),
    category_id: Optional[int] = None,
    keyword: Optional[str] = None,
    is_on_sale: Optional[bool] = None,
    is_hot: Optional[bool] = None,
    is_new: Optional[bool] = None,
    sort_by: Optional[str] = Query(None, pattern="^(price|sales|created_at)$"),
    sort_order: Optional[str] = Query("desc", pattern="^(asc|desc)$"),
    db: Session = Depends(get_db)
):
    query = db.query(Product)
    
    if category_id is not None:
        query = query.filter(Product.category_id == category_id)
    
    if keyword:
        query = query.filter(
            or_(
                Product.name.contains(keyword),
                Product.description.contains(keyword)
            )
        )
    
    if is_on_sale is not None:
        query = query.filter(Product.is_on_sale == is_on_sale)
    
    if is_hot is not None:
        query = query.filter(Product.is_hot == is_hot)
    
    if is_new is not None:
        query = query.filter(Product.is_new == is_new)
    
    total = query.count()
    total_pages = math.ceil(total / page_size) if total > 0 else 1
    
    if sort_by:
        sort_column = getattr(Product, sort_by)
        if sort_order == "desc":
            sort_column = sort_column.desc()
        else:
            sort_column = sort_column.asc()
        query = query.order_by(sort_column)
    else:
        query = query.order_by(Product.sort_order.asc(), Product.id.desc())
    
    products = query.offset((page - 1) * page_size).limit(page_size).all()
    
    return ResponseModel(
        data=PaginatedResponse(
            total=total,
            page=page,
            page_size=page_size,
            total_pages=total_pages,
            items=[ProductResponse.from_orm(p) for p in products]
        )
    )

@router.get("/{product_id}", response_model=ResponseModel[ProductResponse])
def get_product(product_id: int, db: Session = Depends(get_db)):
    product = db.query(Product).filter(Product.id == product_id).first()
    
    if not product:
        raise HTTPException(status_code=404, detail="商品不存在")
    
    return ResponseModel(data=ProductResponse.from_orm(product))

@router.post("", response_model=ResponseModel[ProductResponse])
def create_product(
    product_data: ProductCreate,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    category = db.query(Category).filter(Category.id == product_data.category_id).first()
    if not category:
        raise HTTPException(status_code=400, detail="分类不存在")
    
    new_product = Product(**product_data.dict())
    
    db.add(new_product)
    db.commit()
    db.refresh(new_product)
    
    return ResponseModel(data=ProductResponse.from_orm(new_product))

@router.put("/{product_id}", response_model=ResponseModel[ProductResponse])
def update_product(
    product_id: int,
    update_data: ProductUpdate,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    product = db.query(Product).filter(Product.id == product_id).first()
    
    if not product:
        raise HTTPException(status_code=404, detail="商品不存在")
    
    update_dict = update_data.dict(exclude_unset=True)
    
    if "category_id" in update_dict:
        category = db.query(Category).filter(Category.id == update_dict["category_id"]).first()
        if not category:
            raise HTTPException(status_code=400, detail="分类不存在")
    
    for key, value in update_dict.items():
        if value is not None:
            setattr(product, key, value)
    
    db.commit()
    db.refresh(product)
    
    return ResponseModel(data=ProductResponse.from_orm(product))

@router.delete("/{product_id}", response_model=ResponseModel)
def delete_product(
    product_id: int,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    product = db.query(Product).filter(Product.id == product_id).first()
    
    if not product:
        raise HTTPException(status_code=404, detail="商品不存在")
    
    db.delete(product)
    db.commit()
    
    return ResponseModel(message="删除成功")
