import pytest
from extensions import db
from models import User

class TestAuthRegister:
    def test_register_success(self, client):
        response = client.post('/api/auth/register', json={
            'username': 'newuser',
            'email': 'newuser@example.com',
            'password': 'newpassword123'
        })
        
        assert response.status_code == 201
        data = response.get_json()
        assert data['success'] == True
        assert '注册成功' in data['message']
        assert 'token' in data['data']
        assert 'user' in data['data']
    
    def test_register_missing_fields(self, client):
        response = client.post('/api/auth/register', json={
            'username': 'newuser'
        })
        
        assert response.status_code == 400
        data = response.get_json()
        assert data['success'] == False
    
    def test_register_duplicate_username(self, app, client):
        with app.app_context():
            user = User(
                username='existinguser',
                email='existing@example.com',
                role='user'
            )
            user.set_password('password123')
            db.session.add(user)
            db.session.commit()
        
        response = client.post('/api/auth/register', json={
            'username': 'existinguser',
            'email': 'another@example.com',
            'password': 'password123'
        })
        
        assert response.status_code == 400
        data = response.get_json()
        assert data['success'] == False

class TestAuthLogin:
    def test_login_success(self, app, client):
        with app.app_context():
            user = User(
                username='testuser',
                email='test@example.com',
                role='user'
            )
            user.set_password('testpassword')
            db.session.add(user)
            db.session.commit()
        
        response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert data['message'] == '登录成功'
        assert 'token' in data['data']
        assert 'user' in data['data']
    
    def test_login_wrong_password(self, app, client):
        with app.app_context():
            user = User(
                username='testuser',
                email='test@example.com',
                role='user'
            )
            user.set_password('testpassword')
            db.session.add(user)
            db.session.commit()
        
        response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'wrongpassword'
        })
        
        assert response.status_code == 401
        data = response.get_json()
        assert data['success'] == False
        assert '用户名或密码错误' in data['message']
    
    def test_login_user_not_found(self, client):
        response = client.post('/api/auth/login', json={
            'username': 'nonexistent',
            'password': 'password'
        })
        
        assert response.status_code == 401
        data = response.get_json()
        assert data['success'] == False
    
    def test_login_missing_fields(self, client):
        response = client.post('/api/auth/login', json={
            'username': 'testuser'
        })
        
        assert response.status_code == 400
        data = response.get_json()
        assert data['success'] == False

class TestAuthProfile:
    def test_get_profile_authenticated(self, app, client):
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
        
        response = client.get('/api/auth/profile', headers=headers)
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert data['data']['username'] == 'testuser'
    
    def test_get_profile_unauthenticated(self, client):
        response = client.get('/api/auth/profile')
        
        assert response.status_code == 401
    
    def test_update_profile(self, app, client):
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
        
        response = client.put('/api/auth/profile', headers=headers, json={
            'phone': '13800138000',
            'avatar': 'new_avatar.jpg'
        })
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert data['data']['phone'] == '13800138000'

class TestAuthAdminUsers:
    def test_get_users_as_admin(self, app, client):
        with app.app_context():
            admin = User(
                username='testadmin',
                email='admin@example.com',
                role='admin'
            )
            admin.set_password('adminpassword')
            db.session.add(admin)
            
            user1 = User(
                username='user1',
                email='user1@example.com',
                role='user'
            )
            user1.set_password('password')
            db.session.add(user1)
            
            user2 = User(
                username='user2',
                email='user2@example.com',
                role='user'
            )
            user2.set_password('password')
            db.session.add(user2)
            db.session.commit()
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testadmin',
            'password': 'adminpassword'
        })
        token = login_response.get_json()['data']['token']
        headers = {'Authorization': f'Bearer {token}'}
        
        response = client.get('/api/auth/users', headers=headers)
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['success'] == True
        assert 'items' in data['data']
    
    def test_get_users_as_regular_user(self, app, client):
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
        
        response = client.get('/api/auth/users', headers=headers)
        
        assert response.status_code == 403
        data = response.get_json()
        assert data['success'] == False
    
    def test_get_users_unauthenticated(self, client):
        response = client.get('/api/auth/users')
        
        assert response.status_code == 401
