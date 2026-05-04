from datetime import datetime
from . import db


class Application(db.Model):
    __tablename__ = 'applications'
    
    id = db.Column(db.Integer, primary_key=True)
    
    job_id = db.Column(db.Integer, db.ForeignKey('jobs.id'), nullable=False, index=True)
    student_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False, index=True)
    
    status = db.Column(db.String(20), default='pending')
    
    real_name = db.Column(db.String(50), nullable=True)
    phone = db.Column(db.String(20), nullable=True)
    email = db.Column(db.String(100), nullable=True)
    message = db.Column(db.Text, nullable=True)
    
    resume_data = db.Column(db.Text, nullable=True)
    
    applied_at = db.Column(db.DateTime, default=datetime.utcnow)
    reviewed_at = db.Column(db.DateTime, nullable=True)
    accepted_at = db.Column(db.DateTime, nullable=True)
    rejected_at = db.Column(db.DateTime, nullable=True)
    completed_at = db.Column(db.DateTime, nullable=True)
    
    reject_reason = db.Column(db.String(200), nullable=True)
    
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    review = db.relationship('Review', backref='application', uselist=False, cascade='all, delete-orphan')
    
    def to_dict(self, include_job=False, include_student=False):
        data = {
            'id': self.id,
            'job_id': self.job_id,
            'student_id': self.student_id,
            'status': self.status,
            'real_name': self.real_name,
            'phone': self.phone,
            'email': self.email,
            'message': self.message,
            'applied_at': self.applied_at.isoformat() if self.applied_at else None,
            'reviewed_at': self.reviewed_at.isoformat() if self.reviewed_at else None,
            'accepted_at': self.accepted_at.isoformat() if self.accepted_at else None,
            'rejected_at': self.rejected_at.isoformat() if self.rejected_at else None,
            'completed_at': self.completed_at.isoformat() if self.completed_at else None,
            'reject_reason': self.reject_reason,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None,
        }
        
        if include_job and self.job:
            data['job'] = {
                'id': self.job.id,
                'title': self.job.title,
                'location': self.job.location,
                'salary_min': self.job.salary_min,
                'salary_max': self.job.salary_max,
                'salary_type': self.job.salary_type,
                'salary_unit': self.job.salary_unit,
                'image': self.job.image,
            }
        
        if include_student and self.student:
            data['student'] = {
                'id': self.student.id,
                'username': self.student.username,
                'avatar': self.student.avatar,
                'real_name': self.student.real_name,
            }
        
        if self.review:
            data['review'] = {
                'id': self.review.id,
                'rating': self.review.rating,
                'content': self.review.content,
                'created_at': self.review.created_at.isoformat() if self.review.created_at else None,
            }
        
        return data
    
    def get_status_text(self):
        status_map = {
            'pending': '待审核',
            'reviewing': '审核中',
            'accepted': '已录用',
            'rejected': '已拒绝',
            'working': '工作中',
            'completed': '已完成',
            'cancelled': '已取消',
        }
        return status_map.get(self.status, self.status)
    
    def __repr__(self):
        return f'<Application job_id={self.job_id} student_id={self.student_id}>'
