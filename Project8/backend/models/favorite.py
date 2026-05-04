from datetime import datetime
from . import db


class Favorite(db.Model):
    __tablename__ = 'favorites'
    
    id = db.Column(db.Integer, primary_key=True)
    
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False, index=True)
    job_id = db.Column(db.Integer, db.ForeignKey('jobs.id'), nullable=False, index=True)
    
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    __table_args__ = (
        db.UniqueConstraint('user_id', 'job_id', name='unique_user_job_favorite'),
    )
    
    def to_dict(self, include_job=False):
        data = {
            'id': self.id,
            'user_id': self.user_id,
            'job_id': self.job_id,
            'created_at': self.created_at.isoformat() if self.created_at else None,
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
                'status': self.job.status,
                'publisher_id': self.job.publisher_id,
            }
        
        return data
    
    def __repr__(self):
        return f'<Favorite user_id={self.user_id} job_id={self.job_id}>'
