from flask import Blueprint, request, jsonify
from flask_jwt_extended import get_jwt_identity
from datetime import datetime
from models import db, Application, Job, Resume
from utils.decorators import login_required, role_required
from utils.helpers import get_paginated_list

application_bp = Blueprint('application', __name__)


@application_bp.route('/', methods=['GET'])
@login_required
def get_applications():
    user_id = get_jwt_identity()
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    status = request.args.get('status', '')
    
    from models import User
    user = User.query.get(user_id)
    
    if user.role == 'student':
        query = Application.query.filter_by(student_id=user_id)
        if status:
            query = query.filter_by(status=status)
        query = query.order_by(Application.created_at.desc())
        
        result = get_paginated_list(query, page, per_page, {'include_job': True})
        
    else:
        query = Application.query.join(Job).filter(Job.publisher_id == user_id)
        if status:
            query = query.filter(Application.status == status)
        query = query.order_by(Application.created_at.desc())
        
        result = get_paginated_list(query, page, per_page, {'include_job': True, 'include_student': True})
    
    return jsonify({
        'success': True,
        'data': result
    }), 200


@application_bp.route('/<int:application_id>', methods=['GET'])
@login_required
def get_application(application_id):
    user_id = get_jwt_identity()
    application = Application.query.get_or_404(application_id)
    
    from models import User
    user = User.query.get(user_id)
    
    if user.role == 'student' and application.student_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权查看此申请'
        }), 403
    
    if user.role == 'company':
        job = Job.query.get(application.job_id)
        if job.publisher_id != user_id:
            return jsonify({
                'success': False,
                'message': '无权查看此申请'
            }), 403
    
    return jsonify({
        'success': True,
        'data': application.to_dict(include_job=True, include_student=True)
    }), 200


@application_bp.route('/', methods=['POST'])
@login_required
@role_required('student')
def create_application():
    user_id = get_jwt_identity()
    data = request.get_json()
    
    if not data or not data.get('job_id'):
        return jsonify({
            'success': False,
            'message': '岗位ID为必填项'
        }), 400
    
    job = Job.query.get(data['job_id'])
    if not job or job.status != 'active':
        return jsonify({
            'success': False,
            'message': '岗位不存在或已下架'
        }), 404
    
    existing = Application.query.filter_by(
        job_id=data['job_id'],
        student_id=user_id
    ).first()
    
    if existing:
        return jsonify({
            'success': False,
            'message': '您已经申请过此岗位'
        }), 400
    
    resume = Resume.query.filter_by(user_id=user_id).first()
    resume_data = None
    if resume:
        resume_data = resume.to_application_dict()
    
    application = Application(
        job_id=data['job_id'],
        student_id=user_id,
        real_name=data.get('real_name') or (resume.real_name if resume else None),
        phone=data.get('phone') or (resume.phone if resume else None),
        email=data.get('email') or (resume.email if resume else None),
        message=data.get('message'),
        resume_data=str(resume_data) if resume_data else None,
        status='pending'
    )
    
    db.session.add(application)
    job.application_count += 1
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '申请成功',
        'data': application.to_dict()
    }), 201


@application_bp.route('/<int:application_id>/accept', methods=['POST'])
@login_required
@role_required('company')
def accept_application(application_id):
    user_id = get_jwt_identity()
    application = Application.query.get_or_404(application_id)
    
    job = Job.query.get(application.job_id)
    if job.publisher_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权操作此申请'
        }), 403
    
    if application.status != 'pending' and application.status != 'reviewing':
        return jsonify({
            'success': False,
            'message': '此申请状态无法录用'
        }), 400
    
    application.status = 'accepted'
    application.accepted_at = datetime.utcnow()
    application.reviewed_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '已录用',
        'data': application.to_dict()
    }), 200


@application_bp.route('/<int:application_id>/reject', methods=['POST'])
@login_required
@role_required('company')
def reject_application(application_id):
    user_id = get_jwt_identity()
    application = Application.query.get_or_404(application_id)
    data = request.get_json() or {}
    
    job = Job.query.get(application.job_id)
    if job.publisher_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权操作此申请'
        }), 403
    
    if application.status != 'pending' and application.status != 'reviewing':
        return jsonify({
            'success': False,
            'message': '此申请状态无法拒绝'
        }), 400
    
    application.status = 'rejected'
    application.rejected_at = datetime.utcnow()
    application.reviewed_at = datetime.utcnow()
    application.reject_reason = data.get('reason')
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '已拒绝',
        'data': application.to_dict()
    }), 200


@application_bp.route('/<int:application_id>/start', methods=['POST'])
@login_required
def start_application(application_id):
    user_id = get_jwt_identity()
    application = Application.query.get_or_404(application_id)
    
    from models import User
    user = User.query.get(user_id)
    
    if user.role == 'student':
        if application.student_id != user_id:
            return jsonify({
                'success': False,
                'message': '无权操作此申请'
            }), 403
    else:
        job = Job.query.get(application.job_id)
        if job.publisher_id != user_id:
            return jsonify({
                'success': False,
                'message': '无权操作此申请'
            }), 403
    
    if application.status != 'accepted':
        return jsonify({
            'success': False,
            'message': '此申请状态无法开始工作'
        }), 400
    
    application.status = 'working'
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '已开始工作',
        'data': application.to_dict()
    }), 200


@application_bp.route('/<int:application_id>/complete', methods=['POST'])
@login_required
def complete_application(application_id):
    user_id = get_jwt_identity()
    application = Application.query.get_or_404(application_id)
    
    from models import User
    user = User.query.get(user_id)
    
    if user.role == 'company':
        job = Job.query.get(application.job_id)
        if job.publisher_id != user_id:
            return jsonify({
                'success': False,
                'message': '无权操作此申请'
            }), 403
    else:
        return jsonify({
            'success': False,
            'message': '只有企业可以完成工作'
        }), 403
    
    if application.status != 'working':
        return jsonify({
            'success': False,
            'message': '此申请状态无法完成'
        }), 400
    
    application.status = 'completed'
    application.completed_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '工作已完成',
        'data': application.to_dict()
    }), 200


@application_bp.route('/<int:application_id>/cancel', methods=['POST'])
@login_required
def cancel_application(application_id):
    user_id = get_jwt_identity()
    application = Application.query.get_or_404(application_id)
    
    from models import User
    user = User.query.get(user_id)
    
    if user.role == 'student' and application.student_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权操作此申请'
        }), 403
    
    if user.role == 'company':
        job = Job.query.get(application.job_id)
        if job.publisher_id != user_id:
            return jsonify({
                'success': False,
                'message': '无权操作此申请'
            }), 403
    
    if application.status not in ['pending', 'reviewing']:
        return jsonify({
            'success': False,
            'message': '此申请状态无法取消'
        }), 400
    
    application.status = 'cancelled'
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '申请已取消',
        'data': application.to_dict()
    }), 200
