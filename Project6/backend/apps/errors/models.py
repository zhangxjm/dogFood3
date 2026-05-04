from django.db import models
from django.conf import settings
from django.utils.translation import gettext_lazy as _


class Subject(models.Model):
    name = models.CharField(_('学科名称'), max_length=50, unique=True)
    icon = models.CharField(_('图标'), max_length=100, null=True, blank=True)
    color = models.CharField(_('颜色'), max_length=20, default='#409EFF')
    sort_order = models.IntegerField(_('排序'), default=0)
    is_active = models.BooleanField(_('是否启用'), default=True)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    class Meta:
        db_table = 'subjects'
        verbose_name = _('学科')
        verbose_name_plural = _('学科')
        ordering = ['sort_order', 'name']

    def __str__(self):
        return self.name


class KnowledgePoint(models.Model):
    subject = models.ForeignKey(
        Subject,
        on_delete=models.CASCADE,
        related_name='knowledge_points',
        verbose_name=_('所属学科')
    )
    parent = models.ForeignKey(
        'self',
        on_delete=models.SET_NULL,
        null=True,
        blank=True,
        related_name='children',
        verbose_name=_('父知识点')
    )
    name = models.CharField(_('知识点名称'), max_length=100)
    description = models.TextField(_('描述'), null=True, blank=True)
    sort_order = models.IntegerField(_('排序'), default=0)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    class Meta:
        db_table = 'knowledge_points'
        verbose_name = _('知识点')
        verbose_name_plural = _('知识点')
        ordering = ['sort_order', 'name']

    def __str__(self):
        return self.name


class Tag(models.Model):
    name = models.CharField(_('标签名称'), max_length=50)
    color = models.CharField(_('标签颜色'), max_length=20, default='#409EFF')
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='tags',
        verbose_name=_('所属用户'),
        null=True,
        blank=True
    )
    is_system = models.BooleanField(_('是否系统标签'), default=False)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)

    class Meta:
        db_table = 'tags'
        verbose_name = _('标签')
        verbose_name_plural = _('标签')
        unique_together = ['name', 'user']
        ordering = ['-created_at']

    def __str__(self):
        return self.name


class ErrorBook(models.Model):
    DIFFICULTY_CHOICES = [
        ('easy', '简单'),
        ('medium', '中等'),
        ('hard', '困难'),
    ]

    SOURCE_CHOICES = [
        ('homework', '作业'),
        ('exam', '考试'),
        ('exercise', '练习'),
        ('textbook', '课本'),
        ('other', '其他'),
    ]

    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='error_books',
        verbose_name=_('所属用户')
    )
    subject = models.ForeignKey(
        Subject,
        on_delete=models.SET_NULL,
        null=True,
        related_name='error_books',
        verbose_name=_('所属学科')
    )
    knowledge_points = models.ManyToManyField(
        KnowledgePoint,
        related_name='error_books',
        verbose_name=_('相关知识点'),
        blank=True
    )
    tags = models.ManyToManyField(
        Tag,
        related_name='error_books',
        verbose_name=_('标签'),
        blank=True
    )
    title = models.CharField(_('错题标题'), max_length=200)
    question_content = models.TextField(_('题目内容'))
    question_image = models.ImageField(_('题目图片'), upload_to='questions/', null=True, blank=True)
    answer_content = models.TextField(_('答案内容'))
    answer_image = models.ImageField(_('答案图片'), upload_to='answers/', null=True, blank=True)
    analysis_content = models.TextField(_('解析内容'), null=True, blank=True)
    analysis_image = models.ImageField(_('解析图片'), upload_to='analysis/', null=True, blank=True)
    wrong_answer = models.TextField(_('错误答案'), null=True, blank=True)
    error_reason = models.TextField(_('错误原因'), null=True, blank=True)
    difficulty = models.CharField(_('难度'), max_length=20, choices=DIFFICULTY_CHOICES, default='medium')
    source = models.CharField(_('来源'), max_length=20, choices=SOURCE_CHOICES, default='exercise')
    is_favorite = models.BooleanField(_('是否收藏'), default=False)
    review_count = models.IntegerField(_('复习次数'), default=0)
    correct_count = models.IntegerField(_('做对次数'), default=0)
    wrong_count = models.IntegerField(_('做错次数'), default=0)
    master_level = models.IntegerField(_('掌握程度'), default=0)
    last_review_at = models.DateTimeField(_('最后复习时间'), null=True, blank=True)
    next_review_at = models.DateTimeField(_('下次复习时间'), null=True, blank=True)
    created_at = models.DateTimeField(_('创建时间'), auto_now_add=True)
    updated_at = models.DateTimeField(_('更新时间'), auto_now=True)

    class Meta:
        db_table = 'error_books'
        verbose_name = _('错题本')
        verbose_name_plural = _('错题本')
        ordering = ['-created_at']

    def __str__(self):
        return self.title


class ErrorReview(models.Model):
    RESULT_CHOICES = [
        ('correct', '答对'),
        ('wrong', '答错'),
    ]

    error_book = models.ForeignKey(
        ErrorBook,
        on_delete=models.CASCADE,
        related_name='reviews',
        verbose_name=_('错题')
    )
    user = models.ForeignKey(
        settings.AUTH_USER_MODEL,
        on_delete=models.CASCADE,
        related_name='reviews',
        verbose_name=_('用户')
    )
    result = models.CharField(_('复习结果'), max_length=20, choices=RESULT_CHOICES)
    user_answer = models.TextField(_('用户答案'), null=True, blank=True)
    review_notes = models.TextField(_('复习笔记'), null=True, blank=True)
    created_at = models.DateTimeField(_('复习时间'), auto_now_add=True)

    class Meta:
        db_table = 'error_reviews'
        verbose_name = _('复习记录')
        verbose_name_plural = _('复习记录')
        ordering = ['-created_at']

    def __str__(self):
        return f'{self.error_book.title} - {self.get_result_display()}'
