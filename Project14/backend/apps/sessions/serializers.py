from rest_framework import serializers
from .models import Session, SessionPlayer
from apps.scripts.serializers import ScriptListSerializer
from apps.rooms.serializers import RoomListSerializer
from apps.users.serializers import UserSerializer


class SessionPlayerSerializer(serializers.ModelSerializer):
    user = UserSerializer(read_only=True)
    
    class Meta:
        model = SessionPlayer
        fields = ['id', 'user', 'role', 'player_count', 'joined_at']
        read_only_fields = ['id', 'joined_at']


class SessionListSerializer(serializers.ModelSerializer):
    script = ScriptListSerializer(read_only=True)
    room = RoomListSerializer(read_only=True)
    is_full = serializers.BooleanField(read_only=True)
    available_slots = serializers.IntegerField(read_only=True)
    
    class Meta:
        model = Session
        fields = [
            'id', 'script', 'room', 'start_time', 'end_time',
            'current_players', 'min_players', 'max_players',
            'price', 'status', 'is_carpool', 'is_full', 'available_slots',
            'created_at'
        ]
        read_only_fields = ['id', 'current_players', 'created_at']


class SessionDetailSerializer(serializers.ModelSerializer):
    script = ScriptListSerializer(read_only=True)
    room = RoomListSerializer(read_only=True)
    host = UserSerializer(read_only=True)
    players = SessionPlayerSerializer(many=True, read_only=True)
    is_full = serializers.BooleanField(read_only=True)
    available_slots = serializers.IntegerField(read_only=True)
    
    class Meta:
        model = Session
        fields = [
            'id', 'script', 'room', 'host', 'start_time', 'end_time',
            'current_players', 'min_players', 'max_players',
            'price', 'total_price', 'status', 'is_carpool', 'note',
            'is_full', 'available_slots', 'players',
            'created_at', 'updated_at'
        ]
        read_only_fields = ['id', 'current_players', 'total_price', 'created_at', 'updated_at']


class SessionCreateUpdateSerializer(serializers.ModelSerializer):
    class Meta:
        model = Session
        fields = [
            'script', 'room', 'host', 'start_time', 'end_time',
            'min_players', 'max_players', 'price', 'status',
            'is_carpool', 'note'
        ]


class SessionJoinSerializer(serializers.Serializer):
    player_count = serializers.IntegerField(min_value=1, max_value=10, default=1)
