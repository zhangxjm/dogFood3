#!/bin/bash

echo "========================================"
echo "  美食菜谱分享收藏系统 - Windows 启动脚本"
echo "========================================"

echo "系统要求:"
echo "  - Python 3.10+"
echo "  - Node.js 18+"
echo "  - Docker Desktop (用于 MySQL)"
echo ""

echo "请确保 Docker Desktop 已启动"
echo ""

echo "1. 启动 MySQL 容器..."
docker ps -q -f name=foodie-mysql > nul 2>&1
if %errorlevel% equ 0 (
    echo "MySQL 容器已在运行"
) else (
    docker run -d --name foodie-mysql -e MYSQL_ROOT_PASSWORD=ld123456 -e MYSQL_DATABASE=foodie -p 3306:3306 mysql:8.0 --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
    echo "等待 MySQL 初始化..."
    timeout /t 30 /nobreak > nul
)

echo ""
echo "2. 设置后端环境..."
cd backend

if not exist "venv" (
    echo "创建 Python 虚拟环境..."
    python -m venv venv
)

echo "激活虚拟环境并安装依赖..."
call venv\Scripts\activate.bat
pip install --upgrade pip -q
pip install -r requirements.txt -q

echo "运行数据库迁移..."
python manage.py makemigrations 2> nul
python manage.py migrate

echo "创建管理员账户..."
python manage.py init_admin

echo "初始化默认数据..."
python manage.py init_data

echo "收集静态文件..."
python manage.py collectstatic --noinput 2> nul

cd ..

echo ""
echo "3. 设置前端环境..."
cd frontend

if not exist "node_modules" (
    echo "安装 Node.js 依赖..."
    npm install --registry=https://registry.npmmirror.com
)

cd ..

echo ""
echo "========================================"
echo "  环境设置完成！"
echo "========================================"
echo ""
echo "请在新的终端窗口中运行以下命令:"
echo ""
echo "后端服务:"
echo "  cd backend"
echo "  venv\Scripts\activate.bat"
echo "  python manage.py runserver"
echo ""
echo "前端服务:"
echo "  cd frontend"
echo "  npm run dev"
echo ""
echo "访问地址:"
echo "  - 前端: http://127.0.0.1:5173"
echo "  - 后端 API: http://127.0.0.1:8000/api/"
echo "  - Django Admin: http://127.0.0.1:8000/admin/"
echo ""
echo "默认管理员账户:"
echo "  - 用户名: admin"
echo "  - 密码: admin123456"
echo "========================================"

pause
