from flask import Blueprint, request, jsonify
from app import db
from app.models.category import Category
from app.models.product import Product

category_bp = Blueprint('category', __name__)

@category_bp.route('', methods=['GET'])
def get_categories():
    parent_only = request.args.get('parent_only', 'true').lower() == 'true'
    include_children = request.args.get('include_children', 'true').lower() == 'true'
    
    if parent_only:
        categories = Category.query.filter_by(
            parent_id=None, 
            is_active=True
        ).order_by(Category.sort_order.asc()).all()
        
        result = []
        for cat in categories:
            cat_dict = cat.to_dict()
            if include_children:
                children = Category.query.filter_by(
                    parent_id=cat.id, 
                    is_active=True
                ).order_by(Category.sort_order.asc()).all()
                cat_dict['children'] = [c.to_dict() for c in children]
                cat_dict['product_count'] = Product.query.filter(
                    Product.category_id.in_([cat.id] + [c.id for c in children]),
                    Product.status == 'approved',
                    Product.is_sold == False
                ).count()
            else:
                cat_dict['product_count'] = Product.query.filter_by(
                    category_id=cat.id,
                    status='approved',
                    is_sold=False
                ).count()
            result.append(cat_dict)
        
        return jsonify({'categories': result})
    else:
        categories = Category.query.filter_by(
            is_active=True
        ).order_by(Category.sort_order.asc()).all()
        
        return jsonify({
            'categories': [c.to_dict() for c in categories]
        })

@category_bp.route('/<int:category_id>', methods=['GET'])
def get_category(category_id):
    category = Category.query.get(category_id)
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    result = category.to_dict()
    
    if category.parent_id is None:
        children = Category.query.filter_by(
            parent_id=category.id, 
            is_active=True
        ).order_by(Category.sort_order.asc()).all()
        result['children'] = [c.to_dict() for c in children]
    
    return jsonify(result)

@category_bp.route('/tree', methods=['GET'])
def get_category_tree():
    def build_tree(parent_id=None):
        categories = Category.query.filter_by(
            parent_id=parent_id, 
            is_active=True
        ).order_by(Category.sort_order.asc()).all()
        
        result = []
        for cat in categories:
            cat_dict = cat.to_dict()
            cat_dict['product_count'] = Product.query.filter_by(
                category_id=cat.id,
                status='approved',
                is_sold=False
            ).count()
            children = build_tree(cat.id)
            if children:
                cat_dict['children'] = children
            result.append(cat_dict)
        return result
    
    tree = build_tree()
    return jsonify({'tree': tree})

@category_bp.route('', methods=['POST'])
def create_category():
    data = request.get_json()
    
    if not data.get('name'):
        return jsonify({'error': '分类名称不能为空'}), 400
    
    existing = Category.query.filter_by(name=data.get('name')).first()
    if existing:
        return jsonify({'error': '分类名称已存在'}), 400
    
    category = Category(
        name=data.get('name'),
        name_en=data.get('name_en'),
        description=data.get('description'),
        icon=data.get('icon'),
        parent_id=data.get('parent_id'),
        sort_order=data.get('sort_order', 0)
    )
    
    db.session.add(category)
    db.session.commit()
    
    return jsonify({
        'message': '分类创建成功',
        'category': category.to_dict()
    }), 201

@category_bp.route('/<int:category_id>', methods=['PUT'])
def update_category(category_id):
    category = Category.query.get(category_id)
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    data = request.get_json()
    
    if data.get('name'):
        category.name = data.get('name')
    if data.get('name_en') is not None:
        category.name_en = data.get('name_en')
    if data.get('description') is not None:
        category.description = data.get('description')
    if data.get('icon') is not None:
        category.icon = data.get('icon')
    if data.get('parent_id') is not None:
        category.parent_id = data.get('parent_id')
    if data.get('sort_order') is not None:
        category.sort_order = data.get('sort_order')
    if data.get('is_active') is not None:
        category.is_active = data.get('is_active')
    
    db.session.commit()
    
    return jsonify({
        'message': '分类更新成功',
        'category': category.to_dict()
    })

@category_bp.route('/<int:category_id>', methods=['DELETE'])
def delete_category(category_id):
    category = Category.query.get(category_id)
    
    if not category:
        return jsonify({'error': '分类不存在'}), 404
    
    product_count = Product.query.filter_by(category_id=category_id).count()
    if product_count > 0:
        return jsonify({'error': '该分类下还有商品，无法删除'}), 400
    
    children = Category.query.filter_by(parent_id=category_id).all()
    for child in children:
        child.parent_id = None
    
    db.session.delete(category)
    db.session.commit()
    
    return jsonify({'message': '分类已删除'})
