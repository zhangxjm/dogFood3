from django.core.management.base import BaseCommand
from recipes.models import Category, Cuisine


class Command(BaseCommand):
    help = 'Initialize default categories and cuisines'

    def handle(self, *args, **options):
        default_categories = [
            {'name': '家常菜', 'description': '日常家庭烹饪的菜肴', 'sort_order': 1},
            {'name': '川菜', 'description': '四川地区特色菜肴', 'sort_order': 2},
            {'name': '粤菜', 'description': '广东地区特色菜肴', 'sort_order': 3},
            {'name': '湘菜', 'description': '湖南地区特色菜肴', 'sort_order': 4},
            {'name': '鲁菜', 'description': '山东地区特色菜肴', 'sort_order': 5},
            {'name': '苏菜', 'description': '江苏地区特色菜肴', 'sort_order': 6},
            {'name': '浙菜', 'description': '浙江地区特色菜肴', 'sort_order': 7},
            {'name': '闽菜', 'description': '福建地区特色菜肴', 'sort_order': 8},
            {'name': '徽菜', 'description': '安徽地区特色菜肴', 'sort_order': 9},
            {'name': '西餐', 'description': '西方风味菜肴', 'sort_order': 10},
            {'name': '日料', 'description': '日本料理', 'sort_order': 11},
            {'name': '韩料', 'description': '韩国料理', 'sort_order': 12},
            {'name': '甜点', 'description': '甜点和小食', 'sort_order': 13},
            {'name': '饮品', 'description': '各种饮品制作', 'sort_order': 14},
        ]

        created_count = 0
        for cat_data in default_categories:
            category, created = Category.objects.get_or_create(
                name=cat_data['name'],
                defaults=cat_data
            )
            if created:
                created_count += 1

        self.stdout.write(
            self.style.SUCCESS(f'Categories initialized: {created_count} created, {len(default_categories) - created_count} already exists')
        )

        default_cuisines = [
            {'name': '川渝菜', 'description': '四川重庆地区风味', 'region': '西南', 'sort_order': 1},
            {'name': '江南菜', 'description': '长江以南地区风味', 'region': '华东', 'sort_order': 2},
            {'name': '北方菜', 'description': '北方地区风味', 'region': '华北', 'sort_order': 3},
            {'name': '粤菜', 'description': '广东地区风味', 'region': '华南', 'sort_order': 4},
            {'name': '湘菜', 'description': '湖南地区风味', 'region': '华中', 'sort_order': 5},
            {'name': '闽菜', 'description': '福建地区风味', 'region': '东南', 'sort_order': 6},
            {'name': '徽菜', 'description': '安徽地区风味', 'region': '华东', 'sort_order': 7},
        ]

        created_count = 0
        for cuisine_data in default_cuisines:
            cuisine, created = Cuisine.objects.get_or_create(
                name=cuisine_data['name'],
                defaults=cuisine_data
            )
            if created:
                created_count += 1

        self.stdout.write(
            self.style.SUCCESS(f'Cuisines initialized: {created_count} created, {len(default_cuisines) - created_count} already exists')
        )
