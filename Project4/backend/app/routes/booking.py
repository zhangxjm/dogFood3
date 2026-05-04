from flask import Blueprint, request, jsonify
from app import db
from app.models import Booking, Trainer, Course, Member, MemberCard, ConsumptionRecord, User
from app.utils.jwt import token_required, admin_required
from datetime import datetime, date, time, timedelta

booking_bp = Blueprint('booking', __name__)

@booking_bp.route('/list', methods=['GET'])
@token_required
def get_bookings():
    """获取预约列表"""
    try:
        user_id = request.user_id
        user_role = request.user_role
        
        # 获取分页参数
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        status = request.args.get('status')
        booking_type = request.args.get('booking_type')
        
        # 构建查询
        query = Booking.query
        
        # 普通用户只能看自己的预约
        if user_role != 'admin':
            query = query.filter_by(user_id=user_id)
        
        if status:
            query = query.filter_by(status=status)
        if booking_type:
            query = query.filter_by(booking_type=booking_type)
        
        # 分页查询
        pagination = query.order_by(Booking.booking_date.desc(), Booking.start_time.desc()).paginate(
            page=page, per_page=per_page, error_out=False
        )
        
        bookings = pagination.items
        
        # 为每个预约添加相关信息
        booking_list = []
        for booking in bookings:
            booking_dict = booking.to_dict()
            
            # 添加教练信息
            if booking.trainer_id:
                trainer = Trainer.query.get(booking.trainer_id)
                booking_dict['trainer'] = trainer.to_dict() if trainer else None
            
            # 添加课程信息
            if booking.course_id:
                course = Course.query.get(booking.course_id)
                booking_dict['course'] = course.to_dict() if course else None
            
            # 添加用户信息（管理员）
            if user_role == 'admin':
                user = User.query.get(booking.user_id)
                booking_dict['user'] = user.to_dict() if user else None
            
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

@booking_bp.route('/<int:booking_id>', methods=['GET'])
@token_required
def get_booking_detail(booking_id):
    """获取预约详情"""
    try:
        user_id = request.user_id
        user_role = request.user_role
        
        booking = Booking.query.get(booking_id)
        if not booking:
            return jsonify({'error': '预约不存在', 'code': 404}), 404
        
        # 普通用户只能看自己的预约
        if user_role != 'admin' and booking.user_id != user_id:
            return jsonify({'error': '无权查看该预约', 'code': 403}), 403
        
        booking_dict = booking.to_dict()
        
        # 添加教练信息
        if booking.trainer_id:
            trainer = Trainer.query.get(booking.trainer_id)
            booking_dict['trainer'] = trainer.to_dict() if trainer else None
        
        # 添加课程信息
        if booking.course_id:
            course = Course.query.get(booking.course_id)
            booking_dict['course'] = course.to_dict() if course else None
        
        return jsonify({
            'code': 200,
            'data': booking_dict
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取预约详情失败', 'message': str(e), 'code': 500}), 500

@booking_bp.route('/trainer-schedule/<int:trainer_id>', methods=['GET'])
def get_trainer_schedule(trainer_id):
    """获取教练可预约时间段"""
    try:
        trainer = Trainer.query.get(trainer_id)
        if not trainer:
            return jsonify({'error': '教练不存在', 'code': 404}), 404
        
        # 获取日期参数，默认今天
        date_str = request.args.get('date', datetime.now().strftime('%Y-%m-%d'))
        booking_date = datetime.strptime(date_str, '%Y-%m-%d').date()
        
        # 检查日期是否是过去的日期
        if booking_date < date.today():
            return jsonify({'error': '不能预约过去的日期', 'code': 400}), 400
        
        # 获取该教练当天已有的预约
        existing_bookings = Booking.query.filter(
            Booking.trainer_id == trainer_id,
            Booking.booking_date == booking_date,
            Booking.status.in_(['pending', 'confirmed'])
        ).all()
        
        # 生成可预约时间段（默认 9:00 - 21:00，每小时一个时间段）
        available_slots = []
        start_hour = 9
        end_hour = 21
        
        for hour in range(start_hour, end_hour):
            slot_start = time(hour, 0)
            slot_end = time(hour + 1, 0)
            
            # 检查该时间段是否已被预约
            is_booked = False
            for booking in existing_bookings:
                if booking.start_time < slot_end and booking.end_time > slot_start:
                    is_booked = True
                    break
            
            available_slots.append({
                'start_time': slot_start.strftime('%H:%M'),
                'end_time': slot_end.strftime('%H:%M'),
                'available': not is_booked
            })
        
        return jsonify({
            'code': 200,
            'data': {
                'trainer': trainer.to_dict(),
                'date': date_str,
                'slots': available_slots
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取教练时间表失败', 'message': str(e), 'code': 500}), 500

@booking_bp.route('/create', methods=['POST'])
@token_required
def create_booking():
    """创建预约"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    user_id = request.user_id
    booking_type = data.get('booking_type')  # private_training 或 group_course
    
    if not booking_type:
        return jsonify({'error': '预约类型不能为空', 'code': 400}), 400
    
    try:
        # 获取会员信息
        member = Member.query.filter_by(user_id=user_id).first()
        if not member:
            return jsonify({'error': '会员信息不存在', 'code': 400}), 400
        
        # 解析日期和时间
        booking_date_str = data.get('booking_date')
        start_time_str = data.get('start_time')
        
        if not booking_date_str or not start_time_str:
            return jsonify({'error': '预约日期和时间不能为空', 'code': 400}), 400
        
        booking_date = datetime.strptime(booking_date_str, '%Y-%m-%d').date()
        start_time = datetime.strptime(start_time_str, '%H:%M').time()
        
        # 检查是否是过去的时间
        now = datetime.now()
        booking_datetime = datetime.combine(booking_date, start_time)
        if booking_datetime < now:
            return jsonify({'error': '不能预约过去的时间', 'code': 400}), 400
        
        # 计算结束时间（默认1小时）
        duration_minutes = data.get('duration', 60)
        start_datetime = datetime.combine(date.today(), start_time)
        end_datetime = start_datetime + timedelta(minutes=duration_minutes)
        end_time = end_datetime.time()
        
        # 根据预约类型处理
        price = 0.0
        
        if booking_type == 'private_training':
            # 私教预约
            trainer_id = data.get('trainer_id')
            if not trainer_id:
                return jsonify({'error': '请选择教练', 'code': 400}), 400
            
            trainer = Trainer.query.get(trainer_id)
            if not trainer:
                return jsonify({'error': '教练不存在', 'code': 404}), 404
            
            if trainer.status != 'active':
                return jsonify({'error': '该教练当前不可预约', 'code': 400}), 400
            
            # 检查该时间段是否已被预约
            existing = Booking.query.filter(
                Booking.trainer_id == trainer_id,
                Booking.booking_date == booking_date,
                Booking.start_time < end_time,
                Booking.end_time > start_time,
                Booking.status.in_(['pending', 'confirmed'])
            ).first()
            
            if existing:
                return jsonify({'error': '该时间段已被预约', 'code': 400}), 400
            
            # 设置价格
            price = trainer.price_per_hour * (duration_minutes / 60)
            
            new_booking = Booking(
                user_id=user_id,
                member_id=member.id,
                trainer_id=trainer_id,
                booking_type='private_training',
                booking_date=booking_date,
                start_time=start_time,
                end_time=end_time,
                status='pending',
                price=price,
                notes=data.get('notes')
            )
            
        elif booking_type == 'group_course':
            # 团体课程预约
            course_id = data.get('course_id')
            if not course_id:
                return jsonify({'error': '请选择课程', 'code': 400}), 400
            
            course = Course.query.get(course_id)
            if not course:
                return jsonify({'error': '课程不存在', 'code': 404}), 404
            
            if not course.is_active:
                return jsonify({'error': '该课程当前不可预约', 'code': 400}), 400
            
            # 检查是否已满员
            if course.current_participants >= course.max_participants:
                return jsonify({'error': '该课程已满员', 'code': 400}), 400
            
            # 检查用户是否已预约该课程的同一时间
            existing = Booking.query.filter(
                Booking.user_id == user_id,
                Booking.course_id == course_id,
                Booking.booking_date == booking_date,
                Booking.status.in_(['pending', 'confirmed'])
            ).first()
            
            if existing:
                return jsonify({'error': '您已预约该课程', 'code': 400}), 400
            
            # 设置价格
            price = course.price
            
            new_booking = Booking(
                user_id=user_id,
                member_id=member.id,
                course_id=course_id,
                trainer_id=course.trainer_id,
                booking_type='group_course',
                booking_date=booking_date,
                start_time=start_time,
                end_time=end_time,
                status='pending',
                price=price,
                notes=data.get('notes')
            )
            
            # 更新课程参与人数
            course.current_participants += 1
        
        else:
            return jsonify({'error': '无效的预约类型', 'code': 400}), 400
        
        db.session.add(new_booking)
        db.session.flush()
        
        # 自动扣款（如果余额足够）
        payment_method = data.get('payment_method')
        if payment_method == 'balance' and member.balance >= price:
            # 从余额扣款
            member.balance -= price
            new_booking.payment_status = 'paid'
            
            # 创建消费记录
            consumption = ConsumptionRecord(
                member_id=member.id,
                booking_id=new_booking.id,
                consumption_type='私教课程' if booking_type == 'private_training' else '团体课程',
                amount=price,
                points_earned=int(price),  # 1元=1积分
                payment_method='会员卡余额',
                balance_before=member.balance + price,
                balance_after=member.balance,
                description=f"{booking_type}预约消费"
            )
            db.session.add(consumption)
        
        elif payment_method == 'times' and member.remaining_times > 0:
            # 使用次卡
            member.remaining_times -= 1
            new_booking.payment_status = 'paid'
            
            # 创建消费记录
            consumption = ConsumptionRecord(
                member_id=member.id,
                booking_id=new_booking.id,
                consumption_type='私教课程' if booking_type == 'private_training' else '团体课程',
                amount=price,
                points_earned=int(price),
                payment_method='次卡',
                times_before=member.remaining_times + 1,
                times_after=member.remaining_times,
                description=f"{booking_type}预约消费（次卡）"
            )
            db.session.add(consumption)
        
        db.session.commit()
        
        return jsonify({
            'message': '预约创建成功',
            'code': 200,
            'data': new_booking.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '创建预约失败', 'message': str(e), 'code': 500}), 500

@booking_bp.route('/<int:booking_id>/cancel', methods=['POST'])
@token_required
def cancel_booking(booking_id):
    """取消预约"""
    try:
        user_id = request.user_id
        user_role = request.user_role
        
        booking = Booking.query.get(booking_id)
        if not booking:
            return jsonify({'error': '预约不存在', 'code': 404}), 404
        
        # 普通用户只能取消自己的预约
        if user_role != 'admin' and booking.user_id != user_id:
            return jsonify({'error': '无权取消该预约', 'code': 403}), 403
        
        # 检查预约状态
        if booking.status not in ['pending', 'confirmed']:
            return jsonify({'error': '该预约不可取消', 'code': 400}), 400
        
        # 检查是否可以取消（提前24小时）
        booking_datetime = datetime.combine(booking.booking_date, booking.start_time)
        now = datetime.now()
        time_diff = booking_datetime - now
        
        if time_diff.total_seconds() < 24 * 3600 and user_role != 'admin':
            return jsonify({'error': '预约开始前24小时内不可取消', 'code': 400}), 400
        
        # 更新预约状态
        booking.status = 'cancelled'
        
        # 如果已付款，退款
        if booking.payment_status == 'paid':
            member = Member.query.get(booking.member_id)
            if member:
                member.balance += booking.price
                booking.payment_status = 'refunded'
                
                # 创建退款记录
                refund = ConsumptionRecord(
                    member_id=member.id,
                    booking_id=booking.id,
                    consumption_type='退款',
                    amount=-booking.price,
                    payment_method='会员卡余额',
                    balance_before=member.balance - booking.price,
                    balance_after=member.balance,
                    description='预约取消退款'
                )
                db.session.add(refund)
        
        # 如果是团体课程，减少参与人数
        if booking.course_id:
            course = Course.query.get(booking.course_id)
            if course and course.current_participants > 0:
                course.current_participants -= 1
        
        db.session.commit()
        
        return jsonify({
            'message': '预约已取消',
            'code': 200
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '取消预约失败', 'message': str(e), 'code': 500}), 500

@booking_bp.route('/<int:booking_id>/checkin', methods=['POST'])
@token_required
def checkin_booking(booking_id):
    """签到"""
    try:
        user_role = request.user_role
        
        # 只有管理员可以签到
        if user_role != 'admin':
            return jsonify({'error': '需要管理员权限', 'code': 403}), 403
        
        booking = Booking.query.get(booking_id)
        if not booking:
            return jsonify({'error': '预约不存在', 'code': 404}), 404
        
        # 检查预约状态
        if booking.status not in ['pending', 'confirmed']:
            return jsonify({'error': '该预约不可签到', 'code': 400}), 400
        
        # 更新状态
        booking.status = 'completed'
        booking.check_in_time = datetime.now()
        
        db.session.commit()
        
        return jsonify({
            'message': '签到成功',
            'code': 200
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '签到失败', 'message': str(e), 'code': 500}), 500

@booking_bp.route('/<int:booking_id>', methods=['PUT'])
@admin_required
def update_booking(booking_id):
    """更新预约（管理员权限）"""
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
