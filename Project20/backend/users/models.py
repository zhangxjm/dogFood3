from django.db import models
from django.contrib.auth.models import AbstractUser
from django.utils.translation import gettext_lazy as _


class User(AbstractUser):
    nickname = models.CharField(_('昵称'), max_length=50, blank=True, null=True)
    avatar = models.ImageField(_('头像'), upload_to='avatars/', blank=True, null=True)
    phone = models.CharField(_('手机号'), max_length=11, blank=True, null=True)
    bio = models.TextField(_('个人简介'), max_length=500, blank=True, null=True)
    is_admin = models.BooleanField(_('是否管理员'), default=False)

    class Meta:
        db_table = 'users'
        verbose_name = _('用户')
        verbose_name_plural = _('用户')

    def __str__(self):
        return self.username
