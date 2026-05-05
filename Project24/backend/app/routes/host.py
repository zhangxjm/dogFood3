from flask import Blueprint, request, jsonify, current_app
from flask_jwt_extended import jwt_required, get_jwt_identity
from werkzeug.utils import secure_filename
from datetime import datetime
import os
import uuid
from app import db
from app.models import Property, PropertyImage, PropertyAmenity, Booking, User

host_bp = Blueprint('host', __name__)

ALLOWED_EXTENSIONS = {'png', 'jpg', 'jpeg', 'gif'}

def allowed_file(filename):
    return '.' in filename and filename.rsplit('.', 1)[1].lower() in ALLOWED_EXTENSIONS

def save_image(file):
    if not file or not allowed_file(file.filename):
        return None
    
    filename = secure_filename(file.filename)
    ext = filename.rsplit('.', 1)[1].lower() if '.' in filename else 'jpg'
    new_filename = f"{uuid.uuid4()}.{ext}"
    
    upload_folder = current_app.config['UPLOAD_FOLDER']
    if not os.path.exists(upload_folder):
        os.makedirs(upload_folder)
    
    properties_folder = os.path.join(upload_folder, 'properties')
    if not os.path.exists(properties_folder):
        os.makedirs(properties_folder)
    
    file_path = os.path.join(properties_folder, new_filename)
    file.save(file_path)
    
    return f'/uploads/properties/{new_filename}'

@host_bp.route('/properties', methods=['GET'])
@jwt_required()
def get_host_properties():
    user_id = get_jwt_identity()
    
    properties = Property.query.filter_by(host_id=user_id).order_by(
        Property.created_at.desc()
    ).all()
    
    return jsonify({
        'properties': [p.to_dict() for p in properties]
    }), 200

@host_bp.route('/properties', methods=['POST'])
@jwt_required()
def create_property():
    user_id = get_jwt_identity()
    
    data = request.form
    files = request.files.getlist('images')
    
    if not data.get('title') or not data.get('location') or not data.get('city'):
        return jsonify({'error': '缺少必要字段'}), 400
    
    property = Property(
        title=data.get('title'),
        description=data.get('description'),
        location=data.get('location'),
        city=data.get('city'),
        address=data.get('address'),
        property_type=data.get('property_type', 'apartment'),
        rooms=int(data.get('rooms', 1)),
        bathrooms=int(data.get('bathrooms', 1)),
        max_guests=int(data.get('max_guests', 2)),
        price_per_night=float(data.get('price_per_night', 0)),
        cleaning_fee=float(data.get('cleaning_fee', 0)),
        is_active=data.get('is_active', 'true').lower() == 'true',
        is_featured=False,
        host_id=user_id
    )
    
    db.session.add(property)
    db.session.flush()
    
    for i, file in enumerate(files):
        if file and file.filename:
            image_url = save_image(file)
            if image_url:
                property_image = PropertyImage(
                    property_id=property.id,
                    image_url=image_url,
                    is_primary=(i == 0)
                )
                db.session.add(property_image)
    
    amenities = request.form.getlist('amenities')
    if not amenities:
        amenities_str = data.get('amenities')
        if amenities_str:
            amenities = [a.strip() for a in amenities_str.split(',')]
    
    for amenity in amenities:
        if amenity:
            prop_amenity = PropertyAmenity(
                property_id=property.id,
                amenity=amenity
            )
            db.session.add(prop_amenity)
    
    db.session.commit()
    
    return jsonify({
        'message': '房源创建成功',
        'property': property.to_dict()
    }), 201

@host_bp.route('/properties/<int:property_id>', methods=['PUT'])
@jwt_required()
def update_property(property_id):
    user_id = get_jwt_identity()
    
    property = Property.query.get(property_id)
    if not property:
        return jsonify({'error': '房源不存在'}), 404
    
    if property.host_id != user_id:
        return jsonify({'error': '无权修改该房源'}), 403
    
    data = request.form
    files = request.files.getlist('images')
    
    if data.get('title'):
        property.title = data.get('title')
    if data.get('description') is not None:
        property.description = data.get('description')
    if data.get('location'):
        property.location = data.get('location')
    if data.get('city'):
        property.city = data.get('city')
    if data.get('address') is not None:
        property.address = data.get('address')
    if data.get('property_type'):
        property.property_type = data.get('property_type')
    if data.get('rooms'):
        property.rooms = int(data.get('rooms'))
    if data.get('bathrooms'):
        property.bathrooms = int(data.get('bathrooms'))
    if data.get('max_guests'):
        property.max_guests = int(data.get('max_guests'))
    if data.get('price_per_night'):
        property.price_per_night = float(data.get('price_per_night'))
    if data.get('cleaning_fee') is not None:
        property.cleaning_fee = float(data.get('cleaning_fee'))
    if data.get('is_active'):
        property.is_active = data.get('is_active').lower() == 'true'
    
    for file in files:
        if file and file.filename:
            image_url = save_image(file)
            if image_url:
                property_image = PropertyImage(
                    property_id=property.id,
                    image_url=image_url,
                    is_primary=False
                )
                db.session.add(property_image)
    
    if data.get('amenities'):
        PropertyAmenity.query.filter_by(property_id=property.id).delete()
        amenities_str = data.get('amenities')
        if amenities_str:
            amenities = [a.strip() for a in amenities_str.split(',')]
            for amenity in amenities:
                if amenity:
                    prop_amenity = PropertyAmenity(
                        property_id=property.id,
                        amenity=amenity
                    )
                    db.session.add(prop_amenity)
    
    db.session.commit()
    
    return jsonify({
        'message': '房源更新成功',
        'property': property.to_dict()
    }), 200

@host_bp.route('/properties/<int:property_id>', methods=['DELETE'])
@jwt_required()
def delete_property(property_id):
    user_id = get_jwt_identity()
    
    property = Property.query.get(property_id)
    if not property:
        return jsonify({'error': '房源不存在'}), 404
    
    if property.host_id != user_id:
        return jsonify({'error': '无权删除该房源'}), 403
    
    active_bookings = Booking.query.filter(
        Booking.property_id == property_id,
        Booking.status.in_(['pending', 'confirmed', 'checked_in'])
    ).first()
    
    if active_bookings:
        return jsonify({'error': '该房源有活跃预订，无法删除'}), 400
    
    db.session.delete(property)
    db.session.commit()
    
    return jsonify({
        'message': '房源删除成功'
    }), 200

@host_bp.route('/bookings', methods=['GET'])
@jwt_required()
def get_host_bookings():
    user_id = get_jwt_identity()
    status = request.args.get('status')
    
    query = Booking.query.join(Property).filter(
        Property.host_id == user_id
    )
    
    if status:
        query = query.filter(Booking.status == status)
    
    bookings = query.order_by(Booking.created_at.desc()).all()
    
    return jsonify({
        'bookings': [b.to_dict() for b in bookings]
    }), 200

@host_bp.route('/bookings/<int:booking_id>/confirm', methods=['POST'])
@jwt_required()
def confirm_booking(booking_id):
    user_id = get_jwt_identity()
    
    booking = Booking.query.get(booking_id)
    if not booking:
        return jsonify({'error': '预订不存在'}), 404
    
    if booking.property.host_id != user_id:
        return jsonify({'error': '无权操作该预订'}), 403
    
    if booking.status != 'pending':
        return jsonify({'error': '只能确认待处理的预订'}), 400
    
    booking.status = 'confirmed'
    db.session.commit()
    
    return jsonify({
        'message': '预订已确认',
        'booking': booking.to_dict()
    }), 200

@host_bp.route('/bookings/<int:booking_id>/checkin', methods=['POST'])
@jwt_required()
def checkin_booking(booking_id):
    user_id = get_jwt_identity()
    
    booking = Booking.query.get(booking_id)
    if not booking:
        return jsonify({'error': '预订不存在'}), 404
    
    if booking.property.host_id != user_id:
        return jsonify({'error': '无权操作该预订'}), 403
    
    if booking.status != 'confirmed':
        return jsonify({'error': '只能为已确认的预订办理入住'}), 400
    
    booking.status = 'checked_in'
    db.session.commit()
    
    return jsonify({
        'message': '入住办理成功',
        'booking': booking.to_dict()
    }), 200

@host_bp.route('/bookings/<int:booking_id>/checkout', methods=['POST'])
@jwt_required()
def checkout_booking(booking_id):
    user_id = get_jwt_identity()
    
    booking = Booking.query.get(booking_id)
    if not booking:
        return jsonify({'error': '预订不存在'}), 404
    
    if booking.property.host_id != user_id:
        return jsonify({'error': '无权操作该预订'}), 403
    
    if booking.status != 'checked_in':
        return jsonify({'error': '只能为已入住的预订办理退房'}), 400
    
    booking.status = 'completed'
    db.session.commit()
    
    return jsonify({
        'message': '退房办理成功',
        'booking': booking.to_dict()
    }), 200

@host_bp.route('/bookings/<int:booking_id>/cancel', methods=['POST'])
@jwt_required()
def host_cancel_booking(booking_id):
    user_id = get_jwt_identity()
    
    booking = Booking.query.get(booking_id)
    if not booking:
        return jsonify({'error': '预订不存在'}), 404
    
    if booking.property.host_id != user_id:
        return jsonify({'error': '无权操作该预订'}), 403
    
    if booking.status not in ['pending', 'confirmed']:
        return jsonify({'error': '该预订无法取消'}), 400
    
    booking.status = 'cancelled'
    db.session.commit()
    
    return jsonify({
        'message': '预订已取消',
        'booking': booking.to_dict()
    }), 200
