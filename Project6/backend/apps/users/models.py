from django.db import models
from django.contrib.auth.models import AbstractUser, BaseUserManager
from django.utils.translation import gettext_lazy as _


class UserManager(BaseUserManager):
    def create_user(self, username, email=None, password=None, **extra_fields):
        if not username:
            raise ValueError(_('The Username field must be set'))
        email = self.normalize_email(email)
        user = self.model(username=username, email=email, **extra_fields)
        user.set_password(password)
        user.save(using=self._db)
        return user

    def create_superuser(self, username, email=None, password=None, **extra_fields):
        extra_fields.setdefault('is_staff', True)
        extra_fields.setdefault('is_superuser', True)
        return self.create_user(username, email, password, **extra_fields)


class User(AbstractUser):
    GENDER_CHOICES = [
        ('male', '男'),
        ('female', '女'),
        ('unknown', '未知'),
    ]

    GRADE_CHOICES = [
        ('grade1', '一年级'),
        ('grade2', '二年级'),
        ('grade3', '三年级'),
        ('grade4', '四年级'),
        ('grade5', '五年级'),
        ('grade6', '六年级'),
        ('grade7', '七年级'),
        ('grade8', '八年级'),
        ('grade9', '九年级'),
        ('grade10', '高一'),
        ('grade11', '高二'),
        ('grade12', '高三'),
        ('college', '大学'),
        ('other', '其他'),
    ]

    email = models.EmailField(_('邮箱地址'), unique=True, null=True, blank=True)
    phone = models.CharField(_('手机号'), max_length=11, unique=True, null=True, blank=True)
    avatar = models.ImageField(_('头像'), upload_to='avatars/', null=True, blank=True)
    gender = models.CharField(_('性别'), max_length=10, choices=GENDER_CHOICES, default='unknown')
    grade = models.CharField(_('年级'), max_length=20, choices=GRADE_CHOICES, null=True, blank=True)
    school = models.CharField(_('学校'), max_length=100, null=True, blank=True)
    bio = models.TextField(_('个人简介'), max_length=500, null=True, blank=True)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    objects = UserManager()

    class Meta:
        db_table = 'users'
        verbose_name = _('用户')
        verbose_name_plural = _('用户')
        ordering = ['-created_at']

    def __str__(self):
        return self.username
