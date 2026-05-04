from flask import Blueprint, request, jsonify
from app import db
from app.models import Member, MemberCard, ConsumptionRecord, User
from app.utils.jwt import token_required, admin_required
from datetime import datetime, date, timedelta
import random
import string

member_bp = Blueprint('member', __name__)

def generate_card_number():
    """生成会员卡卡号"""
    prefix = 'GYM'
    timestamp = datetime.now().strftime('%Y%m%d%H%M%S')
    random_suffix = ''.join(random.choices(string.digits, k=4))
    return f"{prefix}{timestamp}{random_suffix}"

@member_bp.route('/info', methods=['GET'])
@token_required
def get_member_info():
    """获取会员信息"""
    try:
        user_id = request.user_id
        member = Member.query.filter_by(user_id=user_id).first()
        
        if not member:
            return jsonify({'error': '会员信息不存在', 'code': 404}), 404
        
        # 获取会员卡信息
        cards = MemberCard.query.filter_by(member_id=member.id, status='active').all()
        
        return jsonify({
            'code': 200,
            'data': {
                'member': member.to_dict(),
                'cards': [card.to_dict() for card in cards]
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取会员信息失败', 'message': str(e), 'code': 500}), 500

@member_bp.route('/cards', methods=['GET'])
@token_required
def get_member_cards():
    """获取会员的会员卡列表"""
    try:
        user_id = request.user_id
        member = Member.query.filter_by(user_id=user_id).first()
        
        if not member:
            return jsonify({'error': '会员信息不存在', 'code': 404}), 404
        
        # 获取分页参数
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        status = request.args.get('status')
        
        # 构建查询
        query = MemberCard.query.filter_by(member_id=member.id)
        if status:
            query = query.filter_by(status=status)
        
        pagination = query.order_by(MemberCard.created_at.desc()).paginate(
            page=page, per_page=per_page, error_out=False
        )
        
        cards = pagination.items
        
        return jsonify({
            'code': 200,
            'data': {
                'cards': [card.to_dict() for card in cards],
                'total': pagination.total,
                'page': page,
                'per_page': per_page,
                'pages': pagination.pages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取会员卡列表失败', 'message': str(e), 'code': 500}), 500

@member_bp.route('/consumptions', methods=['GET'])
@token_required
def get_consumptions():
    """获取消费记录"""
    try:
        user_id = request.user_id
        member = Member.query.filter_by(user_id=user_id).first()
        
        if not member:
            return jsonify({'error': '会员信息不存在', 'code': 404}), 404
        
        # 获取分页参数
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        
        # 构建查询
        query = ConsumptionRecord.query.filter_by(member_id=member.id)
        
        pagination = query.order_by(ConsumptionRecord.created_at.desc()).paginate(
            page=page, per_page=per_page, error_out=False
        )
        
        consumptions = pagination.items
        
        return jsonify({
            'code': 200,
            'data': {
                'consumptions': [c.to_dict() for c in consumptions],
                'total': pagination.total,
                'page': page,
                'per_page': per_page,
                'pages': pagination.pages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取消费记录失败', 'message': str(e), 'code': 500}), 500

@member_bp.route('/packages', methods=['GET'])
def get_card_packages():
    """获取会员卡套餐列表"""
    try:
        # 预定义的套餐
        packages = [
            {
                'id': 1,
                'card_type': '月卡',
                'card_name': '月度健身卡',
                'original_price': 399,
                'actual_price': 299,
                'duration_days': 30,
                'description': '30天有效期，不限次数入场'
            },
            {
                'id': 2,
                'card_type': '季卡',
                'card_name': '季度健身卡',
                'original_price': 999,
                'actual_price': 799,
                'duration_days': 90,
                'description': '90天有效期，不限次数入场'
            },
            {
                'id': 3,
                'card_type': '年卡',
                'card_name': '年度健身卡',
                'original_price': 2999,
                'actual_price': 1999,
                'duration_days': 365,
                'description': '365天有效期，不限次数入场，赠私教课2节'
            },
            {
                'id': 4,
                'card_type': '次卡',
                'card_name': '30次卡',
                'original_price': 1200,
                'actual_price': 900,
                'total_times': 30,
                'description': '30次入场次数，有效期180天'
            },
            {
                'id': 5,
                'card_type': '次卡',
                'card_name': '50次卡',
                'original_price': 2000,
                'actual_price': 1500,
                'total_times': 50,
                'description': '50次入场次数，有效期365天'
            },
            {
                'id': 6,
                'card_type': '储值卡',
                'card_name': '储值卡1000元',
                'original_price': 1000,
                'actual_price': 1000,
                'balance': 1000,
                'bonus': 200,
                'description': '充值1000元赠200元，合计1200元'
            },
            {
                'id': 7,
                'card_type': '储值卡',
                'card_name': '储值卡2000元',
                'original_price': 2000,
                'actual_price': 2000,
                'balance': 2000,
                'bonus': 500,
                'description': '充值2000元赠500元，合计2500元'
            }
        ]
        
        return jsonify({
            'code': 200,
            'data': {
                'packages': packages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取套餐列表失败', 'message': str(e), 'code': 500}), 500

@member_bp.route('/purchase-card', methods=['POST'])
@token_required
def purchase_card():
    """购买会员卡"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    try:
        user_id = request.user_id
        member = Member.query.filter_by(user_id=user_id).first()
        
        if not member:
            return jsonify({'error': '会员信息不存在', 'code': 404}), 404
        
        package_id = data.get('package_id')
        payment_method = data.get('payment_method', 'wechat')
        
        # 根据套餐ID获取套餐信息
        packages = {
            1: {'card_type': '月卡', 'card_name': '月度健身卡', 'original_price': 399, 'actual_price': 299, 'duration_days': 30},
            2: {'card_type': '季卡', 'card_name': '季度健身卡', 'original_price': 999, 'actual_price': 799, 'duration_days': 90},
            3: {'card_type': '年卡', 'card_name': '年度健身卡', 'original_price': 2999, 'actual_price': 1999, 'duration_days': 365},
            4: {'card_type': '次卡', 'card_name': '30次卡', 'original_price': 1200, 'actual_price': 900, 'total_times': 30, 'duration_days': 180},
            5: {'card_type': '次卡', 'card_name': '50次卡', 'original_price': 2000, 'actual_price': 1500, 'total_times': 50, 'duration_days': 365},
            6: {'card_type': '储值卡', 'card_name': '储值卡1000元', 'original_price': 1000, 'actual_price': 1000, 'balance': 1200},
            7: {'card_type': '储值卡', 'card_name': '储值卡2000元', 'original_price': 2000, 'actual_price': 2000, 'balance': 2500},
        }
        
        if package_id not in packages:
            return jsonify({'error': '无效的套餐ID', 'code': 400}), 400
        
        pkg = packages[package_id]
        
        # 生成卡号
        card_number = generate_card_number()
        
        # 计算有效期
        start_date = date.today()
        expire_date = None
        if 'duration_days' in pkg:
            expire_date = start_date + timedelta(days=pkg['duration_days'])
        
        # 创建会员卡
        new_card = MemberCard(
            member_id=member.id,
            card_number=card_number,
            card_type=pkg['card_type'],
            card_name=pkg['card_name'],
            original_price=pkg['original_price'],
            actual_price=pkg['actual_price'],
            total_times=pkg.get('total_times', 0),
            remaining_times=pkg.get('total_times', 0),
            balance=pkg.get('balance', 0),
            start_date=start_date,
            expire_date=expire_date,
            status='active',
            payment_method=payment_method,
            notes=data.get('notes')
        )
        
        db.session.add(new_card)
        db.session.flush()
        
        # 更新会员信息
        if pkg['card_type'] == '储值卡' and pkg.get('balance', 0) > 0:
            member.balance += pkg['balance']
        
        if pkg['card_type'] == '次卡' and pkg.get('total_times', 0) > 0:
            member.remaining_times += pkg['total_times']
        
        # 更新会员等级
        if pkg['card_type'] == '年卡':
            member.member_level = '钻石会员'
        elif pkg['card_type'] == '季卡':
            member.member_level = '金卡会员'
        elif pkg['card_type'] == '月卡':
            member.member_level = '银卡会员'
        
        # 更新有效期
        if expire_date:
            if not member.expire_date or expire_date > member.expire_date:
                member.expire_date = expire_date
        
        # 创建消费记录
        consumption = ConsumptionRecord(
            member_id=member.id,
            member_card_id=new_card.id,
            consumption_type='会员卡购买',
            amount=pkg['actual_price'],
            points_earned=int(pkg['actual_price']),
            payment_method=payment_method,
            description=f"购买{pkg['card_name']}"
        )
        db.session.add(consumption)
        
        db.session.commit()
        
        return jsonify({
            'message': '会员卡购买成功',
            'code': 200,
            'data': new_card.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '购买会员卡失败', 'message': str(e), 'code': 500}), 500

@member_bp.route('/checkin', methods=['POST'])
@token_required
def member_checkin():
    """会员签到打卡"""
    try:
        user_id = request.user_id
        member = Member.query.filter_by(user_id=user_id).first()
        
        if not member:
            return jsonify({'error': '会员信息不存在', 'code': 404}), 404
        
        # 检查会员状态
        if member.status != 'active':
            return jsonify({'error': '会员账户已失效', 'code': 400}), 400
        
        # 检查有效期（如果有）
        if member.expire_date and date.today() > member.expire_date:
            return jsonify({'error': '会员卡已过期', 'code': 400}), 400
        
        # 增加积分
        member.total_points += 1
        
        # 创建消费记录（签到）
        consumption = ConsumptionRecord(
            member_id=member.id,
            consumption_type='签到打卡',
            amount=0,
            points_earned=1,
            description='每日签到打卡'
        )
        db.session.add(consumption)
        
        db.session.commit()
        
        return jsonify({
            'message': '签到成功，获得1积分',
            'code': 200,
            'data': {
                'total_points': member.total_points,
                'checkin_time': datetime.now().isoformat()
            }
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '签到失败', 'message': str(e), 'code': 500}), 500

@member_bp.route('/admin/list', methods=['GET'])
@admin_required
def admin_get_members():
    """管理员获取会员列表"""
    try:
        # 获取分页参数
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        keyword = request.args.get('keyword')
        status = request.args.get('status')
        
        # 构建查询
        query = Member.query
        
        if keyword:
            query = query.join(User).filter(
                db.or_(
                    Member.real_name.like(f'%{keyword}%'),
                    User.username.like(f'%{keyword}%'),
                    User.phone.like(f'%{keyword}%')
                )
            )
        
        if status:
            query = query.filter_by(status=status)
        
        pagination = query.order_by(Member.created_at.desc()).paginate(
            page=page, per_page=per_page, error_out=False
        )
        
        members = pagination.items
        
        # 添加用户信息
        member_list = []
        for member in members:
            member_dict = member.to_dict()
            user = User.query.get(member.user_id)
            member_dict['user'] = user.to_dict() if user else None
            member_list.append(member_dict)
        
        return jsonify({
            'code': 200,
            'data': {
                'members': member_list,
                'total': pagination.total,
                'page': page,
                'per_page': per_page,
                'pages': pagination.pages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取会员列表失败', 'message': str(e), 'code': 500}), 500

@member_bp.route('/admin/<int:member_id>', methods=['GET'])
@admin_required
def admin_get_member_detail(member_id):
    """管理员获取会员详情"""
    try:
        member = Member.query.get(member_id)
        if not member:
            return jsonify({'error': '会员不存在', 'code': 404}), 404
        
        user = User.query.get(member.user_id)
        cards = MemberCard.query.filter_by(member_id=member.id).all()
        
        member_dict = member.to_dict()
        member_dict['user'] = user.to_dict() if user else None
        member_dict['cards'] = [card.to_dict() for card in cards]
        
        return jsonify({
            'code': 200,
            'data': member_dict
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取会员详情失败', 'message': str(e), 'code': 500}), 500
