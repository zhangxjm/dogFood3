#!/bin/bash

# 剧本杀门店预约系统启动脚本

set -e

echo "====================================="
echo "  剧本杀门店预约系统启动脚本"
echo "====================================="
echo ""

# 检查 Docker 是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ 错误: 未检测到 Docker，请先安装 Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ 错误: 未检测到 docker-compose，请先安装 Docker Compose"
    exit 1
fi

# 检查 Python3 是否安装
if ! command -v python3 &> /dev/null; then
    echo "❌ 错误: 未检测到 Python3，请先安装 Python3"
    exit 1
fi

# 检查 Node.js 是否安装
if ! command -v node &> /dev/null; then
    echo "❌ 错误: 未检测到 Node.js，请先安装 Node.js"
    exit 1
fi

echo "✅ 环境检查通过"
echo ""

# 步骤1: 启动 MySQL 容器
echo "📦 步骤1: 启动 MySQL 容器..."
cd "$(dirname "$0")"
docker-compose up -d mysql

echo "⏳ 等待 MySQL 初始化 (约30秒)..."
sleep 30

# 步骤2: 安装后端依赖
echo ""
echo "📦 步骤2: 安装后端依赖..."
cd backend

# 创建虚拟环境
if [ ! -d "venv" ]; then
    echo "  创建 Python 虚拟环境..."
    python3 -m venv venv
fi

# 激活虚拟环境
source venv/bin/activate

# 安装依赖
echo "  安装 Python 依赖包..."
pip install -r requirements.txt -q

echo "✅ 后端依赖安装完成"

# 步骤3: 数据库迁移
echo ""
echo "🗃️  步骤3: 执行数据库迁移..."
python manage.py makemigrations
python manage.py migrate

# 步骤4: 初始化数据
echo ""
echo "📊 步骤4: 初始化测试数据..."
python manage.py init_data

echo "✅ 数据库初始化完成"

# 步骤5: 安装前端依赖
echo ""
echo "📦 步骤5: 安装前端依赖..."
cd ../frontend

if [ ! -d "node_modules" ]; then
    echo "  安装 Node.js 依赖包..."
    npm install
fi

echo "✅ 前端依赖安装完成"

# 步骤6: 启动服务
echo ""
echo "🚀 步骤6: 启动服务..."
echo ""
echo "====================================="
echo "  服务启动信息"
echo "====================================="
echo ""
echo "📊 后端服务地址: http://localhost:8000"
echo "🎨 前端服务地址: http://localhost:3000"
echo "🗄️  数据库管理: http://localhost:8080 (phpMyAdmin)"
echo ""
echo "🔑 默认管理员账号:"
echo "   用户名: admin"
echo "   密码: admin123456"
echo ""
echo "====================================="
echo ""
echo "请在两个不同的终端窗口中分别运行以下命令:"
echo ""
echo "启动后端服务:"
echo "  cd $(pwd)/backend"
echo "  source venv/bin/activate"
echo "  python manage.py runserver 0.0.0.0:8000"
echo ""
echo "启动前端服务:"
echo "  cd $(pwd)/frontend"
echo "  npm run dev"
echo ""

# 询问是否直接启动服务
read -p "是否立即启动后端服务? (y/n): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo ""
    echo "🚀 启动后端服务..."
    cd ../backend
    source venv/bin/activate
    python manage.py runserver 0.0.0.0:8000
fi
