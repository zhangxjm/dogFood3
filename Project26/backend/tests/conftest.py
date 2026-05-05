import pytest
import os
import sys
import tempfile

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from flask import Flask
from flask_cors import CORS
from extensions import db as extensions_db, jwt as extensions_jwt

class TestConfig:
    TESTING = True
    SECRET_KEY = 'test-secret-key-for-testing-purposes-only'
    JWT_SECRET_KEY = 'test-jwt-secret-key-for-testing-32-chars'
    JWT_TOKEN_LOCATION = ['headers']
    JWT_COOKIE_CSRF_PROTECT = False
    SQLALCHEMY_TRACK_MODIFICATIONS = False
    UPLOAD_FOLDER = 'test_uploads'
    MAX_CONTENT_LENGTH = 16 * 1024 * 1024
    ALLOWED_EXTENSIONS = {'png', 'jpg', 'jpeg', 'gif'}

@pytest.fixture
def app():
    db_fd, db_path = tempfile.mkstemp(suffix='.db')
    os.close(db_fd)
    
    TestConfig.SQLALCHEMY_DATABASE_URI = f'sqlite:///{db_path}'
    
    test_app = Flask(__name__)
    test_app.config.from_object(TestConfig)
    
    CORS(test_app, supports_credentials=True)
    extensions_db.init_app(test_app)
    extensions_jwt.init_app(test_app)
    
    from routes.auth import auth_bp
    from routes.campsites import campsites_bp
    from routes.sessions import sessions_bp
    from routes.equipment import equipment_bp
    from routes.orders import orders_bp
    from routes.reviews import reviews_bp
    from routes.stats import stats_bp
    
    test_app.register_blueprint(auth_bp, url_prefix='/api/auth')
    test_app.register_blueprint(campsites_bp, url_prefix='/api/campsites')
    test_app.register_blueprint(sessions_bp, url_prefix='/api/sessions')
    test_app.register_blueprint(equipment_bp, url_prefix='/api/equipment')
    test_app.register_blueprint(orders_bp, url_prefix='/api/orders')
    test_app.register_blueprint(reviews_bp, url_prefix='/api/reviews')
    test_app.register_blueprint(stats_bp, url_prefix='/api/stats')
    
    @test_app.route('/')
    def index():
        return {'message': 'Test API'}
    
    with test_app.app_context():
        extensions_db.create_all()
        yield test_app
        extensions_db.session.remove()
        extensions_db.drop_all()
    
    if os.path.exists(db_path):
        os.unlink(db_path)

@pytest.fixture
def client(app):
    return app.test_client()
