#!/bin/bash

echo "===================================="
echo "  鲜花售卖平台 - 一键启动脚本"
echo "===================================="
echo ""

PROJECT_DIR=$(pwd)
BACKEND_DIR="$PROJECT_DIR/backend"
FRONTEND_DIR="$PROJECT_DIR/frontend"

check_command() {
    if ! command -v $1 &> /dev/null; then
        echo "❌ 错误: 未找到命令 $1"
        return 1
    fi
    return 0
}

echo "📋 检查环境依赖..."

if ! check_command docker; then
    echo "请先安装 Docker Desktop: https://www.docker.com/products/docker-desktop"
    exit 1
fi

if ! check_command docker-compose; then
    echo "请先安装 docker-compose"
    exit 1
fi

if ! check_command python3; then
    echo "请先安装 Python 3.8+"
    exit 1
fi

if ! check_command node; then
    echo "请先安装 Node.js 18+"
    exit 1
fi

echo "✅ 环境检查通过"
echo ""

echo "🐳 启动 MySQL 数据库容器..."
cd $PROJECT_DIR
docker-compose up -d mysql
echo "⏳ 等待 MySQL 初始化完成..."
sleep 10

echo "📦 安装后端依赖..."
cd $BACKEND_DIR
python3 -m venv venv
source venv/bin/activate
pip install --upgrade pip
pip install -r requirements.txt

echo "🔧 配置数据库..."
python manage.py makemigrations
python manage.py migrate

echo "🌱 导入初始数据..."
python manage.py loaddata fixtures/initial_data.json

echo "👤 创建管理员账户 (admin/admin123456)..."
python manage.py shell << EOF
from django.contrib.auth import get_user_model
User = get_user_model()
if not User.objects.filter(username='admin').exists():
    User.objects.create_superuser('admin', 'admin@example.com', 'admin123456')
    print('✅ 管理员账户创建成功: admin / admin123456')
else:
    print('✅ 管理员账户已存在')
EOF

echo "📦 安装前端依赖..."
cd $FRONTEND_DIR
npm install

echo ""
echo "===================================="
echo "  🎉 项目初始化完成!"
echo "===================================="
echo ""
echo "📋 项目信息:"
echo "  - 后端地址: http://127.0.0.1:8000"
echo "  - 前端地址: http://127.0.0.1:3000"
echo "  - 管理后台: http://127.0.0.1:8000/admin"
echo ""
echo "👤 管理员账户:"
echo "  - 用户名: admin"
echo "  - 密码: admin123456"
echo ""
echo "🚀 启动服务:"
echo "  1. 启动后端:"
echo "     cd $BACKEND_DIR"
echo "     source venv/bin/activate"
echo "     python manage.py runserver"
echo ""
echo "  2. 启动前端 (新终端):"
echo "     cd $FRONTEND_DIR"
echo "     npm run dev"
echo ""
echo "===================================="
