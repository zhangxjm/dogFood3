#!/bin/bash

echo "🌐 启动后端服务..."

BACKEND_DIR=$(dirname "$0")/backend

cd $BACKEND_DIR

if [ ! -d "venv" ]; then
    echo "📦 创建虚拟环境..."
    python3 -m venv venv
fi

echo "🔧 激活虚拟环境..."
source venv/bin/activate

echo "📋 检查数据库..."
docker ps --filter "name=flower_shop_mysql" --format "{{.Names}}" | grep -q "flower_shop_mysql"
if [ $? -ne 0 ]; then
    echo "🐳 启动 MySQL 容器..."
    cd ..
    docker-compose up -d mysql
    cd backend
    echo "⏳ 等待 MySQL 初始化..."
    sleep 5
fi

echo "🔄 执行数据库迁移..."
python manage.py migrate

echo "🚀 启动 Django 服务..."
echo "   后端地址: http://127.0.0.1:8000"
echo "   管理后台: http://127.0.0.1:8000/admin"
echo ""
python manage.py runserver 0.0.0.0:8000
