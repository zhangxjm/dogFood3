import pytest
from datetime import date, timedelta
from app import db
from app.models import Booking, User, Property


class TestBookings:
    
    def test_create_booking_success(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        check_in = date.today() + timedelta(days=5)
        check_out = date.today() + timedelta(days=10)
        
        response = client.post('/api/bookings', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'property_id': test_property.id,
                'check_in': check_in.isoformat(),
                'check_out': check_out.isoformat(),
                'guests': 2
            }
        )
        
        assert response.status_code == 201
        data = response.get_json()
        assert '预订创建成功' in data['message']
        assert data['booking']['status'] == 'pending'
        assert data['booking']['guests'] == 2
    
    def test_create_booking_missing_fields(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.post('/api/bookings', 
            headers={'Authorization': f'Bearer {token}'},
            json={'property_id': test_property.id}
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '缺少必要字段' in data['error']
    
    def test_create_booking_invalid_date_format(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.post('/api/bookings', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'property_id': test_property.id,
                'check_in': '2024/01/01',
                'check_out': '2024/01/05'
            }
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '日期格式错误' in data['error']
    
    def test_create_booking_check_in_after_check_out(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        check_in = date.today() + timedelta(days=10)
        check_out = date.today() + timedelta(days=5)
        
        response = client.post('/api/bookings', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'property_id': test_property.id,
                'check_in': check_in.isoformat(),
                'check_out': check_out.isoformat()
            }
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '入住日期必须早于离店日期' in data['error']
    
    def test_create_booking_check_in_before_today(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        check_in = date.today() - timedelta(days=1)
        check_out = date.today() + timedelta(days=5)
        
        response = client.post('/api/bookings', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'property_id': test_property.id,
                'check_in': check_in.isoformat(),
                'check_out': check_out.isoformat()
            }
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '入住日期不能早于今天' in data['error']
    
    def test_create_booking_guests_exceed_max(self, client, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        check_in = date.today() + timedelta(days=5)
        check_out = date.today() + timedelta(days=10)
        
        response = client.post('/api/bookings', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'property_id': test_property.id,
                'check_in': check_in.isoformat(),
                'check_out': check_out.isoformat(),
                'guests': 10
            }
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '最多容纳' in data['error']
    
    def test_create_booking_not_available(self, client, test_booking, test_user, test_property):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        check_in = test_booking.check_in
        check_out = test_booking.check_out
        
        response = client.post('/api/bookings', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'property_id': test_property.id,
                'check_in': check_in.isoformat(),
                'check_out': check_out.isoformat()
            }
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '该时间段已被预订' in data['error']
    
    def test_get_my_bookings(self, client, test_booking, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get('/api/bookings/my', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'bookings' in data
        assert len(data['bookings']) >= 1
    
    def test_get_my_bookings_filter_by_status(self, client, test_booking, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get('/api/bookings/my?status=pending', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        for booking in data['bookings']:
            assert booking['status'] == 'pending'
    
    def test_get_booking_success(self, client, test_booking, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get(f'/api/bookings/{test_booking.id}', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['id'] == test_booking.id
        assert data['status'] == 'pending'
    
    def test_get_booking_not_found(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get('/api/bookings/9999', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 404
        data = response.get_json()
        assert '预订不存在' in data['error']
    
    def test_get_booking_no_permission(self, client, test_booking, test_host):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.get(f'/api/bookings/{test_booking.id}', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
    
    def test_cancel_booking_success(self, client, test_booking, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.post(f'/api/bookings/{test_booking.id}/cancel', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert '预订已取消' in data['message']
        assert data['booking']['status'] == 'cancelled'
    
    def test_cancel_booking_not_owner(self, client, test_booking, test_host):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.post(f'/api/bookings/{test_booking.id}/cancel', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 403
        data = response.get_json()
        assert '无权取消该预订' in data['error']
