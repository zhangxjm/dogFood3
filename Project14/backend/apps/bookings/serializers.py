from rest_framework import serializers
from .models import Booking, ConsumptionRecord
from apps.users.serializers import UserSerializer
from apps.sessions.serializers import SessionListSerializer
from apps.scripts.serializers import ScriptListSerializer


class BookingListSerializer(serializers.ModelSerializer):
    script = ScriptListSerializer(read_only=True)
    session = SessionListSerializer(read_only=True)
    
    class Meta:
        model = Booking
        fields = [
            'id', 'booking_no', 'script', 'session', 'player_count',
            'contact_name', 'contact_phone', 'price', 'total_price',
            'paid_amount', 'status', 'payment_method', 'paid_at',
            'created_at'
        ]
        read_only_fields = ['id', 'booking_no', 'paid_amount', 'paid_at', 'created_at']


class BookingDetailSerializer(serializers.ModelSerializer):
    user = UserSerializer(read_only=True)
    script = ScriptListSerializer(read_only=True)
    session = SessionListSerializer(read_only=True)
    
    class Meta:
        model = Booking
        fields = [
            'id', 'booking_no', 'user', 'script', 'session',
            'player_count', 'contact_name', 'contact_phone',
            'price', 'total_price', 'paid_amount', 'status',
            'payment_method', 'paid_at', 'note', 'admin_note',
            'created_at', 'updated_at'
        ]
        read_only_fields = [
            'id', 'booking_no', 'user', 'paid_amount', 'paid_at',
            'created_at', 'updated_at'
        ]


class BookingCreateSerializer(serializers.ModelSerializer):
    class Meta:
        model = Booking
        fields = [
            'session', 'script', 'player_count',
            'contact_name', 'contact_phone', 'note'
        ]
    
    def validate(self, attrs):
        session = attrs.get('session')
        script = attrs.get('script')
        
        if not session and not script:
            raise serializers.ValidationError('必须选择场次或剧本')
        
        if session:
            attrs['script'] = session.script
            attrs['price'] = session.price
        elif script:
            attrs['price'] = script.price
        
        player_count = attrs.get('player_count', 1)
        attrs['total_price'] = attrs['price'] * player_count
        
        return attrs


class BookingUpdateStatusSerializer(serializers.Serializer):
    status = serializers.ChoiceField(choices=Booking.STATUS_CHOICES)
    admin_note = serializers.CharField(required=False, allow_blank=True)


class ConsumptionRecordSerializer(serializers.ModelSerializer):
    booking_no = serializers.CharField(source='booking.booking_no', read_only=True)
    
    class Meta:
        model = ConsumptionRecord
        fields = [
            'id', 'type', 'amount', 'balance_before', 'balance_after',
            'description', 'booking_no', 'created_at'
        ]
        read_only_fields = ['id', 'balance_before', 'balance_after', 'created_at']
