from rest_framework import serializers
from django.conf import settings
from .models import (
    Like, Favorite, FavoriteFolder, Comment, CommentLike
)
from recipes.models import Recipe

User = settings.AUTH_USER_MODEL


class LikeSerializer(serializers.ModelSerializer):
    user_name = serializers.CharField(source='user.username', read_only=True)
    user_avatar = serializers.ImageField(source='user.avatar', read_only=True)
    recipe_title = serializers.CharField(source='recipe.title', read_only=True)
    recipe_cover = serializers.ImageField(source='recipe.cover_image', read_only=True)

    class Meta:
        model = Like
        fields = [
            'id', 'user', 'user_name', 'user_avatar',
            'recipe', 'recipe_title', 'recipe_cover',
            'created_at'
        ]
        read_only_fields = ['id', 'user', 'created_at']


class FavoriteFolderSerializer(serializers.ModelSerializer):
    user_name = serializers.CharField(source='user.username', read_only=True)

    class Meta:
        model = FavoriteFolder
        fields = [
            'id', 'user', 'user_name', 'name', 'description',
            'cover', 'is_public', 'recipe_count',
            'created_at', 'updated_at'
        ]
        read_only_fields = ['id', 'user', 'recipe_count', 'created_at', 'updated_at']


class FavoriteSerializer(serializers.ModelSerializer):
    user_name = serializers.CharField(source='user.username', read_only=True)
    recipe_title = serializers.CharField(source='recipe.title', read_only=True)
    recipe_cover = serializers.ImageField(source='recipe.cover_image', read_only=True)
    recipe_author = serializers.CharField(source='recipe.author.username', read_only=True)
    folder_name = serializers.CharField(source='folder.name', read_only=True)

    class Meta:
        model = Favorite
        fields = [
            'id', 'user', 'user_name',
            'recipe', 'recipe_title', 'recipe_cover', 'recipe_author',
            'folder', 'folder_name',
            'created_at'
        ]
        read_only_fields = ['id', 'user', 'created_at']


class CommentReplySerializer(serializers.ModelSerializer):
    user_name = serializers.CharField(source='user.username', read_only=True)
    user_avatar = serializers.ImageField(source='user.avatar', read_only=True)

    class Meta:
        model = Comment
        fields = [
            'id', 'user', 'user_name', 'user_avatar',
            'content', 'like_count', 'is_anonymous',
            'created_at'
        ]
        read_only_fields = ['id', 'user', 'like_count', 'created_at']


class CommentSerializer(serializers.ModelSerializer):
    user_name = serializers.CharField(source='user.username', read_only=True)
    user_avatar = serializers.ImageField(source='user.avatar', read_only=True)
    recipe_title = serializers.CharField(source='recipe.title', read_only=True)
    replies = CommentReplySerializer(many=True, read_only=True)
    is_liked = serializers.SerializerMethodField()

    class Meta:
        model = Comment
        fields = [
            'id', 'user', 'user_name', 'user_avatar',
            'recipe', 'recipe_title', 'parent',
            'content', 'like_count', 'is_anonymous',
            'status', 'replies', 'is_liked',
            'created_at', 'updated_at'
        ]
        read_only_fields = ['id', 'user', 'like_count', 'status', 'created_at', 'updated_at']

    def get_is_liked(self, obj):
        user = self.context.get('request').user
        if user.is_authenticated:
            return CommentLike.objects.filter(user=user, comment=obj).exists()
        return False


class CommentCreateSerializer(serializers.ModelSerializer):
    class Meta:
        model = Comment
        fields = ['recipe', 'parent', 'content', 'is_anonymous']

    def create(self, validated_data):
        validated_data['user'] = self.context['request'].user
        return super().create(validated_data)
