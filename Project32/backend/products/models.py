from django.db import models
from django.conf import settings


class Category(models.Model):
    name = models.CharField(max_length=50, unique=True, verbose_name='分类名称')
    description = models.TextField(blank=True, null=True, verbose_name='分类描述')
    image = models.ImageField(upload_to='categories/', null=True, blank=True, verbose_name='分类图片')
    sort = models.IntegerField(default=0, verbose_name='排序')
    is_active = models.BooleanField(default=True, verbose_name='是否启用')
    created_at = models.DateTimeField(auto_now_add=True, verbose_name='创建时间')
    updated_at = models.DateTimeField(auto_now=True, verbose_name='更新时间')

    class Meta:
        db_table = 'categories'
        verbose_name = '分类'
        verbose_name_plural = verbose_name
        ordering = ['sort', '-created_at']

    def __str__(self):
        return self.name


class Product(models.Model):
    STATUS_CHOICES = (
        (0, '下架'),
        (1, '上架'),
    )

    name = models.CharField(max_length=100, verbose_name='商品名称')
    description = models.TextField(blank=True, null=True, verbose_name='商品描述')
    price = models.DecimalField(max_digits=10, decimal_places=2, verbose_name='商品价格')
    original_price = models.DecimalField(max_digits=10, decimal_places=2, null=True, blank=True, verbose_name='原价')
    stock = models.IntegerField(default=0, verbose_name='库存')
    sales = models.IntegerField(default=0, verbose_name='销量')
    image = models.ImageField(upload_to='products/', null=True, blank=True, verbose_name='商品主图')
    images = models.JSONField(default=list, null=True, blank=True, verbose_name='商品图片列表')
    category = models.ForeignKey(Category, on_delete=models.CASCADE, related_name='products', verbose_name='所属分类')
    status = models.IntegerField(choices=STATUS_CHOICES, default=1, verbose_name='商品状态')
    sort = models.IntegerField(default=0, verbose_name='排序')
    created_at = models.DateTimeField(auto_now_add=True, verbose_name='创建时间')
    updated_at = models.DateTimeField(auto_now=True, verbose_name='更新时间')

    class Meta:
        db_table = 'products'
        verbose_name = '商品'
        verbose_name_plural = verbose_name
        ordering = ['sort', '-sales', '-created_at']

    def __str__(self):
        return self.name
