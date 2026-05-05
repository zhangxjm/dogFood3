from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from datetime import datetime
from app import db
from app.models import Review, Booking, Property

reviews_bp = Blueprint('reviews', __name__)

@reviews_bp.route('/property/<int:property_id>', methods=['GET'])
def get_property_reviews(property_id):
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    
    property = Property.query.get(property_id)
    if not property:
        return jsonify({'error': '房源不存在'}), 404
    
    pagination = Review.query.filter_by(property_id=property_id).order_by(
        Review.created_at.desc()
    ).paginate(page=page, per_page=per_page, error_out=False)
    
    reviews = [r.to_dict() for r in pagination.items]
    
    return jsonify({
        'reviews': reviews,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    }), 200

@reviews_bp.route('', methods=['POST'])
@jwt_required()
def create_review():
    user_id = get_jwt_identity()
    data = request.get_json()
    
    booking_id = data.get('booking_id')
    rating = data.get('rating')
    content = data.get('content')
    
    if not booking_id or not rating:
        return jsonify({'error': '缺少必要字段'}), 400
    
    booking = Booking.query.get(booking_id)
    
    if not booking:
        return jsonify({'error': '预订不存在'}), 404
    
    if booking.guest_id != user_id:
        return jsonify({'error': '无权评价该预订'}), 403
    
    if booking.status != 'completed':
        return jsonify({'error': '只能评价已完成的预订'}), 400
    
    existing_review = Review.query.filter_by(booking_id=booking_id).first()
    if existing_review:
        return jsonify({'error': '该预订已评价'}), 400
    
    if rating < 1 or rating > 5:
        return jsonify({'error': '评分必须在1-5之间'}), 400
    
    review = Review(
        property_id=booking.property_id,
        booking_id=booking_id,
        author_id=user_id,
        rating=rating,
        content=content
    )
    
    db.session.add(review)
    db.session.commit()
    
    return jsonify({
        'message': '评价创建成功',
        'review': review.to_dict()
    }), 201

@reviews_bp.route('/my', methods=['GET'])
@jwt_required()
def get_my_reviews():
    user_id = get_jwt_identity()
    
    reviews = Review.query.filter_by(author_id=user_id).order_by(
        Review.created_at.desc()
    ).all()
    
    return jsonify({
        'reviews': [r.to_dict() for r in reviews]
    }), 200
