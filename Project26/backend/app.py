from flask import Flask, jsonify, request, send_from_directory
from flask_cors import CORS
import os
from config import Config
from extensions import db, migrate, jwt

def register_blueprints(app):
    from routes.auth import auth_bp
    from routes.campsites import campsites_bp
    from routes.sessions import sessions_bp
    from routes.equipment import equipment_bp
    from routes.orders import orders_bp
    from routes.reviews import reviews_bp
    from routes.stats import stats_bp
    from routes.upload import upload_bp
    
    app.register_blueprint(auth_bp, url_prefix='/api/auth')
    app.register_blueprint(campsites_bp, url_prefix='/api/campsites')
    app.register_blueprint(sessions_bp, url_prefix='/api/sessions')
    app.register_blueprint(equipment_bp, url_prefix='/api/equipment')
    app.register_blueprint(orders_bp, url_prefix='/api/orders')
    app.register_blueprint(reviews_bp, url_prefix='/api/reviews')
    app.register_blueprint(stats_bp, url_prefix='/api/stats')
    app.register_blueprint(upload_bp, url_prefix='/api/upload')

def create_app(config_class=Config):
    app = Flask(__name__)
    app.config.from_object(config_class)
    
    CORS(app, supports_credentials=True)
    db.init_app(app)
    migrate.init_app(app, db)
    jwt.init_app(app)
    
    os.makedirs(app.config['UPLOAD_FOLDER'], exist_ok=True)
    
    @app.route('/')
    def index():
        return jsonify({'message': 'Camping Booking API', 'version': '1.0.0'})
    
    @app.route('/api/uploads/<filename>')
    def uploaded_file(filename):
        return send_from_directory(app.config['UPLOAD_FOLDER'], filename)
    
    @app.errorhandler(404)
    def not_found(error):
        return jsonify({'success': False, 'message': '资源未找到'}), 404
    
    @app.errorhandler(500)
    def internal_error(error):
        return jsonify({'success': False, 'message': '服务器内部错误'}), 500
    
    return app

app = create_app()

with app.app_context():
    register_blueprints(app)

if __name__ == '__main__':
    with app.app_context():
        db.create_all()
        from models import User
        
        if not User.query.filter_by(username='admin').first():
            admin = User(
                username='admin',
                email='admin@camping.com',
                role='admin'
            )
            admin.set_password('admin123')
            db.session.add(admin)
            db.session.commit()
            print('Admin user created: admin/admin123')
    
    app.run(debug=True, host='0.0.0.0', port=5000)
