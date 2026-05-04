from django.contrib import admin
from .models import Review, ReviewLike


class ReviewLikeInline(admin.TabularInline):
    model = ReviewLike
    extra = 0
    readonly_fields = ['created_at']


@admin.register(Review)
class ReviewAdmin(admin.ModelAdmin):
    list_display = [
        'id', 'user', 'script', 'rating', 'content_preview',
        'is_anonymous', 'status', 'like_count', 'has_reply',
        'created_at'
    ]
    list_filter = ['status', 'rating', 'is_anonymous', 'created_at']
    search_fields = ['content', 'user__username', 'script__title']
    ordering = ['-created_at']
    readonly_fields = ['like_count', 'created_at', 'updated_at', 'reply_at']
    inlines = [ReviewLikeInline]
    date_hierarchy = 'created_at'
    raw_id_fields = ['user', 'script', 'session']
    actions = ['approve_reviews', 'reject_reviews']
    
    def content_preview(self, obj):
        return obj.content[:50] + '...' if len(obj.content) > 50 else obj.content
    content_preview.short_description = '评价内容'
    
    def has_reply(self, obj):
        return bool(obj.reply)
    has_reply.boolean = True
    has_reply.short_description = '有回复'
    
    def approve_reviews(self, request, queryset):
        queryset.update(status='approved')
    approve_reviews.short_description = '审核通过选中的评价'
    
    def reject_reviews(self, request, queryset):
        queryset.update(status='rejected')
    reject_reviews.short_description = '拒绝选中的评价'


@admin.register(ReviewLike)
class ReviewLikeAdmin(admin.ModelAdmin):
    list_display = ['id', 'review', 'user', 'created_at']
    list_filter = ['created_at']
    search_fields = ['user__username', 'review__content']
    ordering = ['-created_at']
    readonly_fields = ['created_at']
    raw_id_fields = ['review', 'user']
