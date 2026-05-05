from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from extensions import db
from models import Session, Campsite, User
from datetime import datetime, date

sessions_bp = Blueprint('sessions', __name__)

@sessions_bp.route('', methods=['GET'])
def list_sessions():
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('per_page', 20, type=int)
    campsite_id = request.args.get('campsite_id', type=int)
    date_str = request.args.get('date')
    status = request.args.get('status')
    
    query = Session.query
    
    if campsite_id:
        query = query.filter_by(campsite_id=campsite_id)
    if date_str:
        try:
            session_date = datetime.strptime(date_str, '%Y-%m-%d').date()
            query = query.filter_by(date=session_date)
        except ValueError:
            pass
    if status:
        query = query.filter_by(status=status)
    
    pagination = query.order_by(Session.date, Session.time_slot).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    return jsonify({
        'success': True,
        'data': {
            'items': [session.to_dict() for session in pagination.items],
            'total': pagination.total,
            'page': page,
            'per_page': per_page
        }
    })

@sessions_bp.route('/<int:session_id>', methods=['GET'])
def get_session(session_id):
    session = Session.query.get(session_id)
    
    if not session:
        return jsonify({'success': False, 'message': '场次不存在'}), 404
    
    return jsonify({
        'success': True,
        'data': session.to_dict()
    })

@sessions_bp.route('', methods=['POST'])
@jwt_required()
def create_session():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    data = request.get_json()
    
    if not data or not data.get('campsite_id') or not data.get('date') or not data.get('time_slot'):
        return jsonify({'success': False, 'message': '营地、日期和时段不能为空'}), 400
    
    campsite = Campsite.query.get(data['campsite_id'])
    if not campsite:
        return jsonify({'success': False, 'message': '营地不存在'}), 404
    
    try:
        session_date = datetime.strptime(data['date'], '%Y-%m-%d').date()
    except ValueError:
        return jsonify({'success': False, 'message': '日期格式错误，应为YYYY-MM-DD'}), 400
    
    existing_session = Session.query.filter_by(
        campsite_id=data['campsite_id'],
        date=session_date,
        time_slot=data['time_slot']
    ).first()
    
    if existing_session:
        return jsonify({'success': False, 'message': '该时段已存在'}), 400
    
    session = Session(
        campsite_id=data['campsite_id'],
        date=session_date,
        time_slot=data['time_slot'],
        available_slots=data.get('available_slots', campsite.capacity),
        price=data.get('price', campsite.price_per_session),
        status=data.get('status', 'available')
    )
    
    db.session.add(session)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '创建成功',
        'data': session.to_dict()
    }), 201

@sessions_bp.route('/batch', methods=['POST'])
@jwt_required()
def batch_create_sessions():
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    data = request.get_json()
    
    if not data or not data.get('campsite_id') or not data.get('start_date') or not data.get('end_date'):
        return jsonify({'success': False, 'message': '营地、开始日期和结束日期不能为空'}), 400
    
    campsite = Campsite.query.get(data['campsite_id'])
    if not campsite:
        return jsonify({'success': False, 'message': '营地不存在'}), 404
    
    time_slots = data.get('time_slots', ['上午 09:00-12:00', '下午 14:00-17:00', '晚上 19:00-22:00'])
    
    try:
        start_date = datetime.strptime(data['start_date'], '%Y-%m-%d').date()
        end_date = datetime.strptime(data['end_date'], '%Y-%m-%d').date()
    except ValueError:
        return jsonify({'success': False, 'message': '日期格式错误，应为YYYY-MM-DD'}), 400
    
    if start_date > end_date:
        return jsonify({'success': False, 'message': '开始日期不能晚于结束日期'}), 400
    
    created_count = 0
    
    from datetime import timedelta
    current_date = start_date
    
    while current_date <= end_date:
        for time_slot in time_slots:
            existing_session = Session.query.filter_by(
                campsite_id=data['campsite_id'],
                date=current_date,
                time_slot=time_slot
            ).first()
            
            if not existing_session:
                session = Session(
                    campsite_id=data['campsite_id'],
                    date=current_date,
                    time_slot=time_slot,
                    available_slots=data.get('available_slots', campsite.capacity),
                    price=data.get('price', campsite.price_per_session),
                    status='available'
                )
                db.session.add(session)
                created_count += 1
        
        current_date += timedelta(days=1)
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': f'成功创建 {created_count} 个场次',
        'data': {'created_count': created_count}
    })

@sessions_bp.route('/<int:session_id>', methods=['PUT'])
@jwt_required()
def update_session(session_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    session = Session.query.get(session_id)
    
    if not session:
        return jsonify({'success': False, 'message': '场次不存在'}), 404
    
    data = request.get_json()
    
    if data.get('time_slot'):
        session.time_slot = data['time_slot']
    if data.get('available_slots') is not None:
        session.available_slots = data['available_slots']
    if data.get('price') is not None:
        session.price = data['price']
    if data.get('status'):
        session.status = data['status']
    
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '更新成功',
        'data': session.to_dict()
    })

@sessions_bp.route('/<int:session_id>', methods=['DELETE'])
@jwt_required()
def delete_session(session_id):
    user_id = int(get_jwt_identity())
    current_user = User.query.get(user_id)
    
    if not current_user or current_user.role != 'admin':
        return jsonify({'success': False, 'message': '无权限操作'}), 403
    
    session = Session.query.get(session_id)
    
    if not session:
        return jsonify({'success': False, 'message': '场次不存在'}), 404
    
    db.session.delete(session)
    db.session.commit()
    
    return jsonify({
        'success': True,
        'message': '删除成功'
    })
