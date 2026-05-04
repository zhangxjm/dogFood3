from datetime import datetime
from math import ceil
from typing import Optional
from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.orm import Session, joinedload

from ..database import get_db
from ..models import Submission, User, Poetry
from ..schemas import (
    SubmissionCreate, SubmissionResponse,
    PoetryResponse, MessageResponse
)
from ..utils import get_current_active_user

router = APIRouter(prefix="/submissions", tags=["用户投稿"])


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


@router.post("", response_model=SubmissionResponse, status_code=status.HTTP_201_CREATED)
def create_submission(
    submission_data: SubmissionCreate,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    用户投稿
    
    提交原创诗词投稿，需要管理员审核通过后才能发布。
    
    - **title**: 诗词标题
    - **content**: 诗词内容
    - **poetry_type**: 诗词类型（诗/词/曲等）
    - **metrical_pattern**: 格律/词牌名
    - **annotation**: 注释
    """
    # 创建投稿记录
    new_submission = Submission(
        user_id=current_user.id,
        title=submission_data.title,
        content=submission_data.content,
        poetry_type=submission_data.poetry_type,
        metrical_pattern=submission_data.metrical_pattern,
        annotation=submission_data.annotation,
        status="pending"
    )
    
    db.add(new_submission)
    db.commit()
    db.refresh(new_submission)
    
    return new_submission


@router.get("")
def list_submissions(
    page: int = Query(1, ge=1),
    size: int = Query(10, ge=1, le=100),
    status: Optional[str] = Query(None, description="筛选状态（pending/approved/rejected）"),
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    获取当前用户的投稿列表
    
    支持按状态筛选查看投稿进度。
    """
    query = db.query(Submission).filter(
        Submission.user_id == current_user.id
    ).options(
        joinedload(Submission.user)
    ).order_by(Submission.created_at.desc())
    
    if status:
        query = query.filter(Submission.status == status)
    
    result = get_paginated_response(query, page, size, db)
    result["items"] = [SubmissionResponse.model_validate(item) for item in result["items"]]
    
    return result


@router.get("/{submission_id}", response_model=SubmissionResponse)
def get_submission_detail(
    submission_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    获取投稿详情
    
    只能查看自己的投稿详情。
    """
    submission = db.query(Submission).options(
        joinedload(Submission.user),
        joinedload(Submission.review)
    ).filter(
        Submission.id == submission_id,
        Submission.user_id == current_user.id
    ).first()
    
    if not submission:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="投稿不存在"
        )
    
    return submission


@router.put("/{submission_id}", response_model=SubmissionResponse)
def update_submission(
    submission_id: int,
    submission_data: SubmissionCreate,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    编辑投稿
    
    只能编辑自己的、状态为 pending（待审核）的投稿。
    """
    submission = db.query(Submission).filter(
        Submission.id == submission_id,
        Submission.user_id == current_user.id
    ).first()
    
    if not submission:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="投稿不存在"
        )
    
    # 只能编辑待审核的投稿
    if submission.status != "pending":
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="只能编辑待审核状态的投稿"
        )
    
    # 更新投稿信息
    update_data = submission_data.model_dump(exclude_unset=True)
    for key, value in update_data.items():
        setattr(submission, key, value)
    
    db.commit()
    db.refresh(submission)
    
    return submission


@router.delete("/{submission_id}", response_model=MessageResponse)
def delete_submission(
    submission_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """
    删除投稿
    
    只能删除自己的、状态为 pending（待审核）的投稿。
    """
    submission = db.query(Submission).filter(
        Submission.id == submission_id,
        Submission.user_id == current_user.id
    ).first()
    
    if not submission:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="投稿不存在"
        )
    
    # 只能删除待审核的投稿
    if submission.status != "pending":
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="只能删除待审核状态的投稿"
        )
    
    db.delete(submission)
    db.commit()
    
    return MessageResponse(message="投稿已删除")
