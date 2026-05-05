from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models import Review, Campsite, Order, User
from sqlalchemy import func

reviews_bp = Blueprint('reviews', __name__)

@reviews_bp.route('', methods=['GET'])
def list_reviews():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    campsite_id = request.args.get('campsite_id', type=int)
    user_id = request.args.get('user_id', type=int)
    rating = request.args.get('rating', type=int)
    
    query = Review.query.filter_by(status='active')
    
    if campsite_id:
        query = query.filter_by(campsite_id=campsite_id)
    if user_id:
        query = query.filter_by(user_id=user_id)
    if rating:
        query = query.filter_by(rating=rating)
    
    pagination = query.order_by(Review.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    return jsonify({
        'success': True,
        'data': {
            'items': [review.to_dict() for review in pagination.items],
            'total': pagination.total,
            'page': page,
            'per_page': per_page
        }
    })

@reviews_bp.route('/<int:review_id>', methods=['GET'])
def get_review(review_id):
    review = Review.query.filter_by(id=review_id, status='active').first()
    
    if not review:
        return jsonify({'success': False, 'message': '评价不存在'}), 404
    
    return jsonify({
        'success': True,
        'data': review.to_dict()
    })

@reviews_bp.route('', methods=['POST'])
@jwt_required()
def create_review():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    data = request.get_json()
    
    if not data or not data.get('campsite_id') or not data.get('rating'):
        return jsonify({'success': False, 'message': '营地和评分不能为空'}), 400
    
    campsite = Campsite.query.get(data['campsite_id'])
    if not campsite:
        return jsonify({'success': False, 'message': '营地不存在'}), 404
    
    if data.get('order_id'):
        order = Order.query.get(data['order_id'])
        if not order or order.user_id != user_id:
            return jsonify({'success': False, 'message': '订单不存在或无权限'}), 404
        
        existing_review = Review.query.filter_by(
            user_id=user_id,
            order_id=data['order_id']
        ).first()
        
        if existing_review:
            return jsonify({'success': False, 'message': '该订单已评价'}), 400
    
    rating = data.get('rating')
    if rating < 1 or rating > 5:
        return jsonify({'success': False, 'message': '评分必须在1-5之间'}), 400
    
    review = Review(
        user_id=user_id,
        campsite_id=data['campsite_id'],
        order_id=data.get('order_id'),
        rating=rating,
        content=data.get('content'),
        images=data.get('images', [])
    )
    
    db.session.add(review)
    db.session.flush()
    
    stats = db.session.query(
        func.avg(Review.rating).label('avg_rating'),
        func.count(Review.id).label('count')
    ).filter(
        Review.campsite_id == data['campsite_id'],
        Review.status == 'active'
    ).first()
    
    if stats:
        campsite.rating = round(stats.avg_rating or 0, 1)
        campsite.review_count = stats.count or 0
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '评价成功',
        'data': review.to_dict()
    }), 201

@reviews_bp.route('/<int:review_id>', methods=['DELETE'])
@jwt_required()
def delete_review(review_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    review = Review.query.get(review_id)
    
    if not review:
        return jsonify({'success': False, 'message': '评价不存在'}), 404
    
    if current_user.role != 'admin' and review.user_id != user_id:
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    campsite_id = review.campsite_id
    review.status = 'deleted'
    
    db.session.flush()
    
    campsite = Campsite.query.get(campsite_id)
    if campsite:
        stats = db.session.query(
            func.avg(Review.rating).label('avg_rating'),
            func.count(Review.id).label('count')
        ).filter(
            Review.campsite_id == campsite_id,
            Review.status == 'active'
        ).first()
        
        if stats:
            campsite.rating = round(stats.avg_rating or 0, 1)
            campsite.review_count = stats.count or 0
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '评价已删除'
    })
