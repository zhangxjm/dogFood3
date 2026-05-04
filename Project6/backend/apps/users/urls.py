from django.urls import path
from .views import (
    UserRegisterView,
    UserLoginView,
    UserDetailView,
    UserUpdateView,
    UserPasswordChangeView,
    UserLogoutView,
)

urlpatterns = [
    path('register/', UserRegisterView.as_view(), name='user-register'),
    path('login/', UserLoginView.as_view(), name='user-login'),
    path('profile/', UserDetailView.as_view(), name='user-profile'),
    path('profile/update/', UserUpdateView.as_view(), name='user-update'),
    path('password/change/', UserPasswordChangeView.as_view(), name='password-change'),
    path('logout/', UserLogoutView.as_view(), name='user-logout'),
]
