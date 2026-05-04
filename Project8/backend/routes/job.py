from flask import Blueprint, request, jsonify
from flask_jwt_extended import get_jwt_identity
from models import db, Job, JobCategory, User
from utils.decorators import login_required, role_required
from utils.helpers import get_paginated_list
from datetime import datetime

job_bp = Blueprint('job', __name__)


@job_bp.route('/', methods=['GET'])
def get_jobs():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    
    keyword = request.args.get('keyword', '')
    category_id = request.args.get('category_id', type=int)
    location = request.args.get('location', '')
    salary_type = request.args.get('salary_type', '')
    salary_min = request.args.get('salary_min', type=float)
    salary_max = request.args.get('salary_max', type=float)
    
    is_hot = request.args.get('is_hot', 'false').lower() == 'true'
    is_recommended = request.args.get('is_recommended', 'false').lower() == 'true'
    
    sort_by = request.args.get('sort_by', 'created_at')
    sort_order = request.args.get('sort_order', 'desc')
    
    query = Job.query.filter_by(status='active')
    
    if keyword:
        query = query.filter(
            db.or_(
                Job.title.contains(keyword),
                Job.description.contains(keyword),
                Job.location.contains(keyword)
            )
        )
    
    if category_id:
        query = query.filter_by(category_id=category_id)
    
    if location:
        query = query.filter(Job.location.contains(location))
    
    if salary_type:
        query = query.filter_by(salary_type=salary_type)
    
    if salary_min is not None:
        query = query.filter(Job.salary_min >= salary_min)
    
    if salary_max is not None:
        query = query.filter(Job.salary_max <= salary_max)
    
    if is_hot:
        query = query.filter_by(is_hot=True)
    
    if is_recommended:
        query = query.filter_by(is_recommended=True)
    
    sort_column = getattr(Job, sort_by, Job.created_at)
    if sort_order == 'asc':
        query = query.order_by(sort_column.asc())
    else:
        query = query.order_by(sort_column.desc())
    
    result = get_paginated_list(
        query, page, per_page,
        {'include_company': True, 'include_category': True}
    )
    
    return jsonify({
        'success': True,
        'data': result
    }), 200


@job_bp.route('/hot', methods=['GET'])
def get_hot_jobs():
    limit = request.args.get('limit', 10, type=int)
    
    hot_jobs = Job.query.filter_by(
        status='active', is_hot=True
    ).order_by(Job.view_count.desc()).limit(limit).all()
    
    return jsonify({
        'success': True,
        'data': {
            'items': [job.to_dict(include_company=True, include_category=True) for job in hot_jobs],
            'total': len(hot_jobs)
        }
    }), 200


@job_bp.route('/recommended', methods=['GET'])
def get_recommended_jobs():
    limit = request.args.get('limit', 10, type=int)
    
    recommended_jobs = Job.query.filter_by(
        status='active', is_recommended=True
    ).order_by(Job.created_at.desc()).limit(limit).all()
    
    return jsonify({
        'success': True,
        'data': {
            'items': [job.to_dict(include_company=True, include_category=True) for job in recommended_jobs],
            'total': len(recommended_jobs)
        }
    }), 200


@job_bp.route('/<int:job_id>', methods=['GET'])
def get_job(job_id):
    job = Job.query.get_or_404(job_id)
    
    job.view_count += 1
    db.session.commit()
    
    return jsonify({
        'success': True,
        'data': job.to_dict(include_company=True, include_category=True)
    }), 200


@job_bp.route('/', methods=['POST'])
@login_required
@role_required('company')
def create_job():
    user_id = get_jwt_identity()
    data = request.get_json()
    
    required_fields = ['title', 'description', 'category_id', 'salary_min', 'salary_max', 'location', 'work_time']
    for field in required_fields:
        if not data.get(field):
            return jsonify({
                'success': False,
                'message': f'{field}为必填项'
            }), 400
    
    category = JobCategory.query.get(data['category_id'])
    if not category:
        return jsonify({
            'success': False,
            'message': '岗位分类不存在'
        }), 400
    
    job = Job(
        title=data['title'],
        description=data['description'],
        category_id=data['category_id'],
        publisher_id=user_id,
        salary_type=data.get('salary_type', 'hourly'),
        salary_min=data['salary_min'],
        salary_max=data['salary_max'],
        salary_unit=data.get('salary_unit', '元'),
        location=data['location'],
        location_detail=data.get('location_detail'),
        work_time=data['work_time'],
        work_days=data.get('work_days'),
        requirements=data.get('requirements'),
        benefits=data.get('benefits'),
        contact_person=data.get('contact_person'),
        contact_phone=data.get('contact_phone'),
        contact_email=data.get('contact_email'),
        image=data.get('image'),
        is_hot=data.get('is_hot', False),
        is_recommended=data.get('is_recommended', False)
    )
    
    db.session.add(job)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '岗位发布成功',
        'data': job.to_dict()
    }), 201


@job_bp.route('/<int:job_id>', methods=['PUT'])
@login_required
@role_required('company')
def update_job(job_id):
    user_id = get_jwt_identity()
    job = Job.query.get_or_404(job_id)
    
    if job.publisher_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权修改此岗位'
        }), 403
    
    data = request.get_json()
    
    if data.get('category_id'):
        category = JobCategory.query.get(data['category_id'])
        if not category:
            return jsonify({
                'success': False,
                'message': '岗位分类不存在'
            }), 400
    
    allowed_fields = [
        'title', 'description', 'category_id', 'salary_type',
        'salary_min', 'salary_max', 'salary_unit', 'location',
        'location_detail', 'work_time', 'work_days', 'start_date',
        'end_date', 'requirements', 'benefits', 'contact_person',
        'contact_phone', 'contact_email', 'image', 'status',
        'is_hot', 'is_recommended', 'deadline'
    ]
    
    for field in allowed_fields:
        if field in data:
            setattr(job, field, data[field])
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '岗位更新成功',
        'data': job.to_dict()
    }), 200


@job_bp.route('/<int:job_id>', methods=['DELETE'])
@login_required
@role_required('company')
def delete_job(job_id):
    user_id = get_jwt_identity()
    job = Job.query.get_or_404(job_id)
    
    if job.publisher_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权删除此岗位'
        }), 403
    
    job.status = 'inactive'
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '岗位已下架'
    }), 200


@job_bp.route('/my', methods=['GET'])
@login_required
@role_required('company')
def get_my_jobs():
    user_id = get_jwt_identity()
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    status = request.args.get('status', '')
    
    query = Job.query.filter_by(publisher_id=user_id)
    
    if status:
        query = query.filter_by(status=status)
    
    query = query.order_by(Job.created_at.desc())
    
    result = get_paginated_list(query, page, per_page, {'include_category': True})
    
    return jsonify({
        'success': True,
        'data': result
    }), 200


@job_bp.route('/<int:job_id>/stats', methods=['GET'])
@login_required
@role_required('company')
def get_job_stats(job_id):
    user_id = get_jwt_identity()
    job = Job.query.get_or_404(job_id)
    
    if job.publisher_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权查看此岗位数据'
        }), 403
    
    from models import Application, Review
    
    applications_count = Application.query.filter_by(job_id=job_id).count()
    pending_count = Application.query.filter_by(job_id=job_id, status='pending').count()
    accepted_count = Application.query.filter_by(job_id=job_id, status='accepted').count()
    completed_count = Application.query.filter_by(job_id=job_id, status='completed').count()
    
    reviews = Review.query.filter_by(job_id=job_id).all()
    reviews_count = len(reviews)
    avg_rating = 0
    if reviews_count > 0:
        avg_rating = sum(r.rating for r in reviews) / reviews_count
    
    return jsonify({
        'success': True,
        'data': {
            'view_count': job.view_count,
            'application_count': applications_count,
            'pending_count': pending_count,
            'accepted_count': accepted_count,
            'completed_count': completed_count,
            'reviews_count': reviews_count,
            'avg_rating': round(avg_rating, 1)
        }
    }), 200
