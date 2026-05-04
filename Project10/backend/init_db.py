from sqlalchemy.orm import Session
from app.database import engine, Base, SessionLocal
from app.models import User, Category, Template
from app.utils import get_password_hash

def init_database():
    Base.metadata.create_all(bind=engine)
    
    db = SessionLocal()
    
    try:
        admin_user = db.query(User).filter(User.username == "admin").first()
        if not admin_user:
            admin_user = User(
                username="admin",
                password=get_password_hash("admin123"),
                email="admin@example.com",
                is_admin=True
            )
            db.add(admin_user)
        
        test_user = db.query(User).filter(User.username == "test").first()
        if not test_user:
            test_user = User(
                username="test",
                password=get_password_hash("test123"),
                email="test@example.com",
                is_admin=False
            )
            db.add(test_user)
        
        categories_data = [
            {"name": "新年贺卡", "description": "新年节日祝福贺卡", "icon": "🎉", "sort_order": 1, "is_featured": True},
            {"name": "生日贺卡", "description": "生日祝福贺卡", "icon": "🎂", "sort_order": 2, "is_featured": True},
            {"name": "情人节", "description": "情人节浪漫贺卡", "icon": "💕", "sort_order": 3, "is_featured": True},
            {"name": "圣诞节", "description": "圣诞快乐贺卡", "icon": "🎄", "sort_order": 4, "is_featured": True},
            {"name": "感恩节", "description": "感恩祝福贺卡", "icon": "🦃", "sort_order": 5, "is_featured": False},
            {"name": "母亲节", "description": "母亲节祝福贺卡", "icon": "💐", "sort_order": 6, "is_featured": False},
            {"name": "父亲节", "description": "父亲节祝福贺卡", "icon": "👔", "sort_order": 7, "is_featured": False},
            {"name": "儿童节", "description": "儿童节快乐贺卡", "icon": "🎈", "sort_order": 8, "is_featured": False},
        ]
        
        categories = {}
        for cat_data in categories_data:
            category = db.query(Category).filter(Category.name == cat_data["name"]).first()
            if not category:
                category = Category(**cat_data)
                db.add(category)
                db.flush()
            categories[category.name] = category.id
        
        db.commit()
        
        templates_data = [
            {
                "name": "新年快乐 - 红色喜庆",
                "description": "经典红色新年祝福模板",
                "category_name": "新年贺卡",
                "thumbnail_url": "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=chinese%20new%20year%20greeting%20card%20red%20festive%20lanterns&image_size=square",
                "background_color": "#FF0000",
                "default_text": "新年快乐！\n愿新的一年带给你和家人幸福、健康和繁荣。\n祝万事如意，心想事成！",
                "default_font": "Arial",
                "default_font_size": 28,
                "default_font_color": "#FFFFFF",
                "default_text_align": "center",
                "is_featured": True
            },
            {
                "name": "生日快乐 - 金色庆祝",
                "description": "金色主题生日祝福模板",
                "category_name": "生日贺卡",
                "thumbnail_url": "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=birthday%20greeting%20card%20golden%20celebration%20balloons&image_size=square",
                "background_color": "#FFD700",
                "default_text": "生日快乐！\n愿你的生日充满欢乐和幸福。\n愿你所有的愿望都能实现！",
                "default_font": "Arial",
                "default_font_size": 24,
                "default_font_color": "#8B4513",
                "default_text_align": "center",
                "is_featured": True
            },
            {
                "name": "情人节 - 粉色浪漫",
                "description": "粉色浪漫情人节模板",
                "category_name": "情人节",
                "thumbnail_url": "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=valentines%20day%20greeting%20card%20pink%20romantic%20hearts&image_size=square",
                "background_color": "#FFB6C1",
                "default_text": "亲爱的，\n情人节快乐！\n你是我生命中最美的礼物。\n永远爱你！",
                "default_font": "Arial",
                "default_font_size": 26,
                "default_font_color": "#C71585",
                "default_text_align": "center",
                "is_featured": True
            },
            {
                "name": "圣诞节 - 绿色温馨",
                "description": "绿色温馨圣诞祝福模板",
                "category_name": "圣诞节",
                "thumbnail_url": "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=christmas%20greeting%20card%20green%20cozy%20christmas%20tree%20snow&image_size=square",
                "background_color": "#228B22",
                "default_text": "圣诞快乐！\n愿圣诞的欢乐带给你和家人无尽的幸福。\n祝你和你的家人圣诞快乐，新年幸福！",
                "default_font": "Arial",
                "default_font_size": 24,
                "default_font_color": "#FFFFFF",
                "default_text_align": "center",
                "is_featured": True
            },
            {
                "name": "新年快乐 - 金色祥云",
                "description": "金色祥云新年祝福模板",
                "category_name": "新年贺卡",
                "thumbnail_url": "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=chinese%20new%20year%20greeting%20card%20golden%20auspicious%20clouds%20traditional&image_size=square",
                "background_color": "#FFD700",
                "default_text": "新春快乐！\n金龙献瑞，福运亨通。\n愿新的一年带给你无尽的好运和幸福！",
                "default_font": "Arial",
                "default_font_size": 26,
                "default_font_color": "#8B0000",
                "default_text_align": "center",
                "is_featured": False
            },
            {
                "name": "生日快乐 - 蓝色梦幻",
                "description": "蓝色梦幻生日祝福模板",
                "category_name": "生日贺卡",
                "thumbnail_url": "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=birthday%20greeting%20card%20blue%20dreamy%20sparkles%20elegant&image_size=square",
                "background_color": "#4169E1",
                "default_text": "生日快乐！\n愿你的每一天都如梦幻般美好。\n祝你生日快乐，美梦成真！",
                "default_font": "Arial",
                "default_font_size": 24,
                "default_font_color": "#FFFFFF",
                "default_text_align": "center",
                "is_featured": False
            },
        ]
        
        for temp_data in templates_data:
            category_name = temp_data.pop("category_name")
            category_id = categories.get(category_name)
            if category_id:
                existing = db.query(Template).filter(Template.name == temp_data["name"]).first()
                if not existing:
                    temp_data["category_id"] = category_id
                    template = Template(**temp_data)
                    db.add(template)
        
        db.commit()
        print("数据库初始化完成！")
        print("默认管理员账户: admin / admin123")
        print("测试用户账户: test / test123")
        
    except Exception as e:
        db.rollback()
        print(f"初始化失败: {e}")
        raise
    finally:
        db.close()

if __name__ == "__main__":
    init_database()
