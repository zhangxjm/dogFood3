from flask import Blueprint, request, jsonify
from flask_jwt_extended import get_jwt_identity
from datetime import datetime
from models import db, Review, Application, Job
from utils.decorators import login_required
from utils.helpers import get_paginated_list

review_bp = Blueprint('review', __name__)


@review_bp.route('/', methods=['GET'])
def get_reviews():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    job_id = request.args.get('job_id', type=int)
    publisher_id = request.args.get('publisher_id', type=int)
    rating = request.args.get('rating', type=int)
    
    query = Review.query.filter_by(status='active')
    
    if job_id:
        query = query.filter_by(job_id=job_id)
    
    if publisher_id:
        query = query.filter_by(publisher_id=publisher_id)
    
    if rating:
        query = query.filter_by(rating=rating)
    
    query = query.order_by(Review.created_at.desc())
    
    result = get_paginated_list(query, page, per_page, {'include_job': True, 'include_student': True})
    
    return jsonify({
        'success': True,
        'data': result
    }), 200


@review_bp.route('/<int:review_id>', methods=['GET'])
def get_review(review_id):
    review = Review.query.get_or_404(review_id)
    
    return jsonify({
        'success': True,
        'data': review.to_dict(include_job=True, include_student=True)
    }), 200


@review_bp.route('/', methods=['POST'])
@login_required
def create_review():
    user_id = get_jwt_identity()
    data = request.get_json()
    
    if not data or not data.get('application_id'):
        return jsonify({
            'success': False,
            'message': '申请ID为必填项'
        }), 400
    
    application = Application.query.get(data['application_id'])
    if not application:
        return jsonify({
            'success': False,
            'message': '申请不存在'
        }), 404
    
    if application.student_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权评价此申请'
        }), 403
    
    if application.status != 'completed':
        return jsonify({
            'success': False,
            'message': '只有完成的工作才能评价'
        }), 400
    
    existing = Review.query.filter_by(application_id=data['application_id']).first()
    if existing:
        return jsonify({
            'success': False,
            'message': '已评价过此岗位'
        }), 400
    
    job = Job.query.get(application.job_id)
    
    rating = data.get('rating', 5)
    if rating < 1 or rating > 5:
        rating = 5
    
    review = Review(
        application_id=data['application_id'],
        job_id=application.job_id,
        student_id=user_id,
        publisher_id=job.publisher_id,
        rating=rating,
        content=data.get('content'),
        is_anonymous=data.get('is_anonymous', False)
    )
    
    db.session.add(review)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '评价成功',
        'data': review.to_dict()
    }), 201


@review_bp.route('/<int:review_id>', methods=['PUT'])
@login_required
def update_review(review_id):
    user_id = get_jwt_identity()
    review = Review.query.get_or_404(review_id)
    data = request.get_json()
    
    if review.student_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权修改此评价'
        }), 403
    
    if 'rating' in data:
        rating = data['rating']
        if rating < 1 or rating > 5:
            rating = 5
        review.rating = rating
    
    if 'content' in data:
        review.content = data['content']
    
    if 'is_anonymous' in data:
        review.is_anonymous = data['is_anonymous']
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '评价更新成功',
        'data': review.to_dict()
    }), 200


@review_bp.route('/<int:review_id>/reply', methods=['POST'])
@login_required
def reply_review(review_id):
    user_id = get_jwt_identity()
    review = Review.query.get_or_404(review_id)
    data = request.get_json()
    
    if review.publisher_id != user_id:
        return jsonify({
            'success': False,
            'message': '只有发布者才能回复评价'
        }), 403
    
    if not data or not data.get('reply'):
        return jsonify({
            'success': False,
            'message': '回复内容为必填项'
        }), 400
    
    review.reply = data['reply']
    review.reply_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '回复成功',
        'data': review.to_dict()
    }), 200


@review_bp.route('/my', methods=['GET'])
@login_required
def get_my_reviews():
    user_id = get_jwt_identity()
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    
    from models import User
    user = User.query.get(user_id)
    
    if user.role == 'student':
        query = Review.query.filter_by(student_id=user_id)
    else:
        query = Review.query.filter_by(publisher_id=user_id)
    
    query = query.order_by(Review.created_at.desc())
    
    result = get_paginated_list(query, page, per_page, {'include_job': True})
    
    return jsonify({
        'success': True,
        'data': result
    }), 200


@review_bp.route('/stats/<int:job_id>', methods=['GET'])
def get_job_review_stats(job_id):
    reviews = Review.query.filter_by(job_id=job_id, status='active').all()
    
    total = len(reviews)
    avg_rating = 0
    
    if total > 0:
        avg_rating = sum(r.rating for r in reviews) / total
    
    rating_distribution = {
        '5': 0, '4': 0, '3': 0, '2': 0, '1': 0
    }
    
    for review in reviews:
        rating_distribution[str(review.rating)] += 1
    
    return jsonify({
        'success': True,
        'data': {
            'total': total,
            'avg_rating': round(avg_rating, 1),
            'rating_distribution': rating_distribution
        }
    }), 200
