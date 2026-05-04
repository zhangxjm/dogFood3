from pydantic_settings import BaseSettings
from typing import Optional
from functools import lru_cache


class Settings(BaseSettings):
    """应用配置类"""
    
    # 应用名称
    APP_NAME: str = "诗词赏析投稿平台"
    # 应用版本
    APP_VERSION: str = "1.0.0"
    # API 前缀
    API_PREFIX: str = "/api/v1"
    
    # 数据库配置 - 使用 SQLite
    DATABASE_URL: str = "sqlite:///./poetry_platform.db"
    
    # JWT 配置
    SECRET_KEY: str = "your-secret-key-change-in-production-please-12345678"
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 60 * 24  # 24小时
    
    # CORS 配置
    CORS_ORIGINS: list = ["http://localhost:3000", "http://127.0.0.1:3000"]
    
    # 超级管理员配置
    ADMIN_USERNAME: str = "admin"
    ADMIN_PASSWORD: str = "admin123456"
    ADMIN_EMAIL: str = "admin@poetry.com"
    
    class Config:
        env_file = ".env"
        case_sensitive = True


@lru_cache()
def get_settings() -> Settings:
    """获取配置单例"""
    return Settings()


settings = get_settings()
