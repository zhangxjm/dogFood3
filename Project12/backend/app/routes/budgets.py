from flask import Blueprint, request, jsonify
from flask_login import login_required, current_user
from datetime import datetime
from sqlalchemy import func
from app import db
from app.models import Budget, Category, Transaction

budgets = Blueprint('budgets', __name__)

@budgets.route('/', methods=['GET'])
@login_required
def get_budgets():
    month = request.args.get('month')
    
    if not month:
        now = datetime.now()
        month = now.strftime('%Y-%m')
    
    query = Budget.query.filter_by(user_id=current_user.id, month=month)
    budgets = query.all()
    
    result = []
    for budget in budgets:
        spent = 0
        if budget.category_id:
            category = Category.query.get(budget.category_id)
            start_date = datetime.strptime(month + '-01', '%Y-%m-%d')
            if start_date.month == 12:
                end_date = start_date.replace(year=start_date.year + 1, month=1, day=1)
            else:
                end_date = start_date.replace(month=start_date.month + 1, day=1)
            
            spent = db.session.query(func.sum(Transaction.amount)).filter(
                Transaction.user_id == current_user.id,
                Transaction.category_id == budget.category_id,
                Transaction.transaction_date >= start_date,
                Transaction.transaction_date < end_date
            ).scalar() or 0
        else:
            start_date = datetime.strptime(month + '-01', '%Y-%m-%d')
            if start_date.month == 12:
                end_date = start_date.replace(year=start_date.year + 1, month=1, day=1)
            else:
                end_date = start_date.replace(month=start_date.month + 1, day=1)
            
            spent = db.session.query(func.sum(Transaction.amount)).join(Category).filter(
                Transaction.user_id == current_user.id,
                Category.type == 'expense',
                Transaction.transaction_date >= start_date,
                Transaction.transaction_date < end_date
            ).scalar() or 0
        
        result.append({
            'id': budget.id,
            'amount': budget.amount,
            'month': budget.month,
            'category_id': budget.category_id,
            'category': {
                'id': budget.category.id,
                'name': budget.category.name,
                'icon': budget.category.icon,
                'color': budget.category.color
            } if budget.category else None,
            'spent': spent,
            'remaining': budget.amount - spent,
            'percentage': min((spent / budget.amount) * 100, 100) if budget.amount > 0 else 0
        })
    
    return jsonify(result)

@budgets.route('/<int:id>', methods=['GET'])
@login_required
def get_budget(id):
    budget = Budget.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not budget:
        return jsonify({'error': '预算不存在'}), 404
    
    spent = 0
    if budget.category_id:
        start_date = datetime.strptime(budget.month + '-01', '%Y-%m-%d')
        if start_date.month == 12:
            end_date = start_date.replace(year=start_date.year + 1, month=1, day=1)
        else:
            end_date = start_date.replace(month=start_date.month + 1, day=1)
        
        spent = db.session.query(func.sum(Transaction.amount)).filter(
            Transaction.user_id == current_user.id,
            Transaction.category_id == budget.category_id,
            Transaction.transaction_date >= start_date,
            Transaction.transaction_date < end_date
        ).scalar() or 0
    else:
        start_date = datetime.strptime(budget.month + '-01', '%Y-%m-%d')
        if start_date.month == 12:
            end_date = start_date.replace(year=start_date.year + 1, month=1, day=1)
        else:
            end_date = start_date.replace(month=start_date.month + 1, day=1)
        
        spent = db.session.query(func.sum(Transaction.amount)).join(Category).filter(
            Transaction.user_id == current_user.id,
            Category.type == 'expense',
            Transaction.transaction_date >= start_date,
            Transaction.transaction_date < end_date
        ).scalar() or 0
    
    return jsonify({
        'id': budget.id,
        'amount': budget.amount,
        'month': budget.month,
        'category_id': budget.category_id,
        'category': {
            'id': budget.category.id,
            'name': budget.category.name,
            'icon': budget.category.icon,
            'color': budget.category.color
        } if budget.category else None,
        'spent': spent,
        'remaining': budget.amount - spent,
        'percentage': min((spent / budget.amount) * 100, 100) if budget.amount > 0 else 0
    })

@budgets.route('/', methods=['POST'])
@login_required
def create_budget():
    data = request.get_json()
    
    if not data or not data.get('amount') or not data.get('month'):
        return jsonify({'error': '金额和月份不能为空'}), 400
    
    category_id = data.get('category_id')
    
    existing = Budget.query.filter_by(
        user_id=current_user.id,
        month=data['month'],
        category_id=category_id
    ).first()
    
    if existing:
        return jsonify({'error': '该月度预算已存在'}), 400
    
    if category_id:
        category = Category.query.filter_by(id=category_id, user_id=current_user.id).first()
        if not category:
            return jsonify({'error': '分类不存在'}), 404
    
    budget = Budget(
        amount=float(data['amount']),
        month=data['month'],
        category_id=category_id,
        user_id=current_user.id
    )
    
    db.session.add(budget)
    db.session.commit()
    
    return jsonify({
        'message': '预算创建成功',
        'budget': {
            'id': budget.id,
            'amount': budget.amount,
            'month': budget.month,
            'category_id': budget.category_id
        }
    }), 201

@budgets.route('/<int:id>', methods=['PUT'])
@login_required
def update_budget(id):
    budget = Budget.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not budget:
        return jsonify({'error': '预算不存在'}), 404
    
    data = request.get_json()
    
    if data.get('amount'):
        budget.amount = float(data['amount'])
    
    db.session.commit()
    
    return jsonify({
        'message': '预算更新成功',
        'budget': {
            'id': budget.id,
            'amount': budget.amount,
            'month': budget.month
        }
    })

@budgets.route('/<int:id>', methods=['DELETE'])
@login_required
def delete_budget(id):
    budget = Budget.query.filter_by(id=id, user_id=current_user.id).first()
    
    if not budget:
        return jsonify({'error': '预算不存在'}), 404
    
    db.session.delete(budget)
    db.session.commit()
    
    return jsonify({'message': '预算删除成功'})

@budgets.route('/check-overbudget', methods=['GET'])
@login_required
def check_overbudget():
    now = datetime.now()
    month = now.strftime('%Y-%m')
    
    budgets = Budget.query.filter_by(user_id=current_user.id, month=month).all()
    
    overbudget_items = []
    
    for budget in budgets:
        spent = 0
        if budget.category_id:
            start_date = datetime.strptime(month + '-01', '%Y-%m-%d')
            if start_date.month == 12:
                end_date = start_date.replace(year=start_date.year + 1, month=1, day=1)
            else:
                end_date = start_date.replace(month=start_date.month + 1, day=1)
            
            spent = db.session.query(func.sum(Transaction.amount)).filter(
                Transaction.user_id == current_user.id,
                Transaction.category_id == budget.category_id,
                Transaction.transaction_date >= start_date,
                Transaction.transaction_date < end_date
            ).scalar() or 0
        else:
            start_date = datetime.strptime(month + '-01', '%Y-%m-%d')
            if start_date.month == 12:
                end_date = start_date.replace(year=start_date.year + 1, month=1, day=1)
            else:
                end_date = start_date.replace(month=start_date.month + 1, day=1)
            
            spent = db.session.query(func.sum(Transaction.amount)).join(Category).filter(
                Transaction.user_id == current_user.id,
                Category.type == 'expense',
                Transaction.transaction_date >= start_date,
                Transaction.transaction_date < end_date
            ).scalar() or 0
        
        if spent > budget.amount:
            overbudget_items.append({
                'id': budget.id,
                'amount': budget.amount,
                'spent': spent,
                'overage': spent - budget.amount,
                'category': {
                    'id': budget.category.id,
                    'name': budget.category.name,
                    'icon': budget.category.icon,
                    'color': budget.category.color
                } if budget.category else None,
                'is_total': budget.category_id is None
            })
    
    return jsonify({
        'month': month,
        'overbudget_items': overbudget_items,
        'has_overbudget': len(overbudget_items) > 0
    })
