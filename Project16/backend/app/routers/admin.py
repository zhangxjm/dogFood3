from datetime import datetime
from math import ceil
from typing import Optional, List
from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.orm import Session, joinedload

from ..database import get_db
from ..models import (
    User, Poetry, Dynasty, Author, Category, Comment
)
from ..schemas import (
    DynastyCreate, DynastyResponse,
    AuthorCreate, AuthorResponse,
    CategoryCreate, CategoryResponse,
    UserResponse, PoetryResponse,
    PoetryUpdate, MessageResponse
)
from ..utils import get_current_admin, get_password_hash

router = APIRouter(prefix="/admin", tags=["系统管理"])


def get_paginated_response(query, page: int, size: int, db: Session):
    """通用分页查询函数"""
    total = query.count()
    pages = ceil(total / size) if size > 0 else 0
    offset = (page - 1) * size
    
    items = query.offset(offset).limit(size).all()
    
    return {
        "items": items,
        "total": total,
        "page": page,
        "size": size,
        "pages": pages
    }


# ==================== 朝代管理 ====================

@router.post("/dynasties", response_model=DynastyResponse, status_code=status.HTTP_201_CREATED)
def create_dynasty(
    dynasty_data: DynastyCreate,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """创建新朝代"""
    # 检查朝代名称是否已存在
    existing = db.query(Dynasty).filter(Dynasty.name == dynasty_data.name).first()
    if existing:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="朝代名称已存在"
        )
    
    new_dynasty = Dynasty(**dynasty_data.model_dump())
    db.add(new_dynasty)
    db.commit()
    db.refresh(new_dynasty)
    
    return new_dynasty


@router.get("/dynasties")
def list_dynasties(
    page: int = Query(1, ge=1),
    size: int = Query(100, ge=1, le=100),
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """获取朝代列表"""
    query = db.query(Dynasty).order_by(Dynasty.sort_order.asc())
    result = get_paginated_response(query, page, size, db)
    result["items"] = [DynastyResponse.model_validate(item) for item in result["items"]]
    return result


@router.get("/dynasties/all", response_model=List[DynastyResponse])
def get_all_dynasties(
    db: Session = Depends(get_db)
):
    """获取所有朝代（不分页，用于下拉选择）"""
    dynasties = db.query(Dynasty).order_by(Dynasty.sort_order.asc()).all()
    return [DynastyResponse.model_validate(d) for d in dynasties]


@router.put("/dynasties/{dynasty_id}", response_model=DynastyResponse)
def update_dynasty(
    dynasty_id: int,
    dynasty_data: DynastyCreate,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """更新朝代"""
    dynasty = db.query(Dynasty).filter(Dynasty.id == dynasty_id).first()
    if not dynasty:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="朝代不存在")
    
    # 检查名称冲突
    existing = db.query(Dynasty).filter(
        Dynasty.name == dynasty_data.name,
        Dynasty.id != dynasty_id
    ).first()
    if existing:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="朝代名称已存在"
        )
    
    for key, value in dynasty_data.model_dump(exclude_unset=True).items():
        setattr(dynasty, key, value)
    
    db.commit()
    db.refresh(dynasty)
    return dynasty


@router.delete("/dynasties/{dynasty_id}", response_model=MessageResponse)
def delete_dynasty(
    dynasty_id: int,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """删除朝代"""
    dynasty = db.query(Dynasty).filter(Dynasty.id == dynasty_id).first()
    if not dynasty:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="朝代不存在")
    
    # 检查是否有关联数据
    has_authors = db.query(Author).filter(Author.dynasty_id == dynasty_id).first()
    has_poems = db.query(Poetry).filter(Poetry.dynasty_id == dynasty_id).first()
    
    if has_authors or has_poems:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="该朝代有关联数据，无法删除"
        )
    
    db.delete(dynasty)
    db.commit()
    return MessageResponse(message="朝代已删除")


# ==================== 作者管理 ====================

@router.post("/authors", response_model=AuthorResponse, status_code=status.HTTP_201_CREATED)
def create_author(
    author_data: AuthorCreate,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """创建新作者"""
    new_author = Author(**author_data.model_dump())
    db.add(new_author)
    db.commit()
    db.refresh(new_author)
    return new_author


@router.get("/authors")
def list_authors(
    page: int = Query(1, ge=1),
    size: int = Query(20, ge=1, le=100),
    dynasty_id: Optional[int] = Query(None, description="朝代筛选"),
    keyword: Optional[str] = Query(None, description="姓名搜索"),
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """获取作者列表"""
    query = db.query(Author).options(joinedload(Author.dynasty))
    
    if dynasty_id:
        query = query.filter(Author.dynasty_id == dynasty_id)
    
    if keyword:
        query = query.filter(Author.name.contains(keyword))
    
    query = query.order_by(Author.name.asc())
    result = get_paginated_response(query, page, size, db)
    result["items"] = [AuthorResponse.model_validate(item) for item in result["items"]]
    return result


@router.get("/authors/all")
def get_all_authors(
    dynasty_id: Optional[int] = Query(None),
    db: Session = Depends(get_db)
):
    """获取所有作者（不分页，用于下拉选择）"""
    query = db.query(Author)
    if dynasty_id:
        query = query.filter(Author.dynasty_id == dynasty_id)
    authors = query.order_by(Author.name.asc()).all()
    return [AuthorResponse.model_validate(a) for a in authors]


@router.put("/authors/{author_id}", response_model=AuthorResponse)
def update_author(
    author_id: int,
    author_data: AuthorCreate,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """更新作者"""
    author = db.query(Author).filter(Author.id == author_id).first()
    if not author:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作者不存在")
    
    for key, value in author_data.model_dump(exclude_unset=True).items():
        setattr(author, key, value)
    
    db.commit()
    db.refresh(author)
    return author


@router.delete("/authors/{author_id}", response_model=MessageResponse)
def delete_author(
    author_id: int,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """删除作者"""
    author = db.query(Author).filter(Author.id == author_id).first()
    if not author:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="作者不存在")
    
    # 检查是否有关联诗词
    has_poems = db.query(Poetry).filter(Poetry.author_id == author_id).first()
    if has_poems:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="该作者有关联诗词，无法删除"
        )
    
    db.delete(author)
    db.commit()
    return MessageResponse(message="作者已删除")


# ==================== 分类管理 ====================

@router.post("/categories", response_model=CategoryResponse, status_code=status.HTTP_201_CREATED)
def create_category(
    category_data: CategoryCreate,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """创建新分类"""
    existing = db.query(Category).filter(Category.name == category_data.name).first()
    if existing:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="分类名称已存在"
        )
    
    new_category = Category(**category_data.model_dump())
    db.add(new_category)
    db.commit()
    db.refresh(new_category)
    return new_category


@router.get("/categories/all", response_model=List[CategoryResponse])
def get_all_categories(db: Session = Depends(get_db)):
    """获取所有分类"""
    categories = db.query(Category).order_by(Category.sort_order.asc()).all()
    return [CategoryResponse.model_validate(c) for c in categories]


@router.put("/categories/{category_id}", response_model=CategoryResponse)
def update_category(
    category_id: int,
    category_data: CategoryCreate,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """更新分类"""
    category = db.query(Category).filter(Category.id == category_id).first()
    if not category:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="分类不存在")
    
    existing = db.query(Category).filter(
        Category.name == category_data.name,
        Category.id != category_id
    ).first()
    if existing:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="分类名称已存在"
        )
    
    for key, value in category_data.model_dump(exclude_unset=True).items():
        setattr(category, key, value)
    
    db.commit()
    db.refresh(category)
    return category


@router.delete("/categories/{category_id}", response_model=MessageResponse)
def delete_category(
    category_id: int,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """删除分类"""
    category = db.query(Category).filter(Category.id == category_id).first()
    if not category:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="分类不存在")
    
    has_poems = db.query(Poetry).filter(Poetry.category_id == category_id).first()
    if has_poems:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="该分类有关联诗词，无法删除"
        )
    
    db.delete(category)
    db.commit()
    return MessageResponse(message="分类已删除")


# ==================== 用户管理 ====================

@router.get("/users")
def list_users(
    page: int = Query(1, ge=1),
    size: int = Query(20, ge=1, le=100),
    role: Optional[str] = Query(None, description="角色筛选"),
    is_active: Optional[bool] = Query(None, description="状态筛选"),
    keyword: Optional[str] = Query(None, description="用户名搜索"),
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """获取用户列表"""
    query = db.query(User)
    
    if role:
        query = query.filter(User.role == role)
    
    if is_active is not None:
        query = query.filter(User.is_active == is_active)
    
    if keyword:
        query = query.filter(
            User.username.contains(keyword) | User.nickname.contains(keyword)
        )
    
    query = query.order_by(User.created_at.desc())
    result = get_paginated_response(query, page, size, db)
    result["items"] = [UserResponse.model_validate(item) for item in result["items"]]
    return result


@router.put("/users/{user_id}/toggle-active", response_model=MessageResponse)
def toggle_user_active(
    user_id: int,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """启用/禁用用户"""
    user = db.query(User).filter(User.id == user_id).first()
    if not user:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="用户不存在")
    
    # 不能禁用自己
    if user.id == current_admin.id:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="不能禁用自己"
        )
    
    user.is_active = not user.is_active
    db.commit()
    
    status_text = "已启用" if user.is_active else "已禁用"
    return MessageResponse(message=f"用户{status_text}")


@router.put("/users/{user_id}/make-admin", response_model=MessageResponse)
def make_user_admin(
    user_id: int,
    is_admin: bool = Query(True, description="是否设为管理员"),
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """设置/取消管理员权限"""
    user = db.query(User).filter(User.id == user_id).first()
    if not user:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="用户不存在")
    
    user.role = "admin" if is_admin else "user"
    db.commit()
    
    action = "已设为管理员" if is_admin else "已取消管理员权限"
    return MessageResponse(message=f"用户{action}")


# ==================== 诗词管理 ====================

@router.put("/poetries/{poetry_id}")
def update_poetry_admin(
    poetry_id: int,
    poetry_data: PoetryUpdate,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """管理员更新诗词"""
    poetry = db.query(Poetry).filter(Poetry.id == poetry_id).first()
    if not poetry:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="诗词不存在")
    
    for key, value in poetry_data.model_dump(exclude_unset=True).items():
        setattr(poetry, key, value)
    
    db.commit()
    db.refresh(poetry)
    return PoetryResponse.model_validate(poetry)


@router.delete("/poetries/{poetry_id}", response_model=MessageResponse)
def delete_poetry_admin(
    poetry_id: int,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """管理员删除诗词"""
    poetry = db.query(Poetry).filter(Poetry.id == poetry_id).first()
    if not poetry:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="诗词不存在")
    
    db.delete(poetry)
    db.commit()
    return MessageResponse(message="诗词已删除")


@router.put("/poetries/{poetry_id}/toggle-publish", response_model=MessageResponse)
def toggle_poetry_publish(
    poetry_id: int,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """上架/下架诗词"""
    poetry = db.query(Poetry).filter(Poetry.id == poetry_id).first()
    if not poetry:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="诗词不存在")
    
    poetry.is_published = not poetry.is_published
    db.commit()
    
    status_text = "已上架" if poetry.is_published else "已下架"
    return MessageResponse(message=f"诗词{status_text}")


# ==================== 评论管理 ====================

@router.get("/comments")
def list_comments_admin(
    page: int = Query(1, ge=1),
    size: int = Query(20, ge=1, le=100),
    is_approved: Optional[bool] = Query(None),
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """获取评论列表（管理员）"""
    query = db.query(Comment).options(
        joinedload(Comment.user),
        joinedload(Comment.poetry)
    ).order_by(Comment.created_at.desc())
    
    if is_approved is not None:
        query = query.filter(Comment.is_approved == is_approved)
    
    result = get_paginated_response(query, page, size, db)
    
    from ..schemas import CommentResponse
    result["items"] = [CommentResponse.model_validate(item) for item in result["items"]]
    return result


@router.delete("/comments/{comment_id}", response_model=MessageResponse)
def delete_comment_admin(
    comment_id: int,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """管理员删除评论"""
    comment = db.query(Comment).filter(Comment.id == comment_id).first()
    if not comment:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="评论不存在")
    
    # 更新诗词评论计数
    poetry = db.query(Poetry).filter(Poetry.id == comment.poetry_id).first()
    if poetry:
        poetry.comment_count -= 1
    
    db.delete(comment)
    db.commit()
    return MessageResponse(message="评论已删除")
