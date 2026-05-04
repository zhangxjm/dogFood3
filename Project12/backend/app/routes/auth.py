from flask import Blueprint, request, jsonify, session
from flask_login import login_user, logout_user, login_required, current_user
from app import db
from app.models import User, Category

auth = Blueprint('auth', __name__)

def init_default_categories(user):
    default_income_categories = [
        {'name': '工资', 'icon': 'money', 'color': '#67C23A'},
        {'name': '奖金', 'icon': 'present', 'color': '#E6A23C'},
        {'name': '投资收益', 'icon': 'trend-chart', 'color': '#409EFF'},
        {'name': '其他收入', 'icon': 'wallet', 'color': '#909399'},
    ]
    
    default_expense_categories = [
        {'name': '餐饮', 'icon': 'knife-fork', 'color': '#F56C6C'},
        {'name': '交通', 'icon': 'van', 'color': '#E6A23C'},
        {'name': '购物', 'icon': 'shopping-bag', 'color': '#409EFF'},
        {'name': '娱乐', 'icon': 'video-camera', 'color': '#67C23A'},
        {'name': '住房', 'icon': 'office-building', 'color': '#909399'},
        {'name': '医疗', 'icon': 'medkit', 'color': '#F56C6C'},
        {'name': '教育', 'icon': 'reading', 'color': '#409EFF'},
        {'name': '其他支出', 'icon': 'more', 'color': '#909399'},
    ]
    
    for cat in default_income_categories:
        category = Category(
            name=cat['name'],
            type='income',
            icon=cat['icon'],
            color=cat['color'],
            user_id=user.id,
            is_default=True
        )
        db.session.add(category)
    
    for cat in default_expense_categories:
        category = Category(
            name=cat['name'],
            type='expense',
            icon=cat['icon'],
            color=cat['color'],
            user_id=user.id,
            is_default=True
        )
        db.session.add(category)
    
    db.session.commit()

@auth.route('/register', methods=['POST'])
def register():
    data = request.get_json()
    
    if not data or not data.get('username') or not data.get('password'):
        return jsonify({'error': '用户名和密码不能为空'}), 400
    
    if User.query.filter_by(username=data['username']).first():
        return jsonify({'error': '用户名已存在'}), 400
    
    user = User(username=data['username'])
    user.set_password(data['password'])
    db.session.add(user)
    db.session.commit()
    
    init_default_categories(user)
    
    return jsonify({'message': '注册成功', 'user': {'id': user.id, 'username': user.username}}), 201

@auth.route('/login', methods=['POST'])
def login():
    data = request.get_json()
    
    if not data or not data.get('username') or not data.get('password'):
        return jsonify({'error': '用户名和密码不能为空'}), 400
    
    user = User.query.filter_by(username=data['username']).first()
    
    if not user or not user.check_password(data['password']):
        return jsonify({'error': '用户名或密码错误'}), 401
    
    login_user(user, remember=True)
    session.permanent = True
    
    return jsonify({
        'message': '登录成功',
        'user': {
            'id': user.id,
            'username': user.username
        }
    })

@auth.route('/logout', methods=['POST'])
@login_required
def logout():
    logout_user()
    return jsonify({'message': '已登出'})

@auth.route('/me', methods=['GET'])
@login_required
def get_current_user():
    return jsonify({
        'id': current_user.id,
        'username': current_user.username
    })

@auth.route('/change-password', methods=['POST'])
@login_required
def change_password():
    data = request.get_json()
    
    if not data or not data.get('old_password') or not data.get('new_password'):
        return jsonify({'error': '请提供旧密码和新密码'}), 400
    
    if not current_user.check_password(data['old_password']):
        return jsonify({'error': '旧密码错误'}), 400
    
    current_user.set_password(data['new_password'])
    db.session.commit()
    
    return jsonify({'message': '密码修改成功'})
