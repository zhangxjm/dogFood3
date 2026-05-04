from flask import Blueprint, request, jsonify
from flask_jwt_extended import get_jwt_identity
from models import db, Favorite, Job
from utils.decorators import login_required
from utils.helpers import get_paginated_list

favorite_bp = Blueprint('favorite', __name__)


@favorite_bp.route('/', methods=['GET'])
@login_required
def get_favorites():
    user_id = get_jwt_identity()
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 10, type=int)
    
    query = Favorite.query.filter_by(user_id=user_id).order_by(Favorite.created_at.desc())
    
    result = get_paginated_list(query, page, per_page, {'include_job': True})
    
    return jsonify({
        'success': True,
        'data': result
    }), 200


@favorite_bp.route('/check/<int:job_id>', methods=['GET'])
@login_required
def check_favorite(job_id):
    user_id = get_jwt_identity()
    
    favorite = Favorite.query.filter_by(user_id=user_id, job_id=job_id).first()
    
    return jsonify({
        'success': True,
        'data': {
            'is_favorite': favorite is not None,
            'favorite_id': favorite.id if favorite else None
        }
    }), 200


@favorite_bp.route('/', methods=['POST'])
@login_required
def toggle_favorite():
    user_id = get_jwt_identity()
    data = request.get_json()
    
    if not data or not data.get('job_id'):
        return jsonify({
            'success': False,
            'message': '岗位ID为必填项'
        }), 400
    
    job_id = data['job_id']
    
    job = Job.query.get(job_id)
    if not job or job.status != 'active':
        return jsonify({
            'success': False,
            'message': '岗位不存在或已下架'
        }), 404
    
    favorite = Favorite.query.filter_by(user_id=user_id, job_id=job_id).first()
    
    if favorite:
        db.session.delete(favorite)
        db.session.commit()
        return jsonify({
            'success': True,
            'message': '已取消收藏',
            'data': {'is_favorite': False}
        }), 200
    else:
        favorite = Favorite(user_id=user_id, job_id=job_id)
        db.session.add(favorite)
        db.session.commit()
        return jsonify({
            'success': True,
            'message': '已收藏',
            'data': {'is_favorite': True}
        }), 201


@favorite_bp.route('/<int:favorite_id>', methods=['DELETE'])
@login_required
def delete_favorite(favorite_id):
    user_id = get_jwt_identity()
    
    favorite = Favorite.query.get_or_404(favorite_id)
    
    if favorite.user_id != user_id:
        return jsonify({
            'success': False,
            'message': '无权操作此收藏'
        }), 403
    
    db.session.delete(favorite)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '已取消收藏'
    }), 200


@favorite_bp.route('/job/<int:job_id>', methods=['DELETE'])
@login_required
def delete_favorite_by_job(job_id):
    user_id = get_jwt_identity()
    
    favorite = Favorite.query.filter_by(user_id=user_id, job_id=job_id).first()
    
    if not favorite:
        return jsonify({
            'success': True,
            'message': '收藏不存在'
        }), 200
    
    db.session.delete(favorite)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '已取消收藏'
    }), 200
