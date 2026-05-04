from flask import Blueprint, request, jsonify
from app import db, bcrypt
from app.models import User, Member
from app.utils.jwt import token_required, admin_required

user_bp = Blueprint('user', __name__)

@user_bp.route('/profile', methods=['GET'])
@token_required
def get_profile():
    """获取用户信息"""
    try:
        user = request.current_user
        member = Member.query.filter_by(user_id=user.id).first()
        
        user_dict = user.to_dict()
        if member:
            user_dict['member'] = member.to_dict()
        
        return jsonify({
            'code': 200,
            'data': user_dict
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取用户信息失败', 'message': str(e), 'code': 500}), 500

@user_bp.route('/profile', methods=['PUT'])
@token_required
def update_profile():
    """更新用户信息"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    try:
        user = request.current_user
        member = Member.query.filter_by(user_id=user.id).first()
        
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
        
        user_dict = user.to_dict()
        if member:
            user_dict['member'] = member.to_dict()
        
        return jsonify({
            'message': '更新成功',
            'code': 200,
            'data': user_dict
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '更新用户信息失败', 'message': str(e), 'code': 500}), 500

@user_bp.route('/change-password', methods=['POST'])
@token_required
def change_password():
    """修改密码"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    old_password = data.get('old_password')
    new_password = data.get('new_password')
    
    if not old_password or not new_password:
        return jsonify({'error': '旧密码和新密码不能为空', 'code': 400}), 400
    
    try:
        user = request.current_user
        
        # 验证旧密码
        if not bcrypt.check_password_hash(user.password_hash, old_password):
            return jsonify({'error': '旧密码错误', 'code': 401}), 401
        
        # 更新密码
        user.password_hash = bcrypt.generate_password_hash(new_password).decode('utf-8')
        db.session.commit()
        
        return jsonify({
            'message': '密码修改成功',
            'code': 200
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '修改密码失败', 'message': str(e), 'code': 500}), 500
