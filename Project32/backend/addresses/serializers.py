from rest_framework import serializers
from .models import Address


class AddressSerializer(serializers.ModelSerializer):
    full_address = serializers.SerializerMethodField()

    class Meta:
        model = Address
        fields = [
            'id', 'name', 'phone', 'province', 'city',
            'district', 'detail', 'full_address', 'is_default'
        ]

    def get_full_address(self, obj):
        return f"{obj.province}{obj.city}{obj.district}{obj.detail}"
