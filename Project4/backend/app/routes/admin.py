from flask import Blueprint, request, jsonify
from app import db, bcrypt
from app.models import User, Member, Trainer, Course, Booking, MemberCard, ConsumptionRecord
from app.utils.jwt import token_required, admin_required
from datetime import datetime, date

admin_bp = Blueprint('admin', __name__)

@admin_bp.route('/dashboard', methods=['GET'])
@admin_required
def get_dashboard():
    """获取仪表板统计数据"""
    try:
        # 统计数据
        today = date.today()
        
        # 总会员数
        total_members = Member.query.count()
        
        # 今日新增会员
        today_members = Member.query.filter(
            db.func.date(Member.created_at) == today
        ).count()
        
        # 总教练数
        total_trainers = Trainer.query.filter_by(status='active').count()
        
        # 总课程数
        total_courses = Course.query.filter_by(is_active=True).count()
        
        # 今日预约数
        today_bookings = Booking.query.filter(
            Booking.booking_date == today
        ).count()
        
        # 今日完成预约数
        today_completed = Booking.query.filter(
            Booking.booking_date == today,
            Booking.status == 'completed'
        ).count()
        
        # 今日收入（已付款的预约）
        today_income = db.session.query(
            db.func.sum(Booking.price)
        ).filter(
            Booking.booking_date == today,
            Booking.payment_status == 'paid'
        ).scalar() or 0
        
        # 待处理预约
        pending_bookings = Booking.query.filter(
            Booking.status.in_(['pending', 'confirmed'])
        ).count()
        
        return jsonify({
            'code': 200,
            'data': {
                'stats': {
                    'total_members': total_members,
                    'today_members': today_members,
                    'total_trainers': total_trainers,
                    'total_courses': total_courses,
                    'today_bookings': today_bookings,
                    'today_completed': today_completed,
                    'today_income': float(today_income),
                    'pending_bookings': pending_bookings
                }
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取仪表板数据失败', 'message': str(e), 'code': 500}), 500

@admin_bp.route('/users', methods=['GET'])
@admin_required
def get_users():
    """获取用户列表"""
    try:
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        role = request.args.get('role')
        status = request.args.get('status')
        keyword = request.args.get('keyword')
        
        query = User.query
        
        if role:
            query = query.filter_by(role=role)
        if status:
            query = query.filter_by(status=status)
        if keyword:
            query = query.filter(
                db.or_(
                    User.username.like(f'%{keyword}%'),
                    User.phone.like(f'%{keyword}%'),
                    User.email.like(f'%{keyword}%')
                )
            )
        
        pagination = query.order_by(User.created_at.desc()).paginate(
            page=page, per_page=per_page, error_out=False
        )
        
        users = pagination.items
        
        user_list = []
        for user in users:
            user_dict = user.to_dict()
            member = Member.query.filter_by(user_id=user.id).first()
            if member:
                user_dict['member'] = member.to_dict()
            user_list.append(user_dict)
        
        return jsonify({
            'code': 200,
            'data': {
                'users': user_list,
                'total': pagination.total,
                'page': page,
                'per_page': per_page,
                'pages': pagination.pages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取用户列表失败', 'message': str(e), 'code': 500}), 500

@admin_bp.route('/users/<int:user_id>', methods=['GET'])
@admin_required
def get_user_detail(user_id):
    """获取用户详情"""
    try:
        user = User.query.get(user_id)
        if not user:
            return jsonify({'error': '用户不存在', 'code': 404}), 404
        
        user_dict = user.to_dict()
        member = Member.query.filter_by(user_id=user_id).first()
        if member:
            user_dict['member'] = member.to_dict()
        
        # 获取用户的预约记录
        bookings = Booking.query.filter_by(user_id=user_id).order_by(
            Booking.created_at.desc()
        ).limit(10).all()
        user_dict['recent_bookings'] = [b.to_dict() for b in bookings]
        
        return jsonify({
            'code': 200,
            'data': user_dict
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取用户详情失败', 'message': str(e), 'code': 500}), 500

@admin_bp.route('/users/<int:user_id>', methods=['PUT'])
@admin_required
def update_user(user_id):
    """更新用户信息"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    try:
        user = User.query.get(user_id)
        if not user:
            return jsonify({'error': '用户不存在', 'code': 404}), 404
        
        # 更新字段
        if 'username' in data and data['username'] != user.username:
            existing = User.query.filter_by(username=data['username']).first()
            if existing and existing.id != user_id:
                return jsonify({'error': '用户名已存在', 'code': 400}), 400
            user.username = data['username']
        
        if 'phone' in data and data['phone'] != user.phone:
            existing = User.query.filter_by(phone=data['phone']).first()
            if existing and existing.id != user_id:
                return jsonify({'error': '手机号已被使用', 'code': 400}), 400
            user.phone = data['phone']
        
        if 'email' in data and data['email'] != user.email:
            existing = User.query.filter_by(email=data['email']).first()
            if existing and existing.id != user_id:
                return jsonify({'error': '邮箱已被使用', 'code': 400}), 400
            user.email = data['email']
        
        if 'role' in data:
            user.role = data['role']
        if 'status' in data:
            user.status = data['status']
        if 'avatar' in data:
            user.avatar = data['avatar']
        
        # 如果提供了新密码，更新密码
        if 'password' in data and data['password']:
            user.password_hash = bcrypt.generate_password_hash(data['password']).decode('utf-8')
        
        db.session.commit()
        
        return jsonify({
            'message': '用户信息更新成功',
            'code': 200,
            'data': user.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '更新用户信息失败', 'message': str(e), 'code': 500}), 500

@admin_bp.route('/users', methods=['POST'])
@admin_required
def create_user():
    """创建新用户"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    username = data.get('username')
    password = data.get('password')
    
    if not username or not password:
        return jsonify({'error': '用户名和密码不能为空', 'code': 400}), 400
    
    try:
        # 检查用户名是否已存在
        existing = User.query.filter_by(username=username).first()
        if existing:
            return jsonify({'error': '用户名已存在', 'code': 400}), 400
        
        # 检查手机号是否已存在
        phone = data.get('phone')
        if phone:
            existing = User.query.filter_by(phone=phone).first()
            if existing:
                return jsonify({'error': '手机号已被注册', 'code': 400}), 400
        
        # 检查邮箱是否已存在
        email = data.get('email')
        if email:
            existing = User.query.filter_by(email=email).first()
            if existing:
                return jsonify({'error': '邮箱已被注册', 'code': 400}), 400
        
        # 创建用户
        new_user = User(
            username=username,
            phone=phone,
            email=email,
            password_hash=bcrypt.generate_password_hash(password).decode('utf-8'),
            role=data.get('role', 'user'),
            status=data.get('status', 'active')
        )
        db.session.add(new_user)
        db.session.flush()
        
        # 创建会员信息
        new_member = Member(
            user_id=new_user.id,
            real_name=data.get('real_name'),
            member_level='普通会员',
            status='active'
        )
        db.session.add(new_member)
        
        db.session.commit()
        
        return jsonify({
            'message': '用户创建成功',
            'code': 200,
            'data': new_user.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '创建用户失败', 'message': str(e), 'code': 500}), 500

@admin_bp.route('/users/<int:user_id>', methods=['DELETE'])
@admin_required
def delete_user(user_id):
    """删除用户"""
    try:
        user = User.query.get(user_id)
        if not user:
            return jsonify({'error': '用户不存在', 'code': 404}), 404
        
        # 检查是否有关联数据
        bookings = Booking.query.filter_by(user_id=user_id).first()
        if bookings:
            return jsonify({'error': '该用户有关联预约记录，无法删除', 'code': 400}), 400
        
        # 删除会员信息
        member = Member.query.filter_by(user_id=user_id).first()
        if member:
            db.session.delete(member)
        
        db.session.delete(user)
        db.session.commit()
        
        return jsonify({
            'message': '用户删除成功',
            'code': 200
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '删除用户失败', 'message': str(e), 'code': 500}), 500

@admin_bp.route('/bookings', methods=['GET'])
@admin_required
def get_all_bookings():
    """获取所有预约列表"""
    try:
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        status = request.args.get('status')
        booking_type = request.args.get('booking_type')
        start_date = request.args.get('start_date')
        end_date = request.args.get('end_date')
        
        query = Booking.query
        
        if status:
            query = query.filter_by(status=status)
        if booking_type:
            query = query.filter_by(booking_type=booking_type)
        if start_date:
            query = query.filter(Booking.booking_date >= start_date)
        if end_date:
            query = query.filter(Booking.booking_date <= end_date)
        
        pagination = query.order_by(
            Booking.booking_date.desc(),
            Booking.start_time.desc()
        ).paginate(page=page, per_page=per_page, error_out=False)
        
        bookings = pagination.items
        
        booking_list = []
        for booking in bookings:
            booking_dict = booking.to_dict()
            
            # 添加用户信息
            user = User.query.get(booking.user_id)
            booking_dict['user'] = user.to_dict() if user else None
            
            # 添加教练信息
            if booking.trainer_id:
                trainer = Trainer.query.get(booking.trainer_id)
                booking_dict['trainer'] = trainer.to_dict() if trainer else None
            
            # 添加课程信息
            if booking.course_id:
                course = Course.query.get(booking.course_id)
                booking_dict['course'] = course.to_dict() if course else None
            
            booking_list.append(booking_dict)
        
        return jsonify({
            'code': 200,
            'data': {
                'bookings': booking_list,
                'total': pagination.total,
                'page': page,
                'per_page': per_page,
                'pages': pagination.pages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取预约列表失败', 'message': str(e), 'code': 500}), 500

@admin_bp.route('/bookings/<int:booking_id>', methods=['PUT'])
@admin_required
def admin_update_booking(booking_id):
    """管理员更新预约"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    try:
        booking = Booking.query.get(booking_id)
        if not booking:
            return jsonify({'error': '预约不存在', 'code': 404}), 404
        
        # 更新字段
        if 'status' in data:
            booking.status = data['status']
        if 'price' in data:
            booking.price = data['price']
        if 'payment_status' in data:
            booking.payment_status = data['payment_status']
        if 'notes' in data:
            booking.notes = data['notes']
        
        db.session.commit()
        
        return jsonify({
            'message': '预约更新成功',
            'code': 200,
            'data': booking.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '更新预约失败', 'message': str(e), 'code': 500}), 500

@admin_bp.route('/consumptions', methods=['GET'])
@admin_required
def get_consumptions():
    """获取消费记录列表"""
    try:
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        consumption_type = request.args.get('consumption_type')
        start_date = request.args.get('start_date')
        end_date = request.args.get('end_date')
        
        query = ConsumptionRecord.query
        
        if consumption_type:
            query = query.filter_by(consumption_type=consumption_type)
        if start_date:
            query = query.filter(db.func.date(ConsumptionRecord.created_at) >= start_date)
        if end_date:
            query = query.filter(db.func.date(ConsumptionRecord.created_at) <= end_date)
        
        pagination = query.order_by(
            ConsumptionRecord.created_at.desc()
        ).paginate(page=page, per_page=per_page, error_out=False)
        
        consumptions = pagination.items
        
        consumption_list = []
        for c in consumptions:
            c_dict = c.to_dict()
            member = Member.query.get(c.member_id)
            if member:
                user = User.query.get(member.user_id)
                c_dict['member'] = {
                    'member': member.to_dict(),
                    'user': user.to_dict() if user else None
                }
            consumption_list.append(c_dict)
        
        return jsonify({
            'code': 200,
            'data': {
                'consumptions': consumption_list,
                'total': pagination.total,
                'page': page,
                'per_page': per_page,
                'pages': pagination.pages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取消费记录失败', 'message': str(e), 'code': 500}), 500
