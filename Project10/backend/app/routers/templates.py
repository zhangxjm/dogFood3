from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List, Optional

from ..database import get_db
from ..models import Template, Category, Favorite
from ..schemas import TemplateCreate, TemplateUpdate, TemplateResponse
from .auth import get_current_user, get_current_admin

router = APIRouter(prefix="/templates", tags=["模板管理"])

@router.get("/", response_model=List[TemplateResponse])
def get_templates(
    category_id: Optional[int] = None,
    is_featured: Optional[bool] = None,
    is_active: bool = True,
    limit: int = 50,
    offset: int = 0,
    db: Session = Depends(get_db)
):
    query = db.query(Template).filter(Template.is_active == is_active)
    
    if category_id is not None:
        query = query.filter(Template.category_id == category_id)
    if is_featured is not None:
        query = query.filter(Template.is_featured == is_featured)
    
    query = query.order_by(Template.is_featured.desc(), Template.use_count.desc(), Template.id.desc())
    return query.offset(offset).limit(limit).all()

@router.get("/{template_id}", response_model=TemplateResponse)
def get_template(template_id: int, db: Session = Depends(get_db)):
    template = db.query(Template).filter(Template.id == template_id).first()
    if not template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="模板不存在"
        )
    return template

@router.post("/", response_model=TemplateResponse, status_code=status.HTTP_201_CREATED)
def create_template(
    template_data: TemplateCreate,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    category = db.query(Category).filter(Category.id == template_data.category_id).first()
    if not category:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="分类不存在"
        )
    
    new_template = Template(**template_data.dict())
    db.add(new_template)
    db.commit()
    db.refresh(new_template)
    return new_template

@router.put("/{template_id}", response_model=TemplateResponse)
def update_template(
    template_id: int,
    template_data: TemplateUpdate,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    template = db.query(Template).filter(Template.id == template_id).first()
    if not template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="模板不存在"
        )
    
    if template_data.category_id != template.category_id:
        category = db.query(Category).filter(Category.id == template_data.category_id).first()
        if not category:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="分类不存在"
            )
    
    for key, value in template_data.dict(exclude_unset=True).items():
        setattr(template, key, value)
    
    db.commit()
    db.refresh(template)
    return template

@router.delete("/{template_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_template(
    template_id: int,
    db: Session = Depends(get_db),
    admin = Depends(get_current_admin)
):
    template = db.query(Template).filter(Template.id == template_id).first()
    if not template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="模板不存在"
        )
    
    db.delete(template)
    db.commit()

@router.post("/{template_id}/view", status_code=status.HTTP_200_OK)
def increment_view(template_id: int, db: Session = Depends(get_db)):
    template = db.query(Template).filter(Template.id == template_id).first()
    if not template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="模板不存在"
        )
    template.view_count += 1
    db.commit()
    return {"message": "浏览次数已更新"}

@router.post("/{template_id}/use", status_code=status.HTTP_200_OK)
def increment_use(template_id: int, db: Session = Depends(get_db)):
    template = db.query(Template).filter(Template.id == template_id).first()
    if not template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="模板不存在"
        )
    template.use_count += 1
    db.commit()
    return {"message": "使用次数已更新"}
