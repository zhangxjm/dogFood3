#!/bin/bash

set -e

echo "========================================"
echo "  美食菜谱分享收藏系统 - 启动脚本"
echo "========================================"

PROJECT_DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

check_requirements() {
    echo "检查系统要求："
    echo "  - Docker"
    echo "  - Docker Compose"
    echo ""
    
    if ! command -v docker &> /dev/null; then
        echo "✓ Docker 已安装: $(docker --version)"
    else
        echo "✗ Docker 未安装，请先安装 Docker"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        echo "✓ Docker Compose 已安装: $(docker-compose --version)"
    else
        echo "✗ Docker Compose 未安装，请先安装 Docker Compose"
        exit 1
    fi
    echo ""
}

start_mysql() {
    echo "检查 MySQL 容器..."
    
    if [ "$(docker ps -q -f name=foodie-mysql)" ]; then
        echo "✓ MySQL 容器已在运行"
    elif [ "$(docker ps -aq -f name=foodie-mysql -f status=exited)" ]; then
        echo "启动已存在的 MySQL 容器..."
        docker start foodie-mysql
        sleep 5
    else
        echo "创建并启动 MySQL 容器..."
        docker run -d \
            --name foodie-mysql \
            -e MYSQL_ROOT_PASSWORD=ld123456 \
            -e MYSQL_DATABASE=foodie \
            -p 3306:3306 \
            --restart always \
            mysql:8.0 \
            --character-set-server=utf8mb4 \
            --collation-server=utf8mb4_unicode_ci
        
        echo "等待 MySQL 初始化完成（约 30 秒)..."
        sleep 30
    fi
    
    echo "检查数据库连接..."
    until docker exec foodie-mysql mysql -uroot -pld123456 -e "SELECT 1" 2>/dev/null; do
        echo "等待 MySQL 就绪..."
        sleep 3
    done
    echo "✓ MySQL 已就绪"
}

setup_backend() {
    echo ""
    echo "设置后端环境..."
    cd "$PROJECT_DIR/backend"
    
    if [ ! -d "venv" ]; then
        echo "创建 Python 虚拟环境..."
        python3 -m venv venv
    fi
    
    echo "激活虚拟环境并安装依赖..."
    source venv/bin/activate
    pip install --upgrade pip -q
    pip install -r requirements.txt -q
    
    echo "运行数据库迁移..."
    python manage.py makemigrations 2>/dev/null || true
    python manage.py migrate
    
    echo "创建管理员账户..."
    python manage.py init_admin
    
    echo "初始化默认数据..."
    python manage.py init_data
    
    echo "收集静态文件..."
    python manage.py collectstatic --noinput 2>/dev/null || true
    
    echo "创建媒体目录..."
    mkdir -p media
}

start_backend() {
    echo ""
    echo "启动后端服务..."
    cd "$PROJECT_DIR/backend"
    source venv/bin/activate
    
    echo "后端服务将在 http://127.0.0.1:8000 运行"
    echo "按 Ctrl+C 停止服务"
    echo ""
    python manage.py runserver 0.0.0.0:8000
}

setup_frontend() {
    echo ""
    echo "设置前端环境..."
    cd "$PROJECT_DIR/frontend"
    
    if [ ! -d "node_modules" ]; then
        echo "安装 Node.js 依赖..."
        npm install --registry=https://registry.npmmirror.com
    fi
}

start_frontend() {
    echo ""
    echo "启动前端开发服务器..."
    cd "$PROJECT_DIR/frontend"
    
    echo "前端服务将在 http://127.0.0.1:5173 运行"
    echo "按 Ctrl+C 停止服务"
    echo ""
    npm run dev
}

start_all() {
    echo "启动所有服务..."
    
    check_requirements
    start_mysql
    setup_backend
    setup_frontend
    
    echo ""
    echo "========================================"
    echo "  服务启动完成！"
    echo "========================================"
    echo "数据库："
    echo "  - MySQL: 127.0.0.1:3306"
    echo "  - 数据库名: foodie"
    echo "  - 用户名: root"
    echo "  - 密码: ld123456"
    echo ""
    echo "后端服务:"
    echo "  - 地址: http://127.0.0.1:8000"
    echo "  - API: http://127.0.0.1:8000/api/"
    echo "  - Django Admin: http://127.0.0.1:8000/admin/"
    echo ""
    echo "前端服务:"
    echo "  - 地址: http://127.0.0.1:5173"
    echo ""
    echo "默认管理员账户:"
    echo "  - 用户名: admin"
    echo "  - 密码: admin123456"
    echo ""
    echo "请在新终端窗口中分别运行以下命令:"
    echo "  - 启动后端: ./start.sh backend"
    echo "  - 启动前端: ./start.sh frontend"
    echo "========================================"
}

case "${1:-help}" in
    all)
        start_all
        ;;
    mysql)
        check_requirements
        start_mysql
        ;;
    backend)
        setup_backend
        start_backend
        ;;
    frontend)
        setup_frontend
        start_frontend
        ;;
    setup)
        check_requirements
        start_mysql
        setup_backend
        setup_frontend
        echo ""
        echo "环境设置完成！"
        echo "请分别启动后端和前端服务"
        ;;
    docker)
        echo "使用 Docker Compose 启动所有服务..."
        check_requirements
        cd "$PROJECT_DIR"
        docker-compose up -d --build
        echo ""
        echo "服务已启动!"
        echo "前端地址: http://localhost"
        echo "后端地址: http://localhost:8000"
        ;;
    stop)
        echo "停止所有服务..."
        cd "$PROJECT_DIR"
        docker-compose down 2>/dev/null || true
        docker stop foodie-mysql 2>/dev/null || true
        echo "服务已停止"
        ;;
    clean)
        echo "清理所有数据（包括 Docker 容器和数据卷)..."
        cd "$PROJECT_DIR"
        docker-compose down -v 2>/dev/null || true
        docker rm -f foodie-mysql 2>/dev/null || true
        echo "清理完成"
        ;;
    help)
        echo "用法: $0 [命令]"
        echo ""
        echo "命令:"
        echo "  all      启动所有服务（推荐）"
        echo "  mysql    仅启动 MySQL"
        echo "  backend  启动后端服务"
        echo "  frontend 启动前端服务"
        echo "  setup    仅设置环境（不启动服务）"
        echo "  docker   使用 Docker Compose 启动"
        echo "  stop     停止所有服务"
        echo "  clean    清理所有数据"
        echo "  help     显示帮助信息"
        echo ""
        echo "示例:"
        echo "  $0 all        本地开发环境"
        echo "  $0 docker   使用 Docker"
        ;;
esac
