from django.db import models
from django.conf import settings


class Booking(models.Model):
    STATUS_CHOICES = [
        ('pending', '待确认'),
        ('confirmed', '已确认'),
        ('paid', '已支付'),
        ('completed', '已完成'),
        ('cancelled', '已取消'),
        ('refunded', '已退款'),
    ]
    
    PAYMENT_METHOD_CHOICES = [
        ('balance', '余额支付'),
        ('wechat', '微信支付'),
        ('alipay', '支付宝'),
        ('offline', '线下支付'),
    ]
    
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        verbose_name='用户',
        related_name='bookings'
    )
    session = models.ForeignKey(
        'sessions.Session',
        on_delete=models.CASCADE,
        verbose_name='场次',
        related_name='bookings',
        null=True,
        blank=True
    )
    script = models.ForeignKey(
        'scripts.Script',
        on_delete=models.SET_NULL,
        null=True,
        verbose_name='剧本',
        related_name='bookings'
    )
    booking_no = models.CharField('预约编号', max_length=50, unique=True)
    player_count = models.IntegerField('预约人数', default=1)
    contact_name = models.CharField('联系人姓名', max_length=50)
    contact_phone = models.CharField('联系电话', max_length=11)
    price = models.DecimalField('单价', max_digits=10, decimal_places=2, default=0)
    total_price = models.DecimalField('总价', max_digits=10, decimal_places=2, default=0)
    paid_amount = models.DecimalField('已支付金额', max_digits=10, decimal_places=2, default=0)
    status = models.CharField('状态', max_length=20, choices=STATUS_CHOICES, default='pending')
    payment_method = models.CharField('支付方式', max_length=20, choices=PAYMENT_METHOD_CHOICES, blank=True, null=True)
    paid_at = models.DateTimeField('支付时间', blank=True, null=True)
    note = models.TextField('备注', blank=True, null=True)
    admin_note = models.TextField('管理员备注', blank=True, null=True)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)
    updated_at = models.DateTimeField('更新时间', auto_now=True)

    class Meta:
        db_table = 'bookings'
        verbose_name = '预约记录'
        verbose_name_plural = verbose_name
        ordering = ['-created_at']

    def __str__(self):
        return f'{self.booking_no} - {self.user.username}'
    
    def save(self, *args, **kwargs):
        if not self.booking_no:
            import uuid
            self.booking_no = f'BK{uuid.uuid4().hex[:12].upper()}'
        super().save(*args, **kwargs)


class ConsumptionRecord(models.Model):
    TYPE_CHOICES = [
        ('recharge', '充值'),
        ('booking', '预约消费'),
        ('refund', '退款'),
        ('other', '其他'),
    ]
    
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        verbose_name='用户',
        related_name='consumption_records'
    )
    booking = models.ForeignKey(
        Booking,
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        verbose_name='关联预约',
        related_name='consumption_records'
    )
    type = models.CharField('类型', max_length=20, choices=TYPE_CHOICES)
    amount = models.DecimalField('金额', max_digits=10, decimal_places=2)
    balance_before = models.DecimalField('变更前余额', max_digits=10, decimal_places=2, default=0)
    balance_after = models.DecimalField('变更后余额', max_digits=10, decimal_places=2, default=0)
    description = models.TextField('描述', blank=True, null=True)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)

    class Meta:
        db_table = 'consumption_records'
        verbose_name = '消费记录'
        verbose_name_plural = verbose_name
        ordering = ['-created_at']

    def __str__(self):
        return f'{self.user.username} - {self.get_type_display()} - {self.amount}'
