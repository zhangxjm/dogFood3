from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from ..database import get_db
from ..models import User
from ..schemas import UserUpdate, UserResponse, ResponseModel
from ..utils.auth import get_current_user

router = APIRouter(prefix="/api/users", tags=["用户"])

@router.put("/profile", response_model=ResponseModel[UserResponse])
def update_profile(
    update_data: UserUpdate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    update_dict = update_data.dict(exclude_unset=True)
    
    for key, value in update_dict.items():
        if value is not None:
            setattr(current_user, key, value)
    
    db.commit()
    db.refresh(current_user)
    
    return ResponseModel(data=UserResponse.from_orm(current_user))
