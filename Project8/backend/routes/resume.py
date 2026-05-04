from flask import Blueprint, request, jsonify
from flask_jwt_extended import get_jwt_identity
from models import db, Resume
from utils.decorators import login_required, role_required

resume_bp = Blueprint('resume', __name__)


@resume_bp.route('/', methods=['GET'])
@login_required
@role_required('student')
def get_my_resume():
    user_id = get_jwt_identity()
    
    resume = Resume.query.filter_by(user_id=user_id).first()
    
    if not resume:
        return jsonify({
            'success': True,
            'data': None
        }), 200
    
    return jsonify({
        'success': True,
        'data': resume.to_dict()
    }), 200


@resume_bp.route('/', methods=['POST'])
@login_required
@role_required('student')
def create_or_update_resume():
    user_id = get_jwt_identity()
    data = request.get_json()
    
    resume = Resume.query.filter_by(user_id=user_id).first()
    
    if not resume:
        resume = Resume(user_id=user_id)
    
    allowed_fields = [
        'real_name', 'gender', 'birth_date', 'phone', 'email', 'avatar',
        'school', 'major', 'grade', 'student_id',
        'skills', 'experience', 'education', 'certificates',
        'self_introduction', 'expected_salary_min', 'expected_salary_max',
        'expected_location', 'resume_file', 'is_public', 'status'
    ]
    
    for field in allowed_fields:
        if field in data:
            setattr(resume, field, data[field])
    
    if not resume.id:
        db.session.add(resume)
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '简历保存成功',
        'data': resume.to_dict()
    }), 200


@resume_bp.route('/<int:user_id>', methods=['GET'])
def get_public_resume(user_id):
    resume = Resume.query.filter_by(user_id=user_id, is_public=True).first()
    
    if not resume:
        return jsonify({
            'success': False,
            'message': '简历不存在或未公开'
        }), 404
    
    return jsonify({
        'success': True,
        'data': resume.to_dict()
    }), 200


@resume_bp.route('/preview', methods=['GET'])
@login_required
@role_required('company')
def preview_resume():
    application_id = request.args.get('application_id', type=int)
    
    if not application_id:
        return jsonify({
            'success': False,
            'message': '缺少申请ID'
        }), 400
    
    from models import Application, Job
    
    application = Application.query.get_or_404(application_id)
    job = Job.query.get(application.job_id)
    user_id = get_jwt_identity()
    
    if job.publisher_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权查看此简历'
        }), 403
    
    resume = Resume.query.filter_by(user_id=application.student_id).first()
    
    if resume:
        return jsonify({
            'success': True,
            'data': resume.to_dict()
        }), 200
    
    if application.resume_data:
        return jsonify({
            'success': True,
            'data': application.resume_data
        }), 200
    
    return jsonify({
        'success': False,
        'message': '简历不存在'
    }), 404
