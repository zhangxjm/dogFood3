from django.db import models
from django.conf import settings


class Session(models.Model):
    STATUS_CHOICES = [
        ('pending', '待开始'),
        ('in_progress', '进行中'),
        ('completed', '已结束'),
        ('cancelled', '已取消'),
    ]
    
    script = models.ForeignKey(
        'scripts.Script',
        on_delete=models.CASCADE,
        verbose_name='剧本',
        related_name='sessions'
    )
    room = models.ForeignKey(
        'rooms.Room',
        on_delete=models.SET_NULL,
        null=True,
        verbose_name='包间',
        related_name='sessions'
    )
    host = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        verbose_name='主持人',
        related_name='hosted_sessions'
    )
    start_time = models.DateTimeField('开始时间')
    end_time = models.DateTimeField('结束时间', null=True, blank=True)
    current_players = models.IntegerField('当前人数', default=0)
    min_players = models.IntegerField('最少人数', default=4)
    max_players = models.IntegerField('最多人数', default=8)
    price = models.DecimalField('单价', max_digits=10, decimal_places=2, default=0)
    total_price = models.DecimalField('总价格', max_digits=10, decimal_places=2, default=0)
    status = models.CharField('状态', max_length=20, choices=STATUS_CHOICES, default='pending')
    is_carpool = models.BooleanField('是否拼车', default=True)
    note = models.TextField('备注', blank=True, null=True)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)
    updated_at = models.DateTimeField('更新时间', auto_now=True)

    class Meta:
        db_table = 'sessions'
        verbose_name = '场次'
        verbose_name_plural = verbose_name
        ordering = ['-start_time']

    def __str__(self):
        return f'{self.script.title} - {self.start_time.strftime("%Y-%m-%d %H:%M")}'
    
    @property
    def is_full(self):
        return self.current_players >= self.max_players
    
    @property
    def available_slots(self):
        return self.max_players - self.current_players
    
    def can_join(self, player_count=1):
        return self.status == 'pending' and (self.current_players + player_count) <= self.max_players


class SessionPlayer(models.Model):
    ROLE_CHOICES = [
        ('leader', '发起者'),
        ('member', '参与者'),
    ]
    
    session = models.ForeignKey(
        Session,
        on_delete=models.CASCADE,
        verbose_name='场次',
        related_name='players'
    )
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        verbose_name='玩家',
        related_name='session_players'
    )
    role = models.CharField('角色', max_length=20, choices=ROLE_CHOICES, default='member')
    player_count = models.IntegerField('参与人数', default=1)
    joined_at = models.DateTimeField('加入时间', auto_now_add=True)

    class Meta:
        db_table = 'session_players'
        verbose_name = '场次玩家'
        verbose_name_plural = verbose_name
        unique_together = ['session', 'user']

    def __str__(self):
        return f'{self.user.username} - {self.session}'
