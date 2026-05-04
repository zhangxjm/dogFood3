from datetime import datetime
from sqlalchemy import Column, Integer, String, Text, DateTime, ForeignKey, Boolean, Enum
from sqlalchemy.orm import relationship
from enum import Enum as PyEnum
from ..database import Base


class UserRole(PyEnum):
    """用户角色枚举"""
    ADMIN = "admin"  # 管理员
    USER = "user"    # 普通用户


class SubmissionStatus(PyEnum):
    """投稿状态枚举"""
    PENDING = "pending"     # 待审核
    APPROVED = "approved"   # 已通过
    REJECTED = "rejected"   # 已拒绝


class User(Base):
    """用户模型"""
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    username = Column(String(50), unique=True, index=True, nullable=False)
    email = Column(String(100), unique=True, index=True)
    hashed_password = Column(String(255), nullable=False)
    nickname = Column(String(50))
    avatar = Column(String(500))
    bio = Column(Text)  # 个人简介
    role = Column(String(20), default=UserRole.USER.value)
    is_active = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    # 关系
    poems = relationship("Poetry", back_populates="author_user")
    submissions = relationship("Submission", back_populates="user")
    comments = relationship("Comment", back_populates="user")
    likes = relationship("Like", back_populates="user")
    favorites = relationship("Favorite", back_populates="user")
    reviews = relationship("Review", back_populates="admin")


class Dynasty(Base):
    """朝代模型"""
    __tablename__ = "dynasties"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(50), unique=True, nullable=False)  # 朝代名称，如：唐、宋、元
    start_year = Column(Integer)  # 开始年份
    end_year = Column(Integer)    # 结束年份
    description = Column(Text)    # 朝代简介
    sort_order = Column(Integer, default=0)  # 排序
    created_at = Column(DateTime, default=datetime.utcnow)

    # 关系
    poets = relationship("Author", back_populates="dynasty")
    poems = relationship("Poetry", back_populates="dynasty")


class Author(Base):
    """诗人/词人模型"""
    __tablename__ = "authors"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(100), nullable=False, index=True)  # 姓名
    dynasty_id = Column(Integer, ForeignKey("dynasties.id"))
    birth_year = Column(Integer)  # 出生年份
    death_year = Column(Integer)  # 去世年份
    avatar = Column(String(500))  # 头像
    biography = Column(Text)      # 生平简介
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    # 关系
    dynasty = relationship("Dynasty", back_populates="poets")
    poems = relationship("Poetry", back_populates="poet")


class Category(Base):
    """诗词分类模型"""
    __tablename__ = "categories"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(50), unique=True, nullable=False)  # 分类名称，如：抒情、写景、怀古
    description = Column(Text)  # 分类描述
    parent_id = Column(Integer, ForeignKey("categories.id"))  # 父分类ID（支持多级分类）
    sort_order = Column(Integer, default=0)  # 排序
    created_at = Column(DateTime, default=datetime.utcnow)

    # 关系
    poems = relationship("Poetry", back_populates="category")


class Poetry(Base):
    """诗词模型"""
    __tablename__ = "poetries"

    id = Column(Integer, primary_key=True, index=True)
    title = Column(String(200), nullable=False)  # 标题
    content = Column(Text, nullable=False)  # 内容
    author_id = Column(Integer, ForeignKey("authors.id"))  # 作者ID（古代诗人）
    dynasty_id = Column(Integer, ForeignKey("dynasties.id"))  # 朝代ID
    category_id = Column(Integer, ForeignKey("categories.id"))  # 分类ID
    author_user_id = Column(Integer, ForeignKey("users.id"))  # 用户投稿的作者ID
    
    # 诗词类型：诗、词、曲、赋等
    poetry_type = Column(String(20), default="诗")
    # 格律/词牌名
    metrical_pattern = Column(String(100))
    # 赏析/注释
    annotation = Column(Text)
    appreciation = Column(Text)  # 赏析
    translation = Column(Text)   # 译文
    
    # 统计数据
    view_count = Column(Integer, default=0)  # 浏览量
    like_count = Column(Integer, default=0)  # 点赞数
    favorite_count = Column(Integer, default=0)  # 收藏数
    comment_count = Column(Integer, default=0)   # 评论数
    
    # 是否为用户投稿
    is_submission = Column(Boolean, default=False)
    # 发布状态
    is_published = Column(Boolean, default=True)
    
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    # 关系
    poet = relationship("Author", back_populates="poems")
    dynasty = relationship("Dynasty", back_populates="poems")
    category = relationship("Category", back_populates="poems")
    author_user = relationship("User", back_populates="poems")
    comments = relationship("Comment", back_populates="poetry", cascade="all, delete-orphan")
    likes = relationship("Like", back_populates="poetry", cascade="all, delete-orphan")
    favorites = relationship("Favorite", back_populates="poetry", cascade="all, delete-orphan")


class Submission(Base):
    """投稿模型 - 用户原创诗词投稿"""
    __tablename__ = "submissions"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    poetry_id = Column(Integer, ForeignKey("poetries.id"))
    
    # 投稿内容（审核通过前存储在这里）
    title = Column(String(200), nullable=False)
    content = Column(Text, nullable=False)
    poetry_type = Column(String(20), default="诗")
    metrical_pattern = Column(String(100))
    annotation = Column(Text)
    
    # 审核状态
    status = Column(String(20), default=SubmissionStatus.PENDING.value)
    
    # 提交时间和审核时间
    submitted_at = Column(DateTime, default=datetime.utcnow)
    reviewed_at = Column(DateTime)
    
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    # 关系
    user = relationship("User", back_populates="submissions")
    review = relationship("Review", back_populates="submission", uselist=False, cascade="all, delete-orphan")


class Review(Base):
    """审核记录模型"""
    __tablename__ = "reviews"

    id = Column(Integer, primary_key=True, index=True)
    submission_id = Column(Integer, ForeignKey("submissions.id"), nullable=False)
    admin_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    
    # 审核结果
    approved = Column(Boolean, nullable=False)
    # 审核备注/原因
    reason = Column(Text)
    
    reviewed_at = Column(DateTime, default=datetime.utcnow)

    # 关系
    submission = relationship("Submission", back_populates="review")
    admin = relationship("User", back_populates="reviews")


class Comment(Base):
    """评论模型"""
    __tablename__ = "comments"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    poetry_id = Column(Integer, ForeignKey("poetries.id"), nullable=False)
    # 父评论ID（支持回复）
    parent_id = Column(Integer, ForeignKey("comments.id"))
    
    content = Column(Text, nullable=False)
    is_approved = Column(Boolean, default=True)  # 是否审核通过
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    # 关系
    user = relationship("User", back_populates="comments")
    poetry = relationship("Poetry", back_populates="comments")
    replies = relationship("Comment", backref="parent", remote_side=[id])


class Like(Base):
    """点赞模型"""
    __tablename__ = "likes"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    poetry_id = Column(Integer, ForeignKey("poetries.id"), nullable=False)
    created_at = Column(DateTime, default=datetime.utcnow)

    # 关系
    user = relationship("User", back_populates="likes")
    poetry = relationship("Poetry", back_populates="likes")

    # 复合唯一约束，防止重复点赞
    __mapper_args__ = {
        "primary_key": [user_id, poetry_id]
    }


class Favorite(Base):
    """收藏模型"""
    __tablename__ = "favorites"

    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    poetry_id = Column(Integer, ForeignKey("poetries.id"), nullable=False)
    created_at = Column(DateTime, default=datetime.utcnow)

    # 关系
    user = relationship("User", back_populates="favorites")
    poetry = relationship("Poetry", back_populates="favorites")

    # 复合唯一约束，防止重复收藏
    __mapper_args__ = {
        "primary_key": [user_id, poetry_id]
    }
