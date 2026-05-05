from flask import Blueprint, request, jsonify
from flask_jwt_extended import jwt_required, get_jwt_identity
from datetime import datetime
from app import db
from app.models.chat import ChatSession, ChatMessage
from app.models.user import User
from app.models.product import Product

chat_bp = Blueprint('chat', __name__)

@chat_bp.route('/sessions', methods=['GET'])
@jwt_required()
def get_my_sessions():
    current_user_id = get_jwt_identity()
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 20, type=int) or request.args.get('per_page', 20, type=int)
    
    sessions = ChatSession.query.filter(
        db.or_(
            ChatSession.buyer_id == current_user_id,
            ChatSession.seller_id == current_user_id
        )
    ).order_by(ChatSession.last_message_time.desc().nullslast()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    result = []
    for session in sessions.items:
        session_dict = session.to_dict()
        
        if current_user_id == session.buyer_id:
            session_dict['unread_count'] = session.unread_count_buyer
            other_user = User.query.get(session.seller_id)
        else:
            session_dict['unread_count'] = session.unread_count_seller
            other_user = User.query.get(session.buyer_id)
        
        if other_user:
            session_dict['other_user'] = {
                'id': other_user.id,
                'nickname': other_user.nickname or other_user.username,
                'avatar': other_user.avatar
            }
        
        product = Product.query.get(session.product_id)
        if product:
            session_dict['product'] = {
                'id': product.id,
                'title': product.title,
                'cover_image': product.cover_image,
                'price': product.price
            }
        
        result.append(session_dict)
    
    return jsonify({
        'sessions': result,
        'total': sessions.total,
        'pages': sessions.pages,
        'current_page': page
    })

@chat_bp.route('/sessions/<int:session_id>/messages', methods=['GET'])
@jwt_required()
def get_session_messages(session_id):
    current_user_id = get_jwt_identity()
    
    session = ChatSession.query.get(session_id)
    if not session:
        return jsonify({'error': '会话不存在'}), 404
    
    if session.buyer_id != current_user_id and session.seller_id != current_user_id:
        return jsonify({'error': '无权访问此会话'}), 403
    
    page = request.args.get('page', 1, type=int)
    per_page = request.args.get('page_size', 50, type=int) or request.args.get('per_page', 50, type=int)
    
    messages = ChatMessage.query.filter_by(
        session_id=session_id
    ).order_by(ChatMessage.created_at.desc()).paginate(
        page=page, per_page=per_page, error_out=False
    )
    
    unread_messages = ChatMessage.query.filter(
        ChatMessage.session_id == session_id,
        ChatMessage.receiver_id == current_user_id,
        ChatMessage.is_read == False
    ).all()
    
    for msg in unread_messages:
        msg.is_read = True
        msg.read_at = datetime.utcnow()
    
    if current_user_id == session.buyer_id:
        session.unread_count_buyer = 0
    else:
        session.unread_count_seller = 0
    
    db.session.commit()
    
    result = [m.to_dict() for m in reversed(messages.items)]
    
    return jsonify({
        'messages': result,
        'total': messages.total,
        'pages': messages.pages,
        'current_page': page
    })

@chat_bp.route('/sessions', methods=['POST'])
@jwt_required()
def create_or_get_session():
    current_user_id = get_jwt_identity()
    data = request.get_json()
    
    product_id = data.get('product_id')
    if not product_id:
        return jsonify({'error': '商品ID不能为空'}), 400
    
    product = Product.query.get(product_id)
    if not product:
        return jsonify({'error': '商品不存在'}), 404
    
    if product.seller_id == current_user_id:
        return jsonify({'error': '不能和自己聊天'}), 400
    
    existing_session = ChatSession.query.filter_by(
        product_id=product_id,
        buyer_id=current_user_id,
        seller_id=product.seller_id
    ).first()
    
    if existing_session:
        return jsonify({
            'session_id': existing_session.id,
            'session': existing_session.to_dict()
        })
    
    session = ChatSession(
        product_id=product_id,
        buyer_id=current_user_id,
        seller_id=product.seller_id
    )
    
    db.session.add(session)
    db.session.commit()
    
    return jsonify({
        'message': '会话创建成功',
        'session_id': session.id,
        'session': session.to_dict()
    }), 201

@chat_bp.route('/sessions/<int:session_id>/messages', methods=['POST'])
@jwt_required()
def send_message(session_id):
    current_user_id = get_jwt_identity()
    data = request.get_json()
    
    session = ChatSession.query.get(session_id)
    if not session:
        return jsonify({'error': '会话不存在'}), 404
    
    if session.buyer_id != current_user_id and session.seller_id != current_user_id:
        return jsonify({'error': '无权访问此会话'}), 403
    
    content = data.get('content')
    message_type = data.get('message_type', 'text')
    image_url = data.get('image_url')
    
    if message_type == 'text' and not content:
        return jsonify({'error': '消息内容不能为空'}), 400
    
    if message_type == 'image' and not image_url:
        return jsonify({'error': '图片不能为空'}), 400
    
    receiver_id = session.seller_id if current_user_id == session.buyer_id else session.buyer_id
    
    message = ChatMessage(
        session_id=session_id,
        sender_id=current_user_id,
        receiver_id=receiver_id,
        product_id=session.product_id,
        message_type=message_type,
        content=content or '',
        image_url=image_url
    )
    
    db.session.add(message)
    
    session.last_message = content if message_type == 'text' else '[图片]'
    session.last_message_time = datetime.utcnow()
    
    if current_user_id == session.buyer_id:
        session.unread_count_seller += 1
    else:
        session.unread_count_buyer += 1
    
    product = Product.query.get(session.product_id)
    if product:
        product.chat_count += 1
    
    db.session.commit()
    
    return jsonify({
        'message': '发送成功',
        'data': message.to_dict()
    }), 201

@chat_bp.route('/sessions/<int:session_id>/read', methods=['POST'])
@jwt_required()
def mark_session_read(session_id):
    current_user_id = get_jwt_identity()
    
    session = ChatSession.query.get(session_id)
    if not session:
        return jsonify({'error': '会话不存在'}), 404
    
    if session.buyer_id != current_user_id and session.seller_id != current_user_id:
        return jsonify({'error': '无权访问此会话'}), 403
    
    unread_messages = ChatMessage.query.filter(
        ChatMessage.session_id == session_id,
        ChatMessage.receiver_id == current_user_id,
        ChatMessage.is_read == False
    ).all()
    
    for msg in unread_messages:
        msg.is_read = True
        msg.read_at = datetime.utcnow()
    
    if current_user_id == session.buyer_id:
        session.unread_count_buyer = 0
    else:
        session.unread_count_seller = 0
    
    db.session.commit()
    
    return jsonify({'message': '已标记为已读'})

@chat_bp.route('/unread-count', methods=['GET'])
@jwt_required()
def get_unread_count():
    current_user_id = get_jwt_identity()
    
    sessions = ChatSession.query.filter(
        db.or_(
            ChatSession.buyer_id == current_user_id,
            ChatSession.seller_id == current_user_id
        )
    ).all()
    
    total_unread = 0
    for session in sessions:
        if current_user_id == session.buyer_id:
            total_unread += session.unread_count_buyer
        else:
            total_unread += session.unread_count_seller
    
    return jsonify({'unread_count': total_unread})
