from datetime import datetime
from math import ceil
from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.orm import Session, joinedload

from ..database import get_db
from ..models import Poetry, Comment, Like, Favorite, User
from ..schemas import (
    CommentCreate, CommentResponse,
    LikeResponse, FavoriteResponse,
    MessageResponse
)
from ..utils import get_current_active_user

router = APIRouter(prefix="/interactions", tags=["互动功能"])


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


# ==================== 评论相关 ====================

@router.post("/comments", response_model=CommentResponse, status_code=status.HTTP_201_CREATED)
def create_comment(
    comment_data: CommentCreate,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    发表评论
    
    对诗词发表评论，支持回复其他评论。
    
    - **poetry_id**: 诗词ID
    - **parent_id**: 父评论ID（可选，用于回复）
    - **content**: 评论内容
    """
    # 检查诗词是否存在
    poetry = db.query(Poetry).filter(Poetry.id == comment_data.poetry_id).first()
    if not poetry:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="诗词不存在"
        )
    
    # 检查父评论是否存在（如果有）
    if comment_data.parent_id:
        parent_comment = db.query(Comment).filter(
            Comment.id == comment_data.parent_id,
            Comment.poetry_id == comment_data.poetry_id
        ).first()
        if not parent_comment:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail="父评论不存在"
            )
    
    # 创建评论
    new_comment = Comment(
        user_id=current_user.id,
        poetry_id=comment_data.poetry_id,
        parent_id=comment_data.parent_id,
        content=comment_data.content,
        is_approved=True
    )
    
    db.add(new_comment)
    
    # 更新诗词评论计数
    poetry.comment_count += 1
    
    db.commit()
    db.refresh(new_comment)
    
    return new_comment


@router.get("/comments/poetry/{poetry_id}")
def get_poetry_comments(
    poetry_id: int,
    page: int = Query(1, ge=1),
    size: int = Query(10, ge=1, le=100),
    db: Session = Depends(get_db)
):
    """
    获取诗词的评论列表
    
    返回指定诗词的所有评论，支持分页。
    """
    # 检查诗词是否存在
    poetry = db.query(Poetry).filter(Poetry.id == poetry_id).first()
    if not poetry:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="诗词不存在"
        )
    
    query = db.query(Comment).filter(
        Comment.poetry_id == poetry_id,
        Comment.is_approved == True,
        Comment.parent_id == None  # 只获取一级评论
    ).options(
        joinedload(Comment.user)
    ).order_by(Comment.created_at.desc())
    
    result = get_paginated_response(query, page, size, db)
    result["items"] = [CommentResponse.model_validate(item) for item in result["items"]]
    
    return result


@router.delete("/comments/{comment_id}", response_model=MessageResponse)
def delete_comment(
    comment_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    删除评论
    
    只能删除自己发表的评论。
    """
    comment = db.query(Comment).filter(Comment.id == comment_id).first()
    
    if not comment:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="评论不存在"
        )
    
    # 检查是否是自己的评论
    if comment.user_id != current_user.id:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="只能删除自己的评论"
        )
    
    # 更新诗词评论计数
    poetry = db.query(Poetry).filter(Poetry.id == comment.poetry_id).first()
    if poetry:
        poetry.comment_count -= 1
    
    db.delete(comment)
    db.commit()
    
    return MessageResponse(message="评论已删除")


# ==================== 点赞相关 ====================

@router.post("/likes/{poetry_id}")
def toggle_like(
    poetry_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    点赞/取消点赞
    
    切换点赞状态：如果已点赞则取消，未点赞则添加。
    """
    # 检查诗词是否存在
    poetry = db.query(Poetry).filter(Poetry.id == poetry_id).first()
    if not poetry:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="诗词不存在"
        )
    
    # 检查是否已经点赞
    existing_like = db.query(Like).filter(
        Like.user_id == current_user.id,
        Like.poetry_id == poetry_id
    ).first()
    
    if existing_like:
        # 取消点赞
        db.delete(existing_like)
        poetry.like_count -= 1
        db.commit()
        return {"liked": False, "like_count": poetry.like_count, "message": "已取消点赞"}
    else:
        # 添加点赞
        new_like = Like(
            user_id=current_user.id,
            poetry_id=poetry_id
        )
        db.add(new_like)
        poetry.like_count += 1
        db.commit()
        return {"liked": True, "like_count": poetry.like_count, "message": "已点赞"}


@router.get("/likes/check/{poetry_id}")
def check_like_status(
    poetry_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    检查是否已点赞
    """
    existing_like = db.query(Like).filter(
        Like.user_id == current_user.id,
        Like.poetry_id == poetry_id
    ).first()
    
    return {"liked": existing_like is not None}


# ==================== 收藏相关 ====================

@router.post("/favorites/{poetry_id}")
def toggle_favorite(
    poetry_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    收藏/取消收藏
    
    切换收藏状态：如果已收藏则取消，未收藏则添加。
    """
    # 检查诗词是否存在
    poetry = db.query(Poetry).filter(Poetry.id == poetry_id).first()
    if not poetry:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="诗词不存在"
        )
    
    # 检查是否已经收藏
    existing_favorite = db.query(Favorite).filter(
        Favorite.user_id == current_user.id,
        Favorite.poetry_id == poetry_id
    ).first()
    
    if existing_favorite:
        # 取消收藏
        db.delete(existing_favorite)
        poetry.favorite_count -= 1
        db.commit()
        return {"favorited": False, "favorite_count": poetry.favorite_count, "message": "已取消收藏"}
    else:
        # 添加收藏
        new_favorite = Favorite(
            user_id=current_user.id,
            poetry_id=poetry_id
        )
        db.add(new_favorite)
        poetry.favorite_count += 1
        db.commit()
        return {"favorited": True, "favorite_count": poetry.favorite_count, "message": "已收藏"}


@router.get("/favorites/check/{poetry_id}")
def check_favorite_status(
    poetry_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    检查是否已收藏
    """
    existing_favorite = db.query(Favorite).filter(
        Favorite.user_id == current_user.id,
        Favorite.poetry_id == poetry_id
    ).first()
    
    return {"favorited": existing_favorite is not None}
