from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from datetime import datetime
from app import db
from app.models import Booking, Property, User
from app.routes.properties import is_property_available

bookings_bp = Blueprint('bookings', __name__)

@bookings_bp.route('', methods=['POST'])
@jwt_required()
def create_booking():
    user_id = get_jwt_identity()
    data = request.get_json()
    
    property_id = data.get('property_id')
    check_in_str = data.get('check_in')
    check_out_str = data.get('check_out')
    guests = data.get('guests', 1)
    
    if not property_id or not check_in_str or not check_out_str:
        return jsonify({'error': '缺少必要字段'}), 400
    
    try:
        check_in = datetime.strptime(check_in_str, '%Y-%m-%d').date()
        check_out = datetime.strptime(check_out_str, '%Y-%m-%d').date()
    except ValueError:
        return jsonify({'error': '日期格式错误，请使用YYYY-MM-DD'}), 400
    
    if check_in >= check_out:
        return jsonify({'error': '入住日期必须早于离店日期'}), 400
    
    if check_in < datetime.now().date():
        return jsonify({'error': '入住日期不能早于今天'}), 400
    
    property = Property.query.get(property_id)
    if not property or not property.is_active:
        return jsonify({'error': '房源不存在'}), 404
    
    if guests > property.max_guests:
        return jsonify({'error': f'该房源最多容纳{property.max_guests}位客人'}), 400
    
    if not is_property_available(property_id, check_in, check_out):
        return jsonify({'error': '该时间段已被预订'}), 400
    
    nights = (check_out - check_in).days
    total_price = (property.price_per_night * nights) + property.cleaning_fee
    
    booking = Booking(
        property_id=property_id,
        guest_id=user_id,
        check_in=check_in,
        check_out=check_out,
        guests=guests,
        total_price=total_price,
        status='pending',
        special_requests=data.get('special_requests')
    )
    
    db.session.add(booking)
    db.session.commit()
    
    return jsonify({
        'message': '预订创建成功',
        'booking': booking.to_dict()
    }), 201

@bookings_bp.route('/my', methods=['GET'])
@jwt_required()
def get_my_bookings():
    user_id = get_jwt_identity()
    status = request.args.get('status')
    
    query = Booking.query.filter_by(guest_id=user_id)
    
    if status:
        query = query.filter_by(status=status)
    
    bookings = query.order_by(Booking.created_at.desc()).all()
    
    return jsonify({
        'bookings': [b.to_dict() for b in bookings]
    }), 200

@bookings_bp.route('/<int:booking_id>', methods=['GET'])
@jwt_required()
def get_booking(booking_id):
    user_id = get_jwt_identity()
    booking = Booking.query.get(booking_id)
    
    if not booking:
        return jsonify({'error': '预订不存在'}), 404
    
    if booking.guest_id != user_id and booking.property.host_id != user_id:
        return jsonify({'error': '无权访问该预订'}), 403
    
    return jsonify(booking.to_dict()), 200

@bookings_bp.route('/<int:booking_id>/cancel', methods=['POST'])
@jwt_required()
def cancel_booking(booking_id):
    user_id = get_jwt_identity()
    booking = Booking.query.get(booking_id)
    
    if not booking:
        return jsonify({'error': '预订不存在'}), 404
    
    if booking.guest_id != user_id:
        return jsonify({'error': '无权取消该预订'}), 403
    
    if booking.status not in ['pending', 'confirmed']:
        return jsonify({'error': '该预订无法取消'}), 400
    
    booking.status = 'cancelled'
    db.session.commit()
    
    return jsonify({
        'message': '预订已取消',
        'booking': booking.to_dict()
    }), 200
