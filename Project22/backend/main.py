from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from sqlalchemy import create_engine, Column, Integer, String, Text, DateTime, ForeignKey, Boolean, Float
from sqlalchemy.ext.declarative import declarative_base
from sqlalchemy.orm import sessionmaker, relationship
from datetime import datetime
from pydantic import BaseModel
from typing import List, Optional
import os

# 数据库配置
DATABASE_URL = "sqlite:///./anime_community.db"
engine = create_engine(DATABASE_URL, connect_args={"check_same_thread": False})
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)
Base = declarative_base()

# 模型定义
class User(Base):
    __tablename__ = "users"
    id = Column(Integer, primary_key=True, index=True)
    username = Column(String(50), unique=True, index=True)
    email = Column(String(100), unique=True, index=True)
    password = Column(String(255))
    avatar = Column(String(255), default="/static/default_avatar.png")
    bio = Column(Text, default="")
    created_at = Column(DateTime, default=datetime.utcnow)
    is_admin = Column(Boolean, default=False)
    
    works = relationship("Work", back_populates="author")
    comments = relationship("Comment", back_populates="user")
    favorites = relationship("Favorite", back_populates="user")
    followers = relationship("Follow", foreign_keys="Follow.following_id", back_populates="following")
    following = relationship("Follow", foreign_keys="Follow.follower_id", back_populates="follower")

class Category(Base):
    __tablename__ = "categories"
    id = Column(Integer, primary_key=True, index=True)
    name = Column(String(50), unique=True)
    description = Column(Text)
    type = Column(String(20))  # info, illustration, novel
    
    works = relationship("Work", back_populates="category")
    news = relationship("News", back_populates="category")

class News(Base):
    __tablename__ = "news"
    id = Column(Integer, primary_key=True, index=True)
    title = Column(String(200))
    content = Column(Text)
    cover = Column(String(255))
    category_id = Column(Integer, ForeignKey("categories.id"))
    author_id = Column(Integer, ForeignKey("users.id"))
    is_published = Column(Boolean, default=True)
    is_reviewed = Column(Boolean, default=True)
    views = Column(Integer, default=0)
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    category = relationship("Category", back_populates="news")
    author = relationship("User", backref="news")

class Work(Base):
    __tablename__ = "works"
    id = Column(Integer, primary_key=True, index=True)
    title = Column(String(200))
    description = Column(Text)
    content = Column(Text)
    cover = Column(String(255))
    type = Column(String(20))  # illustration, novel
    category_id = Column(Integer, ForeignKey("categories.id"))
    author_id = Column(Integer, ForeignKey("users.id"))
    is_published = Column(Boolean, default=True)
    is_reviewed = Column(Boolean, default=True)
    views = Column(Integer, default=0)
    likes_count = Column(Integer, default=0)
    comments_count = Column(Integer, default=0)
    created_at = Column(DateTime, default=datetime.utcnow)
    updated_at = Column(DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    category = relationship("Category", back_populates="works")
    author = relationship("User", back_populates="works")
    comments = relationship("Comment", back_populates="work")
    favorites = relationship("Favorite", back_populates="work")

class Comment(Base):
    __tablename__ = "comments"
    id = Column(Integer, primary_key=True, index=True)
    content = Column(Text)
    work_id = Column(Integer, ForeignKey("works.id"))
    user_id = Column(Integer, ForeignKey("users.id"))
    parent_id = Column(Integer, ForeignKey("comments.id"), nullable=True)
    is_reviewed = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)
    
    work = relationship("Work", back_populates="comments")
    user = relationship("User", back_populates="comments")
    replies = relationship("Comment", backref="parent", remote_side=[id])

class Favorite(Base):
    __tablename__ = "favorites"
    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"))
    work_id = Column(Integer, ForeignKey("works.id"))
    created_at = Column(DateTime, default=datetime.utcnow)
    
    user = relationship("User", back_populates="favorites")
    work = relationship("Work", back_populates="favorites")

class Follow(Base):
    __tablename__ = "follows"
    id = Column(Integer, primary_key=True, index=True)
    follower_id = Column(Integer, ForeignKey("users.id"))
    following_id = Column(Integer, ForeignKey("users.id"))
    created_at = Column(DateTime, default=datetime.utcnow)
    
    follower = relationship("User", foreign_keys=[follower_id], back_populates="following")
    following = relationship("User", foreign_keys=[following_id], back_populates="followers")

class Like(Base):
    __tablename__ = "likes"
    id = Column(Integer, primary_key=True, index=True)
    user_id = Column(Integer, ForeignKey("users.id"))
    work_id = Column(Integer, ForeignKey("works.id"))
    created_at = Column(DateTime, default=datetime.utcnow)

# Pydantic 模型
class UserCreate(BaseModel):
    username: str
    email: str
    password: str

class UserLogin(BaseModel):
    username: str
    password: str

class UserResponse(BaseModel):
    id: int
    username: str
    email: str
    avatar: str
    bio: str
    created_at: datetime
    is_admin: bool
    
    class Config:
        orm_mode = True

class CategoryCreate(BaseModel):
    name: str
    description: str
    type: str

class CategoryResponse(BaseModel):
    id: int
    name: str
    description: str
    type: str
    
    class Config:
        orm_mode = True

class NewsCreate(BaseModel):
    title: str
    content: str
    cover: str
    category_id: int

class NewsResponse(BaseModel):
    id: int
    title: str
    content: str
    cover: str
    category_id: int
    author_id: int
    is_published: bool
    is_reviewed: bool
    views: int
    created_at: datetime
    updated_at: datetime
    
    class Config:
        orm_mode = True

class WorkCreate(BaseModel):
    title: str
    description: str
    content: str
    cover: str
    type: str
    category_id: int

class WorkResponse(BaseModel):
    id: int
    title: str
    description: str
    content: str
    cover: str
    type: str
    category_id: int
    author_id: int
    is_published: bool
    is_reviewed: bool
    views: int
    likes_count: int
    comments_count: int
    created_at: datetime
    updated_at: datetime
    author: Optional[UserResponse] = None
    category: Optional[CategoryResponse] = None
    
    class Config:
        orm_mode = True

class CommentCreate(BaseModel):
    content: str
    work_id: int
    parent_id: Optional[int] = None

class CommentResponse(BaseModel):
    id: int
    content: str
    work_id: int
    user_id: int
    parent_id: Optional[int]
    is_reviewed: bool
    created_at: datetime
    user: Optional[UserResponse] = None
    
    class Config:
        orm_mode = True

# 创建数据库表
Base.metadata.create_all(bind=engine)

# FastAPI 应用
app = FastAPI(title="动漫资讯同人作品发布系统", version="1.0.0")

# CORS 配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 依赖
def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

# 路由
from fastapi import Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List

@app.post("/api/register", response_model=UserResponse)
def register(user: UserCreate, db: Session = Depends(get_db)):
    db_user = db.query(User).filter(User.username == user.username).first()
    if db_user:
        raise HTTPException(status_code=400, detail="用户名已存在")
    db_user = db.query(User).filter(User.email == user.email).first()
    if db_user:
        raise HTTPException(status_code=400, detail="邮箱已注册")
    
    new_user = User(
        username=user.username,
        email=user.email,
        password=user.password
    )
    db.add(new_user)
    db.commit()
    db.refresh(new_user)
    return new_user

@app.post("/api/login", response_model=UserResponse)
def login(user: UserLogin, db: Session = Depends(get_db)):
    db_user = db.query(User).filter(User.username == user.username).first()
    if not db_user or db_user.password != user.password:
        raise HTTPException(status_code=401, detail="用户名或密码错误")
    return db_user

@app.get("/api/users/{user_id}", response_model=UserResponse)
def get_user(user_id: int, db: Session = Depends(get_db)):
    user = db.query(User).filter(User.id == user_id).first()
    if not user:
        raise HTTPException(status_code=404, detail="用户不存在")
    return user

@app.get("/api/categories", response_model=List[CategoryResponse])
def get_categories(type: Optional[str] = None, db: Session = Depends(get_db)):
    query = db.query(Category)
    if type:
        query = query.filter(Category.type == type)
    return query.all()

@app.post("/api/categories", response_model=CategoryResponse)
def create_category(category: CategoryCreate, db: Session = Depends(get_db)):
    db_category = db.query(Category).filter(Category.name == category.name).first()
    if db_category:
        raise HTTPException(status_code=400, detail="分类已存在")
    
    new_category = Category(**category.dict())
    db.add(new_category)
    db.commit()
    db.refresh(new_category)
    return new_category

@app.get("/api/news", response_model=List[NewsResponse])
def get_news(category_id: Optional[int] = None, db: Session = Depends(get_db)):
    query = db.query(News).filter(News.is_published == True, News.is_reviewed == True)
    if category_id:
        query = query.filter(News.category_id == category_id)
    return query.order_by(News.created_at.desc()).all()

@app.get("/api/news/{news_id}", response_model=NewsResponse)
def get_news_detail(news_id: int, db: Session = Depends(get_db)):
    news = db.query(News).filter(News.id == news_id).first()
    if not news:
        raise HTTPException(status_code=404, detail="资讯不存在")
    
    news.views += 1
    db.commit()
    return news

@app.post("/api/news", response_model=NewsResponse)
def create_news(news: NewsCreate, author_id: int = 1, db: Session = Depends(get_db)):
    new_news = News(**news.dict(), author_id=author_id)
    db.add(new_news)
    db.commit()
    db.refresh(new_news)
    return new_news

@app.get("/api/works", response_model=List[WorkResponse])
def get_works(type: Optional[str] = None, category_id: Optional[int] = None, user_id: Optional[int] = None, db: Session = Depends(get_db)):
    query = db.query(Work).filter(Work.is_published == True, Work.is_reviewed == True)
    if type:
        query = query.filter(Work.type == type)
    if category_id:
        query = query.filter(Work.category_id == category_id)
    if user_id:
        query = query.filter(Work.author_id == user_id)
    return query.order_by(Work.created_at.desc()).all()

@app.get("/api/works/{work_id}", response_model=WorkResponse)
def get_work_detail(work_id: int, db: Session = Depends(get_db)):
    work = db.query(Work).filter(Work.id == work_id).first()
    if not work:
        raise HTTPException(status_code=404, detail="作品不存在")
    
    work.views += 1
    db.commit()
    db.refresh(work)
    return work

@app.post("/api/works", response_model=WorkResponse)
def create_work(work: WorkCreate, author_id: int = 1, db: Session = Depends(get_db)):
    new_work = Work(**work.dict(), author_id=author_id)
    db.add(new_work)
    db.commit()
    db.refresh(new_work)
    return new_work

@app.put("/api/works/{work_id}", response_model=WorkResponse)
def update_work(work_id: int, work_data: WorkCreate, user_id: int = 1, db: Session = Depends(get_db)):
    work = db.query(Work).filter(Work.id == work_id, Work.author_id == user_id).first()
    if not work:
        raise HTTPException(status_code=404, detail="作品不存在或权限不足")
    
    for key, value in work_data.dict().items():
        setattr(work, key, value)
    
    db.commit()
    db.refresh(work)
    return work

@app.delete("/api/works/{work_id}")
def delete_work(work_id: int, user_id: int = 1, db: Session = Depends(get_db)):
    work = db.query(Work).filter(Work.id == work_id, Work.author_id == user_id).first()
    if not work:
        raise HTTPException(status_code=404, detail="作品不存在或权限不足")
    
    db.delete(work)
    db.commit()
    return {"message": "作品已删除"}

@app.get("/api/works/{work_id}/comments", response_model=List[CommentResponse])
def get_comments(work_id: int, db: Session = Depends(get_db)):
    comments = db.query(Comment).filter(Comment.work_id == work_id, Comment.is_reviewed == True).order_by(Comment.created_at.desc()).all()
    return comments

@app.post("/api/comments", response_model=CommentResponse)
def create_comment(comment: CommentCreate, user_id: int = 1, db: Session = Depends(get_db)):
    new_comment = Comment(**comment.dict(), user_id=user_id)
    db.add(new_comment)
    
    work = db.query(Work).filter(Work.id == comment.work_id).first()
    if work:
        work.comments_count += 1
    
    db.commit()
    db.refresh(new_comment)
    return new_comment

@app.post("/api/works/{work_id}/like")
def like_work(work_id: int, user_id: int = 1, db: Session = Depends(get_db)):
    like = db.query(Like).filter(Like.work_id == work_id, Like.user_id == user_id).first()
    
    work = db.query(Work).filter(Work.id == work_id).first()
    if not work:
        raise HTTPException(status_code=404, detail="作品不存在")
    
    if like:
        db.delete(like)
        work.likes_count -= 1
        db.commit()
        return {"message": "取消点赞", "liked": False}
    else:
        new_like = Like(work_id=work_id, user_id=user_id)
        db.add(new_like)
        work.likes_count += 1
        db.commit()
        return {"message": "点赞成功", "liked": True}

@app.post("/api/works/{work_id}/favorite")
def favorite_work(work_id: int, user_id: int = 1, db: Session = Depends(get_db)):
    favorite = db.query(Favorite).filter(Favorite.work_id == work_id, Favorite.user_id == user_id).first()
    
    if favorite:
        db.delete(favorite)
        db.commit()
        return {"message": "取消收藏", "favorited": False}
    else:
        new_favorite = Favorite(work_id=work_id, user_id=user_id)
        db.add(new_favorite)
        db.commit()
        return {"message": "收藏成功", "favorited": True}

@app.get("/api/users/{user_id}/favorites", response_model=List[WorkResponse])
def get_user_favorites(user_id: int, db: Session = Depends(get_db)):
    favorites = db.query(Favorite).filter(Favorite.user_id == user_id).all()
    work_ids = [f.work_id for f in favorites]
    works = db.query(Work).filter(Work.id.in_(work_ids)).all()
    return works

@app.get("/api/users/{user_id}/works", response_model=List[WorkResponse])
def get_user_works(user_id: int, db: Session = Depends(get_db)):
    works = db.query(Work).filter(Work.author_id == user_id).order_by(Work.created_at.desc()).all()
    return works

@app.post("/api/users/{following_id}/follow")
def follow_user(following_id: int, user_id: int = 1, db: Session = Depends(get_db)):
    if following_id == user_id:
        raise HTTPException(status_code=400, detail="不能关注自己")
    
    follow = db.query(Follow).filter(Follow.follower_id == user_id, Follow.following_id == following_id).first()
    
    if follow:
        db.delete(follow)
        db.commit()
        return {"message": "取消关注", "following": False}
    else:
        new_follow = Follow(follower_id=user_id, following_id=following_id)
        db.add(new_follow)
        db.commit()
        return {"message": "关注成功", "following": True}

@app.get("/api/admin/works/pending", response_model=List[WorkResponse])
def get_pending_works(db: Session = Depends(get_db)):
    works = db.query(Work).filter(Work.is_reviewed == False).all()
    return works

@app.put("/api/admin/works/{work_id}/review")
def review_work(work_id: int, approved: bool = True, db: Session = Depends(get_db)):
    work = db.query(Work).filter(Work.id == work_id).first()
    if not work:
        raise HTTPException(status_code=404, detail="作品不存在")
    
    work.is_reviewed = approved
    db.commit()
    return {"message": "审核完成", "approved": approved}

@app.get("/api/admin/news/pending", response_model=List[NewsResponse])
def get_pending_news(db: Session = Depends(get_db)):
    news = db.query(News).filter(News.is_reviewed == False).all()
    return news

@app.put("/api/admin/news/{news_id}/review")
def review_news(news_id: int, approved: bool = True, db: Session = Depends(get_db)):
    news = db.query(News).filter(News.id == news_id).first()
    if not news:
        raise HTTPException(status_code=404, detail="资讯不存在")
    
    news.is_reviewed = approved
    db.commit()
    return {"message": "审核完成", "approved": approved}

# 初始化数据
@app.on_event("startup")
def init_data():
    db = SessionLocal()
    try:
        # 检查是否已有数据
        if db.query(Category).count() == 0:
            # 创建分类
            categories = [
                Category(name="热门资讯", description="最新最热门的动漫资讯", type="info"),
                Category(name="新番推荐", description="本季度新番动画推荐", type="info"),
                Category(name="原创插画", description="精美的原创动漫插画作品", type="illustration"),
                Category(name="同人插画", description="精彩的动漫同人插画", type="illustration"),
                Category(name="同人小说", description="优秀的同人小说作品", type="novel"),
                Category(name="原创小说", description="原创动漫风格小说", type="novel")
            ]
            for cat in categories:
                db.add(cat)
            
            # 创建管理员用户
            admin = User(
                username="admin",
                email="admin@anime.com",
                password="admin123",
                is_admin=True,
                bio="系统管理员"
            )
            db.add(admin)
            
            # 创建测试用户
            test_user = User(
                username="testuser",
                email="test@example.com",
                password="test123",
                bio="热爱动漫的小伙伴"
            )
            db.add(test_user)
            
            db.commit()
            print("初始化数据完成")
    finally:
        db.close()

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
