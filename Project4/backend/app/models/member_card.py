from datetime import datetime
from app import db

class MemberCard(db.Model):
    __tablename__ = 'member_cards'
    
    id = db.Column(db.Integer, primary_key=True)
    member_id = db.Column(db.Integer, db.ForeignKey('members.id'), nullable=False)
    card_number = db.Column(db.String(50), unique=True, nullable=False)
    card_type = db.Column(db.String(50), nullable=False)  # 月卡, 季卡, 年卡, 次卡, 储值卡
    card_name = db.Column(db.String(100), nullable=True)
    original_price = db.Column(db.Float, default=0.0)
    actual_price = db.Column(db.Float, default=0.0)
    total_times = db.Column(db.Integer, default=0)  # 总次数（次卡）
    remaining_times = db.Column(db.Integer, default=0)  # 剩余次数（次卡）
    balance = db.Column(db.Float, default=0.0)  # 储值余额
    start_date = db.Column(db.Date, nullable=True)
    expire_date = db.Column(db.Date, nullable=True)
    status = db.Column(db.String(20), default='active')  # active, expired, used_up, suspended
    purchase_date = db.Column(db.Date, default=lambda: datetime.utcnow().date())
    payment_method = db.Column(db.String(50), nullable=True)  # 微信, 支付宝, 现金, 银行卡
    notes = db.Column(db.Text, nullable=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    def to_dict(self):
        return {
            'id': self.id,
            'member_id': self.member_id,
            'card_number': self.card_number,
            'card_type': self.card_type,
            'card_name': self.card_name,
            'original_price': self.original_price,
            'actual_price': self.actual_price,
            'total_times': self.total_times,
            'remaining_times': self.remaining_times,
            'balance': self.balance,
            'start_date': self.start_date.isoformat() if self.start_date else None,
            'expire_date': self.expire_date.isoformat() if self.expire_date else None,
            'status': self.status,
            'purchase_date': self.purchase_date.isoformat() if self.purchase_date else None,
            'payment_method': self.payment_method,
            'notes': self.notes,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None
        }
    
    def __repr__(self):
        return f'<MemberCard {self.card_number}>'
