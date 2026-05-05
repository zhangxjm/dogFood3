import pytest
from app import db
from app.models import User


class TestAuth:
    
    def test_register_success(self, client):
        response = client.post('/api/auth/register', json={
            'username': 'newuser',
            'email': 'newuser@example.com',
            'password': 'password123'
        })
        
        assert response.status_code == 201
        data = response.get_json()
        assert 'access_token' in data
        assert 'user' in data
        assert data['user']['username'] == 'newuser'
        assert data['user']['email'] == 'newuser@example.com'
        assert data['user']['role'] == 'guest'
    
    def test_register_missing_fields(self, client):
        response = client.post('/api/auth/register', json={
            'username': 'testuser'
        })
        
        assert response.status_code == 400
        data = response.get_json()
        assert 'error' in data
        assert '缺少必要字段' in data['error']
    
    def test_register_duplicate_username(self, client, test_user):
        response = client.post('/api/auth/register', json={
            'username': 'testuser',
            'email': 'another@example.com',
            'password': 'password123'
        })
        
        assert response.status_code == 400
        data = response.get_json()
        assert 'error' in data
        assert '用户名已存在' in data['error']
    
    def test_register_duplicate_email(self, client, test_user):
        response = client.post('/api/auth/register', json={
            'username': 'anotheruser',
            'email': 'testuser@example.com',
            'password': 'password123'
        })
        
        assert response.status_code == 400
        data = response.get_json()
        assert 'error' in data
        assert '邮箱已被注册' in data['error']
    
    def test_register_with_role(self, client):
        response = client.post('/api/auth/register', json={
            'username': 'newhost',
            'email': 'newhost@example.com',
            'password': 'password123',
            'role': 'host'
        })
        
        assert response.status_code == 201
        data = response.get_json()
        assert data['user']['role'] == 'host'
    
    def test_login_success(self, client, test_user):
        response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'access_token' in data
        assert 'user' in data
        assert data['user']['username'] == 'testuser'
    
    def test_login_missing_fields(self, client):
        response = client.post('/api/auth/login', json={
            'username': 'testuser'
        })
        
        assert response.status_code == 400
        data = response.get_json()
        assert 'error' in data
        assert '缺少必要字段' in data['error']
    
    def test_login_wrong_password(self, client, test_user):
        response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'wrongpassword'
        })
        
        assert response.status_code == 401
        data = response.get_json()
        assert 'error' in data
        assert '用户名或密码错误' in data['error']
    
    def test_login_user_not_found(self, client):
        response = client.post('/api/auth/login', json={
            'username': 'nonexistent',
            'password': 'password123'
        })
        
        assert response.status_code == 401
        data = response.get_json()
        assert 'error' in data
        assert '用户名或密码错误' in data['error']
    
    def test_get_current_user(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get('/api/auth/me', headers={
            'Authorization': f'Bearer {token}'
        })
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['username'] == 'testuser'
        assert data['email'] == 'testuser@example.com'
    
    def test_get_current_user_no_token(self, client):
        response = client.get('/api/auth/me')
        
        assert response.status_code == 401
    
    def test_get_current_user_invalid_token(self, client):
        response = client.get('/api/auth/me', headers={
            'Authorization': 'Bearer invalidtoken'
        })
        
        assert response.status_code == 422
    
    def test_update_current_user(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.put('/api/auth/me', 
            headers={'Authorization': f'Bearer {token}'},
            json={'phone': '13900139000'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['phone'] == '13900139000'
    
    def test_update_current_user_change_username(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.put('/api/auth/me', 
            headers={'Authorization': f'Bearer {token}'},
            json={'username': 'updateduser'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['username'] == 'updateduser'
    
    def test_update_current_user_duplicate_username(self, client, test_user, app):
        with app.app_context():
            other_user = User(
                username='otheruser',
                email='other@example.com'
            )
            other_user.set_password('password123')
            db.session.add(other_user)
            db.session.commit()
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.put('/api/auth/me', 
            headers={'Authorization': f'Bearer {token}'},
            json={'username': 'otheruser'}
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '用户名已存在' in data['error']
