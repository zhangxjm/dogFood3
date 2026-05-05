from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from datetime import datetime
from app import db
from app.models.user import User
from app.models.product import Product
from app.models.transaction import Transaction
from app.models.category import Category

admin_bp = Blueprint('admin', __name__)

def require_admin(func):
    from functools import wraps
    @wraps(func)
    @jwt_required()
    def wrapper(*args, **kwargs):
        current_user_id = get_jwt_identity()
        user = User.query.get(current_user_id)
        if not user or not user.is_admin:
            return jsonify({'error': '需要管理员权限'}), 403
        return func(*args, **kwargs)
    return wrapper

@admin_bp.route('/products/pending', methods=['GET'])
@require_admin
def get_pending_products():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    
    pagination = Product.query.filter_by(
        status='pending'
    ).order_by(Product.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    products = []
    for p in pagination.items:
        p_dict = p.to_dict()
        if p.seller:
            p_dict['seller'] = {
                'id': p.seller.id,
                'username': p.seller.username,
                'nickname': p.seller.nickname,
                'phone': p.seller.phone
            }
        products.append(p_dict)
    
    return jsonify({
        'products': products,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })

@admin_bp.route('/products/<int:product_id>/approve', methods=['POST'])
@require_admin
def approve_product(product_id):
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    if product.status != 'pending':
        return jsonify({'error': '商品不在待审核状态'}), 400
    
    product.status = 'approved'
    product.updated_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'message': '商品审核通过',
        'product': product.to_dict()
    })

@admin_bp.route('/products/<int:product_id>/reject', methods=['POST'])
@require_admin
def reject_product(product_id):
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    if product.status != 'pending':
        return jsonify({'error': '商品不在待审核状态'}), 400
    
    data = request.get_json() or {}
    reason = data.get('reason', '商品不符合规范')
    
    product.status = 'rejected'
    product.updated_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'message': '商品审核未通过',
        'reason': reason,
        'product': product.to_dict()
    })

@admin_bp.route('/products/<int:product_id>/offline', methods=['POST'])
@require_admin
def offline_product(product_id):
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    data = request.get_json() or {}
    reason = data.get('reason', '商品违规')
    
    product.status = 'offline'
    product.updated_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'message': '商品已下架',
        'reason': reason,
        'product': product.to_dict()
    })

@admin_bp.route('/products/<int:product_id>/online', methods=['POST'])
@require_admin
def online_product(product_id):
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    if product.status != 'offline' and product.status != 'rejected':
        return jsonify({'error': '商品状态不允许上架'}), 400
    
    product.status = 'approved'
    product.updated_at = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'message': '商品已上架',
        'product': product.to_dict()
    })

@admin_bp.route('/products', methods=['GET'])
@require_admin
def get_all_products():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    status = request.args.get('status')
    keyword = request.args.get('keyword')
    seller_id = request.args.get('seller_id', type=int)
    
    query = Product.query
    
    if status:
        query = query.filter_by(status=status)
    
    if keyword:
        query = query.filter(
            db.or_(
                Product.title.like(f'%{keyword}%'),
                Product.brand.like(f'%{keyword}%'),
                Product.model.like(f'%{keyword}%')
            )
        )
    
    if seller_id:
        query = query.filter_by(seller_id=seller_id)
    
    pagination = query.order_by(Product.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    products = []
    for p in pagination.items:
        p_dict = p.to_dict()
        if p.seller:
            p_dict['seller'] = {
                'id': p.seller.id,
                'username': p.seller.username,
                'nickname': p.seller.nickname
            }
        products.append(p_dict)
    
    return jsonify({
        'products': products,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })

@admin_bp.route('/products/<int:product_id>', methods=['GET'])
@require_admin
def get_admin_product_detail(product_id):
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    p_dict = product.to_dict()
    if product.seller:
        p_dict['seller'] = {
            'id': product.seller.id,
            'username': product.seller.username,
            'nickname': product.seller.nickname
        }
    
    return jsonify(p_dict)

@admin_bp.route('/products/<int:product_id>', methods=['DELETE'])
@require_admin
def delete_admin_product(product_id):
    product = Product.query.get(product_id)
    
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    db.session.delete(product)
    db.session.commit()
    
    return jsonify({'message': '商品已删除'})

@admin_bp.route('/users', methods=['GET'])
@require_admin
def get_all_users():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    keyword = request.args.get('keyword')
    is_active = request.args.get('is_active', type=bool)
    
    query = User.query
    
    if keyword:
        query = query.filter(
            db.or_(
                User.username.like(f'%{keyword}%'),
                User.nickname.like(f'%{keyword}%'),
                User.phone.like(f'%{keyword}%')
            )
        )
    
    if is_active is not None:
        query = query.filter_by(is_active=is_active)
    
    pagination = query.order_by(User.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    users = []
    for u in pagination.items:
        u_dict = u.to_dict()
        u_dict['product_count'] = u.products.count()
        users.append(u_dict)
    
    return jsonify({
        'users': users,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })

@admin_bp.route('/users/<int:user_id>/ban', methods=['POST'])
@require_admin
def ban_user(user_id):
    user = User.query.get(user_id)
    
    if not user:
        return jsonify({'error': '用户不存在'}), 404
    
    if user.is_admin:
        return jsonify({'error': '不能禁用管理员'}), 400
    
    user.is_active = False
    db.session.commit()
    
    return jsonify({
        'message': '用户已禁用',
        'user': user.to_dict()
    })

@admin_bp.route('/users/<int:user_id>/unban', methods=['POST'])
@require_admin
def unban_user(user_id):
    user = User.query.get(user_id)
    
    if not user:
        return jsonify({'error': '用户不存在'}), 404
    
    user.is_active = True
    db.session.commit()
    
    return jsonify({
        'message': '用户已解封',
        'user': user.to_dict()
    })

@admin_bp.route('/transactions', methods=['GET'])
@require_admin
def get_all_transactions():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    status = request.args.get('status')
    
    query = Transaction.query
    
    if status:
        query = query.filter_by(status=status)
    
    pagination = query.order_by(Transaction.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    transactions = [t.to_dict() for t in pagination.items]
    
    return jsonify({
        'transactions': transactions,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })

@admin_bp.route('/stats', methods=['GET'])
@admin_bp.route('/statistics', methods=['GET'])
@require_admin
def get_statistics():
    total_users = User.query.count()
    total_products = Product.query.count()
    pending_products = Product.query.filter_by(status='pending').count()
    approved_products = Product.query.filter_by(status='approved').count()
    sold_products = Product.query.filter_by(is_sold=True).count()
    
    total_transactions = Transaction.query.count()
    pending_transactions = Transaction.query.filter_by(status='pending').count()
    paid_transactions = Transaction.query.filter_by(status='paid').count()
    completed_transactions = Transaction.query.filter_by(status='completed').count()
    
    total_amount = db.session.query(
        db.func.sum(Transaction.total_amount)
    ).filter(Transaction.status == 'completed').scalar() or 0
    
    stats = {
        'total_users': total_users,
        'total_products': total_products,
        'pending_products': pending_products,
        'approved_products': approved_products,
        'sold_products': sold_products,
        'total_transactions': total_transactions,
        'pending_transactions': pending_transactions,
        'paid_transactions': paid_transactions,
        'completed_transactions': completed_transactions,
        'total_amount': float(total_amount),
        'users': {
            'total': total_users
        },
        'products': {
            'total': total_products,
            'pending': pending_products,
            'approved': approved_products,
            'sold': sold_products
        },
        'transactions': {
            'total': total_transactions,
            'pending': pending_transactions,
            'paid': paid_transactions,
            'completed': completed_transactions,
            'total_amount': float(total_amount)
        }
    }
    
    return jsonify({
        **stats,
        'stats': stats
    })

@admin_bp.route('/categories', methods=['GET'])
@require_admin
def get_admin_categories():
    from app.models.product import Product
    
    parent_only = request.args.get('parent_only', 'true').lower() == 'true'
    include_children = request.args.get('include_children', 'true').lower() == 'true'
    
    if parent_only:
        categories = Category.query.filter_by(
            parent_id=None
        ).order_by(Category.sort_order.asc()).all()
        
        result = []
        for cat in categories:
            cat_dict = cat.to_dict()
            if include_children:
                children = Category.query.filter_by(
                    parent_id=cat.id
                ).order_by(Category.sort_order.asc()).all()
                cat_dict['children'] = [c.to_dict() for c in children]
                cat_dict['product_count'] = Product.query.filter(
                    Product.category_id.in_([cat.id] + [c.id for c in children])
                ).count()
            else:
                cat_dict['product_count'] = Product.query.filter_by(
                    category_id=cat.id
                ).count()
            result.append(cat_dict)
        
        return jsonify({'categories': result})
    else:
        categories = Category.query.order_by(Category.sort_order.asc()).all()
        
        return jsonify({
            'categories': [c.to_dict() for c in categories]
        })

@admin_bp.route('/categories', methods=['POST'])
@require_admin
def create_admin_category():
    data = request.get_json()
    
    if not data.get('name'):
        return jsonify({'error': '分类名称不能为空'}), 400
    
    existing = Category.query.filter_by(name=data.get('name')).first()
    if existing:
        return jsonify({'error': '分类名称已存在'}), 400
    
    category = Category(
        name=data.get('name'),
        name_en=data.get('name_en'),
        description=data.get('description'),
        icon=data.get('icon'),
        parent_id=data.get('parent_id'),
        sort_order=data.get('sort_order', 0)
    )
    
    db.session.add(category)
    db.session.commit()
    
    return jsonify({
        'message': '分类创建成功',
        'category': category.to_dict()
    }), 201

@admin_bp.route('/categories/<int:category_id>', methods=['GET'])
@require_admin
def get_admin_category(category_id):
    category = Category.query.get(category_id)
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    return jsonify(category.to_dict())

@admin_bp.route('/categories/<int:category_id>', methods=['PUT'])
@require_admin
def update_admin_category(category_id):
    category = Category.query.get(category_id)
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    data = request.get_json()
    
    if data.get('name'):
        existing = Category.query.filter(
            Category.name == data.get('name'),
            Category.id != category_id
        ).first()
        if existing:
            return jsonify({'error': '分类名称已存在'}), 400
        category.name = data.get('name')
    if data.get('name_en') is not None:
        category.name_en = data.get('name_en')
    if data.get('description') is not None:
        category.description = data.get('description')
    if data.get('icon') is not None:
        category.icon = data.get('icon')
    if data.get('parent_id') is not None:
        if data.get('parent_id') == category_id:
            return jsonify({'error': '不能将自己设为父分类'}), 400
        category.parent_id = data.get('parent_id')
    if data.get('sort_order') is not None:
        category.sort_order = data.get('sort_order')
    if data.get('is_active') is not None:
        category.is_active = data.get('is_active')
    
    db.session.commit()
    
    return jsonify({
        'message': '分类更新成功',
        'category': category.to_dict()
    })

@admin_bp.route('/categories/<int:category_id>', methods=['DELETE'])
@require_admin
def delete_admin_category(category_id):
    from app.models.product import Product
    
    category = Category.query.get(category_id)
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    product_count = Product.query.filter_by(category_id=category_id).count()
    if product_count > 0:
        return jsonify({'error': '该分类下还有商品，无法删除'}), 400
    
    children = Category.query.filter_by(parent_id=category_id).all()
    for child in children:
        child.parent_id = None
    
    db.session.delete(category)
    db.session.commit()
    
    return jsonify({'message': '分类已删除'})
