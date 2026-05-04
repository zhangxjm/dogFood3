from pydantic import BaseModel, Field
from typing import Optional
from decimal import Decimal
from datetime import datetime

class ProductBase(BaseModel):
    name: str = Field(..., min_length=1, max_length=100, description="商品名称")
    category_id: int = Field(..., description="分类ID")
    price: Decimal = Field(..., gt=0, description="价格")
    original_price: Optional[Decimal] = Field(None, description="原价")
    stock: int = Field(0, ge=0, description="库存")
    image: Optional[str] = Field(None, description="主图")
    images: Optional[str] = Field(None, description="图片列表(JSON)")
    description: Optional[str] = Field(None, description="描述")
    detail: Optional[str] = Field(None, description="详情")
    is_hot: bool = Field(False, description="是否热销")
    is_new: bool = Field(False, description="是否新品")
    sort_order: int = Field(0, description="排序")
    unit: str = Field("份", description="单位")

class ProductCreate(ProductBase):
    pass

class ProductUpdate(BaseModel):
    name: Optional[str] = None
    category_id: Optional[int] = None
    price: Optional[Decimal] = None
    original_price: Optional[Decimal] = None
    stock: Optional[int] = None
    image: Optional[str] = None
    images: Optional[str] = None
    description: Optional[str] = None
    detail: Optional[str] = None
    is_on_sale: Optional[bool] = None
    is_hot: Optional[bool] = None
    is_new: Optional[bool] = None
    sort_order: Optional[int] = None
    unit: Optional[str] = None

class ProductResponse(ProductBase):
    id: int
    sales: int
    is_on_sale: bool
    created_at: datetime

    class Config:
        from_attributes = True

class ProductList(ProductResponse):
    pass
