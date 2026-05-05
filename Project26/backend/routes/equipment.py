from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models import Equipment, User

equipment_bp = Blueprint('equipment', __name__)

@equipment_bp.route('', methods=['GET'])
def list_equipment():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 20, type=int)
    category = request.args.get('category')
    status = request.args.get('status')
    keyword = request.args.get('keyword')
    
    query = Equipment.query
    
    if category:
        query = query.filter_by(category=category)
    if status:
        query = query.filter_by(status=status)
    if keyword:
        query = query.filter(Equipment.name.contains(keyword))
    
    pagination = query.order_by(Equipment.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    return jsonify({
        'success': True,
        'data': {
            'items': [item.to_dict() for item in pagination.items],
            'total': pagination.total,
            'page': page,
            'per_page': per_page
        }
    })

@equipment_bp.route('/categories', methods=['GET'])
def get_categories():
    categories = db.session.query(Equipment.category).distinct().all()
    categories = [c[0] for c in categories]
    
    return jsonify({
        'success': True,
        'data': categories
    })

@equipment_bp.route('/<int:equipment_id>', methods=['GET'])
def get_equipment(equipment_id):
    equipment = Equipment.query.get(equipment_id)
    
    if not equipment:
        return jsonify({'success': False, 'message': '装备不存在'}), 404
    
    return jsonify({
        'success': True,
        'data': equipment.to_dict()
    })

@equipment_bp.route('', methods=['POST'])
@jwt_required()
def create_equipment():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    data = request.get_json()
    
    if not data or not data.get('name') or not data.get('category'):
        return jsonify({'success': False, 'message': '装备名称和分类不能为空'}), 400
    
    equipment = Equipment(
        name=data['name'],
        description=data.get('description'),
        category=data['category'],
        price_per_day=data.get('price_per_day', 0),
        stock=data.get('stock', 0),
        available_quantity=data.get('available_quantity', data.get('stock', 0)),
        image=data.get('image'),
        status=data.get('status', 'available')
    )
    
    db.session.add(equipment)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '创建成功',
        'data': equipment.to_dict()
    }), 201

@equipment_bp.route('/<int:equipment_id>', methods=['PUT'])
@jwt_required()
def update_equipment(equipment_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    equipment = Equipment.query.get(equipment_id)
    
    if not equipment:
        return jsonify({'success': False, 'message': '装备不存在'}), 404
    
    data = request.get_json()
    
    if data.get('name'):
        equipment.name = data['name']
    if data.get('description') is not None:
        equipment.description = data['description']
    if data.get('category'):
        equipment.category = data['category']
    if data.get('price_per_day') is not None:
        equipment.price_per_day = data['price_per_day']
    if data.get('stock') is not None:
        equipment.stock = data['stock']
    if data.get('available_quantity') is not None:
        equipment.available_quantity = data['available_quantity']
    if data.get('image'):
        equipment.image = data['image']
    if data.get('status'):
        equipment.status = data['status']
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '更新成功',
        'data': equipment.to_dict()
    })

@equipment_bp.route('/<int:equipment_id>', methods=['DELETE'])
@jwt_required()
def delete_equipment(equipment_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    equipment = Equipment.query.get(equipment_id)
    
    if not equipment:
        return jsonify({'success': False, 'message': '装备不存在'}), 404
    
    db.session.delete(equipment)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '删除成功'
    })
