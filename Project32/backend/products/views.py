from rest_framework import viewsets, permissions, status
from rest_framework.decorators import action
from django.db.models import Q
from .models import Category, Product
from .serializers import (
    CategorySerializer,
    ProductSerializer,
    ProductListSerializer
)
from flower_shop.response import success_response, error_response


class CategoryViewSet(viewsets.ReadOnlyModelViewSet):
    queryset = Category.objects.filter(is_active=True)
    serializer_class = CategorySerializer
    permission_classes = [permissions.AllowAny]

    def list(self, request, *args, **kwargs):
        queryset = self.filter_queryset(self.get_queryset())
        serializer = self.get_serializer(queryset, many=True)
        return success_response(serializer.data)

    def retrieve(self, request, *args, **kwargs):
        instance = self.get_object()
        serializer = self.get_serializer(instance)
        return success_response(serializer.data)


class ProductViewSet(viewsets.ReadOnlyModelViewSet):
    queryset = Product.objects.filter(status=1)
    serializer_class = ProductSerializer
    permission_classes = [permissions.AllowAny]

    def get_serializer_class(self):
        if self.action == 'list':
            return ProductListSerializer
        return ProductSerializer

    def get_queryset(self):
        queryset = super().get_queryset()
        category_id = self.request.query_params.get('category_id')
        keyword = self.request.query_params.get('keyword')
        sort = self.request.query_params.get('sort')

        if category_id:
            queryset = queryset.filter(category_id=category_id)

        if keyword:
            queryset = queryset.filter(
                Q(name__icontains=keyword) | Q(description__icontains=keyword)
            )

        if sort == 'price_asc':
            queryset = queryset.order_by('price')
        elif sort == 'price_desc':
            queryset = queryset.order_by('-price')
        elif sort == 'sales':
            queryset = queryset.order_by('-sales')
        elif sort == 'newest':
            queryset = queryset.order_by('-created_at')

        return queryset

    def list(self, request, *args, **kwargs):
        queryset = self.filter_queryset(self.get_queryset())
        page = self.paginate_queryset(queryset)
        if page is not None:
            serializer = self.get_serializer(page, many=True)
            return self.get_paginated_response(serializer.data)
        serializer = self.get_serializer(queryset, many=True)
        return success_response(serializer.data)

    def retrieve(self, request, *args, **kwargs):
        instance = self.get_object()
        serializer = self.get_serializer(instance)
        return success_response(serializer.data)

    @action(detail=False, methods=['get'])
    def hot(self, request):
        hot_products = Product.objects.filter(status=1).order_by('-sales')[:10]
        serializer = ProductListSerializer(hot_products, many=True)
        return success_response(serializer.data)

    @action(detail=False, methods=['get'])
    def new(self, request):
        new_products = Product.objects.filter(status=1).order_by('-created_at')[:10]
        serializer = ProductListSerializer(new_products, many=True)
        return success_response(serializer.data)
