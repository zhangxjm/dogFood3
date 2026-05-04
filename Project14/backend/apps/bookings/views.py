from django.db import transaction
from django.utils import timezone
from rest_framework import viewsets, permissions, status, filters
from rest_framework.decorators import action
from rest_framework.response import Response
from django_filters.rest_framework import DjangoFilterBackend

from .models import Booking, ConsumptionRecord
from .serializers import (
    BookingListSerializer,
    BookingDetailSerializer,
    BookingCreateSerializer,
    BookingUpdateStatusSerializer,
    ConsumptionRecordSerializer,
)


class IsAdminOrOwner(permissions.BasePermission):
    def has_permission(self, request, view):
        return request.user.is_authenticated
    
    def has_object_permission(self, request, view, obj):
        if request.user.role in ['admin', 'super_admin']:
            return True
        return obj.user == request.user


class BookingViewSet(viewsets.ModelViewSet):
    queryset = Booking.objects.all()
    permission_classes = [IsAdminOrOwner]
    filter_backends = [DjangoFilterBackend, filters.SearchFilter, filters.OrderingFilter]
    filterset_fields = ['status', 'payment_method']
    search_fields = ['booking_no', 'contact_name', 'contact_phone']
    ordering_fields = ['created_at', 'total_price']

    def get_queryset(self):
        user = self.request.user
        if user.role in ['admin', 'super_admin']:
            return Booking.objects.all()
        return Booking.objects.filter(user=user)

    def get_serializer_class(self):
        if self.action == 'list':
            return BookingListSerializer
        elif self.action == 'create':
            return BookingCreateSerializer
        elif self.action in ['update_status', 'confirm', 'cancel']:
            return BookingUpdateStatusSerializer
        return BookingDetailSerializer

    def perform_create(self, serializer):
        user = self.request.user
        contact_name = serializer.validated_data.get('contact_name') or user.nickname or user.username
        contact_phone = serializer.validated_data.get('contact_phone') or user.phone or ''
        
        serializer.save(
            user=user,
            contact_name=contact_name,
            contact_phone=contact_phone
        )

    @action(detail=True, methods=['post'])
    def confirm(self, request, pk=None):
        booking = self.get_object()
        if booking.status != 'pending':
            return Response(
                {'error': '只有待确认状态的预约可以确认'},
                status=status.HTTP_400_BAD_REQUEST
            )
        booking.status = 'confirmed'
        booking.save()
        return Response(BookingDetailSerializer(booking).data)

    @action(detail=True, methods=['post'])
    def cancel(self, request, pk=None):
        booking = self.get_object()
        if booking.status in ['completed', 'refunded']:
            return Response(
                {'error': '该状态的预约无法取消'},
                status=status.HTTP_400_BAD_REQUEST
            )
        booking.status = 'cancelled'
        booking.save()
        return Response(BookingDetailSerializer(booking).data)

    @action(detail=True, methods=['post'])
    def pay(self, request, pk=None):
        booking = self.get_object()
        user = request.user
        
        if booking.status != 'confirmed':
            return Response(
                {'error': '只有已确认状态的预约可以支付'},
                status=status.HTTP_400_BAD_REQUEST
            )
        
        if booking.paid_amount >= booking.total_price:
            return Response(
                {'error': '该预约已支付完成'},
                status=status.HTTP_400_BAD_REQUEST
            )
        
        amount = booking.total_price - booking.paid_amount
        
        if user.balance < amount:
            return Response(
                {'error': '余额不足'},
                status=status.HTTP_400_BAD_REQUEST
            )
        
        with transaction.atomic():
            balance_before = user.balance
            user.balance -= amount
            user.save()
            
            booking.paid_amount += amount
            booking.status = 'paid'
            booking.payment_method = 'balance'
            booking.paid_at = timezone.now()
            booking.save()
            
            ConsumptionRecord.objects.create(
                user=user,
                booking=booking,
                type='booking',
                amount=-amount,
                balance_before=balance_before,
                balance_after=user.balance,
                description=f'预约支付：{booking.booking_no}'
            )
        
        return Response(BookingDetailSerializer(booking).data)

    @action(detail=False, methods=['get'])
    def my_bookings(self, request):
        bookings = self.get_queryset().filter(user=request.user)
        serializer = BookingListSerializer(bookings, many=True)
        return Response(serializer.data)

    @action(detail=False, methods=['get'])
    def consumption_records(self, request):
        user = request.user
        records = ConsumptionRecord.objects.filter(user=user).order_by('-created_at')
        serializer = ConsumptionRecordSerializer(records, many=True)
        return Response(serializer.data)

    @action(detail=True, methods=['post'], permission_classes=[permissions.IsAdminUser])
    def update_status(self, request, pk=None):
        booking = self.get_object()
        serializer = BookingUpdateStatusSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        
        booking.status = serializer.validated_data['status']
        if 'admin_note' in serializer.validated_data:
            booking.admin_note = serializer.validated_data['admin_note']
        booking.save()
        
        return Response(BookingDetailSerializer(booking).data)
