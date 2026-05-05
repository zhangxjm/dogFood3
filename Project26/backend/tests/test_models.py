import pytest
from datetime import datetime, date
from models import User, Campsite, Equipment, Session, Order, OrderItem, Review

class TestUserModel:
    def test_user_creation(self, app):
        with app.app_context():
            user = User(
                username='testuser',
                email='test@example.com',
                role='user'
            )
            user.set_password('testpassword')
            
            assert user.username == 'testuser'
            assert user.email == 'test@example.com'
            assert user.role == 'user'
            assert user.check_password('testpassword') == True
            assert user.check_password('wrongpassword') == False
    
    def test_user_to_dict(self, app):
        with app.app_context():
            user = User(
                username='testuser',
                email='test@example.com',
                role='user',
                phone='1234567890'
            )
            user.set_password('testpassword')
            
            data = user.to_dict()
            assert data['username'] == 'testuser'
            assert data['email'] == 'test@example.com'
            assert data['role'] == 'user'
            assert data['phone'] == '1234567890'
            assert 'password_hash' not in data

class TestCampsiteModel:
    def test_campsite_creation(self, app):
        with app.app_context():
            campsite = Campsite(
                name='测试营地',
                description='这是一个测试营地',
                location='测试地址',
                price_per_session=100.0,
                capacity=20,
                amenities=['wifi', 'water'],
                status='available',
                rating=4.5,
                review_count=10
            )
            
            assert campsite.name == '测试营地'
            assert campsite.price_per_session == 100.0
            assert campsite.capacity == 20
            assert campsite.status == 'available'
    
    def test_campsite_to_dict(self, app):
        with app.app_context():
            campsite = Campsite(
                name='测试营地',
                description='描述',
                location='地址',
                price_per_session=100.0,
                capacity=20
            )
            
            data = campsite.to_dict()
            assert data['name'] == '测试营地'
            assert data['location'] == '地址'
            assert data['price_per_session'] == 100.0

class TestEquipmentModel:
    def test_equipment_creation(self, app):
        with app.app_context():
            equipment = Equipment(
                name='帐篷',
                description='四人帐篷',
                category='帐篷',
                price_per_day=50.0,
                stock=10,
                available_quantity=10,
                status='available'
            )
            
            assert equipment.name == '帐篷'
            assert equipment.category == '帐篷'
            assert equipment.price_per_day == 50.0
            assert equipment.available_quantity == 10
    
    def test_equipment_to_dict(self, app):
        with app.app_context():
            equipment = Equipment(
                name='睡袋',
                category='睡袋',
                price_per_day=30.0,
                stock=20,
                available_quantity=20
            )
            
            data = equipment.to_dict()
            assert data['name'] == '睡袋'
            assert data['category'] == '睡袋'
            assert data['price_per_day'] == 30.0

class TestSessionModel:
    def test_session_creation(self, app):
        with app.app_context():
            campsite = Campsite(
                name='测试营地',
                description='描述',
                location='地址',
                price_per_session=100.0,
                capacity=20
            )
            
            session = Session(
                campsite_id=1,
                date=date(2025, 5, 15),
                time_slot='上午 09:00-12:00',
                available_slots=10,
                price=100.0,
                status='available'
            )
            
            assert session.time_slot == '上午 09:00-12:00'
            assert session.available_slots == 10
            assert session.price == 100.0

class TestOrderModel:
    def test_order_creation(self, app):
        with app.app_context():
            user = User(
                username='testuser',
                email='test@example.com',
                role='user'
            )
            user.set_password('test123')
            
            order = Order(
                order_no='ORD202505050001',
                user_id=1,
                total_amount=200.0,
                status='pending',
                contact_name='测试用户',
                contact_phone='1234567890'
            )
            
            assert order.order_no == 'ORD202505050001'
            assert order.total_amount == 200.0
            assert order.status == 'pending'
            assert order.contact_name == '测试用户'

class TestReviewModel:
    def test_review_creation(self, app):
        with app.app_context():
            review = Review(
                user_id=1,
                campsite_id=1,
                rating=5,
                content='非常棒的营地体验！',
                images=['image1.jpg'],
                status='active'
            )
            
            assert review.rating == 5
            assert review.content == '非常棒的营地体验！'
            assert review.status == 'active'
