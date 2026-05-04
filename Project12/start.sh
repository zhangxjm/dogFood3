#!/bin/bash

echo "=========================================="
echo "  个人记账理财管理平台 - 一键启动脚本"
echo "=========================================="

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_DIR="$PROJECT_DIR/backend"
FRONTEND_DIR="$PROJECT_DIR/frontend"

echo ""
echo "📁 项目目录: $PROJECT_DIR"
echo ""

check_python() {
    if command -v python3 &> /dev/null; then
        echo "✅ Python3 已安装: $(python3 --version)"
        return 0
    elif command -v python &> /dev/null; then
        echo "✅ Python 已安装: $(python --version)"
        return 0
    else
        echo "❌ Python 未安装，请先安装 Python 3.10+"
        return 1
    fi
}

check_node() {
    if command -v node &> /dev/null; then
        echo "✅ Node.js 已安装: $(node --version)"
        return 0
    else
        echo "❌ Node.js 未安装，请先安装 Node.js 18+"
        return 1
    fi
}

install_backend_deps() {
    echo ""
    echo "📦 安装后端依赖..."
    cd "$BACKEND_DIR"
    if [ -d "venv" ]; then
        echo "🔍 检测到已存在的虚拟环境，激活中..."
        source venv/bin/activate
    else
        echo "🔧 创建虚拟环境..."
        python3 -m venv venv || python -m venv venv
        source venv/bin/activate
    fi
    pip install --upgrade pip
    pip install -r requirements.txt -i https://pypi.tuna.tsinghua.edu.cn/simple
    echo "✅ 后端依赖安装完成"
}

install_frontend_deps() {
    echo ""
    echo "📦 安装前端依赖..."
    cd "$FRONTEND_DIR"
    if [ -d "node_modules" ]; then
        echo "🔍 检测到已存在的 node_modules"
    else
        npm install --registry=https://registry.npmmirror.com
    fi
    echo "✅ 前端依赖安装完成"
}

init_database() {
    echo ""
    echo "🗄️  初始化数据库..."
    cd "$BACKEND_DIR"
    source venv/bin/activate
    python -c "
from app import create_app, db
app = create_app()
with app.app_context():
    db.create_all()
    print('数据库表创建成功')
"
    echo "✅ 数据库初始化完成"
}

echo "🔍 检查环境..."
check_python
check_node

install_backend_deps
install_frontend_deps
init_database

echo ""
echo "=========================================="
echo "  🚀 启动服务"
echo "=========================================="
echo ""
echo "📌 后端服务将在: http://localhost:5000"
echo "📌 前端服务将在: http://localhost:3000"
echo ""
echo "📝 使用说明:"
echo "  1. 打开浏览器访问: http://localhost:3000"
echo "  2. 点击「注册」创建新账户"
echo "  3. 登录后即可开始记账"
echo ""
echo "⏳ 正在启动后端服务..."

cd "$BACKEND_DIR"
source venv/bin/activate

if command -v gnome-terminal &> /dev/null; then
    gnome-terminal --tab --title="后端服务" -- bash -c "cd '$BACKEND_DIR' && source venv/bin/activate && python run.py; exec bash"
    gnome-terminal --tab --title="前端服务" -- bash -c "cd '$FRONTEND_DIR' && npm run dev; exec bash"
elif command -v osascript &> /dev/null; then
    osascript <<EOF
tell application "Terminal"
    activate
    do script "cd '$BACKEND_DIR' && source venv/bin/activate && python run.py"
    delay 1
    do script "cd '$FRONTEND_DIR' && npm run dev"
end tell
EOF
else
    echo "⚠️  请手动打开两个终端窗口运行:"
    echo "  终端1: cd $BACKEND_DIR && source venv/bin/activate && python run.py"
    echo "  终端2: cd $FRONTEND_DIR && npm run dev"
fi

echo ""
echo "🎉 初始化完成！请在浏览器中访问 http://localhost:3000"
echo ""
