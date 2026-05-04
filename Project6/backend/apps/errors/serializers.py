from rest_framework import serializers
from .models import Subject, KnowledgePoint, Tag, ErrorBook, ErrorReview


class SubjectSerializer(serializers.ModelSerializer):
    class Meta:
        model = Subject
        fields = ['id', 'name', 'icon', 'color', 'sort_order', 'is_active']
        read_only_fields = ['id']


class KnowledgePointSimpleSerializer(serializers.ModelSerializer):
    class Meta:
        model = KnowledgePoint
        fields = ['id', 'name']


class KnowledgePointSerializer(serializers.ModelSerializer):
    parent_name = serializers.ReadOnlyField(source='parent.name', default=None)
    subject_name = serializers.ReadOnlyField(source='subject.name', default=None)
    children = KnowledgePointSimpleSerializer(many=True, read_only=True)

    class Meta:
        model = KnowledgePoint
        fields = ['id', 'subject', 'subject_name', 'parent', 'parent_name', 'name', 'description', 'sort_order', 'children']
        read_only_fields = ['id', 'children']


class TagSerializer(serializers.ModelSerializer):
    error_count = serializers.SerializerMethodField()

    class Meta:
        model = Tag
        fields = ['id', 'name', 'color', 'is_system', 'error_count', 'created_at']
        read_only_fields = ['id', 'is_system', 'created_at', 'error_count']

    def get_error_count(self, obj):
        return obj.error_books.filter(user=self.context['request'].user).count()


class TagCreateSerializer(serializers.ModelSerializer):
    class Meta:
        model = Tag
        fields = ['name', 'color']


class ErrorBookListSerializer(serializers.ModelSerializer):
    subject_name = serializers.ReadOnlyField(source='subject.name', default=None)
    subject_color = serializers.ReadOnlyField(source='subject.color', default='#409EFF')
    tags = TagSerializer(many=True, read_only=True)
    knowledge_points = KnowledgePointSimpleSerializer(many=True, read_only=True)

    class Meta:
        model = ErrorBook
        fields = [
            'id', 'title', 'subject', 'subject_name', 'subject_color', 'knowledge_points',
            'tags', 'difficulty', 'source', 'is_favorite', 'review_count', 'correct_count',
            'wrong_count', 'master_level', 'last_review_at', 'next_review_at', 'created_at'
        ]
        read_only_fields = ['id', 'review_count', 'correct_count', 'wrong_count', 'master_level', 'last_review_at', 'next_review_at', 'created_at']


class ErrorBookDetailSerializer(serializers.ModelSerializer):
    subject_name = serializers.ReadOnlyField(source='subject.name', default=None)
    subject_color = serializers.ReadOnlyField(source='subject.color', default='#409EFF')
    tags = TagSerializer(many=True, read_only=True)
    knowledge_points = KnowledgePointSimpleSerializer(many=True, read_only=True)

    class Meta:
        model = ErrorBook
        fields = [
            'id', 'title', 'subject', 'subject_name', 'subject_color', 'knowledge_points',
            'tags', 'question_content', 'question_image', 'answer_content', 'answer_image',
            'analysis_content', 'analysis_image', 'wrong_answer', 'error_reason', 'difficulty',
            'source', 'is_favorite', 'review_count', 'correct_count', 'wrong_count', 'master_level',
            'last_review_at', 'next_review_at', 'created_at', 'updated_at'
        ]
        read_only_fields = ['id', 'review_count', 'correct_count', 'wrong_count', 'master_level', 'last_review_at', 'next_review_at', 'created_at', 'updated_at']


class ErrorBookCreateSerializer(serializers.ModelSerializer):
    tag_ids = serializers.ListField(
        child=serializers.IntegerField(),
        write_only=True,
        required=False
    )
    knowledge_point_ids = serializers.ListField(
        child=serializers.IntegerField(),
        write_only=True,
        required=False
    )

    class Meta:
        model = ErrorBook
        fields = [
            'title', 'subject', 'knowledge_point_ids', 'tag_ids', 'question_content',
            'question_image', 'answer_content', 'answer_image', 'analysis_content',
            'analysis_image', 'wrong_answer', 'error_reason', 'difficulty', 'source'
        ]


class ErrorBookUpdateSerializer(serializers.ModelSerializer):
    tag_ids = serializers.ListField(
        child=serializers.IntegerField(),
        write_only=True,
        required=False
    )
    knowledge_point_ids = serializers.ListField(
        child=serializers.IntegerField(),
        write_only=True,
        required=False
    )

    class Meta:
        model = ErrorBook
        fields = [
            'title', 'subject', 'knowledge_point_ids', 'tag_ids', 'question_content',
            'question_image', 'answer_content', 'answer_image', 'analysis_content',
            'analysis_image', 'wrong_answer', 'error_reason', 'difficulty', 'source'
        ]


class ErrorReviewSerializer(serializers.ModelSerializer):
    class Meta:
        model = ErrorReview
        fields = ['id', 'result', 'user_answer', 'review_notes', 'created_at']
        read_only_fields = ['id', 'created_at']


class ErrorReviewCreateSerializer(serializers.ModelSerializer):
    class Meta:
        model = ErrorReview
        fields = ['result', 'user_answer', 'review_notes']
