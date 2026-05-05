from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from app import db
from app.models.user import User
from app.models.product import Product
from app.models.transaction import Transaction

user_bp = Blueprint('user', __name__)

@user_bp.route('/<int:user_id>', methods=['GET'])
def get_user_info(user_id):
    user = User.query.get(user_id)
    if not user:
        return jsonify({'error': '用户不存在'}), 404
    
    return jsonify(user.to_dict())

@user_bp.route('/<int:user_id>/products', methods=['GET'])
def get_user_products(user_id):
    user = User.query.get(user_id)
    if not user:
        return jsonify({'error': '用户不存在'}), 404
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    status = request.args.get('status')
    
    query = Product.query.filter_by(seller_id=user_id, is_sold=False)
    
    if status:
        query = query.filter_by(status=status)
    else:
        query = query.filter_by(status='approved')
    
    pagination = query.order_by(Product.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    products = [p.to_simple_dict() for p in pagination.items]
    
    return jsonify({
        'products': products,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })

@user_bp.route('/me/my-products', methods=['GET'])
@jwt_required()
def get_my_products():
    current_user_id = get_jwt_identity()
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    status = request.args.get('status')
    is_sold = request.args.get('is_sold', type=bool)
    
    query = Product.query.filter_by(seller_id=current_user_id)
    
    if status:
        query = query.filter_by(status=status)
    if is_sold is not None:
        query = query.filter_by(is_sold=is_sold)
    
    pagination = query.order_by(Product.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    products = [p.to_dict() for p in pagination.items]
    
    return jsonify({
        'products': products,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })

@user_bp.route('/me/my-purchases', methods=['GET'])
@jwt_required()
def get_my_purchases():
    current_user_id = get_jwt_identity()
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    status = request.args.get('status')
    
    query = Transaction.query.filter_by(buyer_id=current_user_id)
    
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

@user_bp.route('/me/my-sales', methods=['GET'])
@jwt_required()
def get_my_sales():
    current_user_id = get_jwt_identity()
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    status = request.args.get('status')
    
    query = Transaction.query.filter_by(seller_id=current_user_id)
    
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

@user_bp.route('/me/statistics', methods=['GET'])
@jwt_required()
def get_my_statistics():
    current_user_id = get_jwt_identity()
    
    total_products = Product.query.filter_by(seller_id=current_user_id).count()
    sold_products = Product.query.filter_by(seller_id=current_user_id, is_sold=True).count()
    pending_products = Product.query.filter_by(seller_id=current_user_id, status='pending').count()
    approved_products = Product.query.filter_by(seller_id=current_user_id, status='approved', is_sold=False).count()
    
    total_purchases = Transaction.query.filter_by(buyer_id=current_user_id).count()
    total_sales = Transaction.query.filter_by(seller_id=current_user_id).count()
    
    return jsonify({
        'total_products': total_products,
        'sold_products': sold_products,
        'pending_products': pending_products,
        'approved_products': approved_products,
        'total_purchases': total_purchases,
        'total_sales': total_sales
    })
