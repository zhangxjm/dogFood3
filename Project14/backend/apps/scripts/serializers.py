from rest_framework import serializers
from .models import Category, Tag, Script


class CategorySerializer(serializers.ModelSerializer):
    script_count = serializers.SerializerMethodField()
    
    class Meta:
        model = Category
        fields = ['id', 'name', 'description', 'sort_order', 'is_active', 'script_count', 'created_at']
        read_only_fields = ['id', 'created_at', 'script_count']
    
    def get_script_count(self, obj):
        return obj.scripts.filter(status='active').count()


class TagSerializer(serializers.ModelSerializer):
    class Meta:
        model = Tag
        fields = ['id', 'name', 'color', 'is_active', 'created_at']
        read_only_fields = ['id', 'created_at']


class ScriptListSerializer(serializers.ModelSerializer):
    category_name = serializers.CharField(source='category.name', read_only=True)
    tags = TagSerializer(many=True, read_only=True)
    player_range = serializers.SerializerMethodField()
    
    class Meta:
        model = Script
        fields = [
            'id', 'title', 'category_name', 'tags', 'difficulty',
            'min_players', 'max_players', 'player_range', 'duration',
            'price', 'cover_image', 'is_hot', 'is_recommended',
            'view_count', 'play_count', 'average_rating', 'review_count',
            'status', 'created_at'
        ]
        read_only_fields = ['id', 'view_count', 'play_count', 'average_rating', 'review_count', 'created_at']
    
    def get_player_range(self, obj):
        return obj.get_player_range()


class ScriptDetailSerializer(serializers.ModelSerializer):
    category = CategorySerializer(read_only=True)
    tags = TagSerializer(many=True, read_only=True)
    player_range = serializers.SerializerMethodField()
    
    class Meta:
        model = Script
        fields = [
            'id', 'title', 'description', 'category', 'tags', 'difficulty',
            'min_players', 'max_players', 'player_range', 'duration',
            'price', 'cover_image', 'is_hot', 'is_recommended',
            'view_count', 'play_count', 'average_rating', 'review_count',
            'status', 'created_at', 'updated_at'
        ]
        read_only_fields = ['id', 'view_count', 'play_count', 'average_rating', 'review_count', 'created_at', 'updated_at']
    
    def get_player_range(self, obj):
        return obj.get_player_range()


class ScriptCreateUpdateSerializer(serializers.ModelSerializer):
    class Meta:
        model = Script
        fields = [
            'title', 'description', 'category', 'tags', 'difficulty',
            'min_players', 'max_players', 'duration', 'price',
            'cover_image', 'status', 'is_hot', 'is_recommended'
        ]
