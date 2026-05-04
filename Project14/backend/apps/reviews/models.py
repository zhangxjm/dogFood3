from django.db import models
from django.conf import settings


class Review(models.Model):
    STATUS_CHOICES = [
        ('pending', '待审核'),
        ('approved', '已通过'),
        ('rejected', '已拒绝'),
    ]
    
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        verbose_name='用户',
        related_name='reviews'
    )
    script = models.ForeignKey(
        'scripts.Script',
        on_delete=models.CASCADE,
        verbose_name='剧本',
        related_name='reviews'
    )
    session = models.ForeignKey(
        'sessions.Session',
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        verbose_name='场次',
        related_name='reviews'
    )
    rating = models.IntegerField('评分', default=5)
    content = models.TextField('评价内容')
    images = models.JSONField('图片', default=list, blank=True, null=True)
    is_anonymous = models.BooleanField('是否匿名', default=False)
    status = models.CharField('状态', max_length=20, choices=STATUS_CHOICES, default='approved')
    like_count = models.IntegerField('点赞数', default=0)
    reply = models.TextField('商家回复', blank=True, null=True)
    reply_at = models.DateTimeField('回复时间', blank=True, null=True)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)
    updated_at = models.DateTimeField('更新时间', auto_now=True)

    class Meta:
        db_table = 'reviews'
        verbose_name = '评价'
        verbose_name_plural = verbose_name
        ordering = ['-created_at']
        unique_together = ['user', 'script']

    def __str__(self):
        return f'{self.user.username} - {self.script.title} - {self.rating}星'
    
    def save(self, *args, **kwargs):
        is_new = self.pk is None
        super().save(*args, **kwargs)
        
        if is_new or self.status == 'approved':
            self.update_script_rating()
    
    def update_script_rating(self):
        from django.db.models import Avg, Count
        script = self.script
        reviews = Review.objects.filter(script=script, status='approved')
        result = reviews.aggregate(
            avg_rating=Avg('rating'),
            count=Count('id')
        )
        script.average_rating = result['avg_rating'] or 0
        script.review_count = result['count'] or 0
        script.save(update_fields=['average_rating', 'review_count'])


class ReviewLike(models.Model):
    review = models.ForeignKey(
        Review,
        on_delete=models.CASCADE,
        verbose_name='评价',
        related_name='likes'
    )
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        verbose_name='用户',
        related_name='review_likes'
    )
    created_at = models.DateTimeField('创建时间', auto_now_add=True)

    class Meta:
        db_table = 'review_likes'
        verbose_name = '评价点赞'
        verbose_name_plural = verbose_name
        unique_together = ['review', 'user']

    def __str__(self):
        return f'{self.user.username} liked {self.review}'
