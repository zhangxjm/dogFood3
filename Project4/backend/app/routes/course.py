from flask import Blueprint, request, jsonify
from app import db
from app.models import Course, Trainer
from app.utils.jwt import token_required, admin_required
from datetime import datetime

course_bp = Blueprint('course', __name__)

@course_bp.route('/list', methods=['GET'])
def get_courses():
    """获取课程列表"""
    try:
        # 获取分页参数
        page = request.args.get('page', 1, type=int)
        per_page = request.args.get('per_page', 10, type=int)
        category = request.args.get('category')
        trainer_id = request.args.get('trainer_id', type=int)
        is_active = request.args.get('is_active')
        
        # 构建查询
        query = Course.query
        if category:
            query = query.filter_by(category=category)
        if trainer_id:
            query = query.filter_by(trainer_id=trainer_id)
        if is_active is not None:
            query = query.filter_by(is_active=is_active.lower() == 'true')
        
        # 分页查询
        pagination = query.order_by(Course.created_at.desc()).paginate(
            page=page, per_page=per_page, error_out=False
        )
        
        courses = pagination.items
        
        # 为每个课程添加教练信息
        course_list = []
        for course in courses:
            course_dict = course.to_dict()
            trainer = Trainer.query.get(course.trainer_id)
            course_dict['trainer'] = trainer.to_dict() if trainer else None
            course_list.append(course_dict)
        
        return jsonify({
            'code': 200,
            'data': {
                'courses': course_list,
                'total': pagination.total,
                'page': page,
                'per_page': per_page,
                'pages': pagination.pages
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取课程列表失败', 'message': str(e), 'code': 500}), 500

@course_bp.route('/<int:course_id>', methods=['GET'])
def get_course_detail(course_id):
    """获取课程详情"""
    try:
        course = Course.query.get(course_id)
        if not course:
            return jsonify({'error': '课程不存在', 'code': 404}), 404
        
        # 获取教练信息
        trainer = Trainer.query.get(course.trainer_id)
        
        course_dict = course.to_dict()
        course_dict['trainer'] = trainer.to_dict() if trainer else None
        
        return jsonify({
            'code': 200,
            'data': course_dict
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取课程详情失败', 'message': str(e), 'code': 500}), 500

@course_bp.route('/categories', methods=['GET'])
def get_course_categories():
    """获取课程分类列表"""
    try:
        # 查询所有唯一的课程分类
        categories = db.session.query(Course.category).distinct().all()
        category_list = [cat[0] for cat in categories if cat[0]]
        
        return jsonify({
            'code': 200,
            'data': {
                'categories': category_list
            }
        }), 200
        
    except Exception as e:
        return jsonify({'error': '获取课程分类失败', 'message': str(e), 'code': 500}), 500

@course_bp.route('/create', methods=['POST'])
@admin_required
def create_course():
    """创建课程（管理员权限）"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    name = data.get('name')
    if not name:
        return jsonify({'error': '课程名称不能为空', 'code': 400}), 400
    
    try:
        # 检查教练是否存在
        trainer_id = data.get('trainer_id')
        if trainer_id:
            trainer = Trainer.query.get(trainer_id)
            if not trainer:
                return jsonify({'error': '指定的教练不存在', 'code': 400}), 400
        
        new_course = Course(
            name=name,
            description=data.get('description'),
            category=data.get('category'),
            duration=data.get('duration', 60),
            price=data.get('price', 0.0),
            trainer_id=trainer_id,
            max_participants=data.get('max_participants', 10),
            difficulty_level=data.get('difficulty_level', '初级'),
            equipment_needed=data.get('equipment_needed'),
            image=data.get('image'),
            is_active=data.get('is_active', True)
        )
        
        db.session.add(new_course)
        db.session.commit()
        
        return jsonify({
            'message': '课程创建成功',
            'code': 200,
            'data': new_course.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '创建课程失败', 'message': str(e), 'code': 500}), 500

@course_bp.route('/<int:course_id>', methods=['PUT'])
@admin_required
def update_course(course_id):
    """更新课程信息（管理员权限）"""
    data = request.get_json()
    
    if not data:
        return jsonify({'error': '请求数据不能为空', 'code': 400}), 400
    
    try:
        course = Course.query.get(course_id)
        if not course:
            return jsonify({'error': '课程不存在', 'code': 404}), 404
        
        # 检查教练是否存在
        if 'trainer_id' in data and data['trainer_id']:
            trainer = Trainer.query.get(data['trainer_id'])
            if not trainer:
                return jsonify({'error': '指定的教练不存在', 'code': 400}), 400
            course.trainer_id = data['trainer_id']
        
        # 更新其他字段
        if 'name' in data:
            course.name = data['name']
        if 'description' in data:
            course.description = data['description']
        if 'category' in data:
            course.category = data['category']
        if 'duration' in data:
            course.duration = data['duration']
        if 'price' in data:
            course.price = data['price']
        if 'max_participants' in data:
            course.max_participants = data['max_participants']
        if 'difficulty_level' in data:
            course.difficulty_level = data['difficulty_level']
        if 'equipment_needed' in data:
            course.equipment_needed = data['equipment_needed']
        if 'image' in data:
            course.image = data['image']
        if 'is_active' in data:
            course.is_active = data['is_active']
        
        db.session.commit()
        
        return jsonify({
            'message': '课程信息更新成功',
            'code': 200,
            'data': course.to_dict()
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '更新课程信息失败', 'message': str(e), 'code': 500}), 500

@course_bp.route('/<int:course_id>', methods=['DELETE'])
@admin_required
def delete_course(course_id):
    """删除课程（管理员权限）"""
    try:
        course = Course.query.get(course_id)
        if not course:
            return jsonify({'error': '课程不存在', 'code': 404}), 404
        
        db.session.delete(course)
        db.session.commit()
        
        return jsonify({
            'message': '课程删除成功',
            'code': 200
        }), 200
        
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '删除课程失败', 'message': str(e), 'code': 500}), 500
