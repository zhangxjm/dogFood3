from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List, Optional

from ..database import get_db
from ..models import Card, Template, User
from ..schemas import CardCreate, CardUpdate, CardResponse
from ..utils import generate_share_token
from .auth import get_current_user

router = APIRouter(prefix="/cards", tags=["贺卡管理"])

@router.get("/", response_model=List[CardResponse])
def get_user_cards(
    limit: int = 50,
    offset: int = 0,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    query = db.query(Card).filter(Card.user_id == current_user.id)
    query = query.order_by(Card.updated_at.desc())
    return query.offset(offset).limit(limit).all()

@router.get("/shared/{share_token}", response_model=CardResponse)
def get_shared_card(share_token: str, db: Session = Depends(get_db)):
    card = db.query(Card).filter(Card.share_token == share_token).first()
    if not card:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="贺卡不存在或已被删除"
        )
    
    if not card.is_public:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="该贺卡未公开"
        )
    
    card.view_count += 1
    db.commit()
    db.refresh(card)
    return card

@router.get("/{card_id}", response_model=CardResponse)
def get_card(
    card_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    card = db.query(Card).filter(Card.id == card_id).first()
    if not card:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="贺卡不存在"
        )
    
    if card.user_id != current_user.id and not card.is_public:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="无权限访问该贺卡"
        )
    
    return card

@router.post("/", response_model=CardResponse, status_code=status.HTTP_201_CREATED)
def create_card(
    card_data: CardCreate,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    if card_data.template_id:
        template = db.query(Template).filter(Template.id == card_data.template_id).first()
        if not template:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="模板不存在"
            )
        
        template.use_count += 1
    
    new_card = Card(
        user_id=current_user.id,
        **card_data.dict()
    )
    
    db.add(new_card)
    db.commit()
    db.refresh(new_card)
    return new_card

@router.put("/{card_id}", response_model=CardResponse)
def update_card(
    card_id: int,
    card_data: CardUpdate,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    card = db.query(Card).filter(Card.id == card_id).first()
    if not card:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="贺卡不存在"
        )
    
    if card.user_id != current_user.id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="无权限修改该贺卡"
        )
    
    for key, value in card_data.dict(exclude_unset=True).items():
        setattr(card, key, value)
    
    db.commit()
    db.refresh(card)
    return card

@router.delete("/{card_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_card(
    card_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    card = db.query(Card).filter(Card.id == card_id).first()
    if not card:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="贺卡不存在"
        )
    
    if card.user_id != current_user.id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="无权限删除该贺卡"
        )
    
    db.delete(card)
    db.commit()

@router.post("/{card_id}/share", response_model=CardResponse)
def share_card(
    card_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    card = db.query(Card).filter(Card.id == card_id).first()
    if not card:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="贺卡不存在"
        )
    
    if card.user_id != current_user.id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="无权限分享该贺卡"
        )
    
    if not card.share_token:
        card.share_token = generate_share_token()
    
    card.is_public = True
    db.commit()
    db.refresh(card)
    return card

@router.post("/{card_id}/unshare", response_model=CardResponse)
def unshare_card(
    card_id: int,
    db: Session = Depends(get_db),
    current_user: User = Depends(get_current_user)
):
    card = db.query(Card).filter(Card.id == card_id).first()
    if not card:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="贺卡不存在"
        )
    
    if card.user_id != current_user.id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="无权限操作该贺卡"
        )
    
    card.is_public = False
    db.commit()
    db.refresh(card)
    return card
