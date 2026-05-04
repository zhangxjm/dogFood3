from flask import Blueprint, request, jsonify
from app import db, bcrypt
from app.models import User, Member
from app.utils.jwt import generate_token, token_required
from datetime import datetime

auth_bp = Blueprint('auth', __name__)

@auth_bp.route('/register', methods=['POST'])
def register():
    """用户注册"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    username = data.get('username')
    password = data.get('password')
    phone = data.get('phone')
    email = data.get('email')
    
    if not username or not password:
        return jsonify({'error': '用户名和密码不能为空', 'code': 400}), 400
    
    # 检查用户名是否已存在
    existing_user = User.query.filter_by(username=username).first()
    if existing_user:
        return jsonify({'error': '用户名已存在', 'code': 400}), 400
    
    # 检查手机号是否已存在
    if phone:
        existing_phone = User.query.filter_by(phone=phone).first()
        if existing_phone:
            return jsonify({'error': '手机号已被注册', 'code': 400}), 400
    
    # 检查邮箱是否已存在
    if email:
        existing_email = User.query.filter_by(email=email).first()
        if existing_email:
            return jsonify({'error': '邮箱已被注册', 'code': 400}), 400
    
    try:
        # 创建用户
        new_user = User(
            username=username,
            phone=phone,
            email=email,
            password_hash=bcrypt.generate_password_hash(password).decode('utf-8'),
            role='user',
            status='active'
        )
        db.session.add(new_user)
        db.session.flush()  # 获取 user_id
        
        # 创建会员信息
        new_member = Member(
            user_id=new_user.id,
            member_level='普通会员',
            status='active'
        )
        db.session.add(new_member)
        db.session.commit()
        
        # 生成 token
        token = generate_token(new_user.id, new_user.role)
        
        return jsonify({
            'message': '注册成功',
            'code': 200,
            'data': {
                'token': token,
                'user': {
                    'id': new_user.id,
                    'username': new_user.username,
                    'phone': new_user.phone,
                    'email': new_user.email,
                    'role': new_user.role
                }
            }
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '注册失败', 'message': str(e), 'code': 500}), 500

@auth_bp.route('/login', methods=['POST'])
def login():
    """用户登录"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    username = data.get('username')
    password = data.get('password')
    
    if not username or not password:
        return jsonify({'error': '用户名和密码不能为空', 'code': 400}), 400
    
    # 查找用户
    user = User.query.filter_by(username=username).first()
    
    # 如果用户名不存在，尝试用手机号查找
    if not user and username.isdigit():
        user = User.query.filter_by(phone=username).first()
    
    if not user:
        return jsonify({'error': '用户不存在', 'code': 401}), 401
    
    # 验证密码
    if not bcrypt.check_password_hash(user.password_hash, password):
        return jsonify({'error': '密码错误', 'code': 401}), 401
    
    # 检查用户状态
    if user.status != 'active':
        return jsonify({'error': '用户账户已被禁用', 'code': 403}), 403
    
    # 生成 token
    token = generate_token(user.id, user.role)
    
    # 获取会员信息
    member = Member.query.filter_by(user_id=user.id).first()
    
    return jsonify({
        'message': '登录成功',
        'code': 200,
        'data': {
            'token': token,
            'user': {
                'id': user.id,
                'username': user.username,
                'phone': user.phone,
                'email': user.email,
                'role': user.role,
                'avatar': user.avatar
            },
            'member': member.to_dict() if member else None
        }
    }), 200

@auth_bp.route('/profile', methods=['GET'])
@token_required
def get_profile():
    """获取用户信息"""
    user = request.current_user
    member = Member.query.filter_by(user_id=user.id).first()
    
    return jsonify({
        'code': 200,
        'data': {
            'user': user.to_dict(),
            'member': member.to_dict() if member else None
        }
    }), 200

@auth_bp.route('/profile', methods=['PUT'])
@token_required
def update_profile():
    """更新用户信息"""
    user = request.current_user
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    try:
        # 更新用户基本信息
        if 'phone' in data and data['phone'] != user.phone:
            existing = User.query.filter_by(phone=data['phone']).first()
            if existing and existing.id != user.id:
                return jsonify({'error': '手机号已被使用', 'code': 400}), 400
            user.phone = data['phone']
        
        if 'email' in data and data['email'] != user.email:
            existing = User.query.filter_by(email=data['email']).first()
            if existing and existing.id != user.id:
                return jsonify({'error': '邮箱已被使用', 'code': 400}), 400
            user.email = data['email']
        
        if 'avatar' in data:
            user.avatar = data['avatar']
        
        # 更新会员信息
        member = Member.query.filter_by(user_id=user.id).first()
        if member:
            if 'real_name' in data:
                member.real_name = data['real_name']
            if 'gender' in data:
                member.gender = data['gender']
            if 'birth_date' in data:
                member.birth_date = data['birth_date']
            if 'height' in data:
                member.height = data['height']
            if 'weight' in data:
                member.weight = data['weight']
            if 'fitness_goal' in data:
                member.fitness_goal = data['fitness_goal']
            if 'emergency_contact' in data:
                member.emergency_contact = data['emergency_contact']
            if 'emergency_phone' in data:
                member.emergency_phone = data['emergency_phone']
        
        db.session.commit()
        
        return jsonify({
            'message': '更新成功',
            'code': 200,
            'data': {
                'user': user.to_dict(),
                'member': member.to_dict() if member else None
            }
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '更新失败', 'message': str(e), 'code': 500}), 500

@auth_bp.route('/change-password', methods=['POST'])
@token_required
def change_password():
    """修改密码"""
    user = request.current_user
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    old_password = data.get('old_password')
    new_password = data.get('new_password')
    
    if not old_password or not new_password:
        return jsonify({'error': '旧密码和新密码不能为空', 'code': 400}), 400
    
    # 验证旧密码
    if not bcrypt.check_password_hash(user.password_hash, old_password):
        return jsonify({'error': '旧密码错误', 'code': 401}), 401
    
    try:
        # 更新密码
        user.password_hash = bcrypt.generate_password_hash(new_password).decode('utf-8')
        db.session.commit()
        
        return jsonify({
            'message': '密码修改成功',
            'code': 200
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '密码修改失败', 'message': str(e), 'code': 500}), 500

@auth_bp.route('/logout', methods=['POST'])
@token_required
def logout():
    """用户登出"""
    return jsonify({
        'message': '登出成功',
        'code': 200
    }), 200
