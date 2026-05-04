from flask import Blueprint, request, jsonify
from app import db
from app.models import Trainer, Course
from app.utils.jwt import token_required, admin_required

trainer_bp = Blueprint('trainer', __name__)

@trainer_bp.route('/list', methods=['GET'])
def get_trainers():
    """获取教练列表"""
    try:
        # 获取分页参数
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        status = request.args.get('status')
        
        # 构建查询
        query = Trainer.query
        if status:
            query = query.filter_by(status=status)
        
        # 分页查询
        pagination = query.order_by(Trainer.created_at.desc()).paginate(
            page=page, per_page=per_page, error_out=False
        )
        
        trainers = pagination.items
        
        return jsonify({
            'code': 200,
            'data': {
                'trainers': [trainer.to_dict() for trainer in trainers],
                'total': pagination.total,
                'page': page,
                'per_page': per_page,
                'pages': pagination.pages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取教练列表失败', 'message': str(e), 'code': 500}), 500

@trainer_bp.route('/<int:trainer_id>', methods=['GET'])
def get_trainer_detail(trainer_id):
    """获取教练详情"""
    try:
        trainer = Trainer.query.get(trainer_id)
        if not trainer:
            return jsonify({'error': '教练不存在', 'code': 404}), 404
        
        # 获取教练的课程
        courses = Course.query.filter_by(trainer_id=trainer_id, is_active=True).all()
        
        return jsonify({
            'code': 200,
            'data': {
                'trainer': trainer.to_dict(),
                'courses': [course.to_dict() for course in courses]
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取教练详情失败', 'message': str(e), 'code': 500}), 500

@trainer_bp.route('/create', methods=['POST'])
@admin_required
def create_trainer():
    """创建教练（管理员权限）"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    name = data.get('name')
    if not name:
        return jsonify({'error': '教练姓名不能为空', 'code': 400}), 400
    
    try:
        # 检查手机号是否已存在
        phone = data.get('phone')
        if phone:
            existing = Trainer.query.filter_by(phone=phone).first()
            if existing:
                return jsonify({'error': '手机号已被使用', 'code': 400}), 400
        
        # 检查邮箱是否已存在
        email = data.get('email')
        if email:
            existing = Trainer.query.filter_by(email=email).first()
            if existing:
                return jsonify({'error': '邮箱已被使用', 'code': 400}), 400
        
        new_trainer = Trainer(
            name=name,
            phone=phone,
            email=email,
            avatar=data.get('avatar'),
            specialization=data.get('specialization'),
            experience=data.get('experience', 0),
            certification=data.get('certification'),
            description=data.get('description'),
            price_per_hour=data.get('price_per_hour', 200.0),
            status=data.get('status', 'active')
        )
        
        db.session.add(new_trainer)
        db.session.commit()
        
        return jsonify({
            'message': '教练创建成功',
            'code': 200,
            'data': new_trainer.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '创建教练失败', 'message': str(e), 'code': 500}), 500

@trainer_bp.route('/<int:trainer_id>', methods=['PUT'])
@admin_required
def update_trainer(trainer_id):
    """更新教练信息（管理员权限）"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    try:
        trainer = Trainer.query.get(trainer_id)
        if not trainer:
            return jsonify({'error': '教练不存在', 'code': 404}), 404
        
        # 检查手机号是否已被其他教练使用
        if 'phone' in data and data['phone'] != trainer.phone:
            existing = Trainer.query.filter_by(phone=data['phone']).first()
            if existing and existing.id != trainer_id:
                return jsonify({'error': '手机号已被使用', 'code': 400}), 400
            trainer.phone = data['phone']
        
        # 检查邮箱是否已被其他教练使用
        if 'email' in data and data['email'] != trainer.email:
            existing = Trainer.query.filter_by(email=data['email']).first()
            if existing and existing.id != trainer_id:
                return jsonify({'error': '邮箱已被使用', 'code': 400}), 400
            trainer.email = data['email']
        
        # 更新其他字段
        if 'name' in data:
            trainer.name = data['name']
        if 'avatar' in data:
            trainer.avatar = data['avatar']
        if 'specialization' in data:
            trainer.specialization = data['specialization']
        if 'experience' in data:
            trainer.experience = data['experience']
        if 'certification' in data:
            trainer.certification = data['certification']
        if 'description' in data:
            trainer.description = data['description']
        if 'price_per_hour' in data:
            trainer.price_per_hour = data['price_per_hour']
        if 'status' in data:
            trainer.status = data['status']
        
        db.session.commit()
        
        return jsonify({
            'message': '教练信息更新成功',
            'code': 200,
            'data': trainer.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '更新教练信息失败', 'message': str(e), 'code': 500}), 500

@trainer_bp.route('/<int:trainer_id>', methods=['DELETE'])
@admin_required
def delete_trainer(trainer_id):
    """删除教练（管理员权限）"""
    try:
        trainer = Trainer.query.get(trainer_id)
        if not trainer:
            return jsonify({'error': '教练不存在', 'code': 404}), 404
        
        # 检查是否有关联的课程
        courses = Course.query.filter_by(trainer_id=trainer_id).first()
        if courses:
            return jsonify({'error': '该教练有关联课程，无法删除', 'code': 400}), 400
        
        db.session.delete(trainer)
        db.session.commit()
        
        return jsonify({
            'message': '教练删除成功',
            'code': 200
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '删除教练失败', 'message': str(e), 'code': 500}), 500
