from django.db import models
from django.conf import settings
from products.models import Product
from addresses.models import Address
import uuid


class Order(models.Model):
    STATUS_CHOICES = (
        (0, '待支付'),
        (1, '待发货'),
        (2, '待收货'),
        (3, '已完成'),
        (4, '已取消'),
        (5, '已退款'),
    )

    order_no = models.CharField(
        max_length=32,
        unique=True,
        editable=False,
        verbose_name='订单号'
    )
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='orders',
        verbose_name='所属用户'
    )
    address = models.ForeignKey(
        Address,
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        verbose_name='收货地址'
    )
    total_amount = models.DecimalField(
        max_digits=10,
        decimal_places=2,
        default=0,
        verbose_name='订单总金额'
    )
    status = models.IntegerField(
        choices=STATUS_CHOICES,
        default=0,
        verbose_name='订单状态'
    )
    remark = models.TextField(
        blank=True,
        null=True,
        verbose_name='订单备注'
    )
    paid_at = models.DateTimeField(
        null=True,
        blank=True,
        verbose_name='支付时间'
    )
    shipped_at = models.DateTimeField(
        null=True,
        blank=True,
        verbose_name='发货时间'
    )
    completed_at = models.DateTimeField(
        null=True,
        blank=True,
        verbose_name='完成时间'
    )
    created_at = models.DateTimeField(
        auto_now_add=True,
        verbose_name='创建时间'
    )
    updated_at = models.DateTimeField(
        auto_now=True,
        verbose_name='更新时间'
    )

    class Meta:
        db_table = 'orders'
        verbose_name = '订单'
        verbose_name_plural = verbose_name
        ordering = ['-created_at']

    def __str__(self):
        return self.order_no

    def save(self, *args, **kwargs):
        if not self.order_no:
            self.order_no = uuid.uuid4().hex[:16].upper()
        super().save(*args, **kwargs)


class OrderItem(models.Model):
    order = models.ForeignKey(
        Order,
        on_delete=models.CASCADE,
        related_name='items',
        verbose_name='所属订单'
    )
    product = models.ForeignKey(
        Product,
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        verbose_name='商品'
    )
    product_name = models.CharField(
        max_length=100,
        verbose_name='商品名称'
    )
    product_image = models.CharField(
        max_length=255,
        verbose_name='商品图片'
    )
    price = models.DecimalField(
        max_digits=10,
        decimal_places=2,
        verbose_name='商品单价'
    )
    quantity = models.PositiveIntegerField(
        default=1,
        verbose_name='购买数量'
    )
    subtotal = models.DecimalField(
        max_digits=10,
        decimal_places=2,
        verbose_name='小计金额'
    )
    created_at = models.DateTimeField(
        auto_now_add=True,
        verbose_name='创建时间'
    )

    class Meta:
        db_table = 'order_items'
        verbose_name = '订单详情'
        verbose_name_plural = verbose_name

    def __str__(self):
        return f"{self.order.order_no} - {self.product_name}"

    def save(self, *args, **kwargs):
        self.subtotal = self.price * self.quantity
        super().save(*args, **kwargs)
