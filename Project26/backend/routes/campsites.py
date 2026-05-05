from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models import Campsite, User

campsites_bp = Blueprint('campsites', __name__)

@campsites_bp.route('', methods=['GET'])
def list_campsites():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    status = request.args.get('status')
    keyword = request.args.get('keyword')
    
    query = Campsite.query
    
    if status:
        query = query.filter_by(status=status)
    if keyword:
        query = query.filter(Campsite.name.contains(keyword) | Campsite.location.contains(keyword))
    
    pagination = query.order_by(Campsite.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    return jsonify({
        'success': True,
        'data': {
            'items': [campsite.to_dict() for campsite in pagination.items],
            'total': pagination.total,
            'page': page,
            'per_page': per_page
        }
    })

@campsites_bp.route('/<int:campsite_id>', methods=['GET'])
def get_campsite(campsite_id):
    campsite = Campsite.query.get(campsite_id)
    
    if not campsite:
        return jsonify({'success': False, 'message': '营地不存在'}), 404
    
    return jsonify({
        'success': True,
        'data': campsite.to_dict()
    })

@campsites_bp.route('', methods=['POST'])
@jwt_required()
def create_campsite():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    data = request.get_json()
    
    if not data or not data.get('name') or not data.get('location'):
        return jsonify({'success': False, 'message': '营地名称和地址不能为空'}), 400
    
    campsite = Campsite(
        name=data['name'],
        description=data.get('description'),
        location=data['location'],
        price_per_session=data.get('price_per_session', 0),
        capacity=data.get('capacity', 10),
        amenities=data.get('amenities', []),
        images=data.get('images', []),
        status=data.get('status', 'available')
    )
    
    db.session.add(campsite)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '创建成功',
        'data': campsite.to_dict()
    }), 201

@campsites_bp.route('/<int:campsite_id>', methods=['PUT'])
@jwt_required()
def update_campsite(campsite_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    campsite = Campsite.query.get(campsite_id)
    
    if not campsite:
        return jsonify({'success': False, 'message': '营地不存在'}), 404
    
    data = request.get_json()
    
    if data.get('name'):
        campsite.name = data['name']
    if data.get('description') is not None:
        campsite.description = data['description']
    if data.get('location'):
        campsite.location = data['location']
    if data.get('price_per_session') is not None:
        campsite.price_per_session = data['price_per_session']
    if data.get('capacity') is not None:
        campsite.capacity = data['capacity']
    if data.get('amenities') is not None:
        campsite.amenities = data['amenities']
    if data.get('images') is not None:
        campsite.images = data['images']
    if data.get('status'):
        campsite.status = data['status']
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '更新成功',
        'data': campsite.to_dict()
    })

@campsites_bp.route('/<int:campsite_id>', methods=['DELETE'])
@jwt_required()
def delete_campsite(campsite_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    campsite = Campsite.query.get(campsite_id)
    
    if not campsite:
        return jsonify({'success': False, 'message': '营地不存在'}), 404
    
    db.session.delete(campsite)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '删除成功'
    })
