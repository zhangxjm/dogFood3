import os
from dotenv import load_dotenv
from app import create_app, db
from app.models import User, Member, Trainer, Course, Booking, MemberCard, ConsumptionRecord

# 加载环境变量
load_dotenv()

app = create_app(os.getenv('FLASK_ENV', 'default'))

@app.shell_context_processor
def make_shell_context():
    return dict(
        db=db,
        User=User,
        Member=Member,
        Trainer=Trainer,
        Course=Course,
        Booking=Booking,
        MemberCard=MemberCard,
        ConsumptionRecord=ConsumptionRecord
    )

@app.cli.command()
def init_db():
    """初始化数据库"""
    db.create_all()
    print('数据库初始化完成！')

@app.cli.command()
def seed_db():
    """填充初始数据"""
    # 创建管理员用户
    from app.models import User
    from app import bcrypt
    
    admin = User.query.filter_by(username='admin').first()
    if not admin:
        admin = User(
            username='admin',
            email='admin@gym.com',
            password_hash=bcrypt.generate_password_hash('admin123').decode('utf-8'),
            role='admin'
        )
        db.session.add(admin)
        db.session.commit()
        print('管理员用户创建成功！用户名: admin, 密码: admin123')
    else:
        print('管理员用户已存在！')
    
    # 创建测试教练
    from app.models import Trainer
    
    trainer1 = Trainer.query.filter_by(name='张教练').first()
    if not trainer1:
        trainer1 = Trainer(
            name='张教练',
            phone='13800138001',
            specialization='力量训练,增肌',
            experience=5,
            avatar='',
            description='专业健身教练，5年执教经验，擅长力量训练和增肌计划制定。'
        )
        db.session.add(trainer1)
    
    trainer2 = Trainer.query.filter_by(name='李教练').first()
    if not trainer2:
        trainer2 = Trainer(
            name='李教练',
            phone='13800138002',
            specialization='瑜伽,普拉提,康复训练',
            experience=3,
            avatar='',
            description='瑜伽和普拉提专家，擅长康复训练和体态调整。'
        )
        db.session.add(trainer2)
    
    db.session.commit()
    print('测试教练数据创建成功！')
    
    # 创建测试课程
    from app.models import Course
    
    course1 = Course.query.filter_by(name='基础力量训练').first()
    if not course1:
        course1 = Course(
            name='基础力量训练',
            description='适合初学者的力量训练课程，学习正确的动作姿势和训练方法。',
            duration=60,
            price=199.00,
            trainer_id=1,
            category='力量训练',
            max_participants=10,
            is_active=True
        )
        db.session.add(course1)
    
    course2 = Course.query.filter_by(name='哈他瑜伽').first()
    if not course2:
        course2 = Course(
            name='哈他瑜伽',
            description='通过呼吸和体式练习，放松身心，提升柔韧性。',
            duration=45,
            price=149.00,
            trainer_id=2,
            category='瑜伽',
            max_participants=15,
            is_active=True
        )
        db.session.add(course2)
    
    db.session.commit()
    print('测试课程数据创建成功！')
    
    print('初始数据填充完成！')

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
