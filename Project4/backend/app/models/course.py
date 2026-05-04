from datetime import datetime
from app import db

class Course(db.Model):
    __tablename__ = 'courses'
    
    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(100), nullable=False)
    description = db.Column(db.Text, nullable=True)
    category = db.Column(db.String(50), nullable=True)  # 力量训练, 瑜伽, 有氧, 舞蹈等
    duration = db.Column(db.Integer, default=60)  # 课程时长（分钟）
    price = db.Column(db.Float, default=0.0)
    trainer_id = db.Column(db.Integer, db.ForeignKey('trainers.id'), nullable=True)
    max_participants = db.Column(db.Integer, default=10)  # 最大参与人数
    current_participants = db.Column(db.Integer, default=0)  # 当前参与人数
    difficulty_level = db.Column(db.String(20), default='初级')  # 初级, 中级, 高级
    equipment_needed = db.Column(db.Text, nullable=True)  # 所需器材
    image = db.Column(db.String(500), nullable=True)  # 课程图片
    is_active = db.Column(db.Boolean, default=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    # 关系
    bookings = db.relationship('Booking', backref='course', lazy=True)
    
    def to_dict(self):
        return {
            'id': self.id,
            'name': self.name,
            'description': self.description,
            'category': self.category,
            'duration': self.duration,
            'price': self.price,
            'trainer_id': self.trainer_id,
            'max_participants': self.max_participants,
            'current_participants': self.current_participants,
            'difficulty_level': self.difficulty_level,
            'equipment_needed': self.equipment_needed,
            'image': self.image,
            'is_active': self.is_active,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None
        }
    
    def __repr__(self):
        return f'<Course {self.name}>'
