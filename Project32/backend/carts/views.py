from rest_framework import viewsets, permissions, status
from rest_framework.decorators import action
from django.shortcuts import get_object_or_404
from .models import Cart, CartItem
from .serializers import (
    CartSerializer,
    CartItemSerializer,
    AddToCartSerializer,
    UpdateCartItemSerializer
)
from products.models import Product
from flower_shop.response import success_response, error_response


class CartViewSet(viewsets.ViewSet):
    permission_classes = [permissions.IsAuthenticated]

    def get_cart(self, user):
        cart, created = Cart.objects.get_or_create(user=user)
        return cart

    def list(self, request):
        cart = self.get_cart(request.user)
        serializer = CartSerializer(cart)
        return success_response(serializer.data)

    @action(detail=False, methods=['post'])
    def add(self, request):
        serializer = AddToCartSerializer(data=request.data)
        if serializer.is_valid():
            product_id = serializer.validated_data['product_id']
            quantity = serializer.validated_data.get('quantity', 1)

            try:
                product = Product.objects.get(id=product_id, status=1)
            except Product.DoesNotExist:
                return error_response(message='商品不存在或已下架', code=status.HTTP_404_NOT_FOUND)

            if product.stock < quantity:
                return error_response(message='库存不足', code=status.HTTP_400_BAD_REQUEST)

            cart = self.get_cart(request.user)
            cart_item, created = CartItem.objects.get_or_create(
                cart=cart,
                product=product,
                defaults={'quantity': quantity}
            )

            if not created:
                new_quantity = cart_item.quantity + quantity
                if product.stock < new_quantity:
                    return error_response(message='库存不足', code=status.HTTP_400_BAD_REQUEST)
                cart_item.quantity = new_quantity
                cart_item.save()

            return success_response(
                CartSerializer(cart).data,
                message='添加成功'
            )
        return error_response(message=serializer.errors, code=status.HTTP_400_BAD_REQUEST)

    @action(detail=False, methods=['post'])
    def update_item(self, request):
        serializer = UpdateCartItemSerializer(data=request.data)
        item_id = request.data.get('item_id')

        if not item_id:
            return error_response(message='缺少购物车项ID', code=status.HTTP_400_BAD_REQUEST)

        if serializer.is_valid():
            quantity = serializer.validated_data['quantity']

            try:
                cart = self.get_cart(request.user)
                cart_item = CartItem.objects.get(id=item_id, cart=cart)
            except CartItem.DoesNotExist:
                return error_response(message='购物车项不存在', code=status.HTTP_404_NOT_FOUND)

            if cart_item.product.stock < quantity:
                return error_response(message='库存不足', code=status.HTTP_400_BAD_REQUEST)

            cart_item.quantity = quantity
            cart_item.save()

            return success_response(
                CartSerializer(cart).data,
                message='更新成功'
            )
        return error_response(message=serializer.errors, code=status.HTTP_400_BAD_REQUEST)

    @action(detail=False, methods=['post'])
    def remove_item(self, request):
        item_id = request.data.get('item_id')

        if not item_id:
            return error_response(message='缺少购物车项ID', code=status.HTTP_400_BAD_REQUEST)

        try:
            cart = self.get_cart(request.user)
            cart_item = CartItem.objects.get(id=item_id, cart=cart)
            cart_item.delete()
            return success_response(
                CartSerializer(cart).data,
                message='删除成功'
            )
        except CartItem.DoesNotExist:
            return error_response(message='购物车项不存在', code=status.HTTP_404_NOT_FOUND)

    @action(detail=False, methods=['post'])
    def clear(self, request):
        cart = self.get_cart(request.user)
        cart.items.all().delete()
        return success_response(
            CartSerializer(cart).data,
            message='购物车已清空'
        )
