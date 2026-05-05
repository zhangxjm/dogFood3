import pytest
from extensions import db
from models import Campsite, User

class TestCampsiteGet:
    def test_get_campsites_list(self, app, client):
        with app.app_context():
            for i in range(3):
                campsite = Campsite(
                    name=f'营地{i+1}',
                    description=f'描述{i+1}',
                    location=f'地址{i+1}',
                    price_per_session=100.0 + i * 50,
                    capacity=20 + i * 5
                )
                db.session.add(campsite)
            db.session.commit()
        
        response = client.get('/api/campsites')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert len(data['data']['items']) == 3
    
    def test_get_campsites_pagination(self, app, client):
        with app.app_context():
            for i in range(15):
                campsite = Campsite(
                    name=f'营地{i+1}',
                    description=f'描述{i+1}',
                    location=f'地址{i+1}',
                    price_per_session=100.0,
                    capacity=20
                )
                db.session.add(campsite)
            db.session.commit()
        
        response = client.get('/api/campsites?page=2&per_page=5')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert data['data']['page'] == 2
        assert data['data']['per_page'] == 5
        assert data['data']['total'] == 15
    
    def test_get_campsites_search(self, app, client):
        with app.app_context():
            campsite1 = Campsite(
                name='山地营地',
                description='高山露营体验',
                location='山区',
                price_per_session=200.0,
                capacity=10
            )
            campsite2 = Campsite(
                name='海滨营地',
                description='海边露营体验',
                location='海边',
                price_per_session=150.0,
                capacity=15
            )
            db.session.add(campsite1)
            db.session.add(campsite2)
            db.session.commit()
        
        response = client.get('/api/campsites?keyword=山地')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert len(data['data']['items']) == 1
        assert data['data']['items'][0]['name'] == '山地营地'
    
    def test_get_campsite_detail(self, app, client):
        with app.app_context():
            campsite = Campsite(
                name='测试营地',
                description='测试描述',
                location='测试地址',
                price_per_session=100.0,
                capacity=20
            )
            db.session.add(campsite)
            db.session.commit()
            campsite_id = campsite.id
        
        response = client.get(f'/api/campsites/{campsite_id}')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert data['data']['name'] == '测试营地'
    
    def test_get_campsite_not_found(self, client):
        response = client.get('/api/campsites/9999')
        
        assert response.status_code == 404
        data = response.get_json()
        assert data['success'] == False

class TestCampsiteAdmin:
    def test_create_campsite_as_admin(self, app, client):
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
        
        response = client.post('/api/campsites', headers=headers, json={
            'name': '新营地',
            'description': '新营地描述',
            'location': '新地址',
            'price_per_session': 200.0,
            'capacity': 30,
            'amenities': ['wifi', 'water'],
            'status': 'available'
        })
        
        assert response.status_code == 201
        data = response.get_json()
        assert data['success'] == True
        assert data['data']['name'] == '新营地'
    
    def test_create_campsite_as_regular_user(self, app, client):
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
        
        response = client.post('/api/campsites', headers=headers, json={
            'name': '新营地',
            'description': '新营地描述',
            'location': '新地址',
            'price_per_session': 200.0,
            'capacity': 30
        })
        
        assert response.status_code == 403
        data = response.get_json()
        assert data['success'] == False
    
    def test_update_campsite(self, app, client):
        with app.app_context():
            admin = User(
                username='testadmin',
                email='admin@example.com',
                role='admin'
            )
            admin.set_password('adminpassword')
            db.session.add(admin)
            
            campsite = Campsite(
                name='旧名称',
                description='旧描述',
                location='旧地址',
                price_per_session=100.0,
                capacity=20
            )
            db.session.add(campsite)
            db.session.commit()
            campsite_id = campsite.id
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testadmin',
            'password': 'adminpassword'
        })
        token = login_response.get_json()['data']['token']
        headers = {'Authorization': f'Bearer {token}'}
        
        response = client.put(f'/api/campsites/{campsite_id}', headers=headers, json={
            'name': '新名称',
            'price_per_session': 150.0
        })
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert data['data']['name'] == '新名称'
        assert data['data']['price_per_session'] == 150.0
    
    def test_delete_campsite(self, app, client):
        with app.app_context():
            admin = User(
                username='testadmin',
                email='admin@example.com',
                role='admin'
            )
            admin.set_password('adminpassword')
            db.session.add(admin)
            
            campsite = Campsite(
                name='待删除营地',
                description='描述',
                location='地址',
                price_per_session=100.0,
                capacity=20
            )
            db.session.add(campsite)
            db.session.commit()
            campsite_id = campsite.id
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testadmin',
            'password': 'adminpassword'
        })
        token = login_response.get_json()['data']['token']
        headers = {'Authorization': f'Bearer {token}'}
        
        response = client.delete(f'/api/campsites/{campsite_id}', headers=headers)
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
