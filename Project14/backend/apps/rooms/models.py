from django.db import models


class Room(models.Model):
    STATUS_CHOICES = [
        ('available', '可用'),
        ('maintenance', '维护中'),
        ('disabled', '禁用'),
    ]
    
    name = models.CharField('包间名称', max_length=50)
    description = models.TextField('包间描述', blank=True, null=True)
    capacity = models.IntegerField('容纳人数', default=8)
    equipment = models.TextField('设备配置', blank=True, null=True)
    image = models.ImageField('包间图片', upload_to='rooms/', blank=True, null=True)
    status = models.CharField('状态', max_length=20, choices=STATUS_CHOICES, default='available')
    sort_order = models.IntegerField('排序', default=0)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)
    updated_at = models.DateTimeField('更新时间', auto_now=True)

    class Meta:
        db_table = 'rooms'
        verbose_name = '包间'
        verbose_name_plural = verbose_name
        ordering = ['sort_order', '-created_at']

    def __str__(self):
        return self.name
