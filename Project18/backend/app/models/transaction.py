from datetime import datetime
from app import db

class Transaction(db.Model):
    __tablename__ = 'transactions'
    
    id = db.Column(db.Integer, primary_key=True)
    transaction_no = db.Column(db.String(50), unique=True, nullable=False)
    
    product_id = db.Column(db.Integer, db.ForeignKey('products.id'), nullable=False)
    seller_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    buyer_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    
    price = db.Column(db.Float, nullable=False)
    quantity = db.Column(db.Integer, default=1)
    total_amount = db.Column(db.Float, nullable=False)
    
    status = db.Column(db.String(20), default='pending')
    payment_method = db.Column(db.String(20), nullable=True)
    payment_time = db.Column(db.DateTime, nullable=True)
    
    delivery_address = db.Column(db.Text, nullable=True)
    delivery_phone = db.Column(db.String(20), nullable=True)
    delivery_name = db.Column(db.String(50), nullable=True)
    
    seller_note = db.Column(db.Text, nullable=True)
    buyer_note = db.Column(db.Text, nullable=True)
    
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    completed_at = db.Column(db.DateTime, nullable=True)
    cancelled_at = db.Column(db.DateTime, nullable=True)
    cancel_reason = db.Column(db.Text, nullable=True)
    
    def to_dict(self):
        return {
            'id': self.id,
            'transaction_no': self.transaction_no,
            'product_id': self.product_id,
            'seller_id': self.seller_id,
            'buyer_id': self.buyer_id,
            'price': self.price,
            'quantity': self.quantity,
            'total_amount': self.total_amount,
            'status': self.status,
            'payment_method': self.payment_method,
            'payment_time': self.payment_time.isoformat() if self.payment_time else None,
            'delivery_address': self.delivery_address,
            'delivery_phone': self.delivery_phone,
            'delivery_name': self.delivery_name,
            'seller_note': self.seller_note,
            'buyer_note': self.buyer_note,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None,
            'completed_at': self.completed_at.isoformat() if self.completed_at else None,
            'cancelled_at': self.cancelled_at.isoformat() if self.cancelled_at else None,
            'cancel_reason': self.cancel_reason,
            'product': self.product.to_simple_dict() if self.product else None
        }
