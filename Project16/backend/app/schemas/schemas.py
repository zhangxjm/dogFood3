from datetime import datetime
from typing import Optional, List
from pydantic import BaseModel, Field, EmailStr
from enum import Enum


class UserRole(str, Enum):
    """用户角色枚举"""
    ADMIN = "admin"
    USER = "user"


class SubmissionStatus(str, Enum):
    """投稿状态枚举"""
    PENDING = "pending"
    APPROVED = "approved"
    REJECTED = "rejected"


# ==================== 用户相关 Schema ====================

class UserBase(BaseModel):
    """用户基础模型"""
    username: str = Field(..., min_length=2, max_length=50, description="用户名")
    email: Optional[EmailStr] = Field(None, description="邮箱")
    nickname: Optional[str] = Field(None, max_length=50, description="昵称")
    avatar: Optional[str] = Field(None, description="头像URL")
    bio: Optional[str] = Field(None, description="个人简介")


class UserCreate(UserBase):
    """用户注册模型"""
    password: str = Field(..., min_length=6, max_length=100, description="密码")


class UserUpdate(BaseModel):
    """用户更新模型"""
    email: Optional[EmailStr] = None
    nickname: Optional[str] = None
    avatar: Optional[str] = None
    bio: Optional[str] = None


class UserLogin(BaseModel):
    """用户登录模型"""
    username: str = Field(..., description="用户名")
    password: str = Field(..., description="密码")


class UserResponse(UserBase):
    """用户响应模型"""
    id: int
    role: str
    is_active: bool
    created_at: datetime

    class Config:
        from_attributes = True


# ==================== Token 相关 Schema ====================

class Token(BaseModel):
    """登录令牌"""
    access_token: str
    token_type: str = "bearer"
    user: UserResponse


class TokenData(BaseModel):
    """令牌数据"""
    user_id: Optional[int] = None
    username: Optional[str] = None
    role: Optional[str] = None


# ==================== 朝代相关 Schema ====================

class DynastyBase(BaseModel):
    """朝代基础模型"""
    name: str = Field(..., max_length=50, description="朝代名称")
    start_year: Optional[int] = Field(None, description="开始年份")
    end_year: Optional[int] = Field(None, description="结束年份")
    description: Optional[str] = Field(None, description="朝代简介")
    sort_order: int = Field(default=0, description="排序")


class DynastyCreate(DynastyBase):
    """朝代创建模型"""
    pass


class DynastyResponse(DynastyBase):
    """朝代响应模型"""
    id: int
    created_at: datetime

    class Config:
        from_attributes = True


# ==================== 作者相关 Schema ====================

class AuthorBase(BaseModel):
    """作者基础模型"""
    name: str = Field(..., max_length=100, description="姓名")
    dynasty_id: Optional[int] = Field(None, description="朝代ID")
    birth_year: Optional[int] = Field(None, description="出生年份")
    death_year: Optional[int] = Field(None, description="去世年份")
    avatar: Optional[str] = Field(None, description="头像")
    biography: Optional[str] = Field(None, description="生平简介")


class AuthorCreate(AuthorBase):
    """作者创建模型"""
    pass


class AuthorResponse(AuthorBase):
    """作者响应模型"""
    id: int
    dynasty: Optional[DynastyResponse] = None
    created_at: datetime

    class Config:
        from_attributes = True


# ==================== 分类相关 Schema ====================

class CategoryBase(BaseModel):
    """分类基础模型"""
    name: str = Field(..., max_length=50, description="分类名称")
    description: Optional[str] = Field(None, description="分类描述")
    parent_id: Optional[int] = Field(None, description="父分类ID")
    sort_order: int = Field(default=0, description="排序")


class CategoryCreate(CategoryBase):
    """分类创建模型"""
    pass


class CategoryResponse(CategoryBase):
    """分类响应模型"""
    id: int
    created_at: datetime

    class Config:
        from_attributes = True


# ==================== 诗词相关 Schema ====================

class PoetryBase(BaseModel):
    """诗词基础模型"""
    title: str = Field(..., max_length=200, description="标题")
    content: str = Field(..., description="内容")
    author_id: Optional[int] = Field(None, description="古代诗人ID")
    dynasty_id: Optional[int] = Field(None, description="朝代ID")
    category_id: Optional[int] = Field(None, description="分类ID")
    poetry_type: str = Field(default="诗", description="诗词类型")
    metrical_pattern: Optional[str] = Field(None, description="格律/词牌名")
    annotation: Optional[str] = Field(None, description="注释")
    appreciation: Optional[str] = Field(None, description="赏析")
    translation: Optional[str] = Field(None, description="译文")


class PoetryCreate(PoetryBase):
    """诗词创建模型"""
    pass


class PoetryUpdate(BaseModel):
    """诗词更新模型"""
    title: Optional[str] = None
    content: Optional[str] = None
    category_id: Optional[int] = None
    poetry_type: Optional[str] = None
    metrical_pattern: Optional[str] = None
    annotation: Optional[str] = None
    appreciation: Optional[str] = None
    translation: Optional[str] = None


class PoetryResponse(PoetryBase):
    """诗词响应模型"""
    id: int
    author_user_id: Optional[int] = None
    view_count: int
    like_count: int
    favorite_count: int
    comment_count: int
    is_submission: bool
    is_published: bool
    poet: Optional[AuthorResponse] = None
    dynasty: Optional[DynastyResponse] = None
    category: Optional[CategoryResponse] = None
    author_user: Optional[UserResponse] = None
    created_at: datetime
    updated_at: datetime

    class Config:
        from_attributes = True


# ==================== 投稿相关 Schema ====================

class SubmissionBase(BaseModel):
    """投稿基础模型"""
    title: str = Field(..., max_length=200, description="标题")
    content: str = Field(..., description="内容")
    poetry_type: str = Field(default="诗", description="诗词类型")
    metrical_pattern: Optional[str] = Field(None, description="格律/词牌名")
    annotation: Optional[str] = Field(None, description="注释")


class SubmissionCreate(SubmissionBase):
    """投稿创建模型"""
    pass


class SubmissionResponse(SubmissionBase):
    """投稿响应模型"""
    id: int
    user_id: int
    poetry_id: Optional[int] = None
    status: str
    submitted_at: datetime
    reviewed_at: Optional[datetime] = None
    user: Optional[UserResponse] = None
    created_at: datetime
    updated_at: datetime

    class Config:
        from_attributes = True


# ==================== 审核相关 Schema ====================

class ReviewCreate(BaseModel):
    """审核创建模型"""
    submission_id: int = Field(..., description="投稿ID")
    approved: bool = Field(..., description="是否通过")
    reason: Optional[str] = Field(None, description="审核原因/备注")


class ReviewResponse(BaseModel):
    """审核响应模型"""
    id: int
    submission_id: int
    admin_id: int
    approved: bool
    reason: Optional[str]
    reviewed_at: datetime
    admin: Optional[UserResponse] = None

    class Config:
        from_attributes = True


# ==================== 评论相关 Schema ====================

class CommentCreate(BaseModel):
    """评论创建模型"""
    poetry_id: int = Field(..., description="诗词ID")
    parent_id: Optional[int] = Field(None, description="父评论ID")
    content: str = Field(..., description="评论内容")


class CommentResponse(BaseModel):
    """评论响应模型"""
    id: int
    user_id: int
    poetry_id: int
    parent_id: Optional[int]
    content: str
    is_approved: bool
    user: Optional[UserResponse] = None
    created_at: datetime
    updated_at: datetime

    class Config:
        from_attributes = True


# ==================== 点赞/收藏相关 Schema ====================

class LikeResponse(BaseModel):
    """点赞响应模型"""
    id: int
    user_id: int
    poetry_id: int
    created_at: datetime

    class Config:
        from_attributes = True


class FavoriteResponse(BaseModel):
    """收藏响应模型"""
    id: int
    user_id: int
    poetry_id: int
    created_at: datetime

    class Config:
        from_attributes = True


# ==================== 通用响应 Schema ====================

class MessageResponse(BaseModel):
    """通用消息响应"""
    message: str


class PaginatedResponse(BaseModel):
    """分页响应"""
    items: List
    total: int
    page: int
    size: int
    pages: int
