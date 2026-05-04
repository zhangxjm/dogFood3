from pydantic import BaseModel, Field
from typing import Optional, List
from decimal import Decimal
from datetime import datetime

class OrderItemBase(BaseModel):
    product_id: int
    product_name: str
    product_image: Optional[str] = None
    price: Decimal
    quantity: int
    total_price: Decimal
    unit: str = "份"

class OrderItemResponse(OrderItemBase):
    id: int
    order_id: int
    created_at: datetime

    class Config:
        from_attributes = True

class OrderBase(BaseModel):
    address_id: int = Field(..., description="地址ID")
    remark: Optional[str] = Field(None, max_length=500, description="备注")

class OrderCreate(OrderBase):
    cart_ids: List[int] = Field(..., description="购物车ID列表")

class OrderUpdate(BaseModel):
    remark: Optional[str] = None
    status: Optional[str] = None

class OrderStatusUpdate(BaseModel):
    status: str = Field(..., description="订单状态")

class OrderResponse(BaseModel):
    id: int
    order_no: str
    user_id: int
    total_amount: Decimal
    status: str
    remark: Optional[str] = None
    receiver_name: str
    receiver_phone: str
    receiver_address: str
    created_at: datetime
    updated_at: Optional[datetime] = None
    items: List[OrderItemResponse] = []

    class Config:
        from_attributes = True

class OrderListResponse(OrderResponse):
    pass
