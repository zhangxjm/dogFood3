from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from datetime import datetime
from app import db
from app.models.product import Product
from app.models.user import User
from app.models.category import Category
from app.models.favorite import Favorite

product_bp = Blueprint('product', __name__)

@product_bp.route('', methods=['GET'])
def get_products():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    category_id = request.args.get('category_id', type=int)
    city = request.args.get('city')
    keyword = request.args.get('keyword')
    min_price = request.args.get('min_price', type=float)
    max_price = request.args.get('max_price', type=float)
    sort_by = request.args.get('sort_by', 'latest')
    condition = request.args.get('condition')
    
    query = Product.query.filter_by(status='approved', is_sold=False)
    
    if category_id:
        category = Category.query.get(category_id)
        if category:
            if category.parent_id is None:
                child_categories = Category.query.filter_by(parent_id=category_id).all()
                category_ids = [category_id] + [c.id for c in child_categories]
                query = query.filter(Product.category_id.in_(category_ids))
            else:
                query = query.filter_by(category_id=category_id)
    
    if city:
        query = query.filter(Product.city.like(f'%{city}%'))
    
    if keyword:
        query = query.filter(
            db.or_(
                Product.title.like(f'%{keyword}%'),
                Product.description.like(f'%{keyword}%'),
                Product.brand.like(f'%{keyword}%'),
                Product.model.like(f'%{keyword}%')
            )
        )
    
    if min_price is not None:
        query = query.filter(Product.price >= min_price)
    
    if max_price is not None:
        query = query.filter(Product.price <= max_price)
    
    if condition:
        query = query.filter_by(condition=condition)
    
    if sort_by == 'price_asc':
        query = query.order_by(Product.price.asc())
    elif sort_by == 'price_desc':
        query = query.order_by(Product.price.desc())
    elif sort_by == 'views':
        query = query.order_by(Product.view_count.desc())
    elif sort_by == 'favorites':
        query = query.order_by(Product.favorite_count.desc())
    else:
        query = query.order_by(Product.is_top.desc(), Product.created_at.desc())
    
    pagination = query.paginate(page=page, per_page=per_page, error_out=False)
    
    products = [p.to_simple_dict() for p in pagination.items]
    
    return jsonify({
        'products': products,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })

@product_bp.route('/<int:product_id>', methods=['GET'])
def get_product(product_id):
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    product.view_count += 1
    db.session.commit()
    
    return jsonify(product.to_dict())

@product_bp.route('', methods=['POST'])
@jwt_required()
def create_product():
    current_user_id = get_jwt_identity()
    user = User.query.get(current_user_id)
    
    if not user:
        return jsonify({'error': '用户不存在'}), 404
    
    data = request.get_json()
    
    if not data.get('title') or not data.get('price') or not data.get('category_id'):
        return jsonify({'error': '标题、价格和分类不能为空'}), 400
    
    category = Category.query.get(data.get('category_id'))
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    product = Product(
        title=data.get('title'),
        description=data.get('description'),
        price=float(data.get('price')),
        original_price=float(data.get('original_price')) if data.get('original_price') else None,
        category_id=data.get('category_id'),
        seller_id=current_user_id,
        brand=data.get('brand'),
        model=data.get('model'),
        condition=data.get('condition', '95_new'),
        quality=data.get('quality', 'good'),
        images=','.join(data.get('images', [])) if data.get('images') else None,
        cover_image=data.get('cover_image') or (data.get('images')[0] if data.get('images') else None),
        location=data.get('location') or user.location,
        city=data.get('city') or user.city,
        status='pending'
    )
    
    db.session.add(product)
    db.session.commit()
    
    return jsonify({
        'message': '商品发布成功，等待审核',
        'product': product.to_dict()
    }), 201

@product_bp.route('/<int:product_id>', methods=['PUT'])
@jwt_required()
def update_product(product_id):
    current_user_id = get_jwt_identity()
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    if product.seller_id != current_user_id:
        return jsonify({'error': '无权修改此商品'}), 403
    
    data = request.get_json()
    
    if data.get('title'):
        product.title = data.get('title')
    if data.get('description') is not None:
        product.description = data.get('description')
    if data.get('price') is not None:
        product.price = float(data.get('price'))
    if data.get('original_price') is not None:
        product.original_price = float(data.get('original_price'))
    if data.get('category_id'):
        product.category_id = data.get('category_id')
    if data.get('brand') is not None:
        product.brand = data.get('brand')
    if data.get('model') is not None:
        product.model = data.get('model')
    if data.get('condition'):
        product.condition = data.get('condition')
    if data.get('images') is not None:
        product.images = ','.join(data.get('images')) if data.get('images') else None
    if data.get('cover_image') is not None:
        product.cover_image = data.get('cover_image')
    if data.get('location') is not None:
        product.location = data.get('location')
    if data.get('city') is not None:
        product.city = data.get('city')
    
    product.status = 'pending'
    product.updated_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'message': '商品更新成功，等待重新审核',
        'product': product.to_dict()
    })

@product_bp.route('/<int:product_id>', methods=['DELETE'])
@jwt_required()
def delete_product(product_id):
    current_user_id = get_jwt_identity()
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    if product.seller_id != current_user_id:
        user = User.query.get(current_user_id)
        if not user or not user.is_admin:
            return jsonify({'error': '无权删除此商品'}), 403
    
    Favorite.query.filter_by(product_id=product_id).delete()
    
    db.session.delete(product)
    db.session.commit()
    
    return jsonify({'message': '商品已删除'})

@product_bp.route('/recommended', methods=['GET'])
def get_recommended():
    city = request.args.get('city')
    limit = request.args.get('limit', 10, type=int)
    
    query = Product.query.filter_by(status='approved', is_sold=False)
    
    if city:
        query = query.filter(Product.city.like(f'%{city}%'))
    
    products = query.order_by(
        Product.is_top.desc(),
        Product.favorite_count.desc(),
        Product.view_count.desc(),
        Product.created_at.desc()
    ).limit(limit).all()
    
    return jsonify({
        'products': [p.to_simple_dict() for p in products]
    })

@product_bp.route('/latest', methods=['GET'])
def get_latest():
    limit = request.args.get('limit', 20, type=int)
    
    products = Product.query.filter_by(
        status='approved', 
        is_sold=False
    ).order_by(
        Product.created_at.desc()
    ).limit(limit).all()
    
    return jsonify({
        'products': [p.to_simple_dict() for p in products]
    })
