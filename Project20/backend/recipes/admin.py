from django.contrib import admin
from .models import Category, Cuisine, Recipe, Ingredient, Step, RecipeImage


class IngredientInline(admin.TabularInline):
    model = Ingredient
    extra = 1


class StepInline(admin.TabularInline):
    model = Step
    extra = 1


class RecipeImageInline(admin.TabularInline):
    model = RecipeImage
    extra = 1


@admin.register(Category)
class CategoryAdmin(admin.ModelAdmin):
    list_display = ['id', 'name', 'sort_order', 'is_active', 'created_at']
    list_filter = ['is_active']
    search_fields = ['name']
    ordering = ['sort_order']


@admin.register(Cuisine)
class CuisineAdmin(admin.ModelAdmin):
    list_display = ['id', 'name', 'region', 'sort_order', 'is_active', 'created_at']
    list_filter = ['is_active']
    search_fields = ['name', 'region']
    ordering = ['sort_order']


@admin.register(Recipe)
class RecipeAdmin(admin.ModelAdmin):
    list_display = [
        'id', 'title', 'author', 'category', 'cuisine', 
        'difficulty', 'status', 'is_hot', 'is_recommended',
        'view_count', 'like_count', 'created_at'
    ]
    list_filter = ['category', 'cuisine', 'difficulty', 'status', 'is_hot', 'is_recommended']
    search_fields = ['title', 'description', 'author__username']
    readonly_fields = [
        'view_count', 'like_count', 'favorite_count', 'comment_count',
        'created_at', 'updated_at'
    ]
    inlines = [IngredientInline, StepInline, RecipeImageInline]
    actions = ['approve_recipes', 'reject_recipes', 'mark_as_hot', 'mark_as_recommended']
    ordering = ['-created_at']

    def approve_recipes(self, request, queryset):
        updated = queryset.update(status='approved')
        self.message_user(request, f'成功批准 {updated} 个菜谱')
    approve_recipes.short_description = '批准选中的菜谱'

    def reject_recipes(self, request, queryset):
        updated = queryset.update(status='rejected')
        self.message_user(request, f'成功拒绝 {updated} 个菜谱')
    reject_recipes.short_description = '拒绝选中的菜谱'

    def mark_as_hot(self, request, queryset):
        updated = queryset.update(is_hot=True)
        self.message_user(request, f'成功标记 {updated} 个菜谱为热门')
    mark_as_hot.short_description = '标记为热门'

    def mark_as_recommended(self, request, queryset):
        updated = queryset.update(is_recommended=True)
        self.message_user(request, f'成功标记 {updated} 个菜谱为推荐')
    mark_as_recommended.short_description = '标记为推荐'


@admin.register(Ingredient)
class IngredientAdmin(admin.ModelAdmin):
    list_display = ['id', 'recipe', 'name', 'quantity', 'sort_order']
    list_filter = ['recipe']
    search_fields = ['name']


@admin.register(Step)
class StepAdmin(admin.ModelAdmin):
    list_display = ['id', 'recipe', 'step_number', 'description']
    list_filter = ['recipe']
    search_fields = ['description']


@admin.register(RecipeImage)
class RecipeImageAdmin(admin.ModelAdmin):
    list_display = ['id', 'recipe', 'caption', 'sort_order', 'created_at']
    list_filter = ['recipe']
    search_fields = ['caption']
