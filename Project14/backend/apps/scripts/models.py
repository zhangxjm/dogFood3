from django.db import models


class Category(models.Model):
    name = models.CharField('分类名称', max_length=50, unique=True)
    description = models.TextField('分类描述', blank=True, null=True)
    sort_order = models.IntegerField('排序', default=0)
    is_active = models.BooleanField('是否启用', default=True)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)
    updated_at = models.DateTimeField('更新时间', auto_now=True)

    class Meta:
        db_table = 'categories'
        verbose_name = '剧本分类'
        verbose_name_plural = verbose_name
        ordering = ['sort_order', '-created_at']

    def __str__(self):
        return self.name


class Tag(models.Model):
    name = models.CharField('标签名称', max_length=30, unique=True)
    color = models.CharField('标签颜色', max_length=20, default='#409EFF')
    is_active = models.BooleanField('是否启用', default=True)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)

    class Meta:
        db_table = 'tags'
        verbose_name = '标签'
        verbose_name_plural = verbose_name

    def __str__(self):
        return self.name


class Script(models.Model):
    DIFFICULTY_CHOICES = [
        ('easy', '简单'),
        ('medium', '中等'),
        ('hard', '困难'),
        ('extreme', '烧脑'),
    ]
    
    STATUS_CHOICES = [
        ('draft', '草稿'),
        ('active', '上架'),
        ('inactive', '下架'),
    ]
    
    title = models.CharField('剧本名称', max_length=100)
    description = models.TextField('剧本描述')
    category = models.ForeignKey(Category, on_delete=models.SET_NULL, null=True, verbose_name='分类', related_name='scripts')
    tags = models.ManyToManyField(Tag, verbose_name='标签', related_name='scripts', blank=True)
    difficulty = models.CharField('难度', max_length=20, choices=DIFFICULTY_CHOICES, default='medium')
    min_players = models.IntegerField('最少人数', default=4)
    max_players = models.IntegerField('最多人数', default=8)
    duration = models.IntegerField('预计时长(分钟)', default=180)
    price = models.DecimalField('价格', max_digits=10, decimal_places=2, default=0)
    cover_image = models.ImageField('封面图片', upload_to='scripts/covers/', blank=True, null=True)
    status = models.CharField('状态', max_length=20, choices=STATUS_CHOICES, default='active')
    is_hot = models.BooleanField('是否热门', default=False)
    is_recommended = models.BooleanField('是否推荐', default=False)
    view_count = models.IntegerField('浏览次数', default=0)
    play_count = models.IntegerField('游玩次数', default=0)
    average_rating = models.DecimalField('平均评分', max_digits=3, decimal_places=1, default=0)
    review_count = models.IntegerField('评价数量', default=0)
    created_at = models.DateTimeField('创建时间', auto_now_add=True)
    updated_at = models.DateTimeField('更新时间', auto_now=True)

    class Meta:
        db_table = 'scripts'
        verbose_name = '剧本'
        verbose_name_plural = verbose_name
        ordering = ['-is_hot', '-is_recommended', '-created_at']

    def __str__(self):
        return self.title
    
    def get_player_range(self):
        if self.min_players == self.max_players:
            return f'{self.min_players}人'
        return f'{self.min_players}-{self.max_players}人'
