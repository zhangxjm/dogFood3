from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from app import db
from app.models import Favorite, Property

favorites_bp = Blueprint('favorites', __name__)

@favorites_bp.route('', methods=['GET'])
@jwt_required()
def get_favorites():
    user_id = get_jwt_identity()
    
    favorites = Favorite.query.filter_by(user_id=user_id).order_by(
        Favorite.created_at.desc()
    ).all()
    
    return jsonify({
        'favorites': [f.to_dict() for f in favorites]
    }), 200

@favorites_bp.route('/<int:property_id>', methods=['POST'])
@jwt_required()
def toggle_favorite(property_id):
    user_id = get_jwt_identity()
    
    property = Property.query.get(property_id)
    if not property or not property.is_active:
        return jsonify({'error': '房源不存在'}), 404
    
    favorite = Favorite.query.filter_by(user_id=user_id, property_id=property_id).first()
    
    if favorite:
        db.session.delete(favorite)
        db.session.commit()
        return jsonify({
            'message': '已取消收藏',
            'is_favorite': False
        }), 200
    else:
        favorite = Favorite(user_id=user_id, property_id=property_id)
        db.session.add(favorite)
        db.session.commit()
        return jsonify({
            'message': '收藏成功',
            'is_favorite': True
        }), 201

@favorites_bp.route('/check/<int:property_id>', methods=['GET'])
@jwt_required()
def check_favorite(property_id):
    user_id = get_jwt_identity()
    
    favorite = Favorite.query.filter_by(user_id=user_id, property_id=property_id).first()
    
    return jsonify({
        'is_favorite': favorite is not None
    }), 200
