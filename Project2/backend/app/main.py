from fastapi import FastAPI, Request, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from fastapi.responses import JSONResponse
from contextlib import asynccontextmanager
import os

from .config import settings
from .database import init_db, SessionLocal
from .models import User, Category, Product
from .utils.auth import get_password_hash
from .routers import (
    auth_router, user_router, category_router, product_router,
    cart_router, order_router, address_router, upload_router, home_router
)

@asynccontextmanager
async def lifespan(app: FastAPI):
    print(f"Starting {settings.APP_NAME} v{settings.APP_VERSION}...")
    
    os.makedirs(settings.UPLOAD_DIR, exist_ok=True)
    
    print("Initializing database...")
    init_db()
    
    db = SessionLocal()
    try:
        admin = db.query(User).filter(User.username == "admin").first()
        if not admin:
            admin = User(
                username="admin",
                password_hash=get_password_hash("admin123"),
                email="admin@snackshop.com",
                nickname="管理员",
                role="admin",
                is_active=True
            )
            db.add(admin)
            db.commit()
            print("Created default admin user: admin / admin123")
        
        categories_count = db.query(Category).count()
        if categories_count == 0:
            default_categories = [
                Category(name="膨化食品", icon="", sort_order=1, is_active=True),
                Category(name="坚果炒货", icon="", sort_order=2, is_active=True),
                Category(name="糖果巧克力", icon="", sort_order=3, is_active=True),
                Category(name="饼干糕点", icon="", sort_order=4, is_active=True),
                Category(name="肉类零食", icon="", sort_order=5, is_active=True),
                Category(name="饮料饮品", icon="", sort_order=6, is_active=True),
            ]
            for cat in default_categories:
                db.add(cat)
            db.commit()
            print("Created default categories")
        
        products_count = db.query(Product).count()
        if products_count == 0:
            categories = db.query(Category).all()
            cat_dict = {cat.name: cat.id for cat in categories}
            
            default_products = [
                {
                    "name": "乐事薯片原味",
                    "category_id": cat_dict.get("膨化食品", 1),
                    "price": 12.50,
                    "original_price": 15.00,
                    "stock": 100,
                    "sales": 50,
                    "description": "经典原味，香脆可口",
                    "is_hot": True,
                    "is_new": False,
                    "unit": "袋"
                },
                {
                    "name": "可比克薯片番茄味",
                    "category_id": cat_dict.get("膨化食品", 1),
                    "price": 9.90,
                    "original_price": 12.00,
                    "stock": 80,
                    "sales": 30,
                    "description": "番茄味，酸甜可口",
                    "is_hot": False,
                    "is_new": True,
                    "unit": "袋"
                },
                {
                    "name": "三只松鼠夏威夷果",
                    "category_id": cat_dict.get("坚果炒货", 2),
                    "price": 35.00,
                    "original_price": 45.00,
                    "stock": 50,
                    "sales": 80,
                    "description": "精选夏威夷果，营养丰富",
                    "is_hot": True,
                    "is_new": False,
                    "unit": "袋"
                },
                {
                    "name": "德芙丝滑牛奶巧克力",
                    "category_id": cat_dict.get("糖果巧克力", 3),
                    "price": 28.50,
                    "original_price": 35.00,
                    "stock": 60,
                    "sales": 120,
                    "description": "丝滑口感，浓郁奶香",
                    "is_hot": True,
                    "is_new": False,
                    "unit": "盒"
                },
                {
                    "name": "奥利奥巧克力夹心饼干",
                    "category_id": cat_dict.get("饼干糕点", 4),
                    "price": 15.80,
                    "original_price": 19.90,
                    "stock": 100,
                    "sales": 95,
                    "description": "扭一扭，舔一舔，泡一泡",
                    "is_hot": True,
                    "is_new": True,
                    "unit": "盒"
                },
                {
                    "name": "周黑鸭鸭脖",
                    "category_id": cat_dict.get("肉类零食", 5),
                    "price": 25.00,
                    "original_price": 30.00,
                    "stock": 40,
                    "sales": 150,
                    "description": "麻辣鲜香，回味无穷",
                    "is_hot": True,
                    "is_new": False,
                    "unit": "盒"
                },
                {
                    "name": "农夫山泉天然水",
                    "category_id": cat_dict.get("饮料饮品", 6),
                    "price": 2.00,
                    "original_price": 2.50,
                    "stock": 200,
                    "sales": 300,
                    "description": "天然矿泉水，健康之选",
                    "is_hot": False,
                    "is_new": False,
                    "unit": "瓶"
                },
                {
                    "name": "旺仔牛奶",
                    "category_id": cat_dict.get("饮料饮品", 6),
                    "price": 5.00,
                    "original_price": 6.00,
                    "stock": 150,
                    "sales": 200,
                    "description": "再看我，就把你喝掉",
                    "is_hot": True,
                    "is_new": False,
                    "unit": "罐"
                }
            ]
            
            for prod in default_products:
                product = Product(**prod, is_on_sale=True)
                db.add(product)
            db.commit()
            print("Created default products")
    finally:
        db.close()
    
    print(f"{settings.APP_NAME} is ready!")
    yield
    print(f"Shutting down {settings.APP_NAME}...")

app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    lifespan=lifespan
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

upload_path = os.path.join(os.path.dirname(os.path.dirname(__file__)), "uploads")
os.makedirs(upload_path, exist_ok=True)
app.mount("/uploads", StaticFiles(directory=upload_path), name="uploads")

@app.exception_handler(HTTPException)
async def http_exception_handler(request: Request, exc: HTTPException):
    return JSONResponse(
        status_code=exc.status_code,
        content={
            "code": exc.status_code,
            "message": exc.detail,
            "data": None
        }
    )

@app.exception_handler(Exception)
async def global_exception_handler(request: Request, exc: Exception):
    print(f"Unhandled exception: {exc}")
    return JSONResponse(
        status_code=500,
        content={
            "code": 500,
            "message": str(exc) if settings.DEBUG else "服务器内部错误",
            "data": None
        }
    )

app.include_router(auth_router)
app.include_router(user_router)
app.include_router(category_router)
app.include_router(product_router)
app.include_router(cart_router)
app.include_router(order_router)
app.include_router(address_router)
app.include_router(upload_router)
app.include_router(home_router)

@app.get("/")
async def root():
    return {
        "name": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "status": "running"
    }

@app.get("/health")
async def health_check():
    return {"status": "healthy"}
