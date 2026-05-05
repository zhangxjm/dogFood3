from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models import Order, Campsite, Equipment, User, Review
from sqlalchemy import func
from datetime import datetime, timedelta

stats_bp = Blueprint('stats', __name__)

@stats_bp.route('/overview', methods=['GET'])
@jwt_required()
def overview():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限访问'}), 403
    
    total_users = db.session.query(func.count(User.id)).scalar()
    total_orders = db.session.query(func.count(Order.id)).scalar()
    total_campsites = db.session.query(func.count(Campsite.id)).scalar()
    total_equipment = db.session.query(func.count(Equipment.id)).scalar()
    
    total_revenue = db.session.query(
        func.sum(Order.total_amount)
    ).filter(Order.status.in_(['paid', 'completed'])).scalar() or 0
    
    today = datetime.utcnow().date()
    today_start = datetime.combine(today, datetime.min.time())
    
    today_orders = db.session.query(
        func.count(Order.id)
    ).filter(Order.created_at >= today_start).scalar() or 0
    
    today_revenue = db.session.query(
        func.sum(Order.total_amount)
    ).filter(
        Order.created_at >= today_start,
        Order.status.in_(['paid', 'completed'])
    ).scalar() or 0
    
    order_status_stats = db.session.query(
        Order.status,
        func.count(Order.id).label('count')
    ).group_by(Order.status).all()
    
    order_status = {}
    for status, count in order_status_stats:
        order_status[status] = count
    
    return jsonify({
        'success': True,
        'data': {
            'total_users': total_users,
            'total_orders': total_orders,
            'total_campsites': total_campsites,
            'total_equipment': total_equipment,
            'total_revenue': float(total_revenue),
            'today_orders': today_orders,
            'today_revenue': float(today_revenue),
            'order_status': order_status
        }
    })

@stats_bp.route('/revenue', methods=['GET'])
@jwt_required()
def revenue_stats():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限访问'}), 403
    
    days = request.args.get('days', 7, type=int)
    end_date = datetime.utcnow().date()
    start_date = end_date - timedelta(days=days - 1)
    
    results = db.session.query(
        func.date(Order.created_at).label('date'),
        func.count(Order.id).label('order_count'),
        func.sum(Order.total_amount).label('revenue')
    ).filter(
        func.date(Order.created_at) >= start_date,
        Order.status.in_(['paid', 'completed'])
    ).group_by(
        func.date(Order.created_at)
    ).order_by(
        func.date(Order.created_at)
    ).all()
    
    date_dict = {}
    for row in results:
        date_dict[str(row.date)] = {
            'date': str(row.date),
            'order_count': row.order_count,
            'revenue': float(row.revenue or 0)
        }
    
    chart_data = []
    current = start_date
    while current <= end_date:
        date_str = str(current)
        if date_str in date_dict:
            chart_data.append(date_dict[date_str])
        else:
            chart_data.append({
                'date': date_str,
                'order_count': 0,
                'revenue': 0
            })
        current += timedelta(days=1)
    
    return jsonify({
        'success': True,
        'data': chart_data
    })

@stats_bp.route('/top-campsites', methods=['GET'])
@jwt_required()
def top_campsites():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限访问'}), 403
    
    limit = request.args.get('limit', 10, type=int)
    
    results = db.session.query(
        Campsite.id,
        Campsite.name,
        Campsite.rating,
        Campsite.review_count,
        func.count(Order.id).label('order_count')
    ).outerjoin(
        Session, Session.campsite_id == Campsite.id
    ).outerjoin(
        OrderItem, OrderItem.session_id == Session.id
    ).outerjoin(
        Order, Order.id == OrderItem.order_id
    ).filter(
        Order.status.in_(['paid', 'completed'])
    ).group_by(
        Campsite.id
    ).order_by(
        func.count(Order.id).desc()
    ).limit(limit).all()
    
    campsites = []
    for row in results:
        campsites.append({
            'id': row.id,
            'name': row.name,
            'rating': row.rating,
            'review_count': row.review_count,
            'order_count': row.order_count
        })
    
    return jsonify({
        'success': True,
        'data': campsites
    })

@stats_bp.route('/equipment-stats', methods=['GET'])
@jwt_required()
def equipment_stats():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限访问'}), 403
    
    results = db.session.query(
        Equipment.category,
        func.count(Equipment.id).label('total'),
        func.sum(Equipment.stock).label('total_stock'),
        func.sum(Equipment.available_quantity).label('available')
    ).group_by(Equipment.category).all()
    
    stats = []
    for row in results:
        stats.append({
            'category': row.category,
            'total': row.total,
            'total_stock': row.total_stock,
            'available': row.available,
            'rented': row.total_stock - row.available
        })
    
    return jsonify({
        'success': True,
        'data': stats
    })
