from datetime import datetime
from app import db, bcrypt

class User(db.Model):
    __tablename__ = 'users'
    
    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String(80), unique=True, nullable=False)
    email = db.Column(db.String(120), unique=True, nullable=False)
    password_hash = db.Column(db.String(256), nullable=False)
    role = db.Column(db.String(20), default='guest')
    avatar = db.Column(db.String(256), nullable=True)
    phone = db.Column(db.String(20), nullable=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    properties = db.relationship('Property', backref='host', lazy=True, cascade='all, delete-orphan')
    bookings = db.relationship('Booking', backref='guest', lazy=True, cascade='all, delete-orphan')
    reviews = db.relationship('Review', backref='author', lazy=True, cascade='all, delete-orphan')
    favorites = db.relationship('Favorite', backref='user', lazy=True, cascade='all, delete-orphan')
    
    def set_password(self, password):
        self.password_hash = bcrypt.generate_password_hash(password).decode('utf-8')
    
    def check_password(self, password):
        return bcrypt.check_password_hash(self.password_hash, password)
    
    def to_dict(self):
        return {
            'id': self.id,
            'username': self.username,
            'email': self.email,
            'role': self.role,
            'avatar': self.avatar,
            'phone': self.phone,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }

class Property(db.Model):
    __tablename__ = 'properties'
    
    id = db.Column(db.Integer, primary_key=True)
    title = db.Column(db.String(200), nullable=False)
    description = db.Column(db.Text, nullable=True)
    location = db.Column(db.String(200), nullable=False)
    city = db.Column(db.String(100), nullable=False)
    address = db.Column(db.String(300), nullable=True)
    property_type = db.Column(db.String(50), nullable=False)
    rooms = db.Column(db.Integer, default=1)
    bathrooms = db.Column(db.Integer, default=1)
    max_guests = db.Column(db.Integer, default=2)
    price_per_night = db.Column(db.Float, nullable=False)
    cleaning_fee = db.Column(db.Float, default=0)
    is_active = db.Column(db.Boolean, default=True)
    is_featured = db.Column(db.Boolean, default=False)
    host_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    images = db.relationship('PropertyImage', backref='property', lazy=True, cascade='all, delete-orphan')
    bookings = db.relationship('Booking', backref='property', lazy=True, cascade='all, delete-orphan')
    reviews = db.relationship('Review', backref='property', lazy=True, cascade='all, delete-orphan')
    favorites = db.relationship('Favorite', backref='property', lazy=True, cascade='all, delete-orphan')
    amenities = db.relationship('PropertyAmenity', backref='property', lazy=True, cascade='all, delete-orphan')
    
    def to_dict(self):
        main_image = self.images[0].image_url if self.images else None
        review_count = len(self.reviews)
        avg_rating = sum(r.rating for r in self.reviews) / review_count if review_count > 0 else 0
        
        return {
            'id': self.id,
            'title': self.title,
            'description': self.description,
            'location': self.location,
            'city': self.city,
            'address': self.address,
            'property_type': self.property_type,
            'rooms': self.rooms,
            'bathrooms': self.bathrooms,
            'max_guests': self.max_guests,
            'price_per_night': self.price_per_night,
            'cleaning_fee': self.cleaning_fee,
            'is_active': self.is_active,
            'is_featured': self.is_featured,
            'host_id': self.host_id,
            'host': self.host.to_dict() if self.host else None,
            'main_image': main_image,
            'images': [img.image_url for img in self.images],
            'amenities': [a.amenity for a in self.amenities],
            'review_count': review_count,
            'avg_rating': round(avg_rating, 1),
            'created_at': self.created_at.isoformat() if self.created_at else None
        }

class PropertyImage(db.Model):
    __tablename__ = 'property_images'
    
    id = db.Column(db.Integer, primary_key=True)
    property_id = db.Column(db.Integer, db.ForeignKey('properties.id'), nullable=False)
    image_url = db.Column(db.String(500), nullable=False)
    is_primary = db.Column(db.Boolean, default=False)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

class PropertyAmenity(db.Model):
    __tablename__ = 'property_amenities'
    
    id = db.Column(db.Integer, primary_key=True)
    property_id = db.Column(db.Integer, db.ForeignKey('properties.id'), nullable=False)
    amenity = db.Column(db.String(100), nullable=False)

class Booking(db.Model):
    __tablename__ = 'bookings'
    
    id = db.Column(db.Integer, primary_key=True)
    property_id = db.Column(db.Integer, db.ForeignKey('properties.id'), nullable=False)
    guest_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    check_in = db.Column(db.Date, nullable=False)
    check_out = db.Column(db.Date, nullable=False)
    guests = db.Column(db.Integer, default=1)
    total_price = db.Column(db.Float, nullable=False)
    status = db.Column(db.String(20), default='pending')
    special_requests = db.Column(db.Text, nullable=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    review = db.relationship('Review', backref='booking', uselist=False, lazy=True)
    
    def to_dict(self):
        return {
            'id': self.id,
            'property_id': self.property_id,
            'property': self.property.to_dict() if self.property else None,
            'guest_id': self.guest_id,
            'guest': self.guest.to_dict() if self.guest else None,
            'check_in': self.check_in.isoformat() if self.check_in else None,
            'check_out': self.check_out.isoformat() if self.check_out else None,
            'guests': self.guests,
            'total_price': self.total_price,
            'status': self.status,
            'special_requests': self.special_requests,
            'has_review': self.review is not None,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }

class Review(db.Model):
    __tablename__ = 'reviews'
    
    id = db.Column(db.Integer, primary_key=True)
    property_id = db.Column(db.Integer, db.ForeignKey('properties.id'), nullable=False)
    booking_id = db.Column(db.Integer, db.ForeignKey('bookings.id'), nullable=False)
    author_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    rating = db.Column(db.Integer, nullable=False)
    content = db.Column(db.Text, nullable=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    def to_dict(self):
        return {
            'id': self.id,
            'property_id': self.property_id,
            'booking_id': self.booking_id,
            'author_id': self.author_id,
            'author': self.author.to_dict() if self.author else None,
            'rating': self.rating,
            'content': self.content,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }

class Favorite(db.Model):
    __tablename__ = 'favorites'
    
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    property_id = db.Column(db.Integer, db.ForeignKey('properties.id'), nullable=False)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    __table_args__ = (db.UniqueConstraint('user_id', 'property_id'),)
    
    def to_dict(self):
        return {
            'id': self.id,
            'user_id': self.user_id,
            'property_id': self.property_id,
            'property': self.property.to_dict() if self.property else None,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }
