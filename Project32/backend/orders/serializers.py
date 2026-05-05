from rest_framework import serializers
from .models import Order, OrderItem
from addresses.serializers import AddressSerializer


class OrderItemSerializer(serializers.ModelSerializer):
    class Meta:
        model = OrderItem
        fields = [
            'id', 'product_name', 'product_image',
            'price', 'quantity', 'subtotal'
        ]


class OrderSerializer(serializers.ModelSerializer):
    items = OrderItemSerializer(many=True, read_only=True)
    address_detail = serializers.SerializerMethodField()
    status_display = serializers.CharField(source='get_status_display', read_only=True)

    class Meta:
        model = Order
        fields = [
            'id', 'order_no', 'total_amount', 'status', 'status_display',
            'remark', 'address', 'address_detail', 'paid_at',
            'shipped_at', 'completed_at', 'created_at', 'items'
        ]
        read_only_fields = ['id', 'order_no', 'status', 'paid_at', 'shipped_at', 'completed_at']

    def get_address_detail(self, obj):
        if obj.address:
            return {
                'name': obj.address.name,
                'phone': obj.address.phone,
                'full_address': f"{obj.address.province}{obj.address.city}{obj.address.district}{obj.address.detail}"
            }
        return None


class OrderCreateSerializer(serializers.Serializer):
    address_id = serializers.IntegerField()
    cart_item_ids = serializers.ListField(
        child=serializers.IntegerField(),
        required=False,
        allow_empty=True
    )
    remark = serializers.CharField(required=False, allow_blank=True)
