from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List, Optional
from ..database import get_db
from ..models import Category
from ..schemas import CategoryCreate, CategoryResponse, CategoryUpdate, ResponseModel
from ..utils.auth import get_current_admin

router = APIRouter(prefix="/api/categories", tags=["分类"])

@router.get("", response_model=ResponseModel[List[CategoryResponse]])
def get_categories(
    is_active: Optional[bool] = None,
    db: Session = Depends(get_db)
):
    query = db.query(Category)
    
    if is_active is not None:
        query = query.filter(Category.is_active == is_active)
    
    categories = query.order_by(Category.sort_order.asc(), Category.id.asc()).all()
    
    return ResponseModel(data=[CategoryResponse.from_orm(c) for c in categories])

@router.get("/{category_id}", response_model=ResponseModel[CategoryResponse])
def get_category(category_id: int, db: Session = Depends(get_db)):
    category = db.query(Category).filter(Category.id == category_id).first()
    
    if not category:
        raise HTTPException(status_code=404, detail="分类不存在")
    
    return ResponseModel(data=CategoryResponse.from_orm(category))

@router.post("", response_model=ResponseModel[CategoryResponse])
def create_category(
    category_data: CategoryCreate,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    existing = db.query(Category).filter(Category.name == category_data.name).first()
    if existing:
        raise HTTPException(status_code=400, detail="分类名称已存在")
    
    new_category = Category(**category_data.dict())
    
    db.add(new_category)
    db.commit()
    db.refresh(new_category)
    
    return ResponseModel(data=CategoryResponse.from_orm(new_category))

@router.put("/{category_id}", response_model=ResponseModel[CategoryResponse])
def update_category(
    category_id: int,
    update_data: CategoryUpdate,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    category = db.query(Category).filter(Category.id == category_id).first()
    
    if not category:
        raise HTTPException(status_code=404, detail="分类不存在")
    
    update_dict = update_data.dict(exclude_unset=True)
    
    if "name" in update_dict:
        existing = db.query(Category).filter(
            Category.name == update_dict["name"],
            Category.id != category_id
        ).first()
        if existing:
            raise HTTPException(status_code=400, detail="分类名称已存在")
    
    for key, value in update_dict.items():
        if value is not None:
            setattr(category, key, value)
    
    db.commit()
    db.refresh(category)
    
    return ResponseModel(data=CategoryResponse.from_orm(category))

@router.delete("/{category_id}", response_model=ResponseModel)
def delete_category(
    category_id: int,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    category = db.query(Category).filter(Category.id == category_id).first()
    
    if not category:
        raise HTTPException(status_code=404, detail="分类不存在")
    
    db.delete(category)
    db.commit()
    
    return ResponseModel(message="删除成功")
