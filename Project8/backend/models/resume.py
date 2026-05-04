from datetime import datetime
from . import db


class Resume(db.Model):
    __tablename__ = 'resumes'
    
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False, unique=True, index=True)
    
    real_name = db.Column(db.String(50), nullable=True)
    gender = db.Column(db.String(10), nullable=True)
    birth_date = db.Column(db.Date, nullable=True)
    phone = db.Column(db.String(20), nullable=True)
    email = db.Column(db.String(100), nullable=True)
    avatar = db.Column(db.String(255), nullable=True)
    
    school = db.Column(db.String(100), nullable=True)
    major = db.Column(db.String(100), nullable=True)
    grade = db.Column(db.String(50), nullable=True)
    student_id = db.Column(db.String(50), nullable=True)
    
    skills = db.Column(db.Text, nullable=True)
    experience = db.Column(db.Text, nullable=True)
    education = db.Column(db.Text, nullable=True)
    certificates = db.Column(db.Text, nullable=True)
    
    self_introduction = db.Column(db.Text, nullable=True)
    expected_salary_min = db.Column(db.Float, nullable=True)
    expected_salary_max = db.Column(db.Float, nullable=True)
    expected_location = db.Column(db.String(100), nullable=True)
    
    resume_file = db.Column(db.String(255), nullable=True)
    
    is_public = db.Column(db.Boolean, default=True)
    status = db.Column(db.String(20), default='draft')
    
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    def to_dict(self):
        return {
            'id': self.id,
            'user_id': self.user_id,
            'real_name': self.real_name,
            'gender': self.gender,
            'birth_date': self.birth_date.isoformat() if self.birth_date else None,
            'phone': self.phone,
            'email': self.email,
            'avatar': self.avatar,
            'school': self.school,
            'major': self.major,
            'grade': self.grade,
            'student_id': self.student_id,
            'skills': self.skills,
            'experience': self.experience,
            'education': self.education,
            'certificates': self.certificates,
            'self_introduction': self.self_introduction,
            'expected_salary_min': self.expected_salary_min,
            'expected_salary_max': self.expected_salary_max,
            'expected_location': self.expected_location,
            'resume_file': self.resume_file,
            'is_public': self.is_public,
            'status': self.status,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None,
        }
    
    def to_application_dict(self):
        return {
            'real_name': self.real_name,
            'gender': self.gender,
            'phone': self.phone,
            'email': self.email,
            'school': self.school,
            'major': self.major,
            'grade': self.grade,
            'skills': self.skills,
            'experience': self.experience,
            'self_introduction': self.self_introduction,
        }
    
    def __repr__(self):
        return f'<Resume user_id={self.user_id}>'
