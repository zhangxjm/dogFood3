import pytest
import io
from datetime import date, timedelta


class TestHost:
    
    def test_get_host_properties(self, client, test_host, test_property, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get('/api/host/properties', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'properties' in data
        assert len(data['properties']) >= 1
        assert data['properties'][0]['title'] == '测试房源'
    
    def test_get_host_properties_empty(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get('/api/host/properties', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['properties'] == []
    
    def test_update_property_success(self, client, test_host, test_property, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.put(f'/api/host/properties/{test_property.id}', 
            headers={'Authorization': f'Bearer {token}'},
            data={'title': '更新后的房源', 'price_per_night': '399'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert '房源更新成功' in data['message']
        assert data['property']['title'] == '更新后的房源'
        assert data['property']['price_per_night'] == 399.0
    
    def test_update_property_not_found(self, client, test_host):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.put('/api/host/properties/9999', 
            headers={'Authorization': f'Bearer {token}'},
            data={'title': '测试'}
        )
        
        assert response.status_code == 404
        data = response.get_json()
        assert '房源不存在' in data['error']
    
    def test_update_property_not_owner(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.put(f'/api/host/properties/{test_property.id}', 
            headers={'Authorization': f'Bearer {token}'},
            data={'title': '测试'}
        )
        
        assert response.status_code == 403
        data = response.get_json()
        assert '无权修改该房源' in data['error']
    
    def test_delete_property_success(self, client, test_host, test_property, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.delete(f'/api/host/properties/{test_property.id}', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert '房源删除成功' in data['message']
    
    def test_delete_property_with_active_bookings(self, client, test_host, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'confirmed'
        db.session.commit()
        property_id = test_booking.property_id
        
        response = client.delete(f'/api/host/properties/{property_id}', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '有活跃预订' in data['error']
    
    def test_get_host_bookings(self, client, test_host, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get('/api/host/bookings', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'bookings' in data
        assert len(data['bookings']) >= 1
    
    def test_confirm_booking(self, client, test_host, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'pending'
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post(f'/api/host/bookings/{booking_id}/confirm', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert '预订已确认' in data['message']
        assert data['booking']['status'] == 'confirmed'
    
    def test_checkin_booking(self, client, test_host, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'confirmed'
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post(f'/api/host/bookings/{booking_id}/checkin', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert '入住办理成功' in data['message']
        assert data['booking']['status'] == 'checked_in'
    
    def test_checkout_booking(self, client, test_host, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'checked_in'
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post(f'/api/host/bookings/{booking_id}/checkout', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert '退房办理成功' in data['message']
        assert data['booking']['status'] == 'completed'
    
    def test_host_cancel_booking(self, client, test_host, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'pending'
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post(f'/api/host/bookings/{booking_id}/cancel', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert '预订已取消' in data['message']
        assert data['booking']['status'] == 'cancelled'
