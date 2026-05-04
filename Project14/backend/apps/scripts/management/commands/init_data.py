from django.core.management.base import BaseCommand
from django.contrib.auth import get_user_model
from apps.scripts.models import Category, Tag, Script
from apps.rooms.models import Room

User = get_user_model()


class Command(BaseCommand):
    help = '初始化剧本杀系统数据'

    def handle(self, *args, **options):
        self.stdout.write('开始初始化数据...')
        
        self._create_superuser()
        self._create_categories()
        self._create_tags()
        self._create_rooms()
        self._create_scripts()
        
        self.stdout.write(self.style.SUCCESS('数据初始化完成！'))

    def _create_superuser(self):
        if not User.objects.filter(username='admin').exists():
            User.objects.create_superuser(
                username='admin',
                email='admin@scriptkill.com',
                password='admin123456',
                phone='13800138000',
                role='super_admin',
                nickname='超级管理员'
            )
            self.stdout.write(self.style.SUCCESS('创建超级管理员: admin / admin123456'))
        else:
            self.stdout.write(self.style.WARNING('超级管理员已存在'))

    def _create_categories(self):
        categories_data = [
            {'name': '推理本', 'description': '悬疑推理类剧本，需要玩家通过线索破案', 'sort_order': 1},
            {'name': '情感本', 'description': '情感沉浸类剧本，注重剧情体验', 'sort_order': 2},
            {'name': '恐怖本', 'description': '恐怖惊悚类剧本，氛围刺激', 'sort_order': 3},
            {'name': '欢乐本', 'description': '轻松欢乐类剧本，适合朋友聚会', 'sort_order': 4},
            {'name': '机制本', 'description': '包含特殊游戏机制的剧本', 'sort_order': 5},
            {'name': '阵营本', 'description': '分阵营对抗类剧本', 'sort_order': 6},
        ]
        
        for data in categories_data:
            category, created = Category.objects.get_or_create(
                name=data['name'],
                defaults=data
            )
            if created:
                self.stdout.write(self.style.SUCCESS(f'创建分类: {data["name"]}'))

    def _create_tags(self):
        tags_data = [
            {'name': '硬核', 'color': '#409EFF'},
            {'name': '新手', 'color': '#67C23A'},
            {'name': '烧脑', 'color': '#F56C6C'},
            {'name': '沉浸', 'color': '#E6A23C'},
            {'name': '反转', 'color': '#909399'},
            {'name': '演绎', 'color': '#409EFF'},
            {'name': '情感', 'color': '#EC4899'},
            {'name': '恐怖', 'color': '#303133'},
        ]
        
        for data in tags_data:
            tag, created = Tag.objects.get_or_create(
                name=data['name'],
                defaults=data
            )
            if created:
                self.stdout.write(self.style.SUCCESS(f'创建标签: {data["name"]}'))

    def _create_rooms(self):
        rooms_data = [
            {'name': '古风厅', 'description': '中式古风主题包间，适合古风剧本', 'capacity': 8, 'equipment': '古风服饰、道具、音响', 'sort_order': 1},
            {'name': '现代厅', 'description': '现代简约风格包间', 'capacity': 8, 'equipment': '高清电视、音响、白板', 'sort_order': 2},
            {'name': '恐怖厅', 'description': '暗黑恐怖主题包间，配有恐怖音效', 'capacity': 6, 'equipment': '恐怖道具、特殊音效、灯光', 'sort_order': 3},
            {'name': '日式厅', 'description': '日式榻榻米风格包间', 'capacity': 6, 'equipment': '日式服饰、道具', 'sort_order': 4},
            {'name': 'VIP豪华厅', 'description': '豪华包间，配有独立卫生间', 'capacity': 10, 'equipment': '高端设备、独立卫生间、休息区', 'sort_order': 5},
        ]
        
        for data in rooms_data:
            room, created = Room.objects.get_or_create(
                name=data['name'],
                defaults=data
            )
            if created:
                self.stdout.write(self.style.SUCCESS(f'创建包间: {data["name"]}'))

    def _create_scripts(self):
        try:
            category1 = Category.objects.get(name='推理本')
            category2 = Category.objects.get(name='情感本')
            category3 = Category.objects.get(name='恐怖本')
            
            tag1 = Tag.objects.get(name='硬核')
            tag2 = Tag.objects.get(name='新手')
            tag3 = Tag.objects.get(name='烧脑')
            tag4 = Tag.objects.get(name='沉浸')
            
            scripts_data = [
                {
                    'title': '窗边的女人',
                    'description': '根据真实案件改编的经典推理本。每个角色都有不为人知的秘密，玩家需要通过线索推理出真相。',
                    'category': category1,
                    'difficulty': 'medium',
                    'min_players': 6,
                    'max_players': 6,
                    'duration': 240,
                    'price': 128.00,
                    'status': 'active',
                    'is_hot': True,
                    'is_recommended': True,
                    'view_count': 1500,
                    'play_count': 320,
                    'average_rating': 4.8,
                    'review_count': 156,
                    'tags': [tag2, tag4]
                },
                {
                    'title': '年轮',
                    'description': '硬核推理天花板。玩家需要梳理复杂的时间线，揭开轮回的真相。剧情反转不断，令人震撼。',
                    'category': category1,
                    'difficulty': 'hard',
                    'min_players': 5,
                    'max_players': 5,
                    'duration': 300,
                    'price': 158.00,
                    'status': 'active',
                    'is_hot': True,
                    'is_recommended': False,
                    'view_count': 2000,
                    'play_count': 450,
                    'average_rating': 4.9,
                    'review_count': 230,
                    'tags': [tag1, tag3]
                },
                {
                    'title': '古木吟',
                    'description': '爆款情感本。背景设定在汶川地震前夕，玩家将经历一场感人至深的故事。',
                    'category': category2,
                    'difficulty': 'medium',
                    'min_players': 6,
                    'max_players': 6,
                    'duration': 270,
                    'price': 138.00,
                    'status': 'active',
                    'is_hot': False,
                    'is_recommended': True,
                    'view_count': 1800,
                    'play_count': 380,
                    'average_rating': 4.7,
                    'review_count': 198,
                    'tags': [tag4]
                },
                {
                    'title': '一点半',
                    'description': '经典恐怖本。故事围绕一个神秘的都市传说展开，氛围惊悚，适合喜欢刺激的玩家。',
                    'category': category3,
                    'difficulty': 'medium',
                    'min_players': 6,
                    'max_players': 6,
                    'duration': 240,
                    'price': 148.00,
                    'status': 'active',
                    'is_hot': True,
                    'is_recommended': True,
                    'view_count': 1600,
                    'play_count': 290,
                    'average_rating': 4.6,
                    'review_count': 145,
                    'tags': [tag4]
                },
            ]
            
            for data in scripts_data:
                tags = data.pop('tags', [])
                script, created = Script.objects.get_or_create(
                    title=data['title'],
                    defaults=data
                )
                if created:
                    script.tags.set(tags)
                    self.stdout.write(self.style.SUCCESS(f'创建剧本: {data["title"]}'))
                    
        except Exception as e:
            self.stdout.write(self.style.ERROR(f'创建剧本时出错: {e}'))
