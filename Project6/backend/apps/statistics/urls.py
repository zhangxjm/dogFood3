from django.urls import path
from .views import (
    DashboardStatsAPIView,
    StudyTrendAPIView,
    WeakKnowledgePointsAPIView,
    SubjectDetailStatsAPIView,
    TagStatsAPIView,
    ReviewPerformanceAPIView,
)

urlpatterns = [
    path('dashboard/', DashboardStatsAPIView.as_view(), name='dashboard-stats'),
    path('trend/', StudyTrendAPIView.as_view(), name='study-trend'),
    path('weak-points/', WeakKnowledgePointsAPIView.as_view(), name='weak-knowledge-points'),
    path('subject/<int:subject_id>/', SubjectDetailStatsAPIView.as_view(), name='subject-detail-stats'),
    path('tags/', TagStatsAPIView.as_view(), name='tag-stats'),
    path('review-performance/', ReviewPerformanceAPIView.as_view(), name='review-performance'),
]
