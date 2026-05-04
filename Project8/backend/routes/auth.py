from flask import Blueprint, request, jsonify
from flask_jwt_extended import create_access_token, create_refresh_token, get_jwt_identity, jwt_required
from models import db, User
from utils.decorators import login_required

auth_bp = Blueprint('auth', __name__)


@auth_bp.route('/register', methods=['POST'])
def register():
    data = request.get_json()
    
    if not data or not data.get('username') or not data.get('email') or not data.get('password'):
        return jsonify({
            'success': False,
            'message': '用户名、邮箱和密码为必填项'
        }), 400
    
    if User.query.filter_by(username=data['username']).first():
        return jsonify({
            'success': False,
            'message': '用户名已存在'
        }), 400
    
    if User.query.filter_by(email=data['email']).first():
        return jsonify({
            'success': False,
            'message': '邮箱已被注册'
        }), 400
    
    role = data.get('role', 'student')
    if role not in ['student', 'company']:
        role = 'student'
    
    user = User(
        username=data['username'],
        email=data['email'],
        role=role
    )
    user.password = data['password']
    
    if role == 'company' and data.get('company_name'):
        user.company_name = data['company_name']
    
    db.session.add(user)
    db.session.commit()
    
    access_token = create_access_token(identity=user.id)
    refresh_token = create_refresh_token(identity=user.id)
    
    return jsonify({
        'success': True,
        'message': '注册成功',
        'data': {
            'access_token': access_token,
            'refresh_token': refresh_token,
            'user': user.to_dict()
        }
    }), 201


@auth_bp.route('/login', methods=['POST'])
def login():
    data = request.get_json()
    
    if not data or not data.get('username') or not data.get('password'):
        return jsonify({
            'success': False,
            'message': '用户名和密码为必填项'
        }), 400
    
    user = User.query.filter_by(username=data['username']).first()
    if not user:
        user = User.query.filter_by(email=data['username']).first()
    
    if not user or not user.verify_password(data['password']):
        return jsonify({
            'success': False,
            'message': '用户名或密码错误'
        }), 401
    
    if not user.is_active:
        return jsonify({
            'success': False,
            'message': '账户已被禁用，请联系管理员'
        }), 403
    
    access_token = create_access_token(identity=user.id)
    refresh_token = create_refresh_token(identity=user.id)
    
    return jsonify({
        'success': True,
        'message': '登录成功',
        'data': {
            'access_token': access_token,
            'refresh_token': refresh_token,
            'user': user.to_dict()
        }
    }), 200


@auth_bp.route('/refresh', methods=['POST'])
@jwt_required(refresh=True)
def refresh():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    
    if not user or not user.is_active:
        return jsonify({
            'success': False,
            'message': '用户不存在或已被禁用'
        }), 401
    
    access_token = create_access_token(identity=user_id)
    
    return jsonify({
        'success': True,
        'message': 'Token刷新成功',
        'data': {
            'access_token': access_token
        }
    }), 200


@auth_bp.route('/profile', methods=['GET'])
@login_required
def profile():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    
    return jsonify({
        'success': True,
        'data': user.to_dict(include_sensitive=True)
    }), 200


@auth_bp.route('/profile', methods=['PUT'])
@login_required
def update_profile():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    data = request.get_json()
    
    allowed_fields = ['phone', 'real_name', 'avatar']
    if user.role == 'company':
        allowed_fields.extend(['company_name', 'company_desc'])
    
    for field in allowed_fields:
        if field in data:
            setattr(user, field, data[field])
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '资料更新成功',
        'data': user.to_dict()
    }), 200


@auth_bp.route('/change-password', methods=['POST'])
@login_required
def change_password():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    data = request.get_json()
    
    if not data.get('old_password') or not data.get('new_password'):
        return jsonify({
            'success': False,
            'message': '旧密码和新密码为必填项'
        }), 400
    
    if not user.verify_password(data['old_password']):
        return jsonify({
            'success': False,
            'message': '旧密码错误'
        }), 400
    
    user.password = data['new_password']
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '密码修改成功'
    }), 200
