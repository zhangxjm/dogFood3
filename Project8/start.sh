#!/bin/bash

echo "=================================="
echo "校园兼职招聘接单系统 - 启动脚本"
echo "=================================="

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$PROJECT_DIR/backend"
FRONTEND_DIR="$PROJECT_DIR/frontend"

echo "项目目录: $PROJECT_DIR"

# 检查Python是否安装
check_python() {
    if command -v python3 &> /dev/null; then
        PYTHON_CMD="python3"
    elif command -v python &> /dev/null; then
        PYTHON_CMD="python"
    else
        echo "错误: 未找到Python，请先安装Python 3.8+"
        exit 1
    fi
    
    PYTHON_VERSION=$($PYTHON_CMD --version 2>&1 | awk '{print $2}')
    echo "Python 版本: $PYTHON_VERSION"
}

# 检查Node.js是否安装
check_node() {
    if command -v node &> /dev/null; then
        NODE_VERSION=$(node --version)
        echo "Node.js 版本: $NODE_VERSION"
    else
        echo "错误: 未找到Node.js，请先安装Node.js 16+"
        exit 1
    fi
}

# 检查Docker MySQL是否运行
check_docker_mysql() {
    echo ""
    echo "检查 Docker MySQL 容器..."
    
    # 检查Docker是否安装
    if ! command -v docker &> /dev/null; then
        echo "警告: 未安装Docker，需要手动确保 MySQL 服务运行"
        echo "请确保 MySQL 服务在 localhost:3306 上运行"
        echo "数据库: campus_job"
        echo "用户名: root"
        echo "密码: ld123456"
        return
    fi
    
    # 检查是否有运行中的MySQL容器
    MYSQL_CONTAINER=$(docker ps --filter "name=mysql" --format "{{.Names}}" 2>/dev/null)
    
    if [ -n "$MYSQL_CONTAINER" ]; then
        echo "发现运行中的 MySQL 容器: $MYSQL_CONTAINER"
    else
        # 检查是否有停止的MySQL容器
        MYSQL_STOPPED=$(docker ps -a --filter "name=mysql" --filter "status=exited" --format "{{.Names}}" 2>/dev/null)
        
        if [ -n "$MYSQL_STOPPED" ]; then
            echo "发现已停止的 MySQL 容器: $MYSQL_STOPPED，正在启动..."
            docker start $MYSQL_STOPPED
            sleep 3
        else
            echo "未找到 MySQL 容器，准备创建新的 MySQL 容器..."
            echo "请确保 Docker 已启动，并运行以下命令启动 MySQL:"
            echo ""
            echo "  docker run -d --name mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=ld123456 -e MYSQL_DATABASE=campus_job mysql:8.0"
            echo ""
            echo "或者手动创建数据库:"
            echo "  CREATE DATABASE IF NOT EXISTS campus_job DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
        fi
    fi
}

# 安装后端依赖
install_backend_deps() {
    echo ""
    echo "安装后端依赖..."
    
    cd "$BACKEND_DIR"
    
    if [ -d "venv" ]; then
        echo "检测到虚拟环境，使用现有环境..."
        source venv/bin/activate
    else
        echo "创建虚拟环境..."
        $PYTHON_CMD -m venv venv
        source venv/bin/activate
    fi
    
    pip install --upgrade pip
    pip install -r requirements.txt
    
    echo "后端依赖安装完成"
}

# 安装前端依赖
install_frontend_deps() {
    echo ""
    echo "安装前端依赖..."
    
    cd "$FRONTEND_DIR"
    
    if [ -d "node_modules" ]; then
        echo "检测到 node_modules，跳过安装（如需重新安装请删除 node_modules 目录）"
    else
        npm install
    fi
    
    echo "前端依赖安装完成"
}

# 初始化数据库
init_database() {
    echo ""
    echo "初始化数据库..."
    
    cd "$BACKEND_DIR"
    source venv/bin/activate
    
    $PYTHON_CMD -c "
from app import create_app
from models import db

app = create_app()

with app.app_context():
    db.create_all()
    print('数据库表创建完成')
"
    
    if [ $? -eq 0 ]; then
        echo "数据库初始化完成"
    else
        echo "数据库初始化失败，请检查 MySQL 连接配置"
    fi
}

# 启动后端服务
start_backend() {
    echo ""
    echo "启动后端服务..."
    
    cd "$BACKEND_DIR"
    source venv/bin/activate
    
    echo "后端服务将在 http://localhost:5000 运行"
    echo "按 Ctrl+C 停止服务"
    echo ""
    
    $PYTHON_CMD app.py
}

# 启动前端服务
start_frontend() {
    echo ""
    echo "启动前端服务..."
    
    cd "$FRONTEND_DIR"
    
    echo "前端服务将在 http://localhost:5173 运行"
    echo "按 Ctrl+C 停止服务"
    echo ""
    
    npm run dev
}

# 主菜单
show_menu() {
    echo ""
    echo "请选择操作:"
    echo "1. 安装所有依赖（后端 + 前端）"
    echo "2. 仅安装后端依赖"
    echo "3. 仅安装前端依赖"
    echo "4. 初始化数据库"
    echo "5. 启动后端服务"
    echo "6. 启动前端服务"
    echo "7. 完整启动（安装依赖 + 初始化 + 启动后端）"
    echo "8. 退出"
    echo ""
    read -p "请输入选项 [1-8]: " choice
    
    case $choice in
        1)
            install_backend_deps
            install_frontend_deps
            show_menu
            ;;
        2)
            install_backend_deps
            show_menu
            ;;
        3)
            install_frontend_deps
            show_menu
            ;;
        4)
            init_database
            show_menu
            ;;
        5)
            start_backend
            ;;
        6)
            start_frontend
            ;;
        7)
            install_backend_deps
            install_frontend_deps
            init_database
            start_backend
            ;;
        8)
            echo "再见！"
            exit 0
            ;;
        *)
            echo "无效选项，请重新选择"
            show_menu
            ;;
    esac
}

# 主流程
main() {
    check_python
    check_node
    check_docker_mysql
    
    echo ""
    echo "=================================="
    echo "系统检查完成"
    echo "=================================="
    
    show_menu
}

# 如果直接运行脚本，则执行主流程
if [[ "${BASH_SOURCE[0]}" == "${0}" ]]; then
    main
fi
