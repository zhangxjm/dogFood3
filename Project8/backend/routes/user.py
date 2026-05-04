from flask import Blueprint, request, jsonify
from flask_jwt_extended import get_jwt_identity
from models import db, User
from utils.decorators import login_required, role_required
from utils.helpers import get_paginated_list

user_bp = Blueprint('user', __name__)


@user_bp.route('/info', methods=['GET'])
@login_required
def get_user_info():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    
    return jsonify({
        'success': True,
        'data': user.to_dict(include_sensitive=True)
    }), 200


@user_bp.route('/info', methods=['PUT'])
@login_required
def update_user_info():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    data = request.get_json()
    
    allowed_fields = ['phone', 'real_name', 'avatar', 'email']
    
    if user.role == 'company':
        allowed_fields.extend(['company_name', 'company_desc'])
    
    for field in allowed_fields:
        if field in data:
            if field == 'email':
                existing = User.query.filter(User.email == data[field], User.id != user.id).first()
                if existing:
                    return jsonify({
                        'success': False,
                        'message': '邮箱已被使用'
                    }), 400
            setattr(user, field, data[field])
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '信息更新成功',
        'data': user.to_dict()
    }), 200


@user_bp.route('/stats', methods=['GET'])
@login_required
def get_user_stats():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    
    stats = {}
    
    if user.role == 'student':
        from models import Application, Favorite, Review
        
        applications_count = Application.query.filter_by(student_id=user_id).count()
        accepted_count = Application.query.filter_by(
            student_id=user_id, status='accepted'
        ).count()
        completed_count = Application.query.filter_by(
            student_id=user_id, status='completed'
        ).count()
        favorites_count = Favorite.query.filter_by(user_id=user_id).count()
        reviews_count = Review.query.filter_by(student_id=user_id).count()
        
        stats = {
            'applications_count': applications_count,
            'accepted_count': accepted_count,
            'completed_count': completed_count,
            'favorites_count': favorites_count,
            'reviews_count': reviews_count,
        }
    elif user.role == 'company':
        from models import Job, Application, Review
        
        jobs_count = Job.query.filter_by(publisher_id=user_id).count()
        active_jobs_count = Job.query.filter_by(
            publisher_id=user_id, status='active'
        ).count()
        applications_count = Application.query.join(Job).filter(
            Job.publisher_id == user_id
        ).count()
        pending_applications_count = Application.query.join(Job).filter(
            Job.publisher_id == user_id,
            Application.status == 'pending'
        ).count()
        reviews_count = Review.query.filter_by(publisher_id=user_id).count()
        
        stats = {
            'jobs_count': jobs_count,
            'active_jobs_count': active_jobs_count,
            'applications_count': applications_count,
            'pending_applications_count': pending_applications_count,
            'reviews_count': reviews_count,
        }
    
    return jsonify({
        'success': True,
        'data': stats
    }), 200


@user_bp.route('/<int:user_id>', methods=['GET'])
def get_public_profile(user_id):
    user = User.query.get_or_404(user_id)
    
    data = {
        'id': user.id,
        'username': user.username,
        'avatar': user.avatar,
        'role': user.role,
    }
    
    if user.role == 'company':
        data['company_name'] = user.company_name
        data['company_desc'] = user.company_desc
        
        from models import Job
        active_jobs = Job.query.filter_by(
            publisher_id=user.id, status='active'
        ).order_by(Job.created_at.desc()).limit(5).all()
        data['recent_jobs'] = [job.to_dict() for job in active_jobs]
        data['jobs_count'] = Job.query.filter_by(publisher_id=user.id, status='active').count()
    
    return jsonify({
        'success': True,
        'data': data
    }), 200
