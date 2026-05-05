import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from flask import Flask, request, jsonify
from flask_sqlalchemy import SQLAlchemy
from flask_cors import CORS
from datetime import datetime
from werkzeug.security import generate_password_hash, check_password_hash
import json

db = SQLAlchemy()

class Question(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    question_text = db.Column(db.Text, nullable=False)
    question_type = db.Column(db.String(20), nullable=False)
    options = db.Column(db.Text, nullable=True)
    correct_answer = db.Column(db.Text, nullable=False)
    explanation = db.Column(db.Text, nullable=True)
    category_id = db.Column(db.Integer, db.ForeignKey('category.id'), nullable=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

class Category(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(50), nullable=False)
    description = db.Column(db.Text, nullable=True)
    questions = db.relationship('Question', backref='category', lazy=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

class QuizRecord(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('user.id'), nullable=False)
    question_id = db.Column(db.Integer, db.ForeignKey('question.id'), nullable=False)
    user_answer = db.Column(db.Text, nullable=False)
    is_correct = db.Column(db.Boolean, nullable=False)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

class Favorite(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('user.id'), nullable=False)
    question_id = db.Column(db.Integer, db.ForeignKey('question.id'), nullable=False)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

class User(db.Model):
    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String(50), unique=True, nullable=False)
    password = db.Column(db.String(100), nullable=False)
    email = db.Column(db.String(100), nullable=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    quiz_records = db.relationship('QuizRecord', backref='user', lazy=True)
    favorites = db.relationship('Favorite', backref='user', lazy=True)

def create_app():
    app = Flask(__name__)
    app.config['SECRET_KEY'] = 'dev'
    app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///./quiz.db'
    app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False
    
    CORS(app)
    db.init_app(app)
    
    return app

app = create_app()

@app.route('/api/auth/register', methods=['POST'])
def register():
    data = request.get_json()
    if not data or not data.get('username') or not data.get('password'):
        return jsonify({'error': '用户名和密码不能为空'}), 400
    
    if User.query.filter_by(username=data['username']).first():
        return jsonify({'error': '用户名已存在'}), 400
    
    user = User(
        username=data['username'],
        password=generate_password_hash(data['password'])
    )
    db.session.add(user)
    db.session.commit()
    
    return jsonify({'message': '注册成功', 'user_id': user.id}), 201

@app.route('/api/auth/login', methods=['POST'])
def login():
    data = request.get_json()
    if not data or not data.get('username') or not data.get('password'):
        return jsonify({'error': '用户名和密码不能为空'}), 400
    
    user = User.query.filter_by(username=data['username']).first()
    if not user or not check_password_hash(user.password, data['password']):
        return jsonify({'error': '用户名或密码错误'}), 401
    
    return jsonify({'message': '登录成功', 'user_id': user.id, 'username': user.username}), 200

@app.route('/api/categories', methods=['GET', 'POST'])
def categories():
    if request.method == 'GET':
        categories = Category.query.all()
        return jsonify([{
            'id': c.id,
            'name': c.name,
            'description': c.description,
            'question_count': len(c.questions)
        } for c in categories])
    
    if request.method == 'POST':
        data = request.get_json()
        category = Category(
            name=data['name'],
            description=data.get('description')
        )
        db.session.add(category)
        db.session.commit()
        return jsonify({'id': category.id, 'name': category.name}), 201

@app.route('/api/categories/<int:category_id>', methods=['PUT', 'DELETE'])
def category_detail(category_id):
    category = Category.query.get_or_404(category_id)
    
    if request.method == 'PUT':
        data = request.get_json()
        if data.get('name'):
            category.name = data['name']
        if data.get('description'):
            category.description = data['description']
        db.session.commit()
        return jsonify({'message': '更新成功'})
    
    if request.method == 'DELETE':
        db.session.delete(category)
        db.session.commit()
        return jsonify({'message': '删除成功'})

@app.route('/api/questions', methods=['GET', 'POST'])
def questions():
    if request.method == 'GET':
        category_id = request.args.get('category_id')
        query = Question.query
        if category_id:
            query = query.filter_by(category_id=category_id)
        questions = query.all()
        return jsonify([{
            'id': q.id,
            'question_text': q.question_text,
            'question_type': q.question_type,
            'options': json.loads(q.options) if q.options else [],
            'correct_answer': q.correct_answer,
            'explanation': q.explanation,
            'category_id': q.category_id,
            'category_name': q.category.name if q.category else None
        } for q in questions])
    
    if request.method == 'POST':
        data = request.get_json()
        question = Question(
            question_text=data['question_text'],
            question_type=data['question_type'],
            options=json.dumps(data.get('options')) if data.get('options') else None,
            correct_answer=data['correct_answer'],
            explanation=data.get('explanation'),
            category_id=data.get('category_id')
        )
        db.session.add(question)
        db.session.commit()
        return jsonify({'id': question.id, 'question_text': question.question_text}), 201

@app.route('/api/questions/<int:question_id>', methods=['GET', 'PUT', 'DELETE'])
def question_detail(question_id):
    question = Question.query.get_or_404(question_id)
    
    if request.method == 'GET':
        return jsonify({
            'id': question.id,
            'question_text': question.question_text,
            'question_type': question.question_type,
            'options': json.loads(question.options) if question.options else [],
            'correct_answer': question.correct_answer,
            'explanation': question.explanation,
            'category_id': question.category_id,
            'category_name': question.category.name if question.category else None
        })
    
    if request.method == 'PUT':
        data = request.get_json()
        if data.get('question_text'):
            question.question_text = data['question_text']
        if data.get('question_type'):
            question.question_type = data['question_type']
        if data.get('options'):
            question.options = json.dumps(data['options'])
        if data.get('correct_answer'):
            question.correct_answer = data['correct_answer']
        if data.get('explanation'):
            question.explanation = data['explanation']
        if data.get('category_id'):
            question.category_id = data['category_id']
        db.session.commit()
        return jsonify({'message': '更新成功'})
    
    if request.method == 'DELETE':
        db.session.delete(question)
        db.session.commit()
        return jsonify({'message': '删除成功'})

@app.route('/api/quiz/submit', methods=['POST'])
def submit_answer():
    data = request.get_json()
    user_id = data.get('user_id')
    question_id = data.get('question_id')
    user_answer = data.get('user_answer')
    
    if not all([user_id, question_id, user_answer]):
        return jsonify({'error': '参数不完整'}), 400
    
    question = Question.query.get_or_404(question_id)
    
    is_correct = check_answer(user_answer, question.correct_answer, question.question_type)
    
    quiz_record = QuizRecord(
        user_id=user_id,
        question_id=question_id,
        user_answer=user_answer,
        is_correct=is_correct
    )
    db.session.add(quiz_record)
    db.session.commit()
    
    return jsonify({
        'is_correct': is_correct,
        'correct_answer': question.correct_answer,
        'explanation': question.explanation
    })

def check_answer(user_answer, correct_answer, question_type):
    if question_type == 'choice':
        return user_answer == correct_answer
    elif question_type == 'multiple':
        return set(json.loads(user_answer)) == set(json.loads(correct_answer))
    elif question_type == 'judge':
        return user_answer == correct_answer
    else:
        return user_answer.strip().lower() == correct_answer.strip().lower()

@app.route('/api/favorites', methods=['GET', 'POST', 'DELETE'])
def favorites():
    user_id = request.args.get('user_id') or (request.get_json().get('user_id') if request.is_json else None)
    
    if request.method == 'GET':
        if not user_id:
            return jsonify({'error': '需要用户ID'}), 400
        
        favorites = Favorite.query.filter_by(user_id=user_id).all()
        questions = []
        for fav in favorites:
            q = Question.query.get(fav.question_id)
            if q:
                questions.append({
                    'id': q.id,
                    'question_text': q.question_text,
                    'question_type': q.question_type,
                    'category_name': q.category.name if q.category else None
                })
        return jsonify(questions)
    
    if request.method == 'POST':
        data = request.get_json()
        user_id = data.get('user_id')
        question_id = data.get('question_id')
        
        if not all([user_id, question_id]):
            return jsonify({'error': '参数不完整'}), 400
        
        existing = Favorite.query.filter_by(user_id=user_id, question_id=question_id).first()
        if existing:
            return jsonify({'message': '已收藏'})
        
        favorite = Favorite(user_id=user_id, question_id=question_id)
        db.session.add(favorite)
        db.session.commit()
        return jsonify({'message': '收藏成功'})
    
    if request.method == 'DELETE':
        data = request.get_json()
        user_id = data.get('user_id')
        question_id = data.get('question_id')
        
        if not all([user_id, question_id]):
            return jsonify({'error': '参数不完整'}), 400
        
        favorite = Favorite.query.filter_by(user_id=user_id, question_id=question_id).first()
        if favorite:
            db.session.delete(favorite)
            db.session.commit()
            return jsonify({'message': '取消收藏成功'})
        return jsonify({'error': '收藏不存在'}), 404

@app.route('/api/stats/<int:user_id>', methods=['GET'])
def user_stats(user_id):
    total = QuizRecord.query.filter_by(user_id=user_id).count()
    correct = QuizRecord.query.filter_by(user_id=user_id, is_correct=True).count()
    wrong = total - correct
    accuracy = round(correct / total * 100, 2) if total > 0 else 0
    
    categories = Category.query.all()
    category_stats = []
    for cat in categories:
        cat_questions = Question.query.filter_by(category_id=cat.id).all()
        cat_q_ids = [q.id for q in cat_questions]
        cat_total = QuizRecord.query.filter(
            QuizRecord.user_id == user_id,
            QuizRecord.question_id.in_(cat_q_ids)
        ).count()
        cat_correct = QuizRecord.query.filter(
            QuizRecord.user_id == user_id,
            QuizRecord.question_id.in_(cat_q_ids),
            QuizRecord.is_correct == True
        ).count()
        cat_accuracy = round(cat_correct / cat_total * 100, 2) if cat_total > 0 else 0
        category_stats.append({
            'category_id': cat.id,
            'category_name': cat.name,
            'total': cat_total,
            'correct': cat_correct,
            'accuracy': cat_accuracy
        })
    
    return jsonify({
        'total': total,
        'correct': correct,
        'wrong': wrong,
        'accuracy': accuracy,
        'category_stats': category_stats
    })

@app.route('/api/quiz/history/<int:user_id>', methods=['GET'])
def quiz_history(user_id):
    records = QuizRecord.query.filter_by(user_id=user_id).order_by(QuizRecord.created_at.desc()).all()
    
    result = []
    for record in records:
        q = Question.query.get(record.question_id)
        result.append({
            'id': record.id,
            'question_text': q.question_text if q else '题目已删除',
            'question_type': q.question_type if q else 'unknown',
            'user_answer': record.user_answer,
            'correct_answer': q.correct_answer if q else '',
            'is_correct': record.is_correct,
            'created_at': record.created_at.strftime('%Y-%m-%d %H:%M:%S')
        })
    
    return jsonify(result)

@app.route('/api/init', methods=['GET'])
def init_data():
    if Category.query.first():
        return jsonify({'message': '数据已初始化'})
    
    categories = [
        {'name': 'Python基础', 'description': 'Python语言基础语法和特性'},
        {'name': 'Web开发', 'description': 'Flask、Django等Web框架相关'},
        {'name': '数据库', 'description': 'SQLAlchemy、数据库设计等'},
        {'name': '前端开发', 'description': 'Vue、React等前端框架'},
        {'name': '算法与数据结构', 'description': '常见算法和数据结构'}
    ]
    
    for cat in categories:
        category = Category(name=cat['name'], description=cat['description'])
        db.session.add(category)
    
    db.session.commit()
    
    questions = [
        {
            'question_text': 'Python中如何定义一个空列表？',
            'question_type': 'choice',
            'options': '["list = []", "list = list()", "list = empty()", "A和B都对"]',
            'correct_answer': 'D',
            'explanation': 'Python中可以使用[]或list()来定义空列表。',
            'category_id': 1
        },
        {
            'question_text': 'Flask中如何获取GET请求的参数？',
            'question_type': 'choice',
            'options': '["request.args.get()", "request.form.get()", "request.values.get()", "request.query.get()"]',
            'correct_answer': 'A',
            'explanation': 'Flask中使用request.args.get()获取GET请求参数，request.form.get()获取POST表单参数。',
            'category_id': 2
        },
        {
            'question_text': 'SQLAlchemy中，db.Column(db.Integer, primary_key=True)定义的字段类型是什么？',
            'question_type': 'choice',
            'options': '["字符串", "整数", "布尔值", "日期时间"]',
            'correct_answer': 'B',
            'explanation': 'db.Integer表示整数类型，primary_key=True表示主键。',
            'category_id': 3
        },
        {
            'question_text': 'Vue3中，setup函数返回的对象在模板中可以直接使用。',
            'question_type': 'judge',
            'correct_answer': '对',
            'explanation': 'Vue3的setup函数返回的对象会暴露给模板，可以直接使用。',
            'category_id': 4
        },
        {
            'question_text': '以下哪些是Python中的可变数据类型？',
            'question_type': 'multiple',
            'options': '["list", "tuple", "dict", "set"]',
            'correct_answer': '["A", "C", "D"]',
            'explanation': 'Python中的可变数据类型有list、dict、set，tuple是不可变类型。',
            'category_id': 1
        }
    ]
    
    for q in questions:
        question = Question(
            question_text=q['question_text'],
            question_type=q['question_type'],
            options=q.get('options'),
            correct_answer=q['correct_answer'],
            explanation=q['explanation'],
            category_id=q['category_id']
        )
        db.session.add(question)
    
    db.session.commit()
    
    return jsonify({'message': '数据初始化成功', 'categories': len(categories), 'questions': len(questions)})

if __name__ == '__main__':
    with app.app_context():
        db.create_all()
    print('服务器已启动: http://localhost:5000')
    app.run(debug=True, host='0.0.0.0', port=5000)
