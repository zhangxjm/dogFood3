from flask import Blueprint, request, jsonify
from app import db
from app.models.product import Product
from app.models.category import Category
from app.models.user import User

search_bp = Blueprint('search', __name__)

@search_bp.route('/products', methods=['GET'])
def search_products():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    keyword = request.args.get('keyword', '')
    category_id = request.args.get('category_id', type=int)
    city = request.args.get('city')
    min_price = request.args.get('min_price', type=float)
    max_price = request.args.get('max_price', type=float)
    sort_by = request.args.get('sort_by', 'relevance')
    condition = request.args.get('condition')
    is_same_city = request.args.get('is_same_city', 'false').lower() == 'true'
    
    query = Product.query.filter_by(status='approved', is_sold=False)
    
    if keyword:
        query = query.filter(
            db.or_(
                Product.title.like(f'%{keyword}%'),
                Product.description.like(f'%{keyword}%'),
                Product.brand.like(f'%{keyword}%'),
                Product.model.like(f'%{keyword}%')
            )
        )
    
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
        if is_same_city:
            query = query.filter(Product.city == city)
        else:
            query = query.filter(Product.city.like(f'%{city}%'))
    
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
    elif sort_by == 'newest':
        query = query.order_by(Product.created_at.desc())
    elif sort_by == 'views':
        query = query.order_by(Product.view_count.desc())
    elif sort_by == 'favorites':
        query = query.order_by(Product.favorite_count.desc())
    else:
        query = query.order_by(
            Product.is_top.desc(),
            Product.favorite_count.desc(),
            Product.view_count.desc(),
            Product.created_at.desc()
        )
    
    pagination = query.paginate(page=page, per_page=per_page, error_out=False)
    
    products = [p.to_simple_dict() for p in pagination.items]
    
    return jsonify({
        'products': products,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page,
        'keyword': keyword
    })

@search_bp.route('/suggestions', methods=['GET'])
def get_suggestions():
    keyword = request.args.get('keyword', '')
    limit = request.args.get('limit', 10, type=int)
    
    if not keyword:
        return jsonify({'suggestions': []})
    
    products = Product.query.filter(
        Product.status == 'approved',
        Product.is_sold == False,
        db.or_(
            Product.title.like(f'%{keyword}%'),
            Product.brand.like(f'%{keyword}%'),
            Product.model.like(f'%{keyword}%')
        )
    ).order_by(Product.favorite_count.desc()).limit(limit).all()
    
    suggestions = []
    seen = set()
    for p in products:
        if p.brand and keyword.lower() in p.brand.lower():
            if p.brand not in seen:
                suggestions.append({'type': 'brand', 'text': p.brand})
                seen.add(p.brand)
        if p.model and keyword.lower() in p.model.lower():
            if p.model not in seen:
                suggestions.append({'type': 'model', 'text': p.model})
                seen.add(p.model)
        if p.title and keyword.lower() in p.title.lower():
            title_key = p.title[:30]
            if title_key not in seen:
                suggestions.append({'type': 'product', 'text': p.title, 'product_id': p.id})
                seen.add(title_key)
    
    return jsonify({'suggestions': suggestions[:limit]})

@search_bp.route('/hot-keywords', methods=['GET'])
def get_hot_keywords():
    limit = request.args.get('limit', 10, type=int)
    
    hot_products = Product.query.filter_by(
        status='approved', 
        is_sold=False
    ).order_by(
        Product.favorite_count.desc(),
        Product.view_count.desc()
    ).limit(20).all()
    
    keywords = []
    seen = set()
    for p in hot_products:
        if p.brand and p.brand not in seen:
            keywords.append(p.brand)
            seen.add(p.brand)
        if p.model and p.model not in seen:
            keywords.append(p.model)
            seen.add(p.model)
        if len(keywords) >= limit:
            break
    
    default_keywords = ['iPhone', 'MacBook', '华为', '小米', 'iPad', '游戏本', '二手手机', '笔记本电脑']
    for kw in default_keywords:
        if kw not in keywords and len(keywords) < limit:
            keywords.append(kw)
    
    return jsonify({
        'hot_keywords': keywords[:limit]
    })

@search_bp.route('/nearby', methods=['GET'])
def get_nearby_products():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    city = request.args.get('city')
    keyword = request.args.get('keyword')
    category_id = request.args.get('category_id', type=int)
    min_price = request.args.get('min_price', type=float)
    max_price = request.args.get('max_price', type=float)
    
    if not city:
        return jsonify({
            'products': [],
            'total': 0,
            'pages': 0,
            'current_page': page
        })
    
    query = Product.query.filter(
        Product.status == 'approved',
        Product.is_sold == False,
        Product.city.like(f'%{city}%')
    )
    
    if keyword:
        query = query.filter(
            db.or_(
                Product.title.like(f'%{keyword}%'),
                Product.description.like(f'%{keyword}%'),
                Product.brand.like(f'%{keyword}%')
            )
        )
    
    if category_id:
        query = query.filter_by(category_id=category_id)
    
    if min_price is not None:
        query = query.filter(Product.price >= min_price)
    
    if max_price is not None:
        query = query.filter(Product.price <= max_price)
    
    pagination = query.order_by(
        Product.is_top.desc(),
        Product.created_at.desc()
    ).paginate(page=page, per_page=per_page, error_out=False)
    
    products = [p.to_simple_dict() for p in pagination.items]
    
    return jsonify({
        'products': products,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page,
        'city': city
    })
