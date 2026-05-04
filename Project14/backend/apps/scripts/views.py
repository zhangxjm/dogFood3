from rest_framework import viewsets, permissions, filters
from rest_framework.decorators import action
from rest_framework.response import Response
from django_filters.rest_framework import DjangoFilterBackend

from .models import Category, Tag, Script
from .serializers import (
    CategorySerializer,
    TagSerializer,
    ScriptListSerializer,
    ScriptDetailSerializer,
    ScriptCreateUpdateSerializer,
)


class IsAdminOrReadOnly(permissions.BasePermission):
    def has_permission(self, request, view):
        if request.method in permissions.SAFE_METHODS:
            return True
        return request.user.is_authenticated and request.user.role in ['admin', 'super_admin']


class CategoryViewSet(viewsets.ModelViewSet):
    queryset = Category.objects.all()
    serializer_class = CategorySerializer
    permission_classes = [IsAdminOrReadOnly]
    filter_backends = [DjangoFilterBackend, filters.OrderingFilter]
    filterset_fields = ['is_active']
    ordering_fields = ['sort_order', 'created_at']


class TagViewSet(viewsets.ModelViewSet):
    queryset = Tag.objects.all()
    serializer_class = TagSerializer
    permission_classes = [IsAdminOrReadOnly]
    filter_backends = [DjangoFilterBackend]
    filterset_fields = ['is_active']


class ScriptViewSet(viewsets.ModelViewSet):
    queryset = Script.objects.filter(status='active')
    permission_classes = [IsAdminOrReadOnly]
    filter_backends = [DjangoFilterBackend, filters.SearchFilter, filters.OrderingFilter]
    filterset_fields = ['category', 'difficulty', 'is_hot', 'is_recommended']
    search_fields = ['title', 'description']
    ordering_fields = ['price', 'duration', 'view_count', 'play_count', 'average_rating', 'created_at']

    def get_queryset(self):
        user = self.request.user
        if user.is_authenticated and user.role in ['admin', 'super_admin']:
            return Script.objects.all()
        return Script.objects.filter(status='active')

    def get_serializer_class(self):
        if self.action == 'list':
            return ScriptListSerializer
        elif self.action in ['create', 'update', 'partial_update']:
            return ScriptCreateUpdateSerializer
        return ScriptDetailSerializer

    def retrieve(self, request, *args, **kwargs):
        instance = self.get_object()
        instance.view_count += 1
        instance.save(update_fields=['view_count'])
        serializer = self.get_serializer(instance)
        return Response(serializer.data)

    @action(detail=False, methods=['get'])
    def hot(self, request):
        scripts = self.get_queryset().filter(is_hot=True, status='active')[:10]
        serializer = ScriptListSerializer(scripts, many=True)
        return Response(serializer.data)

    @action(detail=False, methods=['get'])
    def recommended(self, request):
        scripts = self.get_queryset().filter(is_recommended=True, status='active')[:10]
        serializer = ScriptListSerializer(scripts, many=True)
        return Response(serializer.data)

    @action(detail=False, methods=['get'])
    def new(self, request):
        scripts = self.get_queryset().filter(status='active').order_by('-created_at')[:10]
        serializer = ScriptListSerializer(scripts, many=True)
        return Response(serializer.data)
