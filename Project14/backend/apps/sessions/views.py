from django.db import transaction
from django.utils import timezone
from rest_framework import viewsets, permissions, status, filters
from rest_framework.decorators import action
from rest_framework.response import Response
from django_filters.rest_framework import DjangoFilterBackend

from .models import Session, SessionPlayer
from .serializers import (
    SessionListSerializer,
    SessionDetailSerializer,
    SessionCreateUpdateSerializer,
    SessionPlayerSerializer,
    SessionJoinSerializer,
)


class IsAdminOrReadOnly(permissions.BasePermission):
    def has_permission(self, request, view):
        if request.method in permissions.SAFE_METHODS:
            return True
        return request.user.is_authenticated and request.user.role in ['admin', 'super_admin']


class SessionViewSet(viewsets.ModelViewSet):
    queryset = Session.objects.all()
    permission_classes = [permissions.IsAuthenticated]
    filter_backends = [DjangoFilterBackend, filters.SearchFilter, filters.OrderingFilter]
    filterset_fields = ['script', 'room', 'status', 'is_carpool']
    search_fields = ['script__title', 'note']
    ordering_fields = ['start_time', 'price', 'created_at']

    def get_permissions(self):
        if self.action in ['list', 'retrieve', 'available']:
            return [permissions.AllowAny()]
        if self.action in ['join', 'leave', 'my_sessions']:
            return [permissions.IsAuthenticated()]
        return [IsAdminOrReadOnly()]

    def get_queryset(self):
        user = self.request.user
        if self.action == 'my_sessions':
            return Session.objects.filter(players__user=user).distinct()
        if user.is_authenticated and user.role in ['admin', 'super_admin']:
            return Session.objects.all()
        return Session.objects.filter(status='pending')

    def get_serializer_class(self):
        if self.action == 'list':
            return SessionListSerializer
        elif self.action in ['create', 'update', 'partial_update']:
            return SessionCreateUpdateSerializer
        return SessionDetailSerializer

    @action(detail=False, methods=['get'])
    def available(self, request):
        now = timezone.now()
        sessions = Session.objects.filter(
            status='pending',
            start_time__gt=now
        ).order_by('start_time')
        serializer = SessionListSerializer(sessions, many=True)
        return Response(serializer.data)

    @action(detail=False, methods=['get'])
    def my_sessions(self, request):
        sessions = self.get_queryset()
        serializer = SessionListSerializer(sessions, many=True)
        return Response(serializer.data)

    @action(detail=True, methods=['post'])
    def join(self, request, pk=None):
        session = self.get_object()
        serializer = SessionJoinSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        player_count = serializer.validated_data.get('player_count', 1)
        
        if not session.can_join(player_count):
            return Response(
                {'error': '该场次已满或状态不可用'},
                status=status.HTTP_400_BAD_REQUEST
            )
        
        if SessionPlayer.objects.filter(session=session, user=request.user).exists():
            return Response(
                {'error': '您已加入该场次'},
                status=status.HTTP_400_BAD_REQUEST
            )
        
        with transaction.atomic():
            is_leader = session.players.count() == 0
            SessionPlayer.objects.create(
                session=session,
                user=request.user,
                role='leader' if is_leader else 'member',
                player_count=player_count
            )
            session.current_players += player_count
            session.total_price = session.price * session.current_players
            session.save()
        
        return Response(SessionDetailSerializer(session).data)

    @action(detail=True, methods=['post'])
    def leave(self, request, pk=None):
        session = self.get_object()
        
        try:
            player = SessionPlayer.objects.get(session=session, user=request.user)
        except SessionPlayer.DoesNotExist:
            return Response(
                {'error': '您未加入该场次'},
                status=status.HTTP_400_BAD_REQUEST
            )
        
        if session.status != 'pending':
            return Response(
                {'error': '该场次已开始或已结束，无法退出'},
                status=status.HTTP_400_BAD_REQUEST
            )
        
        with transaction.atomic():
            player_count = player.player_count
            player.delete()
            session.current_players -= player_count
            session.total_price = session.price * session.current_players
            session.save()
        
        return Response(SessionDetailSerializer(session).data)

    @action(detail=True, methods=['get'])
    def players(self, request, pk=None):
        session = self.get_object()
        players = session.players.all()
        serializer = SessionPlayerSerializer(players, many=True)
        return Response(serializer.data)
