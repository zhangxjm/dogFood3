from django.db import models
from django.conf import settings
from django.utils.translation import gettext_lazy as _


class Like(models.Model):
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='likes',
        verbose_name=_('用户')
    )
    recipe = models.ForeignKey(
        'recipes.Recipe',
        on_delete=models.CASCADE,
        related_name='likes',
        verbose_name=_('菜谱')
    )
    created_at = models.DateTimeField(_('点赞时间'), auto_now_add=True)

    class Meta:
        db_table = 'likes'
        verbose_name = _('点赞')
        verbose_name_plural = _('点赞')
        unique_together = ['user', 'recipe']
        ordering = ['-created_at']

    def __str__(self):
        return f'{self.user.username} 点赞了 {self.recipe.title}'


class FavoriteFolder(models.Model):
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='favorite_folders',
        verbose_name=_('用户')
    )
    name = models.CharField(_('收藏夹名称'), max_length=50)
    description = models.TextField(_('收藏夹描述'), max_length=200, blank=True, null=True)
    cover = models.ImageField(_('封面图片'), upload_to='folders/', blank=True, null=True)
    is_public = models.BooleanField(_('是否公开'), default=False)
    recipe_count = models.IntegerField(_('菜谱数量'), default=0)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    class Meta:
        db_table = 'favorite_folders'
        verbose_name = _('收藏夹')
        verbose_name_plural = _('收藏夹')
        ordering = ['-created_at']
        unique_together = ['user', 'name']

    def __str__(self):
        return f'{self.user.username} - {self.name}'


class Favorite(models.Model):
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='favorites',
        verbose_name=_('用户')
    )
    recipe = models.ForeignKey(
        'recipes.Recipe',
        on_delete=models.CASCADE,
        related_name='favorites',
        verbose_name=_('菜谱')
    )
    folder = models.ForeignKey(
        FavoriteFolder,
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        related_name='favorites',
        verbose_name=_('收藏夹')
    )
    created_at = models.DateTimeField(_('收藏时间'), auto_now_add=True)

    class Meta:
        db_table = 'favorites'
        verbose_name = _('收藏')
        verbose_name_plural = _('收藏')
        unique_together = ['user', 'recipe']
        ordering = ['-created_at']

    def __str__(self):
        return f'{self.user.username} 收藏了 {self.recipe.title}'


class Comment(models.Model):
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='comments',
        verbose_name=_('用户')
    )
    recipe = models.ForeignKey(
        'recipes.Recipe',
        on_delete=models.CASCADE,
        related_name='comments',
        verbose_name=_('菜谱')
    )
    parent = models.ForeignKey(
        'self',
        on_delete=models.CASCADE,
        null=True,
        blank=True,
        related_name='replies',
        verbose_name=_('父评论')
    )
    content = models.TextField(_('评论内容'), max_length=500)
    like_count = models.IntegerField(_('点赞数'), default=0)
    is_anonymous = models.BooleanField(_('是否匿名'), default=False)
    status = models.CharField(
        _('状态'),
        max_length=20,
        choices=[('active', '正常'), ('hidden', '隐藏'), ('deleted', '已删除')],
        default='active'
    )
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    class Meta:
        db_table = 'comments'
        verbose_name = _('评论')
        verbose_name_plural = _('评论')
        ordering = ['-created_at']

    def __str__(self):
        return f'{self.user.username} 评论了 {self.recipe.title}: {self.content[:30]}...'


class CommentLike(models.Model):
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='comment_likes',
        verbose_name=_('用户')
    )
    comment = models.ForeignKey(
        Comment,
        on_delete=models.CASCADE,
        related_name='comment_likes',
        verbose_name=_('评论')
    )
    created_at = models.DateTimeField(_('点赞时间'), auto_now_add=True)

    class Meta:
        db_table = 'comment_likes'
        verbose_name = _('评论点赞')
        verbose_name_plural = _('评论点赞')
        unique_together = ['user', 'comment']
        ordering = ['-created_at']

    def __str__(self):
        return f'{self.user.username} 点赞了评论'
