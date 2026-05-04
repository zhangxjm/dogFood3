from django.contrib import admin
from .models import Booking, ConsumptionRecord


@admin.register(Booking)
class BookingAdmin(admin.ModelAdmin):
    list_display = [
        'id', 'booking_no', 'user', 'script', 'session',
        'player_count', 'total_price', 'paid_amount', 'status',
        'payment_method', 'created_at'
    ]
    list_filter = ['status', 'payment_method', 'created_at']
    search_fields = ['booking_no', 'contact_name', 'contact_phone', 'user__username']
    ordering = ['-created_at']
    readonly_fields = [
        'booking_no', 'created_at', 'updated_at', 'paid_at'
    ]
    date_hierarchy = 'created_at'
    raw_id_fields = ['user', 'session', 'script']
    actions = ['confirm_bookings', 'cancel_bookings']
    
    def confirm_bookings(self, request, queryset):
        queryset.filter(status='pending').update(status='confirmed')
    confirm_bookings.short_description = '确认选中的预约'
    
    def cancel_bookings(self, request, queryset):
        queryset.exclude(status__in=['completed', 'refunded']).update(status='cancelled')
    cancel_bookings.short_description = '取消选中的预约'


@admin.register(ConsumptionRecord)
class ConsumptionRecordAdmin(admin.ModelAdmin):
    list_display = [
        'id', 'user', 'type', 'amount', 'balance_before',
        'balance_after', 'booking', 'created_at'
    ]
    list_filter = ['type', 'created_at']
    search_fields = ['user__username', 'description']
    ordering = ['-created_at']
    readonly_fields = ['created_at']
    date_hierarchy = 'created_at'
    raw_id_fields = ['user', 'booking']
