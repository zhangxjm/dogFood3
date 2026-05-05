from rest_framework import viewsets, permissions, status
from rest_framework.decorators import action
from .models import Favorite
from .serializers import FavoriteSerializer, AddFavoriteSerializer
from products.models import Product
from flower_shop.response import success_response, error_response


class FavoriteViewSet(viewsets.ViewSet):
    permission_classes = [permissions.IsAuthenticated]

    def list(self, request):
        favorites = Favorite.objects.filter(user=request.user).select_related('product')
        serializer = FavoriteSerializer(favorites, many=True)
        return success_response(serializer.data)

    def create(self, request):
        serializer = AddFavoriteSerializer(data=request.data)
        if serializer.is_valid():
            product_id = serializer.validated_data['product_id']

            try:
                product = Product.objects.get(id=product_id, status=1)
            except Product.DoesNotExist:
                return error_response(message='商品不存在或已下架', code=status.HTTP_404_NOT_FOUND)

            favorite, created = Favorite.objects.get_or_create(
                user=request.user,
                product=product
            )

            if not created:
                return error_response(message='已收藏该商品', code=status.HTTP_400_BAD_REQUEST)

            return success_response(
                FavoriteSerializer(favorite).data,
                message='收藏成功',
                code=status.HTTP_201_CREATED
            )
        return error_response(message=serializer.errors, code=status.HTTP_400_BAD_REQUEST)

    def destroy(self, request, pk=None):
        try:
            favorite = Favorite.objects.get(id=pk, user=request.user)
            favorite.delete()
            return success_response(message='取消收藏成功', code=status.HTTP_204_NO_CONTENT)
        except Favorite.DoesNotExist:
            return error_response(message='收藏不存在', code=status.HTTP_404_NOT_FOUND)

    @action(detail=False, methods=['post'])
    def toggle(self, request):
        serializer = AddFavoriteSerializer(data=request.data)
        if serializer.is_valid():
            product_id = serializer.validated_data['product_id']

            try:
                product = Product.objects.get(id=product_id, status=1)
            except Product.DoesNotExist:
                return error_response(message='商品不存在或已下架', code=status.HTTP_404_NOT_FOUND)

            favorite, created = Favorite.objects.get_or_create(
                user=request.user,
                product=product
            )

            if created:
                return success_response(
                    {'is_favorited': True},
                    message='收藏成功'
                )
            else:
                favorite.delete()
                return success_response(
                    {'is_favorited': False},
                    message='取消收藏成功'
                )
        return error_response(message=serializer.errors, code=status.HTTP_400_BAD_REQUEST)

    @action(detail=False, methods=['get'])
    def check(self, request):
        product_id = request.query_params.get('product_id')
        if not product_id:
            return error_response(message='缺少商品ID', code=status.HTTP_400_BAD_REQUEST)

        is_favorited = Favorite.objects.filter(
            user=request.user,
            product_id=product_id
        ).exists()

        return success_response({'is_favorited': is_favorited})
