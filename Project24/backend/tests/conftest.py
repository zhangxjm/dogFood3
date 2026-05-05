import os
import tempfile
import pytest
from datetime import date, timedelta
from flask import Flask
from flask_sqlalchemy import SQLAlchemy


class TestConfig:
    SECRET_KEY = 'test-secret-key'
    JWT_SECRET_KEY = 'test-jwt-secret-key'
    TESTING = True
    SQLALCHEMY_DATABASE_URI = 'sqlite:///:memory:'
    SQLALCHEMY_TRACK_MODIFICATIONS = False
    JWT_ACCESS_TOKEN_EXPIRES = timedelta(hours=1)
    UPLOAD_FOLDER = tempfile.mkdtemp()
    MAX_CONTENT_LENGTH = 16 * 1024 * 1024


@pytest.fixture
def app():
    from app import create_app, db as _db
    
    app = create_app(TestConfig)
    
    with app.app_context():
        _db.create_all()
        yield app
        _db.session.remove()
        _db.drop_all()


@pytest.fixture
def client(app):
    return app.test_client()


@pytest.fixture
def runner(app):
    return app.test_cli_runner()


@pytest.fixture
def db(app):
    from app import db as _db
    return _db


@pytest.fixture
def test_user(app, db):
    from app.models import User
    
    user = User(
        username='testuser',
        email='testuser@example.com',
        role='guest',
        phone='13800138000'
    )
    user.set_password('testpassword')
    db.session.add(user)
    db.session.commit()
    
    return user


@pytest.fixture
def test_host(app, db):
    from app.models import User
    
    host = User(
        username='testhost',
        email='testhost@example.com',
        role='host',
        phone='13800138001'
    )
    host.set_password('testpassword')
    db.session.add(host)
    db.session.commit()
    
    return host


@pytest.fixture
def test_admin(app, db):
    from app.models import User
    
    admin = User(
        username='testadmin',
        email='testadmin@example.com',
        role='admin',
        phone='13800138002'
    )
    admin.set_password('testpassword')
    db.session.add(admin)
    db.session.commit()
    
    return admin


@pytest.fixture
def test_property(app, db, test_host):
    from app.models import Property, PropertyImage, PropertyAmenity
    
    property = Property(
        title='测试房源',
        description='这是一个测试房源描述',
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
    db.session.add(property)
    db.session.flush()
    
    amenity = PropertyAmenity(property_id=property.id, amenity='WiFi')
    db.session.add(amenity)
    
    image = PropertyImage(property_id=property.id, image_url='/test/image.jpg', is_primary=True)
    db.session.add(image)
    
    db.session.commit()
    
    return property


@pytest.fixture
def test_booking(app, db, test_user, test_property):
    from app.models import Booking
    
    check_in = date.today() + timedelta(days=10)
    check_out = date.today() + timedelta(days=15)
    
    booking = Booking(
        property_id=test_property.id,
        guest_id=test_user.id,
        check_in=check_in,
        check_out=check_out,
        guests=2,
        total_price=1545.0,
        status='pending',
        special_requests='需要安静的房间'
    )
    db.session.add(booking)
    db.session.commit()
    
    return booking


@pytest.fixture
def get_token(client):
    def _get_token(username, password):
        response = client.post('/api/auth/login', json={
            'username': username,
            'password': password
        })
        data = response.get_json()
        return data.get('access_token')
    return _get_token
