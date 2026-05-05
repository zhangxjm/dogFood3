from datetime import datetime
from app import db

class Product(db.Model):
    __tablename__ = 'products'
    
    id = db.Column(db.Integer, primary_key=True)
    title = db.Column(db.String(200), nullable=False)
    description = db.Column(db.Text, nullable=True)
    price = db.Column(db.Float, nullable=False)
    original_price = db.Column(db.Float, nullable=True)
    category_id = db.Column(db.Integer, db.ForeignKey('categories.id'), nullable=False)
    seller_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    
    brand = db.Column(db.String(100), nullable=True)
    model = db.Column(db.String(100), nullable=True)
    condition = db.Column(db.String(50), default='95_new')
    quality = db.Column(db.String(20), default='good')
    
    images = db.Column(db.Text, nullable=True)
    cover_image = db.Column(db.String(256), nullable=True)
    
    location = db.Column(db.String(100), nullable=True)
    city = db.Column(db.String(50), nullable=True)
    
    status = db.Column(db.String(20), default='pending')
    is_sold = db.Column(db.Boolean, default=False)
    is_top = db.Column(db.Boolean, default=False)
    
    view_count = db.Column(db.Integer, default=0)
    favorite_count = db.Column(db.Integer, default=0)
    chat_count = db.Column(db.Integer, default=0)
    
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    sold_at = db.Column(db.DateTime, nullable=True)
    
    favorites = db.relationship('Favorite', backref='product', lazy='dynamic')
    transactions = db.relationship('Transaction', backref='product', lazy='dynamic')
    
    def to_dict(self):
        return {
            'id': self.id,
            'title': self.title,
            'description': self.description,
            'price': self.price,
            'original_price': self.original_price,
            'category_id': self.category_id,
            'seller_id': self.seller_id,
            'brand': self.brand,
            'model': self.model,
            'condition': self.condition,
            'quality': self.quality,
            'images': self.images.split(',') if self.images else [],
            'cover_image': self.cover_image,
            'location': self.location,
            'city': self.city,
            'status': self.status,
            'is_sold': self.is_sold,
            'is_top': self.is_top,
            'view_count': self.view_count,
            'favorite_count': self.favorite_count,
            'chat_count': self.chat_count,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None,
            'sold_at': self.sold_at.isoformat() if self.sold_at else None,
            'seller': self.seller.to_dict() if self.seller else None,
            'category': self.category.to_dict() if self.category else None
        }
    
    def to_simple_dict(self):
        return {
            'id': self.id,
            'title': self.title,
            'price': self.price,
            'original_price': self.original_price,
            'cover_image': self.cover_image,
            'city': self.city,
            'status': self.status,
            'is_sold': self.is_sold,
            'view_count': self.view_count,
            'favorite_count': self.favorite_count,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }
