import jwt
from datetime import datetime, timedelta
from functools import wraps
from flask import request, jsonify, current_app
from app.models import User
from app import db

def generate_token(user_id, role='user'):
    """生成 JWT 令牌"""
    payload = {
        'user_id': user_id,
        'role': role,
        'exp': datetime.utcnow() + timedelta(hours=24),
        'iat': datetime.utcnow()
    }
    token = jwt.encode(payload, current_app.config['JWT_SECRET_KEY'], algorithm='HS256')
    return token

def verify_token(token):
    """验证 JWT 令牌"""
    try:
        payload = jwt.decode(token, current_app.config['JWT_SECRET_KEY'], algorithms=['HS256'])
        return payload
    except jwt.ExpiredSignatureError:
        return None
    except jwt.InvalidTokenError:
        return None

def token_required(f):
    """登录认证装饰器"""
    @wraps(f)
    def decorated(*args, **kwargs):
        token = None
        
        # 从请求头获取 token
        if 'Authorization' in request.headers:
            auth_header = request.headers['Authorization']
            if auth_header.startswith('Bearer '):
                token = auth_header.split(' ')[1]
        
        # 从请求参数获取 token
        if not token:
            token = request.args.get('token')
        
        if not token:
            return jsonify({'error': '未提供认证令牌', 'code': 401}), 401
        
        try:
            payload = verify_token(token)
            if not payload:
                return jsonify({'error': '令牌无效或已过期', 'code': 401}), 401
            
            user = User.query.get(payload['user_id'])
            if not user:
                return jsonify({'error': '用户不存在', 'code': 401}), 401
            
            if user.status != 'active':
                return jsonify({'error': '用户账户已被禁用', 'code': 403}), 403
            
            # 将用户信息添加到请求对象
            request.current_user = user
            request.user_id = user.id
            request.user_role = user.role
            
        except Exception as e:
            return jsonify({'error': '令牌验证失败', 'message': str(e), 'code': 500}), 500
        
        return f(*args, **kwargs)
    return decorated

def admin_required(f):
    """管理员权限装饰器"""
    @wraps(f)
    @token_required
    def decorated(*args, **kwargs):
        if not hasattr(request, 'user_role') or request.user_role != 'admin':
            return jsonify({'error': '需要管理员权限', 'code': 403}), 403
        return f(*args, **kwargs)
    return decorated
