import pytest
from datetime import date, timedelta


class TestReviews:
    
    def test_get_property_reviews_empty(self, client, test_property):
        response = client.get(f'/api/reviews/property/{test_property.id}')
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'reviews' in data
        assert data['reviews'] == []
        assert data['total'] == 0
    
    def test_get_property_reviews_not_found(self, client):
        response = client.get('/api/reviews/property/9999')
        
        assert response.status_code == 404
        data = response.get_json()
        assert '房源不存在' in data['error']
    
    def test_create_review_success(self, client, test_user, test_booking, db):
        from app.models import Review
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'completed'
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post('/api/reviews', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'booking_id': booking_id,
                'rating': 5,
                'content': '非常棒的住宿体验！'
            }
        )
        
        assert response.status_code == 201
        data = response.get_json()
        assert '评价创建成功' in data['message']
        assert data['review']['rating'] == 5
        assert data['review']['content'] == '非常棒的住宿体验！'
    
    def test_create_review_missing_fields(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.post('/api/reviews', 
            headers={'Authorization': f'Bearer {token}'},
            json={'rating': 5}
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '缺少必要字段' in data['error']
    
    def test_create_review_booking_not_found(self, client, test_user):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        response = client.post('/api/reviews', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'booking_id': 9999,
                'rating': 5
            }
        )
        
        assert response.status_code == 404
        data = response.get_json()
        assert '预订不存在' in data['error']
    
    def test_create_review_not_owner(self, client, test_host, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testhost',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'completed'
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post('/api/reviews', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'booking_id': booking_id,
                'rating': 5
            }
        )
        
        assert response.status_code == 403
        data = response.get_json()
        assert '无权评价该预订' in data['error']
    
    def test_create_review_not_completed(self, client, test_user, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'confirmed'
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post('/api/reviews', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'booking_id': booking_id,
                'rating': 5
            }
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '只能评价已完成的预订' in data['error']
    
    def test_create_review_already_reviewed(self, client, test_user, test_booking, db):
        from app.models import Review
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'completed'
        db.session.flush()
        review = Review(
            property_id=test_booking.property_id,
            booking_id=test_booking.id,
            author_id=test_booking.guest_id,
            rating=5
        )
        db.session.add(review)
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post('/api/reviews', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'booking_id': booking_id,
                'rating': 4
            }
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '该预订已评价' in data['error']
    
    def test_create_review_invalid_rating(self, client, test_user, test_booking, db):
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'completed'
        db.session.commit()
        booking_id = test_booking.id
        
        response = client.post('/api/reviews', 
            headers={'Authorization': f'Bearer {token}'},
            json={
                'booking_id': booking_id,
                'rating': 6
            }
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '评分必须在1-5之间' in data['error']
    
    def test_get_my_reviews(self, client, test_user, test_booking, db):
        from app.models import Review
        
        login_response = client.post('/api/auth/login', json={
            'username': 'testuser',
            'password': 'testpassword'
        })
        token = login_response.get_json()['access_token']
        
        test_booking.status = 'completed'
        db.session.flush()
        review = Review(
            property_id=test_booking.property_id,
            booking_id=test_booking.id,
            author_id=test_booking.guest_id,
            rating=5,
            content='很好！'
        )
        db.session.add(review)
        db.session.commit()
        
        response = client.get('/api/reviews/my', 
            headers={'Authorization': f'Bearer {token}'}
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'reviews' in data
        assert len(data['reviews']) >= 1
