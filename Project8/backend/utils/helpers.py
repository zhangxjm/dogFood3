import os
import uuid
from datetime import datetime
from flask import current_app
from werkzeug.utils import secure_filename


def allowed_file(filename):
    if '.' not in filename:
        return False
    ext = filename.rsplit('.', 1)[1].lower()
    return ext in current_app.config['ALLOWED_EXTENSIONS']


def generate_unique_filename(filename):
    if not filename:
        return None
    ext = filename.rsplit('.', 1)[1].lower() if '.' in filename else ''
    timestamp = datetime.now().strftime('%Y%m%d%H%M%S')
    unique_id = uuid.uuid4().hex[:8]
    if ext:
        return f'{timestamp}_{unique_id}.{ext}'
    return f'{timestamp}_{unique_id}'


def save_file(file, subfolder=''):
    if not file or file.filename == '':
        return None
    
    if not allowed_file(file.filename):
        return None
    
    filename = secure_filename(file.filename)
    unique_filename = generate_unique_filename(filename)
    
    upload_folder = current_app.config['UPLOAD_FOLDER']
    if subfolder:
        target_folder = os.path.join(upload_folder, subfolder)
        os.makedirs(target_folder, exist_ok=True)
    else:
        target_folder = upload_folder
    
    file_path = os.path.join(target_folder, unique_filename)
    file.save(file_path)
    
    if subfolder:
        return f'{subfolder}/{unique_filename}'
    return unique_filename


def get_paginated_list(query, page=1, per_page=10, to_dict_kwargs=None):
    to_dict_kwargs = to_dict_kwargs or {}
    pagination = query.paginate(page=page, per_page=per_page, error_out=False)
    
    items = [item.to_dict(**to_dict_kwargs) for item in pagination.items]
    
    return {
        'items': items,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': pagination.page,
        'per_page': pagination.per_page,
        'has_next': pagination.has_next,
        'has_prev': pagination.has_prev,
    }
