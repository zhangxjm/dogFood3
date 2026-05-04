from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime

class UserBase(BaseModel):
    username: str = Field(..., min_length=2, max_length=50)
    email: Optional[str] = None

class UserCreate(UserBase):
    password: str = Field(..., min_length=6, max_length=50)

class UserLogin(BaseModel):
    username: str
    password: str

class UserResponse(UserBase):
    id: int
    is_admin: bool
    created_at: datetime
    
    class Config:
        from_attributes = True

class CategoryBase(BaseModel):
    name: str = Field(..., min_length=1, max_length=50)
    description: Optional[str] = None
    icon: Optional[str] = None
    sort_order: int = 0
    is_featured: bool = False

class CategoryCreate(CategoryBase):
    pass

class CategoryUpdate(CategoryBase):
    pass

class CategoryResponse(CategoryBase):
    id: int
    created_at: datetime
    updated_at: datetime
    
    class Config:
        from_attributes = True

class TemplateBase(BaseModel):
    name: str = Field(..., min_length=1, max_length=100)
    description: Optional[str] = None
    category_id: int
    thumbnail_url: Optional[str] = None
    background_image: Optional[str] = None
    background_color: str = "#ffffff"
    default_text: Optional[str] = None
    default_font: str = "Arial"
    default_font_size: int = 24
    default_font_color: str = "#000000"
    default_text_align: str = "center"
    is_active: bool = True
    is_featured: bool = False

class TemplateCreate(TemplateBase):
    pass

class TemplateUpdate(TemplateBase):
    pass

class TemplateResponse(TemplateBase):
    id: int
    view_count: int
    use_count: int
    created_at: datetime
    updated_at: datetime
    
    class Config:
        from_attributes = True

class CardBase(BaseModel):
    title: str = Field(..., min_length=1, max_length=100)
    content: Optional[str] = None
    custom_text: Optional[str] = None
    font: Optional[str] = None
    font_size: Optional[int] = None
    font_color: Optional[str] = None
    text_align: Optional[str] = None
    background_image: Optional[str] = None
    background_color: Optional[str] = None
    is_public: bool = False

class CardCreate(CardBase):
    template_id: Optional[int] = None

class CardUpdate(CardBase):
    pass

class CardResponse(CardBase):
    id: int
    user_id: int
    template_id: Optional[int]
    share_token: Optional[str]
    view_count: int
    created_at: datetime
    updated_at: datetime
    
    class Config:
        from_attributes = True

class FavoriteBase(BaseModel):
    user_id: int
    template_id: int

class FavoriteCreate(BaseModel):
    template_id: int

class FavoriteResponse(BaseModel):
    id: int
    user_id: int
    template_id: int
    created_at: datetime
    
    class Config:
        from_attributes = True

class Token(BaseModel):
    access_token: str
    token_type: str = "bearer"

class TokenData(BaseModel):
    user_id: Optional[int] = None
    username: Optional[str] = None
    is_admin: bool = False
