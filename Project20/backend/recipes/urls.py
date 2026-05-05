from django.urls import path, include
from rest_framework.routers import DefaultRouter
from .views import (
    CategoryViewSet, CuisineViewSet, RecipeViewSet,
    IngredientViewSet, StepViewSet, RecipeImageViewSet
)

router = DefaultRouter()
router.register(r'categories', CategoryViewSet, basename='category')
router.register(r'cuisines', CuisineViewSet, basename='cuisine')
router.register(r'recipes', RecipeViewSet, basename='recipe')
router.register(r'ingredients', IngredientViewSet, basename='ingredient')
router.register(r'steps', StepViewSet, basename='step')
router.register(r'recipe-images', RecipeImageViewSet, basename='recipe-image')

urlpatterns = [
    path('', include(router.urls)),
]
