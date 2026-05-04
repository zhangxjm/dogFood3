from fastapi import APIRouter, Depends
from sqlalchemy.orm import Session
from typing import List, Dict
from ..database import get_db
from ..models import Product, Category
from ..schemas import ResponseModel

router = APIRouter(prefix="/api/home", tags=["首页"])

@router.get("/data", response_model=ResponseModel[Dict])
def get_home_data(db: Session = Depends(get_db)):
    categories = db.query(Category).filter(
        Category.is_active == True
    ).order_by(Category.sort_order.asc()).all()
    
    hot_products = db.query(Product).filter(
        Product.is_on_sale == True,
        Product.is_hot == True
    ).order_by(Product.sales.desc()).limit(10).all()
    
    new_products = db.query(Product).filter(
        Product.is_on_sale == True,
        Product.is_new == True
    ).order_by(Product.created_at.desc()).limit(10).all()
    
    return ResponseModel(data={
        "categories": [
            {
                "id": c.id,
                "name": c.name,
                "icon": c.icon,
                "description": c.description
            }
            for c in categories
        ],
        "hot_products": [
            {
                "id": p.id,
                "name": p.name,
                "price": float(p.price),
                "original_price": float(p.original_price) if p.original_price else None,
                "image": p.image,
                "sales": p.sales,
                "unit": p.unit
            }
            for p in hot_products
        ],
        "new_products": [
            {
                "id": p.id,
                "name": p.name,
                "price": float(p.price),
                "original_price": float(p.original_price) if p.original_price else None,
                "image": p.image,
                "sales": p.sales,
                "unit": p.unit
            }
            for p in new_products
        ]
    })
