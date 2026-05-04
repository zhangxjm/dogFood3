# API 路由模块
from .auth import router as auth_router
from .users import router as users_router
from .poetries import router as poetries_router
from .submissions import router as submissions_router
from .reviews import router as reviews_router
from .interactions import router as interactions_router
from .admin import router as admin_router

__all__ = [
    "auth_router", "users_router", "poetries_router",
    "submissions_router", "reviews_router", "interactions_router", "admin_router"
]
