import pytest
from extensions import db
from models import Equipment, User

class TestEquipmentGet:
    def test_get_equipment_list(self, app, client):
        with app.app_context():
            for i in range(3):
                equipment = Equipment(
                    name=f'装备{i+1}',
                    description=f'描述{i+1}',
                    category=f'分类{i+1}',
                    price_per_day=50.0 + i * 20,
                    stock=10 + i * 5,
                    available_quantity=10 + i * 5
                )
                db.session.add(equipment)
            db.session.commit()
        
        response = client.get('/api/equipment')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert len(data['data']['items']) == 3
    
    def test_get_equipment_by_category(self, app, client):
        with app.app_context():
            equip1 = Equipment(
                name='帐篷1',
                description='四人帐篷',
                category='帐篷',
                price_per_day=100.0,
                stock=5,
                available_quantity=5
            )
            equip2 = Equipment(
                name='睡袋1',
                description='保暖睡袋',
                category='睡袋',
                price_per_day=30.0,
                stock=10,
                available_quantity=10
            )
            equip3 = Equipment(
                name='帐篷2',
                description='双人帐篷',
                category='帐篷',
                price_per_day=80.0,
                stock=8,
                available_quantity=8
            )
            db.session.add(equip1)
            db.session.add(equip2)
            db.session.add(equip3)
            db.session.commit()
        
        response = client.get('/api/equipment?category=帐篷')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert len(data['data']['items']) == 2
        for item in data['data']['items']:
            assert item['category'] == '帐篷'
    
    def test_get_equipment_categories(self, app, client):
        with app.app_context():
            equip1 = Equipment(
                name='帐篷',
                description='四人帐篷',
                category='帐篷',
                price_per_day=100.0,
                stock=5,
                available_quantity=5
            )
            equip2 = Equipment(
                name='睡袋',
                description='保暖睡袋',
                category='睡袋',
                price_per_day=30.0,
                stock=10,
                available_quantity=10
            )
            db.session.add(equip1)
            db.session.add(equip2)
            db.session.commit()
        
        response = client.get('/api/equipment/categories')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert '帐篷' in data['data']
        assert '睡袋' in data['data']

class TestEquipmentAdmin:
    def test_create_equipment_as_admin(self, app, client):
        with app.app_context():
            admin = User(
                username='testadmin',
                email='admin@example.com',
                role='admin'
            )
            admin.set_password('adminpassword')
            db.session.add(admin)
            db.session.commit()
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testadmin',
            'password': 'adminpassword'
        })
        token = login_response.get_json()['data']['token']
        headers = {'Authorization': f'Bearer {token}'}
        
        response = client.post('/api/equipment', headers=headers, json={
            'name': '新帐篷',
            'description': '新帐篷描述',
            'category': '帐篷',
            'price_per_day': 80.0,
            'stock': 20,
            'available_quantity': 20,
            'status': 'available'
        })
        
        assert response.status_code == 201
        data = response.get_json()
        assert data['success'] == True
        assert data['data']['name'] == '新帐篷'
    
    def test_create_equipment_as_regular_user(self, app, client):
        with app.app_context():
            user = User(
                username='testuser',
                email='test@example.com',
                role='user'
            )
            user.set_password('testpassword')
            db.session.add(user)
            db.session.commit()
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['data']['token']
        headers = {'Authorization': f'Bearer {token}'}
        
        response = client.post('/api/equipment', headers=headers, json={
            'name': '新帐篷',
            'category': '帐篷',
            'price_per_day': 80.0,
            'stock': 20,
            'available_quantity': 20
        })
        
        assert response.status_code == 403
        data = response.get_json()
        assert data['success'] == False
    
    def test_update_equipment(self, app, client):
        with app.app_context():
            admin = User(
                username='testadmin',
                email='admin@example.com',
                role='admin'
            )
            admin.set_password('adminpassword')
            db.session.add(admin)
            
            equipment = Equipment(
                name='旧帐篷',
                description='旧描述',
                category='帐篷',
                price_per_day=50.0,
                stock=10,
                available_quantity=10
            )
            db.session.add(equipment)
            db.session.commit()
            equipment_id = equipment.id
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testadmin',
            'password': 'adminpassword'
        })
        token = login_response.get_json()['data']['token']
        headers = {'Authorization': f'Bearer {token}'}
        
        response = client.put(f'/api/equipment/{equipment_id}', headers=headers, json={
            'name': '新帐篷',
            'price_per_day': 100.0,
            'stock': 30,
            'available_quantity': 30
        })
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert data['data']['name'] == '新帐篷'
        assert data['data']['price_per_day'] == 100.0
    
    def test_delete_equipment(self, app, client):
        with app.app_context():
            admin = User(
                username='testadmin',
                email='admin@example.com',
                role='admin'
            )
            admin.set_password('adminpassword')
            db.session.add(admin)
            
            equipment = Equipment(
                name='待删除装备',
                description='描述',
                category='帐篷',
                price_per_day=50.0,
                stock=10,
                available_quantity=10
            )
            db.session.add(equipment)
            db.session.commit()
            equipment_id = equipment.id
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testadmin',
            'password': 'adminpassword'
        })
        token = login_response.get_json()['data']['token']
        headers = {'Authorization': f'Bearer {token}'}
        
        response = client.delete(f'/api/equipment/{equipment_id}', headers=headers)
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
