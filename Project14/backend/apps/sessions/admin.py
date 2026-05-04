from django.contrib import admin
from .models import Session, SessionPlayer


class SessionPlayerInline(admin.TabularInline):
    model = SessionPlayer
    extra = 0
    readonly_fields = ['joined_at']


@admin.register(Session)
class SessionAdmin(admin.ModelAdmin):
    list_display = [
        'id', 'script', 'room', 'host', 'start_time',
        'current_players', 'max_players', 'price', 'status',
        'is_carpool', 'created_at'
    ]
    list_filter = ['status', 'is_carpool', 'start_time', 'created_at']
    search_fields = ['script__title', 'note']
    ordering = ['-start_time']
    readonly_fields = ['current_players', 'total_price', 'created_at', 'updated_at']
    inlines = [SessionPlayerInline]
    date_hierarchy = 'start_time'
    raw_id_fields = ['script', 'room', 'host']


@admin.register(SessionPlayer)
class SessionPlayerAdmin(admin.ModelAdmin):
    list_display = ['id', 'session', 'user', 'role', 'player_count', 'joined_at']
    list_filter = ['role', 'joined_at']
    search_fields = ['user__username', 'session__script__title']
    ordering = ['-joined_at']
    readonly_fields = ['joined_at']
    raw_id_fields = ['session', 'user']
