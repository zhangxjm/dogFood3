from datetime import datetime
from . import db


class Review(db.Model):
    __tablename__ = 'reviews'
    
    id = db.Column(db.Integer, primary_key=True)
    
    application_id = db.Column(db.Integer, db.ForeignKey('applications.id'), nullable=False, index=True)
    job_id = db.Column(db.Integer, db.ForeignKey('jobs.id'), nullable=False, index=True)
    student_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False, index=True)
    publisher_id = db.Column(db.Integer, nullable=False, index=True)
    
    rating = db.Column(db.Integer, nullable=False, default=5)
    content = db.Column(db.Text, nullable=True)
    
    reply = db.Column(db.Text, nullable=True)
    reply_at = db.Column(db.DateTime, nullable=True)
    
    is_anonymous = db.Column(db.Boolean, default=False)
    status = db.Column(db.String(20), default='active')
    
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    def to_dict(self, include_job=False, include_student=False):
        data = {
            'id': self.id,
            'application_id': self.application_id,
            'job_id': self.job_id,
            'student_id': self.student_id,
            'publisher_id': self.publisher_id,
            'rating': self.rating,
            'content': self.content,
            'reply': self.reply,
            'reply_at': self.reply_at.isoformat() if self.reply_at else None,
            'is_anonymous': self.is_anonymous,
            'status': self.status,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None,
        }
        
        if include_job and self.job:
            data['job'] = {
                'id': self.job.id,
                'title': self.job.title,
                'location': self.job.location,
                'image': self.job.image,
            }
        
        if include_student and self.student:
            if self.is_anonymous:
                data['student'] = {
                    'id': self.student_id,
                    'username': '匿名用户',
                    'avatar': None,
                }
            else:
                data['student'] = {
                    'id': self.student.id,
                    'username': self.student.username,
                    'avatar': self.student.avatar,
                }
        
        return data
    
    def get_rating_stars(self):
        return '★' * self.rating + '☆' * (5 - self.rating)
    
    def __repr__(self):
        return f'<Review job_id={self.job_id} rating={self.rating}>'
