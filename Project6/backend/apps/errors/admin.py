from django.contrib import admin
from .models import Subject, KnowledgePoint, Tag, ErrorBook, ErrorReview


@admin.register(Subject)
class SubjectAdmin(admin.ModelAdmin):
    list_display = ('id', 'name', 'color', 'sort_order', 'is_active', 'created_at')
    list_filter = ('is_active', 'created_at')
    search_fields = ('name',)
    ordering = ('sort_order', 'id')


@admin.register(KnowledgePoint)
class KnowledgePointAdmin(admin.ModelAdmin):
    list_display = ('id', 'name', 'subject', 'parent', 'sort_order', 'created_at')
    list_filter = ('subject', 'created_at')
    search_fields = ('name', 'description')
    ordering = ('sort_order', 'id')


@admin.register(Tag)
class TagAdmin(admin.ModelAdmin):
    list_display = ('id', 'name', 'color', 'user', 'is_system', 'created_at')
    list_filter = ('is_system', 'created_at')
    search_fields = ('name',)
    ordering = ('-created_at',)


@admin.register(ErrorBook)
class ErrorBookAdmin(admin.ModelAdmin):
    list_display = ('id', 'title', 'user', 'subject', 'difficulty', 'is_favorite', 'review_count', 'master_level', 'created_at')
    list_filter = ('subject', 'difficulty', 'source', 'is_favorite', 'created_at')
    search_fields = ('title', 'question_content', 'error_reason')
    ordering = ('-created_at',)
    readonly_fields = ('review_count', 'correct_count', 'wrong_count', 'master_level', 'created_at', 'updated_at')
    filter_horizontal = ('knowledge_points', 'tags')


@admin.register(ErrorReview)
class ErrorReviewAdmin(admin.ModelAdmin):
    list_display = ('id', 'error_book', 'user', 'result', 'created_at')
    list_filter = ('result', 'created_at')
    search_fields = ('error_book__title', 'review_notes')
    ordering = ('-created_at',)
