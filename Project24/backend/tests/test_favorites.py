import pytest


class TestFavorites:
    
    def test_get_favorites_empty(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get('/api/favorites', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'favorites' in data
        assert data['favorites'] == []
    
    def test_toggle_favorite_add(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.post(f'/api/favorites/{test_property.id}', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 201
        data = response.get_json()
        assert '收藏成功' in data['message']
        assert data['is_favorite'] == True
    
    def test_toggle_favorite_remove(self, client, test_user, test_property, db):
        from app.models import Favorite
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        favorite = Favorite(user_id=test_user.id, property_id=test_property.id)
        db.session.add(favorite)
        db.session.commit()
        
        response = client.post(f'/api/favorites/{test_property.id}', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert '已取消收藏' in data['message']
        assert data['is_favorite'] == False
    
    def test_toggle_favorite_property_not_found(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.post('/api/favorites/9999', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 404
        data = response.get_json()
        assert '房源不存在' in data['error']
    
    def test_check_favorite_true(self, client, test_user, test_property, db):
        from app.models import Favorite
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        favorite = Favorite(user_id=test_user.id, property_id=test_property.id)
        db.session.add(favorite)
        db.session.commit()
        
        response = client.get(f'/api/favorites/check/{test_property.id}', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['is_favorite'] == True
    
    def test_check_favorite_false(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get(f'/api/favorites/check/{test_property.id}', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['is_favorite'] == False
    
    def test_get_favorites_with_data(self, client, test_user, test_property, db):
        from app.models import Favorite
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        favorite = Favorite(user_id=test_user.id, property_id=test_property.id)
        db.session.add(favorite)
        db.session.commit()
        
        response = client.get('/api/favorites', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert len(data['favorites']) == 1
        assert data['favorites'][0]['property_id'] == test_property.id
