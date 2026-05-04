from flask import Blueprint, request, jsonify
from flask_login import login_required, current_user
from datetime import datetime, timedelta
from calendar import monthrange
from sqlalchemy import func
from app import db
from app.models import Transaction, Category

reports = Blueprint('reports', __name__)

@reports.route('/monthly-summary', methods=['GET'])
@login_required
def monthly_summary():
    year = request.args.get('year', datetime.now().year, type=int)
    month = request.args.get('month', datetime.now().month, type=int)
    
    start_date = datetime(year, month, 1)
    if month == 12:
        end_date = datetime(year + 1, 1, 1)
    else:
        end_date = datetime(year, month + 1, 1)
    
    total_income = db.session.query(func.sum(Transaction.amount)).select_from(Transaction).join(Category).filter(
        Transaction.user_id == current_user.id,
        Transaction.transaction_date >= start_date,
        Transaction.transaction_date < end_date,
        Category.type == 'income'
    ).scalar() or 0
    
    total_expense = db.session.query(func.sum(Transaction.amount)).select_from(Transaction).join(Category).filter(
        Transaction.user_id == current_user.id,
        Transaction.transaction_date >= start_date,
        Transaction.transaction_date < end_date,
        Category.type == 'expense'
    ).scalar() or 0
    
    income_by_category = db.session.query(
        Category.id,
        Category.name,
        Category.icon,
        Category.color,
        func.sum(Transaction.amount).label('total')
    ).join(Transaction).filter(
        Transaction.user_id == current_user.id,
        Transaction.transaction_date >= start_date,
        Transaction.transaction_date < end_date,
        Category.type == 'income'
    ).group_by(Category.id).all()
    
    expense_by_category = db.session.query(
        Category.id,
        Category.name,
        Category.icon,
        Category.color,
        func.sum(Transaction.amount).label('total')
    ).join(Transaction).filter(
        Transaction.user_id == current_user.id,
        Transaction.transaction_date >= start_date,
        Transaction.transaction_date < end_date,
        Category.type == 'expense'
    ).group_by(Category.id).all()
    
    daily_income = []
    daily_expense = []
    days_in_month = monthrange(year, month)[1]
    
    for day in range(1, days_in_month + 1):
        day_start = datetime(year, month, day)
        day_end = day_start + timedelta(days=1)
        
        day_income = db.session.query(func.sum(Transaction.amount)).join(Category).filter(
            Transaction.user_id == current_user.id,
            Transaction.transaction_date >= day_start,
            Transaction.transaction_date < day_end,
            Category.type == 'income'
        ).scalar() or 0
        
        day_expense = db.session.query(func.sum(Transaction.amount)).join(Category).filter(
            Transaction.user_id == current_user.id,
            Transaction.transaction_date >= day_start,
            Transaction.transaction_date < day_end,
            Category.type == 'expense'
        ).scalar() or 0
        
        daily_income.append({
            'date': f'{year}-{month:02d}-{day:02d}',
            'amount': day_income
        })
        daily_expense.append({
            'date': f'{year}-{month:02d}-{day:02d}',
            'amount': day_expense
        })
    
    return jsonify({
        'month': f'{year}-{month:02d}',
        'total_income': total_income,
        'total_expense': total_expense,
        'balance': total_income - total_expense,
        'income_by_category': [
            {
                'id': row.id,
                'name': row.name,
                'icon': row.icon,
                'color': row.color,
                'amount': row.total,
                'percentage': (row.total / total_income * 100) if total_income > 0 else 0
            } for row in income_by_category
        ],
        'expense_by_category': [
            {
                'id': row.id,
                'name': row.name,
                'icon': row.icon,
                'color': row.color,
                'amount': row.total,
                'percentage': (row.total / total_expense * 100) if total_expense > 0 else 0
            } for row in expense_by_category
        ],
        'daily_income': daily_income,
        'daily_expense': daily_expense
    })

@reports.route('/yearly-summary', methods=['GET'])
@login_required
def yearly_summary():
    year = request.args.get('year', datetime.now().year, type=int)
    
    monthly_data = []
    
    for month in range(1, 13):
        start_date = datetime(year, month, 1)
        if month == 12:
            end_date = datetime(year + 1, 1, 1)
        else:
            end_date = datetime(year, month + 1, 1)
        
        income = db.session.query(func.sum(Transaction.amount)).join(Category).filter(
            Transaction.user_id == current_user.id,
            Transaction.transaction_date >= start_date,
            Transaction.transaction_date < end_date,
            Category.type == 'income'
        ).scalar() or 0
        
        expense = db.session.query(func.sum(Transaction.amount)).join(Category).filter(
            Transaction.user_id == current_user.id,
            Transaction.transaction_date >= start_date,
            Transaction.transaction_date < end_date,
            Category.type == 'expense'
        ).scalar() or 0
        
        monthly_data.append({
            'month': f'{year}-{month:02d}',
            'income': income,
            'expense': expense,
            'balance': income - expense
        })
    
    total_income = sum(item['income'] for item in monthly_data)
    total_expense = sum(item['expense'] for item in monthly_data)
    
    income_by_category = db.session.query(
        Category.id,
        Category.name,
        Category.icon,
        Category.color,
        func.sum(Transaction.amount).label('total')
    ).join(Transaction).filter(
        Transaction.user_id == current_user.id,
        Transaction.transaction_date >= datetime(year, 1, 1),
        Transaction.transaction_date < datetime(year + 1, 1, 1),
        Category.type == 'income'
    ).group_by(Category.id).all()
    
    expense_by_category = db.session.query(
        Category.id,
        Category.name,
        Category.icon,
        Category.color,
        func.sum(Transaction.amount).label('total')
    ).join(Transaction).filter(
        Transaction.user_id == current_user.id,
        Transaction.transaction_date >= datetime(year, 1, 1),
        Transaction.transaction_date < datetime(year + 1, 1, 1),
        Category.type == 'expense'
    ).group_by(Category.id).all()
    
    return jsonify({
        'year': year,
        'total_income': total_income,
        'total_expense': total_expense,
        'balance': total_income - total_expense,
        'monthly_data': monthly_data,
        'income_by_category': [
            {
                'id': row.id,
                'name': row.name,
                'icon': row.icon,
                'color': row.color,
                'amount': row.total,
                'percentage': (row.total / total_income * 100) if total_income > 0 else 0
            } for row in income_by_category
        ],
        'expense_by_category': [
            {
                'id': row.id,
                'name': row.name,
                'icon': row.icon,
                'color': row.color,
                'amount': row.total,
                'percentage': (row.total / total_expense * 100) if total_expense > 0 else 0
            } for row in expense_by_category
        ]
    })

@reports.route('/recent-transactions', methods=['GET'])
@login_required
def recent_transactions():
    limit = request.args.get('limit', 10, type=int)
    
    transactions = Transaction.query.filter_by(user_id=current_user.id).order_by(
        Transaction.transaction_date.desc()
    ).limit(limit).all()
    
    result = []
    for t in transactions:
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
    
    return jsonify(result)
