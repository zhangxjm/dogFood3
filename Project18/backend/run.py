import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from app import create_app, db
from app.models import User, Category, Product

app = create_app('development')

with app.app_context():
    db.create_all()
    
    admin = User.query.filter_by(username='admin').first()
    if not admin:
        admin = User(
            username='admin',
            nickname='管理员',
            is_admin=True
        )
        admin.set_password('admin123')
        db.session.add(admin)
        db.session.commit()
        print('默认管理员账号已创建: admin / admin123')
    
    default_categories = [
        {'name': '手机', 'name_en': 'phone', 'icon': '📱', 'sort_order': 1},
        {'name': '电脑', 'name_en': 'computer', 'icon': '💻', 'sort_order': 2},
        {'name': '平板', 'name_en': 'tablet', 'icon': '📋', 'sort_order': 3},
        {'name': '耳机', 'name_en': 'headphone', 'icon': '🎧', 'sort_order': 4},
        {'name': '相机', 'name_en': 'camera', 'icon': '📷', 'sort_order': 5},
        {'name': '智能手表', 'name_en': 'watch', 'icon': '⌚', 'sort_order': 6},
        {'name': '游戏设备', 'name_en': 'game', 'icon': '🎮', 'sort_order': 7},
        {'name': '其他数码', 'name_en': 'other', 'icon': '🔌', 'sort_order': 8},
    ]
    
    for cat_data in default_categories:
        cat = Category.query.filter_by(name=cat_data['name']).first()
        if not cat:
            new_cat = Category(**cat_data)
            db.session.add(new_cat)
    
    phone_subcategories = [
        {'name': 'iPhone', 'name_en': 'iphone', 'parent_name': '手机', 'sort_order': 1},
        {'name': '华为', 'name_en': 'huawei', 'parent_name': '手机', 'sort_order': 2},
        {'name': '小米', 'name_en': 'xiaomi', 'parent_name': '手机', 'sort_order': 3},
        {'name': 'OPPO', 'name_en': 'oppo', 'parent_name': '手机', 'sort_order': 4},
        {'name': 'vivo', 'name_en': 'vivo', 'parent_name': '手机', 'sort_order': 5},
        {'name': '三星', 'name_en': 'samsung', 'parent_name': '手机', 'sort_order': 6},
        {'name': '其他手机', 'name_en': 'phone_other', 'parent_name': '手机', 'sort_order': 7},
    ]
    
    for sub_data in phone_subcategories:
        parent = Category.query.filter_by(name=sub_data['parent_name']).first()
        if parent:
            sub_cat = Category.query.filter_by(name=sub_data['name']).first()
            if not sub_cat:
                new_sub = Category(
                    name=sub_data['name'],
                    name_en=sub_data['name_en'],
                    parent_id=parent.id,
                    sort_order=sub_data['sort_order']
                )
                db.session.add(new_sub)
    
    computer_subcategories = [
        {'name': 'MacBook', 'name_en': 'macbook', 'parent_name': '电脑', 'sort_order': 1},
        {'name': '游戏本', 'name_en': 'gaming', 'parent_name': '电脑', 'sort_order': 2},
        {'name': '轻薄本', 'name_en': 'ultrabook', 'parent_name': '电脑', 'sort_order': 3},
        {'name': '台式机', 'name_en': 'desktop', 'parent_name': '电脑', 'sort_order': 4},
        {'name': '其他电脑', 'name_en': 'computer_other', 'parent_name': '电脑', 'sort_order': 5},
    ]
    
    for sub_data in computer_subcategories:
        parent = Category.query.filter_by(name=sub_data['parent_name']).first()
        if parent:
            sub_cat = Category.query.filter_by(name=sub_data['name']).first()
            if not sub_cat:
                new_sub = Category(
                    name=sub_data['name'],
                    name_en=sub_data['name_en'],
                    parent_id=parent.id,
                    sort_order=sub_data['sort_order']
                )
                db.session.add(new_sub)
    
    db.session.commit()
    print('默认分类已初始化')

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
