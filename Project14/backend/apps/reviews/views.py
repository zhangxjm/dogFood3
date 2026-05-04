from django.db import transaction
from django.utils import timezone
from rest_framework import viewsets, permissions, status, filters
from rest_framework.decorators import action
from rest_framework.response import Response
from django_filters.rest_framework import DjangoFilterBackend

from .models import Review, ReviewLike
from .serializers import (
    ReviewListSerializer,
    ReviewDetailSerializer,
    ReviewCreateSerializer,
    ReviewReplySerializer,
)


class IsAdminOrOwnerOrReadOnly(permissions.BasePermission):
    def has_permission(self, request, view):
        if request.method in permissions.SAFE_METHODS:
            return True
        return request.user.is_authenticated
    
    def has_object_permission(self, request, view, obj):
        if request.method in permissions.SAFE_METHODS:
            return True
        if request.user.role in ['admin', 'super_admin']:
            return True
        return obj.user == request.user


class ReviewViewSet(viewsets.ModelViewSet):
    queryset = Review.objects.filter(status='approved')
    permission_classes = [IsAdminOrOwnerOrReadOnly]
    filter_backends = [DjangoFilterBackend, filters.SearchFilter, filters.OrderingFilter]
    filterset_fields = ['script', 'session', 'rating', 'status']
    search_fields = ['content']
    ordering_fields = ['rating', 'like_count', 'created_at']

    def get_queryset(self):
        user = self.request.user
        if user.is_authenticated and user.role in ['admin', 'super_admin']:
            return Review.objects.all()
        return Review.objects.filter(status='approved')

    def get_serializer_class(self):
        if self.action == 'list':
            return ReviewListSerializer
        elif self.action == 'create':
            return ReviewCreateSerializer
        elif self.action == 'reply':
            return ReviewReplySerializer
        return ReviewDetailSerializer

    def perform_create(self, serializer):
        user = self.request.user
        serializer.save(user=user)

    @action(detail=True, methods=['post'])
    def like(self, request, pk=None):
        review = self.get_object()
        user = request.user
        
        like, created = ReviewLike.objects.get_or_create(review=review, user=user)
        
        if created:
            review.like_count += 1
            review.save(update_fields=['like_count'])
            return Response({'liked': True, 'like_count': review.like_count})
        else:
            like.delete()
            review.like_count -= 1
            review.save(update_fields=['like_count'])
            return Response({'liked': False, 'like_count': review.like_count})

    @action(detail=True, methods=['post'], permission_classes=[permissions.IsAdminUser])
    def reply(self, request, pk=None):
        review = self.get_object()
        serializer = ReviewReplySerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        
        review.reply = serializer.validated_data['reply']
        review.reply_at = timezone.now()
        review.save()
        
        return Response(ReviewDetailSerializer(review).data)

    @action(detail=True, methods=['post'], permission_classes=[permissions.IsAdminUser])
    def approve(self, request, pk=None):
        review = self.get_object()
        review.status = 'approved'
        review.save()
        return Response(ReviewDetailSerializer(review).data)

    @action(detail=True, methods=['post'], permission_classes=[permissions.IsAdminUser])
    def reject(self, request, pk=None):
        review = self.get_object()
        review.status = 'rejected'
        review.save()
        return Response(ReviewDetailSerializer(review).data)

    @action(detail=False, methods=['get'])
    def my_reviews(self, request):
        user = request.user
        reviews = Review.objects.filter(user=user)
        serializer = ReviewListSerializer(reviews, many=True)
        return Response(serializer.data)
