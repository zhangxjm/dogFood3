from datetime import datetime
from math import ceil
from typing import Optional
from fastapi import APIRouter, Depends, HTTPException, status, Query
from sqlalchemy.orm import Session, joinedload

from ..database import get_db
from ..models import Submission, Review, Poetry, User
from ..schemas import ReviewCreate, ReviewResponse, MessageResponse
from ..utils import get_current_admin, get_current_active_user

router = APIRouter(prefix="/reviews", tags=["审核管理"])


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


@router.get("/submissions")
def list_pending_submissions(
    page: int = Query(1, ge=1),
    size: int = Query(10, ge=1, le=100),
    status: Optional[str] = Query(None, description="筛选状态（pending/approved/rejected）"),
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """
    获取投稿列表（管理员）
    
    管理员查看所有投稿，支持按状态筛选。
    """
    query = db.query(Submission).options(
        joinedload(Submission.user)
    ).order_by(Submission.submitted_at.desc())
    
    if status:
        query = query.filter(Submission.status == status)
    
    result = get_paginated_response(query, page, size, db)
    
    from ..schemas import SubmissionResponse
    result["items"] = [SubmissionResponse.model_validate(item) for item in result["items"]]
    
    return result


@router.get("/submissions/{submission_id}")
def get_submission_for_review(
    submission_id: int,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """
    获取投稿详情用于审核
    
    管理员查看投稿详情。
    """
    submission = db.query(Submission).options(
        joinedload(Submission.user),
        joinedload(Submission.review)
    ).filter(Submission.id == submission_id).first()
    
    if not submission:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="投稿不存在"
        )
    
    from ..schemas import SubmissionResponse
    return SubmissionResponse.model_validate(submission)


@router.post("/approve", response_model=MessageResponse)
def approve_submission(
    review_data: ReviewCreate,
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """
    审核通过投稿
    
    管理员审核通过投稿，并将其发布为正式诗词。
    
    - **submission_id**: 投稿ID
    - **approved**: 是否通过
    - **reason**: 审核备注
    """
    # 检查投稿是否存在
    submission = db.query(Submission).filter(
        Submission.id == review_data.submission_id).first()
    
    if not submission:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="投稿不存在"
        )
    
    # 检查是否已经审核过
    if submission.status != "pending":
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="该投稿已被审核"
        )
    
    if review_data.approved:
        # 审核通过：创建正式诗词记录
        new_poetry = Poetry(
            title=submission.title,
            content=submission.content,
            poetry_type=submission.poetry_type,
            metrical_pattern=submission.metrical_pattern,
            annotation=submission.annotation,
            author_user_id=submission.user_id,
            is_submission=True,
            is_published=True
        )
        
        db.add(new_poetry)
        db.flush()  # 获取 poetry_id
        
        # 更新投稿状态
        submission.status = "approved"
        submission.poetry_id = new_poetry.id
        submission.reviewed_at = datetime.utcnow()
        
        # 创建审核记录
        review = Review(
            submission_id=submission.id,
            admin_id=current_admin.id,
            approved=True,
            reason=review_data.reason or "审核通过"
        )
        
        db.add(review)
        db.commit()
        
        return MessageResponse(message="投稿已审核通过并发布")
    
    else:
        # 审核拒绝
        submission.status = "rejected"
        submission.reviewed_at = datetime.utcnow()
        
        # 创建审核记录
        review = Review(
            submission_id=submission.id,
            admin_id=current_admin.id,
            approved=False,
            reason=review_data.reason or "审核未通过"
        )
        
        db.add(review)
        db.commit()
        
        return MessageResponse(message="投稿已审核拒绝")


@router.get("/history")
def list_review_history(
    page: int = Query(1, ge=1),
    size: int = Query(10, ge=1, le=100),
    current_admin: User = Depends(get_current_admin),
    db: Session = Depends(get_db)
):
    """
    获取审核历史记录
    
    管理员查看所有审核历史。
    """
    query = db.query(Review).options(
        joinedload(Review.admin),
        joinedload(Review.submission)
    ).order_by(Review.reviewed_at.desc())
    
    result = get_paginated_response(query, page, size, db)
    result["items"] = [ReviewResponse.model_validate(item) for item in result["items"]]
    
    return result
