from django.urls import path
from .views import (
    SubjectListAPIView,
    KnowledgePointListAPIView,
    TagListCreateAPIView,
    TagUpdateDestroyAPIView,
    ErrorBookListCreateAPIView,
    ErrorBookRetrieveUpdateDestroyAPIView,
    ErrorBookFavoriteToggleAPIView,
    ErrorBookBatchDeleteAPIView,
    ErrorReviewCreateAPIView,
    ErrorReviewListAPIView,
)

urlpatterns = [
    path('subjects/', SubjectListAPIView.as_view(), name='subject-list'),
    path('knowledge-points/', KnowledgePointListAPIView.as_view(), name='knowledge-point-list'),
    path('tags/', TagListCreateAPIView.as_view(), name='tag-list-create'),
    path('tags/<int:pk>/', TagUpdateDestroyAPIView.as_view(), name='tag-detail'),
    path('error-books/', ErrorBookListCreateAPIView.as_view(), name='error-book-list-create'),
    path('error-books/<int:pk>/', ErrorBookRetrieveUpdateDestroyAPIView.as_view(), name='error-book-detail'),
    path('error-books/<int:pk>/favorite/', ErrorBookFavoriteToggleAPIView.as_view(), name='error-book-favorite'),
    path('error-books/batch-delete/', ErrorBookBatchDeleteAPIView.as_view(), name='error-book-batch-delete'),
    path('error-books/<int:error_book_id>/review/', ErrorReviewCreateAPIView.as_view(), name='error-review-create'),
    path('error-books/<int:error_book_id>/reviews/', ErrorReviewListAPIView.as_view(), name='error-review-list'),
]
