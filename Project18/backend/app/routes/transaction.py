from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from datetime import datetime
import uuid
from app import db
from app.models.transaction import Transaction
from app.models.product import Product
from app.models.user import User

transaction_bp = Blueprint('transaction', __name__)

def generate_transaction_no():
    timestamp = datetime.now().strftime('%Y%m%d%H%M%S')
    unique = uuid.uuid4().hex[:6].upper()
    return f'TX{timestamp}{unique}'

@transaction_bp.route('', methods=['POST'])
@jwt_required()
def create_transaction():
    current_user_id = get_jwt_identity()
    data = request.get_json()
    
    product_id = data.get('product_id')
    if not product_id:
        return jsonify({'error': '商品ID不能为空'}), 400
    
    product = Product.query.get(product_id)
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    if product.is_sold:
        return jsonify({'error': '商品已售出'}), 400
    
    if product.status != 'approved':
        return jsonify({'error': '商品未通过审核，无法购买'}), 400
    
    if product.seller_id == current_user_id:
        return jsonify({'error': '不能购买自己的商品'}), 400
    
    buyer = User.query.get(current_user_id)
    if not buyer:
        return jsonify({'error': '用户不存在'}), 404
    
    quantity = data.get('quantity', 1)
    total_amount = product.price * quantity
    
    transaction = Transaction(
        transaction_no=generate_transaction_no(),
        product_id=product_id,
        seller_id=product.seller_id,
        buyer_id=current_user_id,
        price=product.price,
        quantity=quantity,
        total_amount=total_amount,
        status='pending',
        delivery_name=data.get('delivery_name'),
        delivery_phone=data.get('delivery_phone'),
        delivery_address=data.get('delivery_address'),
        buyer_note=data.get('buyer_note')
    )
    
    db.session.add(transaction)
    db.session.commit()
    
    return jsonify({
        'message': '订单创建成功',
        'transaction': transaction.to_dict()
    }), 201

@transaction_bp.route('/<int:transaction_id>', methods=['GET'])
@jwt_required()
def get_transaction(transaction_id):
    current_user_id = get_jwt_identity()
    
    transaction = Transaction.query.get(transaction_id)
    if not transaction:
        return jsonify({'error': '订单不存在'}), 404
    
    if transaction.buyer_id != current_user_id and transaction.seller_id != current_user_id:
        user = User.query.get(current_user_id)
        if not user or not user.is_admin:
            return jsonify({'error': '无权查看此订单'}), 403
    
    return jsonify(transaction.to_dict())

@transaction_bp.route('/<int:transaction_id>/pay', methods=['POST'])
@jwt_required()
def pay_transaction(transaction_id):
    current_user_id = get_jwt_identity()
    
    transaction = Transaction.query.get(transaction_id)
    if not transaction:
        return jsonify({'error': '订单不存在'}), 404
    
    if transaction.buyer_id != current_user_id:
        return jsonify({'error': '无权操作此订单'}), 403
    
    if transaction.status != 'pending':
        return jsonify({'error': '订单状态不允许支付'}), 400
    
    payment_method = request.get_json().get('payment_method', 'balance')
    
    transaction.status = 'paid'
    transaction.payment_method = payment_method
    transaction.payment_time = datetime.utcnow()
    
    db.session.commit()
    
    return jsonify({
        'message': '支付成功',
        'transaction': transaction.to_dict()
    })

@transaction_bp.route('/<int:transaction_id>/cancel', methods=['POST'])
@jwt_required()
def cancel_transaction(transaction_id):
    current_user_id = get_jwt_identity()
    
    transaction = Transaction.query.get(transaction_id)
    if not transaction:
        return jsonify({'error': '订单不存在'}), 404
    
    if transaction.buyer_id != current_user_id and transaction.seller_id != current_user_id:
        return jsonify({'error': '无权操作此订单'}), 403
    
    if transaction.status not in ['pending', 'paid']:
        return jsonify({'error': '订单状态不允许取消'}), 400
    
    data = request.get_json() or {}
    cancel_reason = data.get('cancel_reason', '用户取消')
    
    transaction.status = 'cancelled'
    transaction.cancelled_at = datetime.utcnow()
    transaction.cancel_reason = cancel_reason
    
    db.session.commit()
    
    return jsonify({
        'message': '订单已取消',
        'transaction': transaction.to_dict()
    })

@transaction_bp.route('/<int:transaction_id>/confirm', methods=['POST'])
@jwt_required()
def confirm_transaction(transaction_id):
    current_user_id = get_jwt_identity()
    
    transaction = Transaction.query.get(transaction_id)
    if not transaction:
        return jsonify({'error': '订单不存在'}), 404
    
    if transaction.buyer_id != current_user_id:
        return jsonify({'error': '无权操作此订单'}), 403
    
    if transaction.status != 'paid':
        return jsonify({'error': '订单状态不允许确认收货'}), 400
    
    transaction.status = 'completed'
    transaction.completed_at = datetime.utcnow()
    
    product = Product.query.get(transaction.product_id)
    if product:
        product.is_sold = True
        product.sold_at = datetime.utcnow()
    
    seller = User.query.get(transaction.seller_id)
    if seller:
        seller.balance += transaction.total_amount
    
    db.session.commit()
    
    return jsonify({
        'message': '确认收货成功，交易完成',
        'transaction': transaction.to_dict()
    })

@transaction_bp.route('/<int:transaction_id>/ship', methods=['POST'])
@jwt_required()
def ship_transaction(transaction_id):
    current_user_id = get_jwt_identity()
    
    transaction = Transaction.query.get(transaction_id)
    if not transaction:
        return jsonify({'error': '订单不存在'}), 404
    
    if transaction.seller_id != current_user_id:
        return jsonify({'error': '无权操作此订单'}), 403
    
    if transaction.status != 'paid':
        return jsonify({'error': '订单状态不允许发货'}), 400
    
    transaction.status = 'shipped'
    db.session.commit()
    
    return jsonify({
        'message': '发货成功',
        'transaction': transaction.to_dict()
    })

@transaction_bp.route('', methods=['GET'])
@jwt_required()
def get_my_transactions():
    current_user_id = get_jwt_identity()
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    status = request.args.get('status')
    role = request.args.get('role')
    
    query = Transaction.query
    
    if role == 'buyer':
        query = query.filter_by(buyer_id=current_user_id)
    elif role == 'seller':
        query = query.filter_by(seller_id=current_user_id)
    else:
        query = query.filter(
            db.or_(
                Transaction.buyer_id == current_user_id,
                Transaction.seller_id == current_user_id
            )
        )
    
    if status:
        query = query.filter_by(status=status)
    
    pagination = query.order_by(Transaction.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    transactions = []
    for t in pagination.items:
        t_dict = t.to_dict()
        t_dict['role'] = 'buyer' if t.buyer_id == current_user_id else 'seller'
        transactions.append(t_dict)
    
    return jsonify({
        'transactions': transactions,
        'total': pagination.total,
        'pages': pagination.pages,
        'current_page': page
    })
