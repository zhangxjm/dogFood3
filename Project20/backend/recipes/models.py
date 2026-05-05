from django.db import models
from django.conf import settings
from django.utils.translation import gettext_lazy as _


class Category(models.Model):
    name = models.CharField(_('分类名称'), max_length=50, unique=True)
    description = models.TextField(_('分类描述'), blank=True, null=True)
    icon = models.ImageField(_('分类图标'), upload_to='categories/', blank=True, null=True)
    sort_order = models.IntegerField(_('排序'), default=0)
    is_active = models.BooleanField(_('是否启用'), default=True)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    class Meta:
        db_table = 'categories'
        verbose_name = _('菜谱分类')
        verbose_name_plural = _('菜谱分类')
        ordering = ['sort_order', 'id']

    def __str__(self):
        return self.name


class Cuisine(models.Model):
    name = models.CharField(_('菜系名称'), max_length=50, unique=True)
    description = models.TextField(_('菜系描述'), blank=True, null=True)
    icon = models.ImageField(_('菜系图标'), upload_to='cuisines/', blank=True, null=True)
    region = models.CharField(_('所属地区'), max_length=50, blank=True, null=True)
    sort_order = models.IntegerField(_('排序'), default=0)
    is_active = models.BooleanField(_('是否启用'), default=True)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    class Meta:
        db_table = 'cuisines'
        verbose_name = _('菜系')
        verbose_name_plural = _('菜系')
        ordering = ['sort_order', 'id']

    def __str__(self):
        return self.name


class Recipe(models.Model):
    STATUS_CHOICES = [
        ('draft', '草稿'),
        ('pending', '待审核'),
        ('approved', '已通过'),
        ('rejected', '已拒绝'),
    ]

    title = models.CharField(_('菜谱名称'), max_length=100)
    description = models.TextField(_('菜谱简介'), max_length=500)
    cover_image = models.ImageField(_('封面图片'), upload_to='recipes/covers/')
    author = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='recipes',
        verbose_name=_('作者')
    )
    category = models.ForeignKey(
        Category,
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        related_name='recipes',
        verbose_name=_('分类')
    )
    cuisine = models.ForeignKey(
        Cuisine,
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        related_name='recipes',
        verbose_name=_('菜系')
    )
    difficulty = models.CharField(
        _('难度'),
        max_length=20,
        choices=[('easy', '简单'), ('medium', '中等'), ('hard', '困难')],
        default='medium'
    )
    cook_time = models.IntegerField(_('烹饪时间(分钟)'), default=30)
    servings = models.IntegerField(_('用餐人数'), default=2)
    is_hot = models.BooleanField(_('是否热门'), default=False)
    is_recommended = models.BooleanField(_('是否推荐'), default=False)
    view_count = models.IntegerField(_('浏览次数'), default=0)
    like_count = models.IntegerField(_('点赞次数'), default=0)
    favorite_count = models.IntegerField(_('收藏次数'), default=0)
    comment_count = models.IntegerField(_('评论次数'), default=0)
    status = models.CharField(
        _('状态'),
        max_length=20,
        choices=STATUS_CHOICES,
        default='draft'
    )
    review_comment = models.TextField(_('审核意见'), blank=True, null=True)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    class Meta:
        db_table = 'recipes'
        verbose_name = _('菜谱')
        verbose_name_plural = _('菜谱')
        ordering = ['-created_at']

    def __str__(self):
        return self.title


class Ingredient(models.Model):
    recipe = models.ForeignKey(
        Recipe,
        on_delete=models.CASCADE,
        related_name='ingredients',
        verbose_name=_('所属菜谱')
    )
    name = models.CharField(_('食材名称'), max_length=50)
    quantity = models.CharField(_('用量'), max_length=50)
    unit = models.CharField(_('单位'), max_length=20, blank=True, null=True)
    sort_order = models.IntegerField(_('排序'), default=0)

    class Meta:
        db_table = 'ingredients'
        verbose_name = _('食材')
        verbose_name_plural = _('食材')
        ordering = ['sort_order', 'id']

    def __str__(self):
        return f'{self.name} - {self.quantity}'


class Step(models.Model):
    recipe = models.ForeignKey(
        Recipe,
        on_delete=models.CASCADE,
        related_name='steps',
        verbose_name=_('所属菜谱')
    )
    step_number = models.IntegerField(_('步骤序号'))
    description = models.TextField(_('步骤描述'))
    image = models.ImageField(_('步骤图片'), upload_to='recipes/steps/', blank=True, null=True)
    duration = models.IntegerField(_('所需时间(分钟)'), blank=True, null=True)

    class Meta:
        db_table = 'steps'
        verbose_name = _('步骤')
        verbose_name_plural = _('步骤')
        ordering = ['step_number']

    def __str__(self):
        return f'步骤 {self.step_number}: {self.description[:30]}...'


class RecipeImage(models.Model):
    recipe = models.ForeignKey(
        Recipe,
        on_delete=models.CASCADE,
        related_name='images',
        verbose_name=_('所属菜谱')
    )
    image = models.ImageField(_('图片'), upload_to='recipes/images/')
    caption = models.CharField(_('图片说明'), max_length=100, blank=True, null=True)
    sort_order = models.IntegerField(_('排序'), default=0)
    created_at = models.DateTimeField(_('上传时间'), auto_now_add=True)

    class Meta:
        db_table = 'recipe_images'
        verbose_name = _('菜谱图片')
        verbose_name_plural = _('菜谱图片')
        ordering = ['sort_order', 'id']

    def __str__(self):
        return f'{self.recipe.title} - 图片'
