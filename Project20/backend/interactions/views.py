from rest_framework import viewsets, status, permissions, filters
from rest_framework.decorators import action
from rest_framework.response import Response
from django.db import transaction
from django.db.models import Count
from django_filters.rest_framework import DjangoFilterBackend
from .models import (
    Like, Favorite, FavoriteFolder, Comment, CommentLike
)
from .serializers import (
    LikeSerializer, FavoriteSerializer, FavoriteFolderSerializer,
    CommentSerializer, CommentCreateSerializer
)
from recipes.models import Recipe


class IsOwnerOrReadOnly(permissions.BasePermission):
    def has_object_permission(self, request, view, obj):
        if request.method in permissions.SAFE_METHODS:
            return True
        return obj.user == request.user


class LikeViewSet(viewsets.ModelViewSet):
    queryset = Like.objects.all()
    serializer_class = LikeSerializer
    permission_classes = [permissions.IsAuthenticated]
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]
    filterset_fields = ['user', 'recipe']
    ordering_fields = ['created_at']
    ordering = ['-created_at']

    def get_queryset(self):
        return Like.objects.filter(user=self.request.user)

    def create(self, request, *args, **kwargs):
        recipe_id = request.data.get('recipe')
        recipe = Recipe.objects.filter(id=recipe_id).first()
        
        if not recipe:
            return Response({'error': '菜谱不存在'}, status=status.HTTP_404_NOT_FOUND)

        like, created = Like.objects.get_or_create(user=request.user, recipe=recipe)
        
        if not created:
            like.delete()
            recipe.like_count = max(0, recipe.like_count - 1)
            recipe.save()
            return Response({'message': '已取消点赞', 'liked': False}, status=status.HTTP_200_OK)
        
        recipe.like_count += 1
        recipe.save()
        return Response({'message': '点赞成功', 'liked': True}, status=status.HTTP_201_CREATED)

    @action(detail=False, methods=['get'])
    def my_likes(self, request):
        likes = Like.objects.filter(user=request.user).select_related('recipe')
        page = self.paginate_queryset(likes)
        if page is not None:
            serializer = self.get_serializer(page, many=True)
            return self.get_paginated_response(serializer.data)
        serializer = self.get_serializer(likes, many=True)
        return Response(serializer.data)


class FavoriteFolderViewSet(viewsets.ModelViewSet):
    queryset = FavoriteFolder.objects.all()
    serializer_class = FavoriteFolderSerializer
    permission_classes = [permissions.IsAuthenticated, IsOwnerOrReadOnly]
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]
    filterset_fields = ['user', 'is_public']
    ordering_fields = ['created_at', 'recipe_count']
    ordering = ['-created_at']

    def get_queryset(self):
        return FavoriteFolder.objects.filter(user=self.request.user)

    def perform_create(self, serializer):
        serializer.save(user=self.request.user)


class FavoriteViewSet(viewsets.ModelViewSet):
    queryset = Favorite.objects.all()
    serializer_class = FavoriteSerializer
    permission_classes = [permissions.IsAuthenticated, IsOwnerOrReadOnly]
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]
    filterset_fields = ['user', 'recipe', 'folder']
    ordering_fields = ['created_at']
    ordering = ['-created_at']

    def get_queryset(self):
        return Favorite.objects.filter(user=self.request.user).select_related('recipe', 'folder')

    def create(self, request, *args, **kwargs):
        recipe_id = request.data.get('recipe')
        folder_id = request.data.get('folder')
        recipe = Recipe.objects.filter(id=recipe_id).first()
        
        if not recipe:
            return Response({'error': '菜谱不存在'}, status=status.HTTP_404_NOT_FOUND)

        folder = None
        if folder_id:
            folder = FavoriteFolder.objects.filter(id=folder_id, user=request.user).first()
            if not folder:
                return Response({'error': '收藏夹不存在'}, status=status.HTTP_404_NOT_FOUND)

        favorite, created = Favorite.objects.get_or_create(
            user=request.user, recipe=recipe,
            defaults={'folder': folder}
        )
        
        if not created:
            favorite.delete()
            recipe.favorite_count = max(0, recipe.favorite_count - 1)
            recipe.save()
            if folder:
                folder.recipe_count = max(0, folder.recipe_count - 1)
                folder.save()
            return Response({'message': '已取消收藏', 'favorited': False}, status=status.HTTP_200_OK)
        
        recipe.favorite_count += 1
        recipe.save()
        if folder:
            folder.recipe_count += 1
            folder.save()
        return Response({'message': '收藏成功', 'favorited': True}, status=status.HTTP_201_CREATED)

    @action(detail=False, methods=['get'])
    def my_favorites(self, request):
        favorites = self.get_queryset()
        page = self.paginate_queryset(favorites)
        if page is not None:
            serializer = self.get_serializer(page, many=True)
            return self.get_paginated_response(serializer.data)
        serializer = self.get_serializer(favorites, many=True)
        return Response(serializer.data)


class CommentViewSet(viewsets.ModelViewSet):
    queryset = Comment.objects.filter(status='active')
    serializer_class = CommentSerializer
    permission_classes = [permissions.IsAuthenticatedOrReadOnly, IsOwnerOrReadOnly]
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]
    filterset_fields = ['user', 'recipe', 'parent']
    ordering_fields = ['created_at', 'like_count']
    ordering = ['-created_at']

    def get_serializer_class(self):
        if self.action in ['create', 'update', 'partial_update']:
            return CommentCreateSerializer
        return CommentSerializer

    def get_queryset(self):
        queryset = super().get_queryset()
        recipe_id = self.request.query_params.get('recipe')
        if recipe_id:
            queryset = queryset.filter(parent__isnull=True)
        return queryset.select_related('user', 'recipe').prefetch_related('replies')

    def perform_create(self, serializer):
        with transaction.atomic():
            comment = serializer.save(user=self.request.user)
            recipe = comment.recipe
            if recipe:
                recipe.comment_count += 1
                recipe.save()

    def perform_destroy(self, instance):
        with transaction.atomic():
            recipe = instance.recipe
            instance.status = 'deleted'
            instance.save()
            if recipe:
                recipe.comment_count = max(0, recipe.comment_count - 1)
                recipe.save()

    @action(detail=True, methods=['post'], permission_classes=[permissions.IsAuthenticated])
    def like(self, request, pk=None):
        comment = self.get_object()
        like, created = CommentLike.objects.get_or_create(user=request.user, comment=comment)
        
        if not created:
            like.delete()
            comment.like_count = max(0, comment.like_count - 1)
            comment.save()
            return Response({'message': '已取消点赞', 'liked': False})
        
        comment.like_count += 1
        comment.save()
        return Response({'message': '点赞成功', 'liked': True})

    @action(detail=False, methods=['get'])
    def my_comments(self, request):
        if not request.user.is_authenticated:
            return Response([])
        comments = Comment.objects.filter(user=request.user, status='active')
        page = self.paginate_queryset(comments)
        if page is not None:
            serializer = self.get_serializer(page, many=True)
            return self.get_paginated_response(serializer.data)
        serializer = self.get_serializer(comments, many=True)
        return Response(serializer.data)
