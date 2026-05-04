from django.contrib import admin
from .models import Category, Tag, Script


@admin.register(Category)
class CategoryAdmin(admin.ModelAdmin):
    list_display = ['id', 'name', 'sort_order', 'is_active', 'created_at']
    list_filter = ['is_active', 'created_at']
    search_fields = ['name']
    ordering = ['sort_order', '-created_at']
    readonly_fields = ['created_at', 'updated_at']


@admin.register(Tag)
class TagAdmin(admin.ModelAdmin):
    list_display = ['id', 'name', 'color', 'is_active', 'created_at']
    list_filter = ['is_active', 'created_at']
    search_fields = ['name']
    readonly_fields = ['created_at']


@admin.register(Script)
class ScriptAdmin(admin.ModelAdmin):
    list_display = [
        'id', 'title', 'category', 'difficulty', 'get_player_range_display',
        'duration', 'price', 'is_hot', 'is_recommended', 'status',
        'view_count', 'play_count', 'average_rating', 'created_at'
    ]
    list_filter = [
        'category', 'difficulty', 'is_hot', 'is_recommended',
        'status', 'created_at'
    ]
    search_fields = ['title', 'description']
    ordering = ['-is_hot', '-is_recommended', '-created_at']
    readonly_fields = [
        'view_count', 'play_count', 'average_rating', 'review_count',
        'created_at', 'updated_at'
    ]
    filter_horizontal = ['tags']
    
    def get_player_range_display(self, obj):
        return obj.get_player_range()
    get_player_range_display.short_description = '人数范围'
