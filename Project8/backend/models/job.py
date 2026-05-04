from datetime import datetime
from . import db


class Job(db.Model):
    __tablename__ = 'jobs'
    
    id = db.Column(db.Integer, primary_key=True)
    title = db.Column(db.String(100), nullable=False, index=True)
    description = db.Column(db.Text, nullable=False)
    
    category_id = db.Column(db.Integer, db.ForeignKey('job_categories.id'), nullable=False, index=True)
    publisher_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False, index=True)
    
    salary_type = db.Column(db.String(20), default='hourly')
    salary_min = db.Column(db.Float, nullable=False)
    salary_max = db.Column(db.Float, nullable=False)
    salary_unit = db.Column(db.String(20), default='元')
    
    location = db.Column(db.String(200), nullable=False)
    location_detail = db.Column(db.String(200), nullable=True)
    
    work_time = db.Column(db.String(200), nullable=False)
    work_days = db.Column(db.String(100), nullable=True)
    start_date = db.Column(db.Date, nullable=True)
    end_date = db.Column(db.Date, nullable=True)
    
    requirements = db.Column(db.Text, nullable=True)
    benefits = db.Column(db.Text, nullable=True)
    
    contact_person = db.Column(db.String(50), nullable=True)
    contact_phone = db.Column(db.String(20), nullable=True)
    contact_email = db.Column(db.String(100), nullable=True)
    
    image = db.Column(db.String(255), nullable=True)
    view_count = db.Column(db.Integer, default=0)
    application_count = db.Column(db.Integer, default=0)
    
    status = db.Column(db.String(20), default='active')
    is_hot = db.Column(db.Boolean, default=False)
    is_recommended = db.Column(db.Boolean, default=False)
    
    deadline = db.Column(db.DateTime, nullable=True)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    applications = db.relationship('Application', backref='job', lazy='dynamic', cascade='all, delete-orphan')
    favorites = db.relationship('Favorite', backref='job', lazy='dynamic', cascade='all, delete-orphan')
    reviews = db.relationship('Review', backref='job', lazy='dynamic', cascade='all, delete-orphan')
    
    def to_dict(self, include_company=False, include_category=False):
        data = {
            'id': self.id,
            'title': self.title,
            'description': self.description,
            'category_id': self.category_id,
            'publisher_id': self.publisher_id,
            'salary_type': self.salary_type,
            'salary_min': self.salary_min,
            'salary_max': self.salary_max,
            'salary_unit': self.salary_unit,
            'location': self.location,
            'location_detail': self.location_detail,
            'work_time': self.work_time,
            'work_days': self.work_days,
            'start_date': self.start_date.isoformat() if self.start_date else None,
            'end_date': self.end_date.isoformat() if self.end_date else None,
            'requirements': self.requirements,
            'benefits': self.benefits,
            'contact_person': self.contact_person,
            'contact_phone': self.contact_phone,
            'contact_email': self.contact_email,
            'image': self.image,
            'view_count': self.view_count,
            'application_count': self.application_count,
            'status': self.status,
            'is_hot': self.is_hot,
            'is_recommended': self.is_recommended,
            'deadline': self.deadline.isoformat() if self.deadline else None,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None,
        }
        
        if include_company and self.publisher:
            data['company'] = {
                'id': self.publisher.id,
                'company_name': self.publisher.company_name or self.publisher.username,
                'avatar': self.publisher.avatar,
            }
        
        if include_category and self.category:
            data['category'] = {
                'id': self.category.id,
                'name': self.category.name,
                'icon': self.category.icon,
            }
        
        return data
    
    def get_salary_display(self):
        if self.salary_type == 'hourly':
            return f'{self.salary_min}-{self.salary_max} {self.salary_unit}/小时'
        elif self.salary_type == 'daily':
            return f'{self.salary_min}-{self.salary_max} {self.salary_unit}/天'
        elif self.salary_type == 'monthly':
            return f'{self.salary_min}-{self.salary_max} {self.salary_unit}/月'
        else:
            return f'{self.salary_min}-{self.salary_max} {self.salary_unit}'
    
    def __repr__(self):
        return f'<Job {self.title}>'
