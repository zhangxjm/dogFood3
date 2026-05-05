from rest_framework import viewsets, permissions, status
from rest_framework.decorators import action
from django.db import transaction
from django.utils import timezone
from .models import Order, OrderItem
from .serializers import (
    OrderSerializer,
    OrderCreateSerializer
)
from carts.models import Cart, CartItem
from addresses.models import Address
from products.models import Product
from flower_shop.response import success_response, error_response


class OrderViewSet(viewsets.ModelViewSet):
    queryset = Order.objects.all()
    serializer_class = OrderSerializer
    permission_classes = [permissions.IsAuthenticated]

    def get_queryset(self):
        queryset = Order.objects.filter(user=self.request.user)
        status_filter = self.request.query_params.get('status')
        if status_filter:
            queryset = queryset.filter(status=status_filter)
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

    def create(self, request, *args, **kwargs):
        serializer = OrderCreateSerializer(data=request.data)
        if not serializer.is_valid():
            return error_response(message=serializer.errors, code=status.HTTP_400_BAD_REQUEST)

        address_id = serializer.validated_data['address_id']
        cart_item_ids = serializer.validated_data.get('cart_item_ids', [])
        remark = serializer.validated_data.get('remark', '')

        try:
            address = Address.objects.get(id=address_id, user=request.user)
        except Address.DoesNotExist:
            return error_response(message='地址不存在', code=status.HTTP_404_NOT_FOUND)

        cart = Cart.objects.filter(user=request.user).first()
        if not cart:
            return error_response(message='购物车为空', code=status.HTTP_400_BAD_REQUEST)

        if cart_item_ids:
            cart_items = CartItem.objects.filter(id__in=cart_item_ids, cart=cart)
        else:
            cart_items = CartItem.objects.filter(cart=cart)

        if not cart_items.exists():
            return error_response(message='购物车为空', code=status.HTTP_400_BAD_REQUEST)

        try:
            with transaction.atomic():
                total_amount = 0
                for item in cart_items:
                    if item.product.stock < item.quantity:
                        raise Exception(f"商品 {item.product.name} 库存不足")
                    total_amount += item.product.price * item.quantity

                order = Order.objects.create(
                    user=request.user,
                    address=address,
                    total_amount=total_amount,
                    remark=remark,
                    status=0
                )

                for item in cart_items:
                    OrderItem.objects.create(
                        order=order,
                        product=item.product,
                        product_name=item.product.name,
                        product_image=item.product.image.url if item.product.image else '',
                        price=item.product.price,
                        quantity=item.quantity
                    )

                    item.product.stock -= item.quantity
                    item.product.save()

                cart_items.delete()

            return success_response(
                OrderSerializer(order).data,
                message='订单创建成功',
                code=status.HTTP_201_CREATED
            )
        except Exception as e:
            return error_response(message=str(e), code=status.HTTP_400_BAD_REQUEST)

    @action(detail=True, methods=['post'])
    def pay(self, request, pk=None):
        order = self.get_object()
        if order.status != 0:
            return error_response(message='订单状态不正确', code=status.HTTP_400_BAD_REQUEST)

        order.status = 1
        order.paid_at = timezone.now()
        order.save()

        for item in order.items.all():
            if item.product:
                item.product.sales += item.quantity
                item.product.save()

        return success_response(
            OrderSerializer(order).data,
            message='支付成功'
        )

    @action(detail=True, methods=['post'])
    def cancel(self, request, pk=None):
        order = self.get_object()
        if order.status != 0:
            return error_response(message='只能取消待支付的订单', code=status.HTTP_400_BAD_REQUEST)

        with transaction.atomic():
            for item in order.items.all():
                if item.product:
                    item.product.stock += item.quantity
                    item.product.save()

            order.status = 4
            order.save()

        return success_response(
            OrderSerializer(order).data,
            message='订单已取消'
        )

    @action(detail=True, methods=['post'])
    def confirm(self, request, pk=None):
        order = self.get_object()
        if order.status != 2:
            return error_response(message='只能确认待收货的订单', code=status.HTTP_400_BAD_REQUEST)

        order.status = 3
        order.completed_at = timezone.now()
        order.save()

        return success_response(
            OrderSerializer(order).data,
            message='订单已确认'
        )
