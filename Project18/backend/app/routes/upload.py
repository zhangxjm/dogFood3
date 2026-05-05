from flask import Blueprint, request, jsonify, current_app
from flask_jwt_extended import jwt_required, get_jwt_identity
from werkzeug.utils import secure_filename
from datetime import datetime
import os
import uuid
from PIL import Image

upload_bp = Blueprint('upload', __name__)

def allowed_file(filename):
    return '.' in filename and \
           filename.rsplit('.', 1)[1].lower() in current_app.config['ALLOWED_EXTENSIONS']

def generate_filename(filename):
    ext = filename.rsplit('.', 1)[1].lower() if '.' in filename else 'jpg'
    timestamp = datetime.now().strftime('%Y%m%d%H%M%S')
    unique = uuid.uuid4().hex[:8]
    return f'{timestamp}_{unique}.{ext}'

def compress_image(image_path, max_size=(1920, 1920), quality=80):
    try:
        with Image.open(image_path) as img:
            if img.mode in ('RGBA', 'LA'):
                background = Image.new('RGB', img.size, (255, 255, 255))
                background.paste(img, mask=img.split()[3] if img.mode == 'RGBA' else img.split()[1])
                img = background
            
            if img.size[0] > max_size[0] or img.size[1] > max_size[1]:
                img.thumbnail(max_size, Image.Resampling.LANCZOS)
            
            img.save(image_path, 'JPEG', quality=quality, optimize=True)
            return True
    except Exception as e:
        print(f'Image compression error: {e}')
        return False

@upload_bp.route('/image', methods=['POST'])
@jwt_required()
def upload_image():
    if 'file' not in request.files:
        return jsonify({'error': '没有选择文件'}), 400
    
    file = request.files['file']
    
    if file.filename == '':
        return jsonify({'error': '没有选择文件'}), 400
    
    if not allowed_file(file.filename):
        return jsonify({'error': '不支持的文件格式'}), 400
    
    upload_folder = current_app.config['UPLOAD_FOLDER']
    
    today = datetime.now().strftime('%Y%m%d')
    date_folder = os.path.join(upload_folder, today)
    os.makedirs(date_folder, exist_ok=True)
    
    filename = generate_filename(file.filename)
    filepath = os.path.join(date_folder, filename)
    
    file.save(filepath)
    
    compress_image(filepath)
    
    relative_path = f'/static/uploads/{today}/{filename}'
    full_url = f'{current_app.config["BASE_URL"]}{relative_path}'
    
    return jsonify({
        'message': '上传成功',
        'url': full_url,
        'path': relative_path,
        'filename': filename
    })

@upload_bp.route('/images', methods=['POST'])
@jwt_required()
def upload_images():
    if 'files' not in request.files:
        return jsonify({'error': '没有选择文件'}), 400
    
    files = request.files.getlist('files')
    
    if not files or len(files) == 0:
        return jsonify({'error': '没有选择文件'}), 400
    
    upload_folder = current_app.config['UPLOAD_FOLDER']
    today = datetime.now().strftime('%Y%m%d')
    date_folder = os.path.join(upload_folder, today)
    os.makedirs(date_folder, exist_ok=True)
    
    results = []
    
    for file in files:
        if file.filename == '':
            continue
        
        if not allowed_file(file.filename):
            continue
        
        filename = generate_filename(file.filename)
        filepath = os.path.join(date_folder, filename)
        
        file.save(filepath)
        compress_image(filepath)
        
        relative_path = f'/static/uploads/{today}/{filename}'
        full_url = f'{current_app.config["BASE_URL"]}{relative_path}'
        
        results.append({
            'url': full_url,
            'path': relative_path,
            'filename': filename
        })
    
    if len(results) == 0:
        return jsonify({'error': '没有成功上传的文件'}), 400
    
    return jsonify({
        'message': f'成功上传 {len(results)} 个文件',
        'images': results
    })

@upload_bp.route('/avatar', methods=['POST'])
@jwt_required()
def upload_avatar():
    from app import db
    from app.models.user import User
    
    current_user_id = get_jwt_identity()
    
    if 'file' not in request.files:
        return jsonify({'error': '没有选择文件'}), 400
    
    file = request.files['file']
    
    if file.filename == '':
        return jsonify({'error': '没有选择文件'}), 400
    
    if not allowed_file(file.filename):
        return jsonify({'error': '不支持的文件格式'}), 400
    
    upload_folder = current_app.config['UPLOAD_FOLDER']
    avatar_folder = os.path.join(upload_folder, 'avatars')
    os.makedirs(avatar_folder, exist_ok=True)
    
    filename = generate_filename(file.filename)
    filepath = os.path.join(avatar_folder, filename)
    
    file.save(filepath)
    
    compress_image(filepath, max_size=(512, 512), quality=85)
    
    relative_path = f'/static/uploads/avatars/{filename}'
    full_url = f'{current_app.config["BASE_URL"]}{relative_path}'
    
    user = User.query.get(current_user_id)
    if user:
        user.avatar = full_url
        db.session.commit()
    
    return jsonify({
        'message': '头像上传成功',
        'url': full_url,
        'path': relative_path
    })
