from flask import Blueprint, request, jsonify, current_app
from flask_jwt_extended import jwt_required, get_jwt_identity
from werkzeug.utils import secure_filename
import os
import uuid
from datetime import datetime
from PIL import Image

upload_bp = Blueprint('upload', __name__)

def allowed_file(filename):
    return '.' in filename and \
           filename.rsplit('.', 1)[1].lower() in current_app.config.get('ALLOWED_EXTENSIONS', {'png', 'jpg', 'jpeg', 'gif'})

@upload_bp.route('/image', methods=['POST'])
@jwt_required()
def upload_image():
    user_id = int(get_jwt_identity())
    
    if 'file' not in request.files:
        return jsonify({'success': False, 'message': '没有文件'}), 400
    
    file = request.files['file']
    
    if file.filename == '':
        return jsonify({'success': False, 'message': '没有选择文件'}), 400
    
    if not allowed_file(file.filename):
        return jsonify({'success': False, 'message': '不支持的文件格式'}), 400
    
    try:
        upload_folder = current_app.config['UPLOAD_FOLDER']
        os.makedirs(upload_folder, exist_ok=True)
        
        filename = secure_filename(file.filename)
        ext = filename.rsplit('.', 1)[1].lower() if '.' in filename else 'jpg'
        new_filename = f"{datetime.now().strftime('%Y%m%d%H%M%S')}_{uuid.uuid4().hex[:8]}.{ext}"
        
        filepath = os.path.join(upload_folder, new_filename)
        
        image = Image.open(file)
        max_size = (1920, 1080)
        image.thumbnail(max_size, Image.Resampling.LANCZOS)
        
        if image.mode in ('RGBA', 'P'):
            image = image.convert('RGB')
        
        image.save(filepath, quality=85)
        
        file_url = f'/api/uploads/{new_filename}'
        
        return jsonify({
            'success': True,
            'message': '上传成功',
            'data': {
                'filename': new_filename,
                'url': file_url,
                'original_name': filename
            }
        })
    
    except Exception as e:
        return jsonify({'success': False, 'message': f'上传失败: {str(e)}'}), 500

@upload_bp.route('/images', methods=['POST'])
@jwt_required()
def upload_images():
    user_id = int(get_jwt_identity())
    
    if 'files' not in request.files:
        return jsonify({'success': False, 'message': '没有文件'}), 400
    
    files = request.files.getlist('files')
    
    if not files or len(files) == 0:
        return jsonify({'success': False, 'message': '没有选择文件'}), 400
    
    if len(files) > 9:
        return jsonify({'success': False, 'message': '最多上传9张图片'}), 400
    
    upload_folder = current_app.config['UPLOAD_FOLDER']
    os.makedirs(upload_folder, exist_ok=True)
    
    results = []
    errors = []
    
    for file in files:
        if file.filename == '':
            continue
        
        if not allowed_file(file.filename):
            errors.append(f'{file.filename}: 不支持的格式')
            continue
        
        try:
            filename = secure_filename(file.filename)
            ext = filename.rsplit('.', 1)[1].lower() if '.' in filename else 'jpg'
            new_filename = f"{datetime.now().strftime('%Y%m%d%H%M%S')}_{uuid.uuid4().hex[:8]}.{ext}"
            
            filepath = os.path.join(upload_folder, new_filename)
            
            image = Image.open(file)
            max_size = (1920, 1080)
            image.thumbnail(max_size, Image.Resampling.LANCZOS)
            
            if image.mode in ('RGBA', 'P'):
                image = image.convert('RGB')
            
            image.save(filepath, quality=85)
            
            file_url = f'/api/uploads/{new_filename}'
            
            results.append({
                'filename': new_filename,
                'url': file_url,
                'original_name': filename
            })
        
        except Exception as e:
            errors.append(f'{file.filename}: {str(e)}')
    
    if len(results) == 0:
        return jsonify({'success': False, 'message': '所有文件上传失败', 'errors': errors}), 400
    
    return jsonify({
        'success': True,
        'message': f'成功上传 {len(results)} 个文件',
        'data': {
            'files': results,
            'errors': errors
        }
    })
