from rest_framework import serializers
from .models import Review, ReviewLike
from apps.users.serializers import UserSerializer
from apps.scripts.serializers import ScriptListSerializer


class ReviewListSerializer(serializers.ModelSerializer):
    user_info = serializers.SerializerMethodField()
    script = ScriptListSerializer(read_only=True)
    
    class Meta:
        model = Review
        fields = [
            'id', 'user_info', 'script', 'rating', 'content',
            'images', 'is_anonymous', 'like_count', 'reply',
            'reply_at', 'created_at'
        ]
        read_only_fields = ['id', 'like_count', 'reply', 'reply_at', 'created_at']
    
    def get_user_info(self, obj):
        if obj.is_anonymous:
            return {
                'id': None,
                'username': '匿名用户',
                'nickname': '匿名用户',
                'avatar': None
            }
        user = obj.user
        return {
            'id': user.id,
            'username': user.username,
            'nickname': user.nickname or user.username,
            'avatar': user.avatar.url if user.avatar else None
        }


class ReviewDetailSerializer(serializers.ModelSerializer):
    user = UserSerializer(read_only=True)
    script = ScriptListSerializer(read_only=True)
    is_liked = serializers.SerializerMethodField()
    
    class Meta:
        model = Review
        fields = [
            'id', 'user', 'script', 'session', 'rating', 'content',
            'images', 'is_anonymous', 'status', 'like_count',
            'is_liked', 'reply', 'reply_at', 'created_at', 'updated_at'
        ]
        read_only_fields = [
            'id', 'user', 'status', 'like_count',
            'reply', 'reply_at', 'created_at', 'updated_at'
        ]
    
    def get_is_liked(self, obj):
        request = self.context.get('request')
        if request and request.user.is_authenticated:
            return ReviewLike.objects.filter(review=obj, user=request.user).exists()
        return False


class ReviewCreateSerializer(serializers.ModelSerializer):
    class Meta:
        model = Review
        fields = [
            'script', 'session', 'rating', 'content',
            'images', 'is_anonymous'
        ]
    
    def validate_rating(self, value):
        if value < 1 or value > 5:
            raise serializers.ValidationError('评分必须在1-5之间')
        return value


class ReviewReplySerializer(serializers.Serializer):
    reply = serializers.CharField()
