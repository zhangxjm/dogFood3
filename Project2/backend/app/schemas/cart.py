from pydantic import BaseModel, Field
from typing import Optional
from decimal import Decimal
from datetime import datetime

class CartBase(BaseModel):
    product_id: int = Field(..., description="商品ID")
    quantity: int = Field(1, gt=0, description="数量")

class CartCreate(CartBase):
    pass

class CartUpdate(BaseModel):
    quantity: int = Field(..., gt=0, description="数量")

class CartResponse(BaseModel):
    id: int
    user_id: int
    product_id: int
    quantity: int
    created_at: datetime
    updated_at: Optional[datetime] = None

    class Config:
        from_attributes = True

class CartDetailResponse(CartResponse):
    product_name: str
    product_image: Optional[str] = None
    product_price: Decimal
    product_unit: str
    is_on_sale: bool
