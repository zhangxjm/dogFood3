from flask import Blueprint, request, jsonify
from flask_login import login_required, current_user
from app import db
from app.models import Category, Transaction

categories = Blueprint('categories', __name__)

@categories.route('/', methods=['GET'])
@login_required
def get_categories():
    type_filter = request.args.get('type')
    
    query = Category.query.filter_by(user_id=current_user.id)
    
    if type_filter:
        query = query.filter_by(type=type_filter)
    
    categories = query.order_by(Category.is_default.desc(), Category.name).all()
    
    result = []
    for cat in categories:
        transaction_count = Transaction.query.filter_by(category_id=cat.id, user_id=current_user.id).count()
        result.append({
            'id': cat.id,
            'name': cat.name,
            'type': cat.type,
            'icon': cat.icon,
            'color': cat.color,
            'is_default': cat.is_default,
            'transaction_count': transaction_count
        })
    
    return jsonify(result)

@categories.route('/<int:id>', methods=['GET'])
@login_required
def get_category(id):
    category = Category.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    transaction_count = Transaction.query.filter_by(category_id=id, user_id=current_user.id).count()
    
    return jsonify({
        'id': category.id,
        'name': category.name,
        'type': category.type,
        'icon': category.icon,
        'color': category.color,
        'is_default': category.is_default,
        'transaction_count': transaction_count
    })

@categories.route('/', methods=['POST'])
@login_required
def create_category():
    data = request.get_json()
    
    if not data or not data.get('name') or not data.get('type'):
        return jsonify({'error': '分类名称和类型不能为空'}), 400
    
    if data['type'] not in ['income', 'expense']:
        return jsonify({'error': '分类类型必须是 income 或 expense'}), 400
    
    existing = Category.query.filter_by(
        name=data['name'],
        type=data['type'],
        user_id=current_user.id
    ).first()
    
    if existing:
        return jsonify({'error': '该分类已存在'}), 400
    
    category = Category(
        name=data['name'],
        type=data['type'],
        icon=data.get('icon', 'folder'),
        color=data.get('color', '#409EFF'),
        user_id=current_user.id,
        is_default=False
    )
    
    db.session.add(category)
    db.session.commit()
    
    return jsonify({
        'message': '分类创建成功',
        'category': {
            'id': category.id,
            'name': category.name,
            'type': category.type,
            'icon': category.icon,
            'color': category.color
        }
    }), 201

@categories.route('/<int:id>', methods=['PUT'])
@login_required
def update_category(id):
    category = Category.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    data = request.get_json()
    
    if data.get('name'):
        existing = Category.query.filter(
            Category.id != id,
            Category.name == data['name'],
            Category.type == category.type,
            Category.user_id == current_user.id
        ).first()
        
        if existing:
            return jsonify({'error': '该分类名称已存在'}), 400
        
        category.name = data['name']
    
    if data.get('icon'):
        category.icon = data['icon']
    
    if data.get('color'):
        category.color = data['color']
    
    db.session.commit()
    
    return jsonify({
        'message': '分类更新成功',
        'category': {
            'id': category.id,
            'name': category.name,
            'icon': category.icon,
            'color': category.color
        }
    })

@categories.route('/<int:id>', methods=['DELETE'])
@login_required
def delete_category(id):
    category = Category.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    if category.is_default:
        return jsonify({'error': '不能删除默认分类'}), 400
    
    transaction_count = Transaction.query.filter_by(category_id=id, user_id=current_user.id).count()
    
    if transaction_count > 0:
        return jsonify({
            'error': f'该分类下有 {transaction_count} 条记录，请先删除或移动这些记录'
        }), 400
    
    db.session.delete(category)
    db.session.commit()
    
    return jsonify({'message': '分类删除成功'})
