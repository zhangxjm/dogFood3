from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models import Order, OrderItem, Session, Equipment, User
from datetime import datetime
import uuid

orders_bp = Blueprint('orders', __name__)

def generate_order_no():
    return f'ORD{datetime.now().strftime("%Y%m%d%H%M%S")}{uuid.uuid4().hex[:4].upper()}'

@orders_bp.route('', methods=['GET'])
@jwt_required()
def list_orders():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    status = request.args.get('status')
    order_no = request.args.get('order_no')
    
    query = Order.query
    
    if current_user.role != 'admin':
        query = query.filter_by(user_id=user_id)
    
    if status:
        query = query.filter_by(status=status)
    if order_no:
        query = query.filter(Order.order_no.contains(order_no))
    
    pagination = query.order_by(Order.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    return jsonify({
        'success': True,
        'data': {
            'items': [order.to_dict() for order in pagination.items],
            'total': pagination.total,
            'page': page,
            'per_page': per_page
        }
    })

@orders_bp.route('/<int:order_id>', methods=['GET'])
@jwt_required()
def get_order(order_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    order = Order.query.get(order_id)
    
    if not order:
        return jsonify({'success': False, 'message': '订单不存在'}), 404
    
    if current_user.role != 'admin' and order.user_id != user_id:
        return jsonify({'success': False, 'message': '无权限查看该订单'}), 403
    
    return jsonify({
        'success': True,
        'data': order.to_dict()
    })

@orders_bp.route('', methods=['POST'])
@jwt_required()
def create_order():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    data = request.get_json()
    
    if not data or not data.get('items') or len(data.get('items', [])) == 0:
        return jsonify({'success': False, 'message': '订单项不能为空'}), 400
    
    if not data.get('contact_name') or not data.get('contact_phone'):
        return jsonify({'success': False, 'message': '联系人信息不能为空'}), 400
    
    order_no = generate_order_no()
    total_amount = 0
    order_items = []
    
    for item_data in data['items']:
        if item_data.get('item_type') == 'session':
            session = Session.query.get(item_data.get('session_id'))
            if not session:
                return jsonify({'success': False, 'message': f'场次不存在: {item_data.get("session_id")}'}), 400
            if session.available_slots < item_data.get('quantity', 1):
                return jsonify({'success': False, 'message': f'场次 {session.time_slot} 可用名额不足'}), 400
            
            price = session.price
            quantity = item_data.get('quantity', 1)
            subtotal = price * quantity
            total_amount += subtotal
            
            order_items.append({
                'item_type': 'session',
                'session_id': session.id,
                'quantity': quantity,
                'price': price,
                'subtotal': subtotal
            })
        
        elif item_data.get('item_type') == 'equipment':
            equipment = Equipment.query.get(item_data.get('equipment_id'))
            if not equipment:
                return jsonify({'success': False, 'message': f'装备不存在: {item_data.get("equipment_id")}'}), 400
            if equipment.available_quantity < item_data.get('quantity', 1):
                return jsonify({'success': False, 'message': f'装备 {equipment.name} 库存不足'}), 400
            
            rental_days = item_data.get('rental_days', 1)
            price = equipment.price_per_day
            quantity = item_data.get('quantity', 1)
            subtotal = price * quantity * rental_days
            total_amount += subtotal
            
            order_items.append({
                'item_type': 'equipment',
                'equipment_id': equipment.id,
                'quantity': quantity,
                'price': price,
                'subtotal': subtotal,
                'rental_days': rental_days
            })
    
    order = Order(
        order_no=order_no,
        user_id=user_id,
        total_amount=total_amount,
        status='pending',
        contact_name=data['contact_name'],
        contact_phone=data['contact_phone'],
        remark=data.get('remark')
    )
    
    db.session.add(order)
    db.session.flush()
    
    for item_data in order_items:
        order_item = OrderItem(
            order_id=order.id,
            **item_data
        )
        db.session.add(order_item)
        
        if item_data['item_type'] == 'session':
            session = Session.query.get(item_data['session_id'])
            session.available_slots -= item_data['quantity']
        
        elif item_data['item_type'] == 'equipment':
            equipment = Equipment.query.get(item_data['equipment_id'])
            equipment.available_quantity -= item_data['quantity']
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '订单创建成功',
        'data': order.to_dict()
    }), 201

@orders_bp.route('/<int:order_id>/pay', methods=['POST'])
@jwt_required()
def pay_order(order_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    order = Order.query.get(order_id)
    
    if not order:
        return jsonify({'success': False, 'message': '订单不存在'}), 404
    
    if current_user.role != 'admin' and order.user_id != user_id:
        return jsonify({'success': False, 'message': '无权限操作该订单'}), 403
    
    if order.status != 'pending':
        return jsonify({'success': False, 'message': '订单状态不正确，无法支付'}), 400
    
    data = request.get_json()
    order.status = 'paid'
    order.payment_method = data.get('payment_method', 'online')
    order.paid_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '支付成功',
        'data': order.to_dict()
    })

@orders_bp.route('/<int:order_id>/cancel', methods=['POST'])
@jwt_required()
def cancel_order(order_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    order = Order.query.get(order_id)
    
    if not order:
        return jsonify({'success': False, 'message': '订单不存在'}), 404
    
    if current_user.role != 'admin' and order.user_id != user_id:
        return jsonify({'success': False, 'message': '无权限操作该订单'}), 403
    
    if order.status not in ['pending', 'paid']:
        return jsonify({'success': False, 'message': '订单状态不正确，无法取消'}), 400
    
    for item in order.order_items:
        if item.item_type == 'session':
            session = Session.query.get(item.session_id)
            if session:
                session.available_slots += item.quantity
        
        elif item.item_type == 'equipment':
            equipment = Equipment.query.get(item.equipment_id)
            if equipment:
                equipment.available_quantity += item.quantity
    
    order.status = 'cancelled'
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '订单已取消',
        'data': order.to_dict()
    })

@orders_bp.route('/<int:order_id>/status', methods=['PUT'])
@jwt_required()
def update_order_status(order_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    order = Order.query.get(order_id)
    
    if not order:
        return jsonify({'success': False, 'message': '订单不存在'}), 404
    
    data = request.get_json()
    new_status = data.get('status')
    
    valid_statuses = ['pending', 'paid', 'completed', 'cancelled', 'refunded']
    if new_status not in valid_statuses:
        return jsonify({'success': False, 'message': '无效的订单状态'}), 400
    
    order.status = new_status
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '订单状态已更新',
        'data': order.to_dict()
    })
