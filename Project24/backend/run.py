import os
from app import create_app, db
from app.models import User, Property, PropertyImage, PropertyAmenity, Booking, Review, Favorite
from datetime import datetime, date

app = create_app()

@app.shell_context_processor
def make_shell_context():
    return {
        'db': db,
        'User': User,
        'Property': Property,
        'PropertyImage': PropertyImage,
        'PropertyAmenity': PropertyAmenity,
        'Booking': Booking,
        'Review': Review,
        'Favorite': Favorite
    }

@app.cli.command()
def initdb():
    db.drop_all()
    db.create_all()
    
    host = User(
        username='host',
        email='host@example.com',
        role='host',
        phone='13800138001'
    )
    host.set_password('123456')
    
    guest = User(
        username='guest',
        email='guest@example.com',
        role='guest',
        phone='13800138002'
    )
    guest.set_password('123456')
    
    admin = User(
        username='admin',
        email='admin@example.com',
        role='admin',
        phone='13800138003'
    )
    admin.set_password('123456')
    
    db.session.add_all([host, guest, admin])
    db.session.flush()
    
    properties_data = [
        {
            'title': '现代简约市中心公寓',
            'description': '位于市中心的现代化公寓，交通便利，周边设施齐全。步行5分钟可达地铁站，周边有大型购物中心、餐厅和便利店。',
            'location': '市中心商业区',
            'city': '北京',
            'address': '北京市朝阳区建国路88号',
            'property_type': '公寓',
            'rooms': 2,
            'bathrooms': 1,
            'max_guests': 4,
            'price_per_night': 399,
            'cleaning_fee': 50,
            'is_featured': True,
            'amenities': ['WiFi', '空调', '洗衣机', '厨房', '电梯', '停车位']
        },
        {
            'title': '温馨海景别墅',
            'description': '面朝大海的独栋别墅，拥有私人花园和泳池。清晨可欣赏日出，傍晚可在露台享用海鲜烧烤。',
            'location': '海滨度假区',
            'city': '三亚',
            'address': '三亚市海棠湾海景路168号',
            'property_type': '别墅',
            'rooms': 4,
            'bathrooms': 3,
            'max_guests': 8,
            'price_per_night': 1599,
            'cleaning_fee': 200,
            'is_featured': True,
            'amenities': ['WiFi', '空调', '泳池', '花园', '厨房', '停车位', '烧烤设施']
        },
        {
            'title': '日式禅意民宿',
            'description': '传统日式风格民宿，榻榻米房间，设有庭院和茶室。体验宁静的东方生活方式。',
            'location': '西湖景区',
            'city': '杭州',
            'address': '杭州市西湖区龙井路58号',
            'property_type': '民宿',
            'rooms': 3,
            'bathrooms': 2,
            'max_guests': 6,
            'price_per_night': 688,
            'cleaning_fee': 100,
            'is_featured': False,
            'amenities': ['WiFi', '茶室', '庭院', '和服体验', '早餐服务']
        },
        {
            'title': 'loft创意空间',
            'description': '工业风loft公寓，挑高4.5米，开放式设计。适合年轻情侣和创意工作者。',
            'location': '艺术区',
            'city': '上海',
            'address': '上海市静安区莫干山路79号',
            'property_type': '公寓',
            'rooms': 1,
            'bathrooms': 1,
            'max_guests': 2,
            'price_per_night': 458,
            'cleaning_fee': 60,
            'is_featured': False,
            'amenities': ['WiFi', '空调', '开放式厨房', '投影设备', '工作区']
        },
        {
            'title': '山景度假小屋',
            'description': '位于半山腰的独立小屋，可俯瞰整个山谷。星空下的篝火，回归自然的完美选择。',
            'location': '玉龙雪山景区',
            'city': '丽江',
            'address': '丽江市玉龙县雪山路22号',
            'property_type': '小屋',
            'rooms': 2,
            'bathrooms': 1,
            'max_guests': 4,
            'price_per_night': 588,
            'cleaning_fee': 80,
            'is_featured': True,
            'amenities': ['WiFi', '壁炉', '观景台', '篝火区', '户外座椅']
        }
    ]
    
    for prop_data in properties_data:
        amenities = prop_data.pop('amenities')
        property = Property(host_id=host.id, **prop_data)
        db.session.add(property)
        db.session.flush()
        
        for amenity in amenities:
            prop_amenity = PropertyAmenity(property_id=property.id, amenity=amenity)
            db.session.add(prop_amenity)
    
    db.session.commit()
    print('数据库初始化完成！')
    print('测试账号:')
    print('  房东: host / 123456')
    print('  房客: guest / 123456')
    print('  管理员: admin / 123456')

if __name__ == '__main__':
    port = int(os.environ.get('FLASK_PORT', 5001))
    debug = os.environ.get('FLASK_DEBUG', 'true').lower() == 'true'
    app.run(host='0.0.0.0', port=port, debug=debug)
