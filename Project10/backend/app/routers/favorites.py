from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List

from ..database import get_db
from ..models import Favorite, Template, User
from ..schemas import FavoriteCreate, FavoriteResponse
from .auth import get_current_user

router = APIRouter(prefix="/favorites", tags=["收藏管理"])

@router.get("/", response_model=List[FavoriteResponse])
def get_user_favorites(
    limit: int = 50,
    offset: int = 0,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    query = db.query(Favorite).filter(Favorite.user_id == current_user.id)
    query = query.order_by(Favorite.created_at.desc())
    return query.offset(offset).limit(limit).all()

@router.get("/check/{template_id}", response_model=dict)
def check_favorite(
    template_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    favorite = db.query(Favorite).filter(
        Favorite.user_id == current_user.id,
        Favorite.template_id == template_id
    ).first()
    return {"is_favorited": favorite is not None}

@router.post("/", response_model=FavoriteResponse, status_code=status.HTTP_201_CREATED)
def add_favorite(
    favorite_data: FavoriteCreate,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    template = db.query(Template).filter(Template.id == favorite_data.template_id).first()
    if not template:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="模板不存在"
        )
    
    existing = db.query(Favorite).filter(
        Favorite.user_id == current_user.id,
        Favorite.template_id == favorite_data.template_id
    ).first()
    if existing:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="已收藏该模板"
        )
    
    new_favorite = Favorite(
        user_id=current_user.id,
        template_id=favorite_data.template_id
    )
    
    db.add(new_favorite)
    db.commit()
    db.refresh(new_favorite)
    return new_favorite

@router.delete("/{template_id}", status_code=status.HTTP_204_NO_CONTENT)
def remove_favorite(
    template_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    favorite = db.query(Favorite).filter(
        Favorite.user_id == current_user.id,
        Favorite.template_id == template_id
    ).first()
    if not favorite:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="未收藏该模板"
        )
    
    db.delete(favorite)
    db.commit()
