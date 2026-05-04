from django.db import models
from django.contrib.auth.models import AbstractUser


class User(AbstractUser):
    ROLE_CHOICES = [
        ('player', '玩家'),
        ('admin', '门店管理员'),
        ('super_admin', '超级管理员'),
    ]
    
    phone = models.CharField('手机号', max_length=11, unique=True, blank=True, null=True)
    role = models.CharField('角色', max_length=20, choices=ROLE_CHOICES, default='player')
    avatar = models.ImageField('头像', upload_to='avatars/', blank=True, null=True)
    nickname = models.CharField('昵称', max_length=50, blank=True, null=True)
    balance = models.DecimalField('余额', max_digits=10, decimal_places=2, default=0)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)
    updated_at = models.DateTimeField('更新时间', auto_now=True)

    class Meta:
        db_table = 'users'
        verbose_name = '用户'
        verbose_name_plural = verbose_name

    def __str__(self):
        return self.username
