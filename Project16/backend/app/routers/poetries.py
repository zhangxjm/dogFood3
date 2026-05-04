from typing import Optional, List
from math import ceil
from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.orm import Session, joinedload
from sqlalchemy import or_

from ..database import get_db
from ..models import Poetry, Dynasty, Author, Category, User, Like, Favorite
from ..schemas import PoetryResponse, MessageResponse
from ..utils import get_current_active_user

router = APIRouter(prefix="/poetries", tags=["诗词浏览"])


def get_paginated_response(query, page: int, size: int, db: Session):
    """
    通用分页查询函数
    
    Args:
        query: SQLAlchemy 查询对象
        page: 页码（从1开始）
        size: 每页数量
        db: 数据库会话
        
    Returns:
        dict: 包含分页信息的结果
    """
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


@router.get("")
def list_poetries(
    page: int = Query(1, ge=1, description="页码"),
    size: int = Query(10, ge=1, le=100, description="每页数量"),
    dynasty_id: Optional[int] = Query(None, description="朝代ID筛选"),
    author_id: Optional[int] = Query(None, description="作者ID筛选"),
    category_id: Optional[int] = Query(None, description="分类ID筛选"),
    poetry_type: Optional[str] = Query(None, description="诗词类型筛选（诗/词/曲等）"),
    keyword: Optional[str] = Query(None, description="关键词搜索（标题、内容、作者）"),
    sort_by: str = Query("created_at", description="排序字段"),
    sort_order: str = Query("desc", description="排序方向（asc/desc）"),
    db: Session = Depends(get_db)
):
    """
    诗词列表（浏览、搜索、筛选）
    
    支持多种筛选条件和搜索功能：
    - 按朝代、作者、分类、类型筛选
    - 关键词搜索（标题、内容、作者名称）
    - 分页和排序
    """
    # 基础查询：只返回已发布的非投稿诗词（或已通过审核的投稿）
    query = db.query(Poetry).filter(Poetry.is_published == True)
    
    # 筛选条件
    if dynasty_id:
        query = query.filter(Poetry.dynasty_id == dynasty_id)
    
    if author_id:
        query = query.filter(Poetry.author_id == author_id)
    
    if category_id:
        query = query.filter(Poetry.category_id == category_id)
    
    if poetry_type:
        query = query.filter(Poetry.poetry_type == poetry_type)
    
    # 关键词搜索
    if keyword:
        # 搜索标题、内容、作者名称
        query = query.outerjoin(Author, Poetry.author_id == Author.id)
        query = query.filter(
            or_(
                Poetry.title.contains(keyword),
                Poetry.content.contains(keyword),
                Author.name.contains(keyword) if Author.name else False
            )
        )
    
    # 排序
    sort_column = getattr(Poetry, sort_by, Poetry.created_at)
    if sort_order == "desc":
        sort_column = sort_column.desc()
    else:
        sort_column = sort_column.asc()
    
    query = query.order_by(sort_column)
    
    # 预加载关联数据
    query = query.options(
        joinedload(Poetry.poet),
        joinedload(Poetry.dynasty),
        joinedload(Poetry.category)
    )
    
    result = get_paginated_response(query, page, size, db)
    
    # 转换为响应模型
    result["items"] = [PoetryResponse.model_validate(item) for item in result["items"]]
    
    return result


@router.get("/{poetry_id}", response_model=PoetryResponse)
def get_poetry_detail(
    poetry_id: int,
    db: Session = Depends(get_db),
    current_user: Optional[User] = Depends(get_current_active_user)
):
    """
    获取诗词详情
    
    增加浏览量计数，返回完整的诗词信息（包括作者、朝代、分类等）。
    
    - **poetry_id**: 诗词ID
    """
    poetry = db.query(Poetry).options(
        joinedload(Poetry.poet),
        joinedload(Poetry.dynasty),
        joinedload(Poetry.category),
        joinedload(Poetry.author_user)
    ).filter(Poetry.id == poetry_id).first()
    
    if not poetry:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="诗词不存在"
        )
    
    # 增加浏览量
    poetry.view_count += 1
    db.commit()
    db.refresh(poetry)
    
    return poetry


@router.get("/recommend/hot")
def get_hot_poetries(
    limit: int = Query(10, ge=1, le=50, description="返回数量"),
    db: Session = Depends(get_db)
):
    """
    获取热门诗词
    
    按浏览量+点赞量综合排序返回热门诗词。
    """
    poetries = db.query(Poetry).filter(
        Poetry.is_published == True
    ).order_by(
        (Poetry.view_count + Poetry.like_count * 10).desc()
    ).options(
        joinedload(Poetry.poet),
        joinedload(Poetry.dynasty)
    ).limit(limit).all()
    
    return [PoetryResponse.model_validate(p) for p in poetries]


@router.get("/recommend/latest")
def get_latest_poetries(
    limit: int = Query(10, ge=1, le=50, description="返回数量"),
    db: Session = Depends(get_db)
):
    """
    获取最新诗词
    
    按创建时间排序返回最新诗词。
    """
    poetries = db.query(Poetry).filter(
        Poetry.is_published == True
    ).order_by(
        Poetry.created_at.desc()
    ).options(
        joinedload(Poetry.poet),
        joinedload(Poetry.dynasty)
    ).limit(limit).all()
    
    return [PoetryResponse.model_validate(p) for p in poetries]


@router.get("/user/my-poems")
def get_my_poems(
    page: int = Query(1, ge=1),
    size: int = Query(10, ge=1, le=100),
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    获取当前用户投稿的诗词
    
    需要登录，返回用户发布的所有诗词。
    """
    query = db.query(Poetry).filter(
        Poetry.author_user_id == current_user.id,
        Poetry.is_submission == True
    ).order_by(Poetry.created_at.desc())
    
    result = get_paginated_response(query, page, size, db)
    result["items"] = [PoetryResponse.model_validate(item) for item in result["items"]]
    
    return result


@router.get("/user/my-favorites")
def get_my_favorites(
    page: int = Query(1, ge=1),
    size: int = Query(10, ge=1, le=100),
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    获取当前用户收藏的诗词
    
    需要登录，返回用户收藏的所有诗词。
    """
    # 查询用户收藏的诗词ID
    favorite_poetry_ids = db.query(Favorite.poetry_id).filter(
        Favorite.user_id == current_user.id
    ).all()
    
    favorite_ids = [f[0] for f in favorite_poetry_ids]
    
    if not favorite_ids:
        return {
            "items": [],
            "total": 0,
            "page": page,
            "size": size,
            "pages": 0
        }
    
    query = db.query(Poetry).filter(
        Poetry.id.in_(favorite_ids)
    ).order_by(Poetry.created_at.desc())
    
    result = get_paginated_response(query, page, size, db)
    result["items"] = [PoetryResponse.model_validate(item) for item in result["items"]]
    
    return result
