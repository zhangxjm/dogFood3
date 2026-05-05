from flask import Blueprint, request, jsonify
from flask_jwt_extended import create_access_token, create_refresh_token, jwt_required, get_jwt_identity
from app import db
from app.models.user import User

auth_bp = Blueprint('auth', __name__)

@auth_bp.route('/register', methods=['POST'])
def register():
    data = request.get_json()
    
    if not data or not data.get('username') or not data.get('password'):
        return jsonify({'error': '用户名和密码不能为空'}), 400
    
    existing_user = User.query.filter_by(username=data.get('username')).first()
    if existing_user:
        return jsonify({'error': '用户名已存在'}), 400
    
    if data.get('phone'):
        existing_phone = User.query.filter_by(phone=data.get('phone')).first()
        if existing_phone:
            return jsonify({'error': '手机号已被注册'}), 400
    
    if data.get('email'):
        existing_email = User.query.filter_by(email=data.get('email')).first()
        if existing_email:
            return jsonify({'error': '邮箱已被注册'}), 400
    
    user = User(
        username=data.get('username'),
        nickname=data.get('nickname') or data.get('username'),
        phone=data.get('phone'),
        email=data.get('email'),
        city=data.get('city'),
        location=data.get('location')
    )
    user.set_password(data.get('password'))
    
    db.session.add(user)
    db.session.commit()
    
    access_token = create_access_token(identity=user.id)
    refresh_token = create_refresh_token(identity=user.id)
    
    return jsonify({
        'message': '注册成功',
        'access_token': access_token,
        'refresh_token': refresh_token,
        'user': user.to_dict()
    }), 201

@auth_bp.route('/login', methods=['POST'])
def login():
    data = request.get_json()
    
    if not data or not data.get('username') or not data.get('password'):
        return jsonify({'error': '用户名和密码不能为空'}), 400
    
    user = User.query.filter_by(username=data.get('username')).first()
    if not user:
        user = User.query.filter_by(phone=data.get('username')).first()
    
    if not user or not user.check_password(data.get('password')):
        return jsonify({'error': '用户名或密码错误'}), 401
    
    if not user.is_active:
        return jsonify({'error': '账户已被禁用'}), 403
    
    access_token = create_access_token(identity=user.id)
    refresh_token = create_refresh_token(identity=user.id)
    
    return jsonify({
        'message': '登录成功',
        'access_token': access_token,
        'refresh_token': refresh_token,
        'user': user.to_dict()
    })

@auth_bp.route('/refresh', methods=['POST'])
@jwt_required(refresh=True)
def refresh():
    current_user_id = get_jwt_identity()
    access_token = create_access_token(identity=current_user_id)
    return jsonify({'access_token': access_token})

@auth_bp.route('/logout', methods=['POST'])
@jwt_required(optional=True)
def logout():
    return jsonify({'message': '登出成功'})

@auth_bp.route('/profile', methods=['GET'])
@auth_bp.route('/me', methods=['GET'])
@jwt_required()
def get_profile():
    current_user_id = get_jwt_identity()
    user = User.query.get(current_user_id)
    
    if not user:
        return jsonify({'error': '用户不存在'}), 404
    
    return jsonify({
        'user': user.to_dict()
    })

@auth_bp.route('/profile', methods=['PUT'])
@jwt_required()
def update_profile():
    current_user_id = get_jwt_identity()
    user = User.query.get(current_user_id)
    
    if not user:
        return jsonify({'error': '用户不存在'}), 404
    
    data = request.get_json()
    
    if data.get('nickname'):
        user.nickname = data.get('nickname')
    if data.get('phone'):
        user.phone = data.get('phone')
    if data.get('email'):
        user.email = data.get('email')
    if data.get('avatar'):
        user.avatar = data.get('avatar')
    if data.get('city'):
        user.city = data.get('city')
    if data.get('location'):
        user.location = data.get('location')
    
    db.session.commit()
    
    return jsonify({
        'message': '更新成功',
        'user': user.to_dict()
    })

@auth_bp.route('/password', methods=['PUT'])
@jwt_required()
def change_password():
    current_user_id = get_jwt_identity()
    user = User.query.get(current_user_id)
    
    if not user:
        return jsonify({'error': '用户不存在'}), 404
    
    data = request.get_json()
    
    if not data.get('old_password') or not data.get('new_password'):
        return jsonify({'error': '旧密码和新密码不能为空'}), 400
    
    if not user.check_password(data.get('old_password')):
        return jsonify({'error': '旧密码错误'}), 400
    
    user.set_password(data.get('new_password'))
    db.session.commit()
    
    return jsonify({'message': '密码修改成功'})
