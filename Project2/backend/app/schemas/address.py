from pydantic import BaseModel, Field
from typing import Optional
from datetime import datetime

class AddressBase(BaseModel):
    name: str = Field(..., min_length=1, max_length=50, description="收货人姓名")
    phone: str = Field(..., min_length=11, max_length=20, description="手机号")
    province: str = Field(..., min_length=1, max_length=50, description="省份")
    city: str = Field(..., min_length=1, max_length=50, description="城市")
    district: str = Field(..., min_length=1, max_length=50, description="区县")
    detail: str = Field(..., min_length=1, max_length=255, description="详细地址")
    is_default: bool = Field(False, description="是否默认地址")

class AddressCreate(AddressBase):
    pass

class AddressUpdate(BaseModel):
    name: Optional[str] = None
    phone: Optional[str] = None
    province: Optional[str] = None
    city: Optional[str] = None
    district: Optional[str] = None
    detail: Optional[str] = None
    is_default: Optional[bool] = None

class AddressResponse(AddressBase):
    id: int
    user_id: int
    created_at: datetime
    updated_at: Optional[datetime] = None

    class Config:
        from_attributes = True
