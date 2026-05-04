from datetime import datetime
from app import db

class Member(db.Model):
    __tablename__ = 'members'
    
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), unique=True, nullable=False)
    real_name = db.Column(db.String(80), nullable=True)
    gender = db.Column(db.String(10), nullable=True)  # male, female
    birth_date = db.Column(db.Date, nullable=True)
    height = db.Column(db.Float, nullable=True)  # 身高 cm
    weight = db.Column(db.Float, nullable=True)  # 体重 kg
    fitness_goal = db.Column(db.String(255), nullable=True)  # 健身目标
    emergency_contact = db.Column(db.String(80), nullable=True)
    emergency_phone = db.Column(db.String(20), nullable=True)
    member_level = db.Column(db.String(20), default='普通会员')  # 普通会员, 银卡会员, 金卡会员, 钻石会员
    total_points = db.Column(db.Integer, default=0)  # 积分
    remaining_times = db.Column(db.Integer, default=0)  # 剩余次数（次卡）
    balance = db.Column(db.Float, default=0.0)  # 储值余额
    join_date = db.Column(db.Date, default=lambda: datetime.utcnow().date())
    expire_date = db.Column(db.Date, nullable=True)
    status = db.Column(db.String(20), default='active')  # active, expired, suspended
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    # 关系
    member_cards = db.relationship('MemberCard', backref='member', lazy=True)
    consumption_records = db.relationship('ConsumptionRecord', backref='member', lazy=True)
    bookings = db.relationship('Booking', backref='member', lazy=True)
    
    def to_dict(self):
        return {
            'id': self.id,
            'user_id': self.user_id,
            'real_name': self.real_name,
            'gender': self.gender,
            'birth_date': self.birth_date.isoformat() if self.birth_date else None,
            'height': self.height,
            'weight': self.weight,
            'fitness_goal': self.fitness_goal,
            'emergency_contact': self.emergency_contact,
            'emergency_phone': self.emergency_phone,
            'member_level': self.member_level,
            'total_points': self.total_points,
            'remaining_times': self.remaining_times,
            'balance': self.balance,
            'join_date': self.join_date.isoformat() if self.join_date else None,
            'expire_date': self.expire_date.isoformat() if self.expire_date else None,
            'status': self.status,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None
        }
    
    def __repr__(self):
        return f'<Member {self.id}>'
