from datetime import datetime
from app import db

class Trainer(db.Model):
    __tablename__ = 'trainers'
    
    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(80), nullable=False)
    phone = db.Column(db.String(20), unique=True, nullable=True)
    email = db.Column(db.String(120), unique=True, nullable=True)
    avatar = db.Column(db.String(500), nullable=True)
    specialization = db.Column(db.String(255), nullable=True)  # 专长领域
    experience = db.Column(db.Integer, default=0)  # 工作年限
    certification = db.Column(db.Text, nullable=True)  # 资质证书
    description = db.Column(db.Text, nullable=True)  # 个人简介
    rating = db.Column(db.Float, default=5.0)  # 评分
    review_count = db.Column(db.Integer, default=0)  # 评价数量
    price_per_hour = db.Column(db.Float, default=200.0)  # 私教单价
    status = db.Column(db.String(20), default='active')  # active, on_leave, inactive
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    # 关系
    courses = db.relationship('Course', backref='trainer', lazy=True)
    bookings = db.relationship('Booking', backref='trainer', lazy=True)
    
    def to_dict(self):
        return {
            'id': self.id,
            'name': self.name,
            'phone': self.phone,
            'email': self.email,
            'avatar': self.avatar,
            'specialization': self.specialization,
            'experience': self.experience,
            'certification': self.certification,
            'description': self.description,
            'rating': self.rating,
            'review_count': self.review_count,
            'price_per_hour': self.price_per_hour,
            'status': self.status,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None
        }
    
    def __repr__(self):
        return f'<Trainer {self.name}>'
