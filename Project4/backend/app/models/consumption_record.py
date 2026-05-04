from datetime import datetime
from app import db

class ConsumptionRecord(db.Model):
    __tablename__ = 'consumption_records'
    
    id = db.Column(db.Integer, primary_key=True)
    member_id = db.Column(db.Integer, db.ForeignKey('members.id'), nullable=False)
    booking_id = db.Column(db.Integer, db.ForeignKey('bookings.id'), nullable=True)
    member_card_id = db.Column(db.Integer, db.ForeignKey('member_cards.id'), nullable=True)
    consumption_type = db.Column(db.String(50), nullable=False)  # 私教课程, 团体课程, 会员卡购买, 商品购买, 其他
    amount = db.Column(db.Float, default=0.0)
    points_earned = db.Column(db.Integer, default=0)
    payment_method = db.Column(db.String(50), nullable=True)  # 微信, 支付宝, 现金, 银行卡, 会员卡余额, 次卡
    balance_before = db.Column(db.Float, default=0.0)  # 消费前余额
    balance_after = db.Column(db.Float, default=0.0)  # 消费后余额
    times_before = db.Column(db.Integer, default=0)  # 消费前次数
    times_after = db.Column(db.Integer, default=0)  # 消费后次数
    description = db.Column(db.Text, nullable=True)
    operator_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=True)  # 操作人ID
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    def to_dict(self):
        return {
            'id': self.id,
            'member_id': self.member_id,
            'booking_id': self.booking_id,
            'member_card_id': self.member_card_id,
            'consumption_type': self.consumption_type,
            'amount': self.amount,
            'points_earned': self.points_earned,
            'payment_method': self.payment_method,
            'balance_before': self.balance_before,
            'balance_after': self.balance_after,
            'times_before': self.times_before,
            'times_after': self.times_after,
            'description': self.description,
            'operator_id': self.operator_id,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }
    
    def __repr__(self):
        return f'<ConsumptionRecord {self.id}>'
