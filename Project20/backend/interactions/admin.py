from django.contrib import admin
from .models import Like, Favorite, FavoriteFolder, Comment, CommentLike


@admin.register(Like)
class LikeAdmin(admin.ModelAdmin):
    list_display = ['id', 'user', 'recipe', 'created_at']
    list_filter = ['created_at']
    search_fields = ['user__username', 'recipe__title']
    ordering = ['-created_at']


@admin.register(FavoriteFolder)
class FavoriteFolderAdmin(admin.ModelAdmin):
    list_display = ['id', 'user', 'name', 'recipe_count', 'is_public', 'created_at']
    list_filter = ['is_public', 'created_at']
    search_fields = ['user__username', 'name']
    ordering = ['-created_at']


@admin.register(Favorite)
class FavoriteAdmin(admin.ModelAdmin):
    list_display = ['id', 'user', 'recipe', 'folder', 'created_at']
    list_filter = ['created_at']
    search_fields = ['user__username', 'recipe__title']
    ordering = ['-created_at']


@admin.register(Comment)
class CommentAdmin(admin.ModelAdmin):
    list_display = ['id', 'user', 'recipe', 'parent', 'content', 'like_count', 'status', 'created_at']
    list_filter = ['status', 'is_anonymous', 'created_at']
    search_fields = ['user__username', 'recipe__title', 'content']
    ordering = ['-created_at']
    actions = ['hide_comments', 'active_comments']

    def hide_comments(self, request, queryset):
        updated = queryset.update(status='hidden')
        self.message_user(request, f'成功隐藏 {updated} 条评论')
    hide_comments.short_description = '隐藏选中的评论'

    def active_comments(self, request, queryset):
        updated = queryset.update(status='active')
        self.message_user(request, f'成功恢复 {updated} 条评论')
    active_comments.short_description = '恢复选中的评论'


@admin.register(CommentLike)
class CommentLikeAdmin(admin.ModelAdmin):
    list_display = ['id', 'user', 'comment', 'created_at']
    list_filter = ['created_at']
    search_fields = ['user__username']
    ordering = ['-created_at']
