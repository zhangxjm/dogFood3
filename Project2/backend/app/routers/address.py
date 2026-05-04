from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List
from ..database import get_db
from ..models import Address, User
from ..schemas import AddressCreate, AddressResponse, AddressUpdate, ResponseModel
from ..utils.auth import get_current_user

router = APIRouter(prefix="/api/addresses", tags=["地址"])

@router.get("", response_model=ResponseModel[List[AddressResponse]])
def get_addresses(
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    addresses = db.query(Address).filter(
        Address.user_id == current_user.id
    ).order_by(Address.is_default.desc(), Address.created_at.desc()).all()
    
    return ResponseModel(data=[AddressResponse.from_orm(a) for a in addresses])

@router.get("/{address_id}", response_model=ResponseModel[AddressResponse])
def get_address(
    address_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    address = db.query(Address).filter(Address.id == address_id).first()
    
    if not address:
        raise HTTPException(status_code=404, detail="地址不存在")
    
    if address.user_id != current_user.id:
        raise HTTPException(status_code=403, detail="无权查看")
    
    return ResponseModel(data=AddressResponse.from_orm(address))

@router.post("", response_model=ResponseModel[AddressResponse])
def create_address(
    address_data: AddressCreate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    if address_data.is_default:
        db.query(Address).filter(
            Address.user_id == current_user.id,
            Address.is_default == True
        ).update({"is_default": False})
    
    new_address = Address(
        user_id=current_user.id,
        **address_data.dict()
    )
    
    db.add(new_address)
    db.commit()
    db.refresh(new_address)
    
    return ResponseModel(data=AddressResponse.from_orm(new_address))

@router.put("/{address_id}", response_model=ResponseModel[AddressResponse])
def update_address(
    address_id: int,
    update_data: AddressUpdate,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    address = db.query(Address).filter(Address.id == address_id).first()
    
    if not address:
        raise HTTPException(status_code=404, detail="地址不存在")
    
    if address.user_id != current_user.id:
        raise HTTPException(status_code=403, detail="无权操作")
    
    update_dict = update_data.dict(exclude_unset=True)
    
    if update_dict.get("is_default"):
        db.query(Address).filter(
            Address.user_id == current_user.id,
            Address.id != address_id,
            Address.is_default == True
        ).update({"is_default": False})
    
    for key, value in update_dict.items():
        if value is not None:
            setattr(address, key, value)
    
    db.commit()
    db.refresh(address)
    
    return ResponseModel(data=AddressResponse.from_orm(address))

@router.delete("/{address_id}", response_model=ResponseModel)
def delete_address(
    address_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    address = db.query(Address).filter(Address.id == address_id).first()
    
    if not address:
        raise HTTPException(status_code=404, detail="地址不存在")
    
    if address.user_id != current_user.id:
        raise HTTPException(status_code=403, detail="无权操作")
    
    db.delete(address)
    db.commit()
    
    return ResponseModel(message="删除成功")

@router.put("/{address_id}/default", response_model=ResponseModel[AddressResponse])
def set_default_address(
    address_id: int,
    current_user: User = Depends(get_current_user),
    db: Session = Depends(get_db)
):
    address = db.query(Address).filter(Address.id == address_id).first()
    
    if not address:
        raise HTTPException(status_code=404, detail="地址不存在")
    
    if address.user_id != current_user.id:
        raise HTTPException(status_code=403, detail="无权操作")
    
    db.query(Address).filter(
        Address.user_id == current_user.id,
        Address.id != address_id,
        Address.is_default == True
    ).update({"is_default": False})
    
    address.is_default = True
    db.commit()
    db.refresh(address)
    
    return ResponseModel(data=AddressResponse.from_orm(address))
