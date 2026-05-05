from flask import Blueprint, request, jsonify, current_app
from flask_jwt_extended import jwt_required, get_jwt_identity
from werkzeug.utils import secure_filename
from datetime import datetime, timedelta
import os
from app import db
from app.models import Property, PropertyImage, PropertyAmenity, Booking, User

properties_bp = Blueprint('properties', __name__)

ALLOWED_EXTENSIONS = {'png', 'jpg', 'jpeg', 'gif'}

def allowed_file(filename):
    return '.' in filename and filename.rsplit('.', 1)[1].lower() in ALLOWED_EXTENSIONS

def is_property_available(property_id, check_in, check_out, exclude_booking_id=None):
    bookings = Booking.query.filter(
        Booking.property_id == property_id,
        Booking.status.in_(['pending', 'confirmed', 'checked_in']),
        Booking.check_in < check_out,
        Booking.check_out > check_in
    )
    if exclude_booking_id:
        bookings = bookings.filter(Booking.id != exclude_booking_id)
    return bookings.count() == 0

@properties_bp.route('', methods=['GET'])
def get_properties():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 12, type=int)
    city = request.args.get('city')
    property_type = request.args.get('property_type')
    min_price = request.args.get('min_price', type=float)
    max_price = request.args.get('max_price', type=float)
    guests = request.args.get('guests', type=int)
    is_featured = request.args.get('is_featured', type=bool)
    
    query = Property.query.filter_by(is_active=True)
    
    if city:
        query = query.filter(Property.city.like(f'%{city}%'))
    if property_type:
        query = query.filter(Property.property_type == property_type)
    if min_price:
        query = query.filter(Property.price_per_night >= min_price)
    if max_price:
        query = query.filter(Property.price_per_night <= max_price)
    if guests:
        query = query.filter(Property.max_guests >= guests)
    if is_featured is not None:
        query = query.filter(Property.is_featured == is_featured)
    
    pagination = query.order_by(Property.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    properties = [p.to_dict() for p in pagination.items]
    
    return jsonify({
        'properties': properties,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    }), 200

@properties_bp.route('/<int:property_id>', methods=['GET'])
def get_property(property_id):
    property = Property.query.get(property_id)
    
    if not property or not property.is_active:
        return jsonify({'error': '房源不存在'}), 404
    
    return jsonify(property.to_dict()), 200

@properties_bp.route('/<int:property_id>/availability', methods=['GET'])
def check_availability(property_id):
    property = Property.query.get(property_id)
    
    if not property or not property.is_active:
        return jsonify({'error': '房源不存在'}), 404
    
    check_in_str = request.args.get('check_in')
    check_out_str = request.args.get('check_out')
    
    if not check_in_str or not check_out_str:
        return jsonify({'error': '请提供入住和离店日期'}), 400
    
    try:
        check_in = datetime.strptime(check_in_str, '%Y-%m-%d').date()
        check_out = datetime.strptime(check_out_str, '%Y-%m-%d').date()
    except ValueError:
        return jsonify({'error': '日期格式错误，请使用YYYY-MM-DD'}), 400
    
    if check_in >= check_out:
        return jsonify({'error': '入住日期必须早于离店日期'}), 400
    
    if check_in < datetime.now().date():
        return jsonify({'error': '入住日期不能早于今天'}), 400
    
    available = is_property_available(property_id, check_in, check_out)
    
    if not available:
        return jsonify({
            'available': False,
            'message': '该时间段已被预订'
        }), 200
    
    nights = (check_out - check_in).days
    total_price = (property.price_per_night * nights) + property.cleaning_fee
    
    return jsonify({
        'available': True,
        'check_in': check_in.isoformat(),
        'check_out': check_out.isoformat(),
        'nights': nights,
        'price_per_night': property.price_per_night,
        'cleaning_fee': property.cleaning_fee,
        'total_price': total_price
    }), 200

@properties_bp.route('/cities', methods=['GET'])
def get_cities():
    cities = db.session.query(Property.city).filter(
        Property.is_active == True
    ).distinct().all()
    
    cities_list = [city[0] for city in cities]
    
    return jsonify({
        'cities': cities_list
    }), 200

@properties_bp.route('/types', methods=['GET'])
def get_property_types():
    types = db.session.query(Property.property_type).filter(
        Property.is_active == True
    ).distinct().all()
    
    types_list = [t[0] for t in types]
    
    return jsonify({
        'types': types_list
    }), 200
