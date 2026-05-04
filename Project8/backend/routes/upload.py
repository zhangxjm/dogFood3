from flask import Blueprint, request, jsonify, current_app, send_from_directory
from flask_jwt_extended import get_jwt_identity
import os
from utils.decorators import login_required
from utils.helpers import save_file, allowed_file

upload_bp = Blueprint('upload', __name__)


@upload_bp.route('/image', methods=['POST'])
@login_required
def upload_image():
    user_id = get_jwt_identity()
    
    if 'file' not in request.files:
        return jsonify({
            'success': False,
            'message': '没有上传文件'
        }), 400
    
    file = request.files['file']
    
    if file.filename == '':
        return jsonify({
            'success': False,
            'message': '没有选择文件'
        }), 400
    
    if not allowed_file(file.filename):
        return jsonify({
            'success': False,
            'message': '文件类型不支持'
        }), 400
    
    folder = request.form.get('folder', 'avatars')
    if folder not in ['avatars', 'jobs', 'resumes']:
        folder = 'avatars'
    
    try:
        filename = save_file(file, folder)
        
        if not filename:
            return jsonify({
                'success': False,
                'message': '文件保存失败'
            }), 500
        
        file_url = f'/api/upload/files/{filename}'
        
        return jsonify({
            'success': True,
            'message': '上传成功',
            'data': {
                'url': file_url,
                'filename': filename,
                'original_name': file.filename
            }
        }), 200
        
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'上传失败: {str(e)}'
        }), 500


@upload_bp.route('/files/<path:filename>', methods=['GET'])
def serve_file(filename):
    upload_folder = current_app.config['UPLOAD_FOLDER']
    return send_from_directory(upload_folder, filename)


@upload_bp.route('/avatar', methods=['POST'])
@login_required
def upload_avatar():
    user_id = get_jwt_identity()
    
    if 'file' not in request.files:
        return jsonify({
            'success': False,
            'message': '没有上传文件'
        }), 400
    
    file = request.files['file']
    
    if file.filename == '':
        return jsonify({
            'success': False,
            'message': '没有选择文件'
        }), 400
    
    if not allowed_file(file.filename):
        return jsonify({
            'success': False,
            'message': '文件类型不支持'
        }), 400
    
    try:
        filename = save_file(file, 'avatars')
        
        if not filename:
            return jsonify({
                'success': False,
                'message': '文件保存失败'
            }), 500
        
        file_url = f'/api/upload/files/{filename}'
        
        from models import db, User
        user = User.query.get(user_id)
        user.avatar = file_url
        db.session.commit()
        
        return jsonify({
            'success': True,
            'message': '头像上传成功',
            'data': {
                'url': file_url,
                'filename': filename
            }
        }), 200
        
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'上传失败: {str(e)}'
        }), 500


@upload_bp.route('/resume', methods=['POST'])
@login_required
def upload_resume_file():
    user_id = get_jwt_identity()
    
    if 'file' not in request.files:
        return jsonify({
            'success': False,
            'message': '没有上传文件'
        }), 400
    
    file = request.files['file']
    
    if file.filename == '':
        return jsonify({
            'success': False,
            'message': '没有选择文件'
        }), 400
    
    if not allowed_file(file.filename):
        return jsonify({
            'success': False,
            'message': '文件类型不支持，请上传PDF或图片文件'
        }), 400
    
    try:
        filename = save_file(file, 'resumes')
        
        if not filename:
            return jsonify({
                'success': False,
                'message': '文件保存失败'
            }), 500
        
        file_url = f'/api/upload/files/{filename}'
        
        return jsonify({
            'success': True,
            'message': '简历文件上传成功',
            'data': {
                'url': file_url,
                'filename': filename,
                'original_name': file.filename
            }
        }), 200
        
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'上传失败: {str(e)}'
        }), 500


@upload_bp.route('/job-image', methods=['POST'])
@login_required
def upload_job_image():
    user_id = get_jwt_identity()
    
    if 'file' not in request.files:
        return jsonify({
            'success': False,
            'message': '没有上传文件'
        }), 400
    
    file = request.files['file']
    
    if file.filename == '':
        return jsonify({
            'success': False,
            'message': '没有选择文件'
        }), 400
    
    if not allowed_file(file.filename):
        return jsonify({
            'success': False,
            'message': '文件类型不支持'
        }), 400
    
    try:
        filename = save_file(file, 'jobs')
        
        if not filename:
            return jsonify({
                'success': False,
                'message': '文件保存失败'
            }), 500
        
        file_url = f'/api/upload/files/{filename}'
        
        return jsonify({
            'success': True,
            'message': '图片上传成功',
            'data': {
                'url': file_url,
                'filename': filename,
                'original_name': file.filename
            }
        }), 200
        
    except Exception as e:
        return jsonify({
            'success': False,
            'message': f'上传失败: {str(e)}'
        }), 500


@upload_bp.route('/multiple', methods=['POST'])
@login_required
def upload_multiple():
    user_id = get_jwt_identity()
    
    if 'files' not in request.files:
        return jsonify({
            'success': False,
            'message': '没有上传文件'
        }), 400
    
    files = request.files.getlist('files')
    
    if not files or all(f.filename == '' for f in files):
        return jsonify({
            'success': False,
            'message': '没有选择文件'
        }), 400
    
    folder = request.form.get('folder', 'jobs')
    if folder not in ['avatars', 'jobs', 'resumes']:
        folder = 'jobs'
    
    results = []
    
    for file in files:
        if file.filename and allowed_file(file.filename):
            try:
                filename = save_file(file, folder)
                if filename:
                    file_url = f'/api/upload/files/{filename}'
                    results.append({
                        'success': True,
                        'url': file_url,
                        'filename': filename,
                        'original_name': file.filename
                    })
            except Exception as e:
                results.append({
                    'success': False,
                    'error': str(e),
                    'original_name': file.filename
                })
    
    return jsonify({
        'success': True,
        'message': f'成功上传 {len(results)} 个文件',
        'data': results
    }), 200
