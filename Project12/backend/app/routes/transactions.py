from flask import Blueprint, request, jsonify
from flask_login import login_required, current_user
from datetime import datetime
from sqlalchemy import func, and_
from app import db
from app.models import Transaction, Category

transactions = Blueprint('transactions', __name__)

@transactions.route('/', methods=['GET'])
@login_required
def get_transactions():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 20, type=int)
    category_id = request.args.get('category_id', type=int)
    start_date = request.args.get('start_date')
    end_date = request.args.get('end_date')
    type_filter = request.args.get('type')
    
    query = Transaction.query.filter_by(user_id=current_user.id)
    
    if category_id:
        query = query.filter_by(category_id=category_id)
    
    if start_date:
        try:
            start = datetime.strptime(start_date, '%Y-%m-%d')
            query = query.filter(Transaction.transaction_date >= start)
        except ValueError:
            pass
    
    if end_date:
        try:
            end = datetime.strptime(end_date, '%Y-%m-%d')
            end = end.replace(hour=23, minute=59, second=59)
            query = query.filter(Transaction.transaction_date <= end)
        except ValueError:
            pass
    
    if type_filter:
        query = query.join(Category).filter(Category.type == type_filter)
    
    pagination = query.order_by(Transaction.transaction_date.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    result = []
    for t in pagination.items:
        result.append({
            'id': t.id,
            'amount': t.amount,
            'description': t.description,
            'transaction_date': t.transaction_date.strftime('%Y-%m-%d %H:%M'),
            'category': {
                'id': t.category.id,
                'name': t.category.name,
                'type': t.category.type,
                'icon': t.category.icon,
                'color': t.category.color
            }
        })
    
    return jsonify({
        'items': result,
        'total': pagination.total,
        'page': page,
        'per_page': per_page,
        'pages': pagination.pages
    })

@transactions.route('/<int:id>', methods=['GET'])
@login_required
def get_transaction(id):
    transaction = Transaction.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not transaction:
        return jsonify({'error': '记录不存在'}), 404
    
    return jsonify({
        'id': transaction.id,
        'amount': transaction.amount,
        'description': transaction.description,
        'transaction_date': transaction.transaction_date.strftime('%Y-%m-%d %H:%M'),
        'category_id': transaction.category_id,
        'category': {
            'id': transaction.category.id,
            'name': transaction.category.name,
            'type': transaction.category.type,
            'icon': transaction.category.icon,
            'color': transaction.category.color
        }
    })

@transactions.route('/', methods=['POST'])
@login_required
def create_transaction():
    data = request.get_json()
    
    if not data or not data.get('amount') or not data.get('category_id'):
        return jsonify({'error': '金额和分类不能为空'}), 400
    
    category = Category.query.filter_by(id=data['category_id'], user_id=current_user.id).first()
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    transaction_date = datetime.utcnow()
    if data.get('transaction_date'):
        try:
            transaction_date = datetime.strptime(data['transaction_date'], '%Y-%m-%d %H:%M')
        except ValueError:
            try:
                transaction_date = datetime.strptime(data['transaction_date'], '%Y-%m-%d')
            except ValueError:
                pass
    
    transaction = Transaction(
        amount=float(data['amount']),
        description=data.get('description', ''),
        transaction_date=transaction_date,
        category_id=data['category_id'],
        user_id=current_user.id
    )
    
    db.session.add(transaction)
    db.session.commit()
    
    return jsonify({
        'message': '记录创建成功',
        'transaction': {
            'id': transaction.id,
            'amount': transaction.amount,
            'description': transaction.description,
            'transaction_date': transaction.transaction_date.strftime('%Y-%m-%d %H:%M'),
            'category_id': transaction.category_id
        }
    }), 201

@transactions.route('/<int:id>', methods=['PUT'])
@login_required
def update_transaction(id):
    transaction = Transaction.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not transaction:
        return jsonify({'error': '记录不存在'}), 404
    
    data = request.get_json()
    
    if data.get('amount'):
        transaction.amount = float(data['amount'])
    
    if data.get('description') is not None:
        transaction.description = data['description']
    
    if data.get('category_id'):
        category = Category.query.filter_by(id=data['category_id'], user_id=current_user.id).first()
        if not category:
            return jsonify({'error': '分类不存在'}), 404
        transaction.category_id = data['category_id']
    
    if data.get('transaction_date'):
        try:
            transaction.transaction_date = datetime.strptime(data['transaction_date'], '%Y-%m-%d %H:%M')
        except ValueError:
            try:
                transaction.transaction_date = datetime.strptime(data['transaction_date'], '%Y-%m-%d')
            except ValueError:
                pass
    
    db.session.commit()
    
    return jsonify({
        'message': '记录更新成功',
        'transaction': {
            'id': transaction.id,
            'amount': transaction.amount,
            'description': transaction.description,
            'transaction_date': transaction.transaction_date.strftime('%Y-%m-%d %H:%M')
        }
    })

@transactions.route('/<int:id>', methods=['DELETE'])
@login_required
def delete_transaction(id):
    transaction = Transaction.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not transaction:
        return jsonify({'error': '记录不存在'}), 404
    
    db.session.delete(transaction)
    db.session.commit()
    
    return jsonify({'message': '记录删除成功'})

@transactions.route('/stats/summary', methods=['GET'])
@login_required
def get_summary():
    start_date = request.args.get('start_date')
    end_date = request.args.get('end_date')
    
    base_query = Transaction.query.filter_by(user_id=current_user.id)
    
    filters = []
    if start_date:
        try:
            start = datetime.strptime(start_date, '%Y-%m-%d')
            filters.append(Transaction.transaction_date >= start)
        except ValueError:
            pass
    
    if end_date:
        try:
            end = datetime.strptime(end_date, '%Y-%m-%d')
            end = end.replace(hour=23, minute=59, second=59)
            filters.append(Transaction.transaction_date <= end)
        except ValueError:
            pass
    
    total_income = db.session.query(func.sum(Transaction.amount)).select_from(Transaction).join(Category).filter(
        Transaction.user_id == current_user.id,
        Category.type == 'income',
        *filters
    ).scalar() or 0
    
    total_expense = db.session.query(func.sum(Transaction.amount)).select_from(Transaction).join(Category).filter(
        Transaction.user_id == current_user.id,
        Category.type == 'expense',
        *filters
    ).scalar() or 0
    
    count_query = base_query
    for f in filters:
        count_query = count_query.filter(f)
    transaction_count = count_query.count()
    
    return jsonify({
        'total_income': total_income,
        'total_expense': total_expense,
        'balance': total_income - total_expense,
        'transaction_count': transaction_count
    })
