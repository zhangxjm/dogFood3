from flask import Flask, jsonify
from flask_sqlalchemy import SQLAlchemy
from flask_migrate import Migrate
from flask_cors import CORS
from flask_bcrypt import Bcrypt
from config import config

db = SQLAlchemy()
migrate = Migrate()
bcrypt = Bcrypt()

def create_app(config_name='default'):
    app = Flask(__name__)
    app.config.from_object(config[config_name])
    
    # 初始化扩展
    db.init_app(app)
    migrate.init_app(app, db)
    bcrypt.init_app(app)
    
    # 启用 CORS
    CORS(app, origins=app.config['CORS_ORIGINS'], 
         supports_credentials=app.config['CORS_SUPPORTS_CREDENTIALS'])
    
    # 注册蓝图
    from app.routes.auth import auth_bp
    from app.routes.user import user_bp
    from app.routes.trainer import trainer_bp
    from app.routes.course import course_bp
    from app.routes.booking import booking_bp
    from app.routes.member import member_bp
    from app.routes.admin import admin_bp
    
    app.register_blueprint(auth_bp, url_prefix='/api/auth')
    app.register_blueprint(user_bp, url_prefix='/api/user')
    app.register_blueprint(trainer_bp, url_prefix='/api/trainer')
    app.register_blueprint(course_bp, url_prefix='/api/course')
    app.register_blueprint(booking_bp, url_prefix='/api/booking')
    app.register_blueprint(member_bp, url_prefix='/api/member')
    app.register_blueprint(admin_bp, url_prefix='/api/admin')
    
    # 健康检查路由
    @app.route('/api/health')
    def health_check():
        return jsonify({'status': 'healthy', 'message': 'Gym System API is running'})
    
    # 错误处理
    @app.errorhandler(404)
    def not_found(error):
        return jsonify({'error': 'Not found', 'message': str(error)}), 404
    
    @app.errorhandler(500)
    def internal_error(error):
        return jsonify({'error': 'Internal server error', 'message': str(error)}), 500
    
    return app
