from rest_framework import serializers
from django.conf import settings
from .models import (
    Category, Cuisine, Recipe, Ingredient, Step, RecipeImage
)

User = settings.AUTH_USER_MODEL


class CategorySerializer(serializers.ModelSerializer):
    class Meta:
        model = Category
        fields = ['id', 'name', 'description', 'icon', 'sort_order', 'is_active', 'created_at']
        read_only_fields = ['id', 'created_at']


class CuisineSerializer(serializers.ModelSerializer):
    class Meta:
        model = Cuisine
        fields = ['id', 'name', 'description', 'icon', 'region', 'sort_order', 'is_active', 'created_at']
        read_only_fields = ['id', 'created_at']


class IngredientSerializer(serializers.ModelSerializer):
    class Meta:
        model = Ingredient
        fields = ['id', 'name', 'quantity', 'unit', 'sort_order']


class StepSerializer(serializers.ModelSerializer):
    class Meta:
        model = Step
        fields = ['id', 'step_number', 'description', 'image', 'duration']


class RecipeImageSerializer(serializers.ModelSerializer):
    class Meta:
        model = RecipeImage
        fields = ['id', 'image', 'caption', 'sort_order', 'created_at']
        read_only_fields = ['id', 'created_at']


class RecipeListSerializer(serializers.ModelSerializer):
    category_name = serializers.CharField(source='category.name', read_only=True)
    cuisine_name = serializers.CharField(source='cuisine.name', read_only=True)
    author_name = serializers.CharField(source='author.username', read_only=True)
    author_avatar = serializers.ImageField(source='author.avatar', read_only=True)

    class Meta:
        model = Recipe
        fields = [
            'id', 'title', 'description', 'cover_image', 'author', 'author_name', 'author_avatar',
            'category', 'category_name', 'cuisine', 'cuisine_name',
            'difficulty', 'cook_time', 'servings',
            'is_hot', 'is_recommended',
            'view_count', 'like_count', 'favorite_count', 'comment_count',
            'status', 'created_at', 'updated_at'
        ]
        read_only_fields = [
            'id', 'author', 'view_count', 'like_count', 'favorite_count', 'comment_count',
            'created_at', 'updated_at'
        ]


class RecipeDetailSerializer(serializers.ModelSerializer):
    category_name = serializers.CharField(source='category.name', read_only=True)
    cuisine_name = serializers.CharField(source='cuisine.name', read_only=True)
    author_name = serializers.CharField(source='author.username', read_only=True)
    author_avatar = serializers.ImageField(source='author.avatar', read_only=True)
    ingredients = IngredientSerializer(many=True, read_only=True)
    steps = StepSerializer(many=True, read_only=True)
    images = RecipeImageSerializer(many=True, read_only=True)

    class Meta:
        model = Recipe
        fields = [
            'id', 'title', 'description', 'cover_image', 'author', 'author_name', 'author_avatar',
            'category', 'category_name', 'cuisine', 'cuisine_name',
            'difficulty', 'cook_time', 'servings',
            'is_hot', 'is_recommended',
            'view_count', 'like_count', 'favorite_count', 'comment_count',
            'status', 'review_comment',
            'ingredients', 'steps', 'images',
            'created_at', 'updated_at'
        ]
        read_only_fields = [
            'id', 'author', 'view_count', 'like_count', 'favorite_count', 'comment_count',
            'status', 'review_comment', 'created_at', 'updated_at'
        ]


class RecipeCreateSerializer(serializers.ModelSerializer):
    ingredients = IngredientSerializer(many=True, required=False)
    steps = StepSerializer(many=True, required=False)
    images = RecipeImageSerializer(many=True, required=False)

    class Meta:
        model = Recipe
        fields = [
            'title', 'description', 'cover_image',
            'category', 'cuisine',
            'difficulty', 'cook_time', 'servings',
            'status', 'ingredients', 'steps', 'images'
        ]

    def create(self, validated_data):
        ingredients_data = validated_data.pop('ingredients', [])
        steps_data = validated_data.pop('steps', [])
        images_data = validated_data.pop('images', [])
        
        validated_data['author'] = self.context['request'].user
        recipe = Recipe.objects.create(**validated_data)

        for ingredient_data in ingredients_data:
            Ingredient.objects.create(recipe=recipe, **ingredient_data)

        for step_data in steps_data:
            Step.objects.create(recipe=recipe, **step_data)

        for image_data in images_data:
            RecipeImage.objects.create(recipe=recipe, **image_data)

        return recipe

    def update(self, instance, validated_data):
        ingredients_data = validated_data.pop('ingredients', None)
        steps_data = validated_data.pop('steps', None)
        images_data = validated_data.pop('images', None)

        for attr, value in validated_data.items():
            setattr(instance, attr, value)
        instance.save()

        if ingredients_data is not None:
            instance.ingredients.all().delete()
            for ingredient_data in ingredients_data:
                Ingredient.objects.create(recipe=instance, **ingredient_data)

        if steps_data is not None:
            instance.steps.all().delete()
            for step_data in steps_data:
                Step.objects.create(recipe=instance, **step_data)

        if images_data is not None:
            instance.images.all().delete()
            for image_data in images_data:
                RecipeImage.objects.create(recipe=instance, **image_data)

        return instance
