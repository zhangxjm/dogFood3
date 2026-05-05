import pytest
from datetime import date, timedelta
from app import db, bcrypt
from app.models import User, Property, Booking, Review, Favorite, PropertyImage, PropertyAmenity


class TestUserModel:
    
    def test_set_password(self):
        user = User(username='test', email='test@example.com')
        user.set_password('testpassword')
        
        assert user.password_hash is not None
        assert user.password_hash != 'testpassword'
    
    def test_check_password_correct(self):
        user = User(username='test', email='test@example.com')
        user.set_password('testpassword')
        
        assert user.check_password('testpassword') == True
    
    def test_check_password_incorrect(self):
        user = User(username='test', email='test@example.com')
        user.set_password('testpassword')
        
        assert user.check_password('wrongpassword') == False
    
    def test_to_dict(self):
        user = User(
            id=1,
            username='testuser',
            email='test@example.com',
            role='guest',
            phone='13800138000'
        )
        
        result = user.to_dict()
        
        assert result['id'] == 1
        assert result['username'] == 'testuser'
        assert result['email'] == 'test@example.com'
        assert result['role'] == 'guest'
        assert result['phone'] == '13800138000'
        assert 'password_hash' not in result
    
    def test_user_relationships(self):
        user = User(username='test', email='test@example.com')
        
        assert user.properties == []
        assert user.bookings == []
        assert user.reviews == []
        assert user.favorites == []


class TestPropertyModel:
    
    def test_to_dict(self, test_host):
        property = Property(
            id=1,
            title='测试房源',
            description='测试描述',
            location='测试位置',
            city='北京',
            address='测试地址',
            property_type='公寓',
            rooms=2,
            bathrooms=1,
            max_guests=4,
            price_per_night=299.0,
            cleaning_fee=50.0,
            is_active=True,
            is_featured=True,
            host_id=test_host.id
        )
        property.host = test_host
        
        image = PropertyImage(
            property_id=1,
            image_url='/test/image.jpg',
            is_primary=True
        )
        property.images = [image]
        
        amenity = PropertyAmenity(property_id=1, amenity='WiFi')
        property.amenities = [amenity]
        
        result = property.to_dict()
        
        assert result['id'] == 1
        assert result['title'] == '测试房源'
        assert result['city'] == '北京'
        assert result['property_type'] == '公寓'
        assert result['rooms'] == 2
        assert result['bathrooms'] == 1
        assert result['max_guests'] == 4
        assert result['price_per_night'] == 299.0
        assert result['cleaning_fee'] == 50.0
        assert result['is_active'] == True
        assert result['is_featured'] == True
        assert result['main_image'] == '/test/image.jpg'
        assert 'WiFi' in result['amenities']
        assert result['review_count'] == 0
        assert result['avg_rating'] == 0
    
    def test_to_dict_with_reviews(self, test_host, test_user):
        property = Property(
            id=1,
            title='测试房源',
            city='北京',
            property_type='公寓',
            rooms=2,
            bathrooms=1,
            max_guests=4,
            price_per_night=299.0,
            cleaning_fee=50.0,
            host_id=test_host.id
        )
        property.host = test_host
        
        review1 = Review(id=1, property_id=1, booking_id=1, author_id=test_user.id, rating=5)
        review2 = Review(id=2, property_id=1, booking_id=2, author_id=test_user.id, rating=3)
        property.reviews = [review1, review2]
        
        result = property.to_dict()
        
        assert result['review_count'] == 2
        assert result['avg_rating'] == 4.0
    
    def test_property_relationships(self, test_host):
        property = Property(
            title='测试房源',
            location='测试位置',
            city='北京',
            property_type='公寓',
            rooms=1,
            bathrooms=1,
            max_guests=2,
            price_per_night=100.0,
            host_id=test_host.id
        )
        
        assert property.images == []
        assert property.bookings == []
        assert property.reviews == []
        assert property.favorites == []
        assert property.amenities == []


class TestBookingModel:
    
    def test_to_dict(self, test_user, test_property):
        check_in = date.today() + timedelta(days=1)
        check_out = date.today() + timedelta(days=5)
        
        booking = Booking(
            id=1,
            property_id=test_property.id,
            guest_id=test_user.id,
            check_in=check_in,
            check_out=check_out,
            guests=2,
            total_price=450.0,
            status='confirmed',
            special_requests='需要安静'
        )
        booking.property = test_property
        booking.guest = test_user
        
        result = booking.to_dict()
        
        assert result['id'] == 1
        assert result['property_id'] == test_property.id
        assert result['guest_id'] == test_user.id
        assert result['check_in'] == check_in.isoformat()
        assert result['check_out'] == check_out.isoformat()
        assert result['guests'] == 2
        assert result['total_price'] == 450.0
        assert result['status'] == 'confirmed'
        assert result['special_requests'] == '需要安静'
        assert result['has_review'] == False


class TestReviewModel:
    
    def test_to_dict(self, test_user):
        review = Review(
            id=1,
            property_id=1,
            booking_id=1,
            author_id=test_user.id,
            rating=5,
            content='非常好！'
        )
        review.author = test_user
        
        result = review.to_dict()
        
        assert result['id'] == 1
        assert result['property_id'] == 1
        assert result['booking_id'] == 1
        assert result['author_id'] == test_user.id
        assert result['rating'] == 5
        assert result['content'] == '非常好！'
        assert 'author' in result


class TestFavoriteModel:
    
    def test_to_dict(self, test_property):
        favorite = Favorite(
            id=1,
            user_id=1,
            property_id=test_property.id
        )
        favorite.property = test_property
        
        result = favorite.to_dict()
        
        assert result['id'] == 1
        assert result['user_id'] == 1
        assert result['property_id'] == test_property.id
        assert 'property' in result
    
    def test_unique_constraint(self):
        pass
