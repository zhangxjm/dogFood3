from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from app import db
from app.models.favorite import Favorite
from app.models.product import Product

favorite_bp = Blueprint('favorite', __name__)

@favorite_bp.route('', methods=['GET'])
@jwt_required()
def get_my_favorites():
    current_user_id = get_jwt_identity()
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    
    pagination = Favorite.query.filter_by(
        user_id=current_user_id
    ).order_by(Favorite.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    favorites = []
    for fav in pagination.items:
        fav_dict = fav.to_dict()
        if fav.product:
            fav_dict['product'] = fav.product.to_simple_dict()
        favorites.append(fav_dict)
    
    return jsonify({
        'favorites': favorites,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })

@favorite_bp.route('/check/<int:product_id>', methods=['GET'])
@jwt_required()
def check_favorite(product_id):
    current_user_id = get_jwt_identity()
    
    favorite = Favorite.query.filter_by(
        user_id=current_user_id,
        product_id=product_id
    ).first()
    
    return jsonify({
        'is_favorite': favorite is not None
    })

@favorite_bp.route('', methods=['POST'])
@jwt_required()
def toggle_favorite():
    current_user_id = get_jwt_identity()
    data = request.get_json()
    
    product_id = data.get('product_id')
    if not product_id:
        return jsonify({'error': '商品ID不能为空'}), 400
    
    product = Product.query.get(product_id)
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    existing = Favorite.query.filter_by(
        user_id=current_user_id,
        product_id=product_id
    ).first()
    
    if existing:
        db.session.delete(existing)
        if product.favorite_count > 0:
            product.favorite_count -= 1
        db.session.commit()
        return jsonify({
            'message': '已取消收藏',
            'is_favorite': False
        })
    else:
        favorite = Favorite(
            user_id=current_user_id,
            product_id=product_id
        )
        db.session.add(favorite)
        product.favorite_count += 1
        db.session.commit()
        return jsonify({
            'message': '收藏成功',
            'is_favorite': True
        }), 201

@favorite_bp.route('/<int:product_id>', methods=['DELETE'])
@jwt_required()
def remove_favorite(product_id):
    current_user_id = get_jwt_identity()
    
    favorite = Favorite.query.filter_by(
        user_id=current_user_id,
        product_id=product_id
    ).first()
    
    if not favorite:
        return jsonify({'error': '收藏不存在'}), 404
    
    product = Product.query.get(product_id)
    if product and product.favorite_count > 0:
        product.favorite_count -= 1
    
    db.session.delete(favorite)
    db.session.commit()
    
    return jsonify({'message': '已取消收藏'})

@favorite_bp.route('/batch', methods=['DELETE'])
@jwt_required()
def batch_remove_favorites():
    current_user_id = get_jwt_identity()
    data = request.get_json()
    
    product_ids = data.get('product_ids', [])
    
    if not product_ids:
        return jsonify({'error': '请选择要取消收藏的商品'}), 400
    
    favorites = Favorite.query.filter(
        Favorite.user_id == current_user_id,
        Favorite.product_id.in_(product_ids)
    ).all()
    
    for fav in favorites:
        product = Product.query.get(fav.product_id)
        if product and product.favorite_count > 0:
            product.favorite_count -= 1
        db.session.delete(fav)
    
    db.session.commit()
    
    return jsonify({
        'message': f'已取消 {len(favorites)} 个商品的收藏'
    })
