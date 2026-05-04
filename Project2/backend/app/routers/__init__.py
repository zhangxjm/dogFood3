from .auth import router as auth_router
from .user import router as user_router
from .category import router as category_router
from .product import router as product_router
from .cart import router as cart_router
from .order import router as order_router
from .address import router as address_router
from .upload import router as upload_router
from .home import router as home_router

__all__ = [
    "auth_router", "user_router", "category_router", "product_router",
    "cart_router", "order_router", "address_router", "upload_router", "home_router"
]
