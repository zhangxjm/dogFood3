from functools import wraps
from flask import jsonify
from flask_jwt_extended import verify_jwt_in_request, get_jwt_identity
from models import User


def login_required(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        try:
            verify_jwt_in_request()
            user_id = get_jwt_identity()
            user = User.query.get(user_id)
            if not user or not user.is_active:
                return jsonify({
                    'success': False,
                    'message': '用户不存在或已被禁用'
                }), 401
            return fn(*args, **kwargs)
        except Exception as e:
            return jsonify({
                'success': False,
                'message': '请先登录'
            }), 401
    return wrapper


def role_required(*roles):
    def decorator(fn):
        @wraps(fn)
        @login_required
        def wrapper(*args, **kwargs):
            user_id = get_jwt_identity()
            user = User.query.get(user_id)
            if not user or user.role not in roles:
                return jsonify({
                    'success': False,
                    'message': f'权限不足，需要角色: {", ".join(roles)}'
                }), 403
            return fn(*args, **kwargs)
        return wrapper
    return decorator


def get_current_user():
    try:
        verify_jwt_in_request()
        user_id = get_jwt_identity()
        return User.query.get(user_id)
    except Exception:
        return None
