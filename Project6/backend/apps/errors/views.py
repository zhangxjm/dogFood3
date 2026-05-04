from rest_framework import generics, status, permissions, filters
from rest_framework.response import Response
from rest_framework.views import APIView
from django.db import models
from django.utils import timezone
from datetime import timedelta
from .models import Subject, KnowledgePoint, Tag, ErrorBook, ErrorReview
from .serializers import (
    SubjectSerializer,
    KnowledgePointSerializer,
    TagSerializer,
    TagCreateSerializer,
    ErrorBookListSerializer,
    ErrorBookDetailSerializer,
    ErrorBookCreateSerializer,
    ErrorBookUpdateSerializer,
    ErrorReviewSerializer,
    ErrorReviewCreateSerializer,
)


class SubjectListAPIView(generics.ListAPIView):
    queryset = Subject.objects.filter(is_active=True).order_by('sort_order', 'id')
    serializer_class = SubjectSerializer
    permission_classes = [permissions.IsAuthenticated]
    pagination_class = None

    def list(self, request, *args, **kwargs):
        queryset = self.filter_queryset(self.get_queryset())
        serializer = self.get_serializer(queryset, many=True)
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': serializer.data
        })


class KnowledgePointListAPIView(generics.ListAPIView):
    serializer_class = KnowledgePointSerializer
    permission_classes = [permissions.IsAuthenticated]
    pagination_class = None

    def get_queryset(self):
        subject_id = self.request.query_params.get('subject_id')
        parent_id = self.request.query_params.get('parent_id')
        
        queryset = KnowledgePoint.objects.all()
        if subject_id:
            queryset = queryset.filter(subject_id=subject_id)
        if parent_id:
            if parent_id == '0':
                queryset = queryset.filter(parent__isnull=True)
            else:
                queryset = queryset.filter(parent_id=parent_id)
        else:
            queryset = queryset.filter(parent__isnull=True)
        
        return queryset.order_by('sort_order', 'id')

    def list(self, request, *args, **kwargs):
        queryset = self.filter_queryset(self.get_queryset())
        serializer = self.get_serializer(queryset, many=True)
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': serializer.data
        })


class TagListCreateAPIView(generics.ListCreateAPIView):
    permission_classes = [permissions.IsAuthenticated]
    pagination_class = None

    def get_queryset(self):
        return Tag.objects.filter(
            models.Q(user=self.request.user) | models.Q(is_system=True)
        ).order_by('-created_at')

    def get_serializer_class(self):
        if self.request.method == 'POST':
            return TagCreateSerializer
        return TagSerializer

    def list(self, request, *args, **kwargs):
        queryset = self.filter_queryset(self.get_queryset())
        serializer = self.get_serializer(queryset, many=True, context={'request': request})
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': serializer.data
        })

    def create(self, request, *args, **kwargs):
        serializer = self.get_serializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        
        tag_name = serializer.validated_data['name']
        existing_tag = Tag.objects.filter(
            name=tag_name,
            user=request.user
        ).first()
        
        if existing_tag:
            return Response({
                'code': 400,
                'message': '该标签已存在',
                'data': None
            }, status=status.HTTP_400_BAD_REQUEST)

        tag = Tag.objects.create(
            name=tag_name,
            color=serializer.validated_data.get('color', '#409EFF'),
            user=request.user
        )
        
        return Response({
            'code': 200,
            'message': '创建成功',
            'data': TagSerializer(tag, context={'request': request}).data
        }, status=status.HTTP_200_OK)


class TagUpdateDestroyAPIView(generics.RetrieveUpdateDestroyAPIView):
    permission_classes = [permissions.IsAuthenticated]
    serializer_class = TagSerializer

    def get_queryset(self):
        return Tag.objects.filter(user=self.request.user)

    def update(self, request, *args, **kwargs):
        partial = kwargs.pop('partial', False)
        instance = self.get_object()
        serializer = self.get_serializer(instance, data=request.data, partial=partial)
        serializer.is_valid(raise_exception=True)
        self.perform_update(serializer)
        return Response({
            'code': 200,
            'message': '更新成功',
            'data': serializer.data
        })

    def destroy(self, request, *args, **kwargs):
        instance = self.get_object()
        self.perform_destroy(instance)
        return Response({
            'code': 200,
            'message': '删除成功',
            'data': None
        })


class ErrorBookListCreateAPIView(generics.ListCreateAPIView):
    permission_classes = [permissions.IsAuthenticated]
    filter_backends = [filters.SearchFilter, filters.OrderingFilter]
    search_fields = ['title', 'question_content', 'error_reason']
    ordering_fields = ['created_at', 'review_count', 'master_level']

    def get_queryset(self):
        queryset = ErrorBook.objects.filter(user=self.request.user)
        
        subject_id = self.request.query_params.get('subject_id')
        if subject_id:
            queryset = queryset.filter(subject_id=subject_id)
        
        knowledge_point_id = self.request.query_params.get('knowledge_point_id')
        if knowledge_point_id:
            queryset = queryset.filter(knowledge_points__id=knowledge_point_id)
        
        tag_id = self.request.query_params.get('tag_id')
        if tag_id:
            queryset = queryset.filter(tags__id=tag_id)
        
        is_favorite = self.request.query_params.get('is_favorite')
        if is_favorite:
            queryset = queryset.filter(is_favorite=is_favorite.lower() == 'true')
        
        difficulty = self.request.query_params.get('difficulty')
        if difficulty:
            queryset = queryset.filter(difficulty=difficulty)
        
        need_review = self.request.query_params.get('need_review')
        if need_review and need_review.lower() == 'true':
            now = timezone.now()
            queryset = queryset.filter(
                models.Q(next_review_at__lte=now) | models.Q(next_review_at__isnull=True)
            )
        
        return queryset.select_related('subject').prefetch_related('tags', 'knowledge_points')

    def get_serializer_class(self):
        if self.request.method == 'POST':
            return ErrorBookCreateSerializer
        return ErrorBookListSerializer

    def list(self, request, *args, **kwargs):
        queryset = self.filter_queryset(self.get_queryset())
        page = self.paginate_queryset(queryset)
        if page is not None:
            serializer = self.get_serializer(page, many=True)
            return self.get_paginated_response(serializer.data)
        serializer = self.get_serializer(queryset, many=True)
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': {
                'count': len(serializer.data),
                'results': serializer.data
            }
        })

    def create(self, request, *args, **kwargs):
        serializer = self.get_serializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        
        tag_ids = serializer.validated_data.pop('tag_ids', [])
        knowledge_point_ids = serializer.validated_data.pop('knowledge_point_ids', [])
        
        error_book = ErrorBook.objects.create(
            user=request.user,
            **serializer.validated_data
        )
        
        if tag_ids:
            error_book.tags.set(tag_ids)
        if knowledge_point_ids:
            error_book.knowledge_points.set(knowledge_point_ids)
        
        return Response({
            'code': 200,
            'message': '创建成功',
            'data': ErrorBookDetailSerializer(error_book).data
        }, status=status.HTTP_200_OK)


class ErrorBookRetrieveUpdateDestroyAPIView(generics.RetrieveUpdateDestroyAPIView):
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        return ErrorBook.objects.filter(user=self.request.user).select_related('subject')

    def get_serializer_class(self):
        if self.request.method in ['PUT', 'PATCH']:
            return ErrorBookUpdateSerializer
        return ErrorBookDetailSerializer

    def retrieve(self, request, *args, **kwargs):
        instance = self.get_object()
        serializer = self.get_serializer(instance)
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': serializer.data
        })

    def update(self, request, *args, **kwargs):
        partial = kwargs.pop('partial', False)
        instance = self.get_object()
        serializer = self.get_serializer(instance, data=request.data, partial=partial)
        serializer.is_valid(raise_exception=True)
        
        tag_ids = serializer.validated_data.pop('tag_ids', None)
        knowledge_point_ids = serializer.validated_data.pop('knowledge_point_ids', None)
        
        self.perform_update(serializer)
        
        if tag_ids is not None:
            instance.tags.set(tag_ids)
        if knowledge_point_ids is not None:
            instance.knowledge_points.set(knowledge_point_ids)
        
        return Response({
            'code': 200,
            'message': '更新成功',
            'data': ErrorBookDetailSerializer(instance).data
        })

    def destroy(self, request, *args, **kwargs):
        instance = self.get_object()
        self.perform_destroy(instance)
        return Response({
            'code': 200,
            'message': '删除成功',
            'data': None
        })


class ErrorBookFavoriteToggleAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, pk):
        try:
            error_book = ErrorBook.objects.get(pk=pk, user=request.user)
            error_book.is_favorite = not error_book.is_favorite
            error_book.save()
            
            return Response({
                'code': 200,
                'message': '操作成功',
                'data': {
                    'is_favorite': error_book.is_favorite
                }
            })
        except ErrorBook.DoesNotExist:
            return Response({
                'code': 404,
                'message': '错题不存在',
                'data': None
            }, status=status.HTTP_404_NOT_FOUND)


class ErrorBookBatchDeleteAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request):
        ids = request.data.get('ids', [])
        if not ids:
            return Response({
                'code': 400,
                'message': '请选择要删除的错题',
                'data': None
            }, status=status.HTTP_400_BAD_REQUEST)
        
        deleted_count = ErrorBook.objects.filter(
            id__in=ids,
            user=request.user
        ).delete()[0]
        
        return Response({
            'code': 200,
            'message': f'成功删除 {deleted_count} 条错题',
            'data': None
        })


class ErrorReviewCreateAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def post(self, request, error_book_id):
        try:
            error_book = ErrorBook.objects.get(pk=error_book_id, user=request.user)
        except ErrorBook.DoesNotExist:
            return Response({
                'code': 404,
                'message': '错题不存在',
                'data': None
            }, status=status.HTTP_404_NOT_FOUND)
        
        serializer = ErrorReviewCreateSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        
        result = serializer.validated_data['result']
        
        review = ErrorReview.objects.create(
            error_book=error_book,
            user=request.user,
            **serializer.validated_data
        )
        
        error_book.review_count += 1
        if result == 'correct':
            error_book.correct_count += 1
            error_book.master_level = min(error_book.master_level + 1, 10)
            interval = (error_book.master_level + 1) * 3
            error_book.next_review_at = timezone.now() + timedelta(days=interval)
        else:
            error_book.wrong_count += 1
            error_book.master_level = max(error_book.master_level - 1, 0)
            error_book.next_review_at = timezone.now() + timedelta(days=1)
        
        error_book.last_review_at = timezone.now()
        error_book.save()
        
        return Response({
            'code': 200,
            'message': '提交成功',
            'data': {
                'master_level': error_book.master_level,
                'next_review_at': error_book.next_review_at
            }
        })


class ErrorReviewListAPIView(generics.ListAPIView):
    serializer_class = ErrorReviewSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        error_book_id = self.kwargs.get('error_book_id')
        return ErrorReview.objects.filter(
            error_book_id=error_book_id,
            user=self.request.user
        ).select_related('error_book').order_by('-created_at')

    def list(self, request, *args, **kwargs):
        queryset = self.filter_queryset(self.get_queryset())
        page = self.paginate_queryset(queryset)
        if page is not None:
            serializer = self.get_serializer(page, many=True)
            return self.get_paginated_response(serializer.data)
        serializer = self.get_serializer(queryset, many=True)
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': {
                'count': len(serializer.data),
                'results': serializer.data
            }
        })
