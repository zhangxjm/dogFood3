import os
import sys
from flask import Flask, jsonify
from flask_jwt_extended import JWTManager

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from config import config
from models import init_extensions, db
from routes import register_blueprints


def create_app(config_name='default'):
    app = Flask(__name__)
    app.config.from_object(config[config_name])
    config[config_name].init_app(app)
    
    init_extensions(app)
    register_blueprints(app)
    
    register_error_handlers(app)
    
    return app


def register_error_handlers(app):
    @app.errorhandler(400)
    def bad_request(error):
        return jsonify({
            'success': False,
            'message': '请求参数错误',
            'error': str(error)
        }), 400
    
    @app.errorhandler(401)
    def unauthorized(error):
        return jsonify({
            'success': False,
            'message': '未授权，请先登录'
        }), 401
    
    @app.errorhandler(403)
    def forbidden(error):
        return jsonify({
            'success': False,
            'message': '权限不足'
        }), 403
    
    @app.errorhandler(404)
    def not_found(error):
        return jsonify({
            'success': False,
            'message': '资源不存在'
        }), 404
    
    @app.errorhandler(500)
    def internal_error(error):
        db.session.rollback()
        return jsonify({
            'success': False,
            'message': '服务器内部错误'
        }), 500


def init_database(app):
    with app.app_context():
        db.create_all()
        print('Database tables created successfully.')
        
        from models import JobCategory
        
        if JobCategory.query.count() == 0:
            default_categories = [
                {'name': '校园兼职', 'name_en': 'campus', 'description': '校园内的兼职工作', 'icon': '🏫', 'sort_order': 1},
                {'name': '家教辅导', 'name_en': 'tutor', 'description': '家教、辅导类工作', 'icon': '📚', 'sort_order': 2},
                {'name': '服务员', 'name_en': 'waiter', 'description': '餐饮服务类工作', 'icon': '🍽️', 'sort_order': 3},
                {'name': '促销员', 'name_en': 'promoter', 'description': '促销、推广类工作', 'icon': '🛒', 'sort_order': 4},
                {'name': '派单员', 'name_en': 'distributor', 'description': '传单派发类工作', 'icon': '📄', 'sort_order': 5},
                {'name': '礼仪模特', 'name_en': 'model', 'description': '礼仪、模特类工作', 'icon': '👗', 'sort_order': 6},
                {'name': '翻译', 'name_en': 'translator', 'description': '翻译类工作', 'icon': '🌍', 'sort_order': 7},
                {'name': '客服', 'name_en': 'customer_service', 'description': '客服类工作', 'icon': '📞', 'sort_order': 8},
                {'name': '技术开发', 'name_en': 'developer', 'description': '技术开发类工作', 'icon': '💻', 'sort_order': 9},
                {'name': '设计', 'name_en': 'designer', 'description': '设计类工作', 'icon': '🎨', 'sort_order': 10},
                {'name': '文案编辑', 'name_en': 'writer', 'description': '文案编辑类工作', 'icon': '✍️', 'sort_order': 11},
                {'name': '其他', 'name_en': 'other', 'description': '其他类型的兼职工作', 'icon': '📋', 'sort_order': 12},
            ]
            
            for cat_data in default_categories:
                category = JobCategory(**cat_data)
                db.session.add(category)
            
            db.session.commit()
            print('Default job categories created successfully.')


app = create_app(os.getenv('FLASK_ENV') or 'default')


@app.route('/')
def index():
    return jsonify({
        'success': True,
        'message': '校园兼职招聘系统 API',
        'version': '1.0.0',
        'docs': '请查看 API 文档使用接口'
    })


@app.route('/health')
def health():
    return jsonify({
        'success': True,
        'status': 'healthy'
    })


if __name__ == '__main__':
    with app.app_context():
        db.create_all()
    
    app.run(host='0.0.0.0', port=5000, debug=True)
