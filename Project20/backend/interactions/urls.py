from django.urls import path, include
from rest_framework.routers import DefaultRouter
from .views import (
    LikeViewSet, FavoriteViewSet, FavoriteFolderViewSet, CommentViewSet
)

router = DefaultRouter()
router.register(r'likes', LikeViewSet, basename='like')
router.register(r'favorites', FavoriteViewSet, basename='favorite')
router.register(r'favorite-folders', FavoriteFolderViewSet, basename='favorite-folder')
router.register(r'comments', CommentViewSet, basename='comment')

urlpatterns = [
    path('', include(router.urls)),
]
