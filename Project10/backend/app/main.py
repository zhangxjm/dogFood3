from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
import os

from .config import settings
from .database import engine, Base
from .routers import auth, categories, templates, cards, favorites

Base.metadata.create_all(bind=engine)

os.makedirs(settings.UPLOAD_DIR, exist_ok=True)

app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description="一个全栈在线节日贺卡制作分享系统"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.mount("/uploads", StaticFiles(directory=settings.UPLOAD_DIR), name="uploads")

app.include_router(auth.router, prefix="/api")
app.include_router(categories.router, prefix="/api")
app.include_router(templates.router, prefix="/api")
app.include_router(cards.router, prefix="/api")
app.include_router(favorites.router, prefix="/api")

@app.get("/")
def root():
    return {
        "message": "在线贺卡制作分享系统",
        "version": settings.APP_VERSION,
        "docs": "/docs"
    }

@app.get("/api/health")
def health_check():
    return {"status": "ok"}
