from flask import Blueprint, request, jsonify
from flask_jwt_extended import get_jwt_identity
from models import db, JobCategory
from utils.decorators import login_required, role_required
from utils.helpers import get_paginated_list

category_bp = Blueprint('category', __name__)


@category_bp.route('/', methods=['GET'])
def get_categories():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 20, type=int)
    all_categories = request.args.get('all', 'false').lower() == 'true'
    
    query = JobCategory.query.filter_by(is_active=True).order_by(JobCategory.sort_order.asc())
    
    if all_categories:
        categories = query.all()
        return jsonify({
            'success': True,
            'data': {
                'items': [cat.to_dict() for cat in categories],
                'total': len(categories)
            }
        }), 200
    
    result = get_paginated_list(query, page, per_page)
    return jsonify({
        'success': True,
        'data': result
    }), 200


@category_bp.route('/<int:category_id>', methods=['GET'])
def get_category(category_id):
    category = JobCategory.query.get_or_404(category_id)
    
    return jsonify({
        'success': True,
        'data': category.to_dict()
    }), 200


@category_bp.route('/', methods=['POST'])
@login_required
@role_required('company')
def create_category():
    user_id = get_jwt_identity()
    data = request.get_json()
    
    if not data or not data.get('name'):
        return jsonify({
            'success': False,
            'message': '分类名称为必填项'
        }), 400
    
    if JobCategory.query.filter_by(name=data['name']).first():
        return jsonify({
            'success': False,
            'message': '分类名称已存在'
        }), 400
    
    category = JobCategory(
        name=data['name'],
        name_en=data.get('name_en'),
        description=data.get('description'),
        icon=data.get('icon'),
        sort_order=data.get('sort_order', 0)
    )
    
    db.session.add(category)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '分类创建成功',
        'data': category.to_dict()
    }), 201


@category_bp.route('/<int:category_id>', methods=['PUT'])
@login_required
@role_required('company')
def update_category(category_id):
    category = JobCategory.query.get_or_404(category_id)
    data = request.get_json()
    
    if data.get('name') and data['name'] != category.name:
        if JobCategory.query.filter_by(name=data['name']).first():
            return jsonify({
                'success': False,
                'message': '分类名称已存在'
            }), 400
    
    allowed_fields = ['name', 'name_en', 'description', 'icon', 'sort_order', 'is_active']
    for field in allowed_fields:
        if field in data:
            setattr(category, field, data[field])
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '分类更新成功',
        'data': category.to_dict()
    }), 200


@category_bp.route('/<int:category_id>', methods=['DELETE'])
@login_required
@role_required('company')
def delete_category(category_id):
    category = JobCategory.query.get_or_404(category_id)
    
    if category.jobs.count() > 0:
        return jsonify({
            'success': False,
            'message': '该分类下还有岗位，无法删除'
        }), 400
    
    db.session.delete(category)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '分类删除成功'
    }), 200
