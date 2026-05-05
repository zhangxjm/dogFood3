import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from app import create_app
from extensions import db
from models import User

print('🚀 开始初始化数据库...')

app = create_app()

with app.app_context():
    print('📦 创建数据库表...')
    db.create_all()
    print('✅ 数据库表创建完成')
    
    if not User.query.filter_by(username='admin').first():
        print('👤 创建管理员账户...')
        admin = User(
            username='admin',
            email='admin@camping.com',
            role='admin'
        )
        admin.set_password('admin123')
        db.session.add(admin)
        db.session.commit()
        print('✅ 管理员账户创建成功: admin / admin123')
    else:
        print('✅ 管理员账户已存在')

print('🎉 数据库初始化完成！')
