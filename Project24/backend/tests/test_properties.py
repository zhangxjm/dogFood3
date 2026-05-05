import pytest
from datetime import date, timedelta
from app import db
from app.models import Property, PropertyAmenity, PropertyImage, Booking, User


class TestProperties:
    
    def test_get_properties_success(self, client, test_property):
        response = client.get('/api/properties')
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'properties' in data
        assert 'total' in data
        assert 'pages' in data
        assert 'current_page' in data
        assert len(data['properties']) >= 1
        assert data['properties'][0]['title'] == '测试房源'
    
    def test_get_properties_pagination(self, client, test_property):
        response = client.get('/api/properties?page=1&per_page=5')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['current_page'] == 1
        assert data['pages'] >= 1
    
    def test_get_properties_filter_by_city(self, client, test_property):
        response = client.get('/api/properties?city=北京')
        
        assert response.status_code == 200
        data = response.get_json()
        assert len(data['properties']) >= 1
        assert data['properties'][0]['city'] == '北京'
    
    def test_get_properties_filter_by_type(self, client, test_property):
        response = client.get('/api/properties?property_type=公寓')
        
        assert response.status_code == 200
        data = response.get_json()
        assert len(data['properties']) >= 1
        assert data['properties'][0]['property_type'] == '公寓'
    
    def test_get_properties_filter_by_price(self, client, test_property):
        response = client.get('/api/properties?min_price=200&max_price=400')
        
        assert response.status_code == 200
        data = response.get_json()
        for prop in data['properties']:
            assert 200 <= prop['price_per_night'] <= 400
    
    def test_get_properties_filter_by_guests(self, client, test_property):
        response = client.get('/api/properties?guests=2')
        
        assert response.status_code == 200
        data = response.get_json()
        for prop in data['properties']:
            assert prop['max_guests'] >= 2
    
    def test_get_properties_filter_by_featured(self, client, test_property):
        response = client.get('/api/properties?is_featured=true')
        
        assert response.status_code == 200
        data = response.get_json()
        for prop in data['properties']:
            assert prop['is_featured'] == True
    
    def test_get_property_success(self, client, test_property):
        response = client.get(f'/api/properties/{test_property.id}')
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['title'] == '测试房源'
        assert data['city'] == '北京'
        assert data['property_type'] == '公寓'
        assert 'images' in data
        assert 'amenities' in data
    
    def test_get_property_not_found(self, client):
        response = client.get('/api/properties/9999')
        
        assert response.status_code == 404
        data = response.get_json()
        assert '房源不存在' in data['error']
    
    def test_check_availability_success(self, client, test_property):
        check_in = date.today() + timedelta(days=5)
        check_out = date.today() + timedelta(days=10)
        
        response = client.get(
            f'/api/properties/{test_property.id}/availability'
            f'?check_in={check_in.isoformat()}&check_out={check_out.isoformat()}'
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['available'] == True
        assert data['nights'] == 5
        assert 'total_price' in data
    
    def test_check_availability_missing_dates(self, client, test_property):
        response = client.get(f'/api/properties/{test_property.id}/availability')
        
        assert response.status_code == 400
        data = response.get_json()
        assert '请提供入住和离店日期' in data['error']
    
    def test_check_availability_invalid_date_format(self, client, test_property):
        response = client.get(
            f'/api/properties/{test_property.id}/availability'
            f'?check_in=2024/01/01&check_out=2024/01/05'
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '日期格式错误' in data['error']
    
    def test_check_availability_check_in_after_check_out(self, client, test_property):
        check_in = date.today() + timedelta(days=10)
        check_out = date.today() + timedelta(days=5)
        
        response = client.get(
            f'/api/properties/{test_property.id}/availability'
            f'?check_in={check_in.isoformat()}&check_out={check_out.isoformat()}'
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '入住日期必须早于离店日期' in data['error']
    
    def test_check_availability_check_in_before_today(self, client, test_property):
        check_in = date.today() - timedelta(days=1)
        check_out = date.today() + timedelta(days=5)
        
        response = client.get(
            f'/api/properties/{test_property.id}/availability'
            f'?check_in={check_in.isoformat()}&check_out={check_out.isoformat()}'
        )
        
        assert response.status_code == 400
        data = response.get_json()
        assert '入住日期不能早于今天' in data['error']
    
    def test_check_availability_not_available(self, client, test_booking, test_property, test_user):
        check_in = test_booking.check_in
        check_out = test_booking.check_out
        
        response = client.get(
            f'/api/properties/{test_property.id}/availability'
            f'?check_in={check_in.isoformat()}&check_out={check_out.isoformat()}'
        )
        
        assert response.status_code == 200
        data = response.get_json()
        assert data['available'] == False
        assert '该时间段已被预订' in data['message']
    
    def test_get_cities(self, client, test_property):
        response = client.get('/api/properties/cities')
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'cities' in data
        assert '北京' in data['cities']
    
    def test_get_property_types(self, client, test_property):
        response = client.get('/api/properties/types')
        
        assert response.status_code == 200
        data = response.get_json()
        assert 'types' in data
        assert '公寓' in data['types']
    
    def test_property_to_dict_includes_all_fields(self, test_property):
        prop_dict = test_property.to_dict()
        
        assert prop_dict['id'] == test_property.id
        assert prop_dict['title'] == '测试房源'
        assert prop_dict['city'] == '北京'
        assert prop_dict['property_type'] == '公寓'
        assert prop_dict['rooms'] == 2
        assert prop_dict['bathrooms'] == 1
        assert prop_dict['max_guests'] == 4
        assert prop_dict['price_per_night'] == 299.0
        assert prop_dict['cleaning_fee'] == 50.0
        assert prop_dict['is_active'] == True
        assert prop_dict['is_featured'] == True
        assert 'host' in prop_dict
        assert 'main_image' in prop_dict
        assert 'images' in prop_dict
        assert 'amenities' in prop_dict
        assert 'review_count' in prop_dict
        assert 'avg_rating' in prop_dict
