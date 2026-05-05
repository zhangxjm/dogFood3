#!/bin/bash

echo "🚀 正在启动户外露营场地预订平台..."

PROJECT_DIR=$(pwd)

echo "📦 检查Docker环境..."
if ! command -v docker &> /dev/null; then
    echo "❌ 请先安装 Docker"
    exit 1
fi

# if ! command -v dockercompose &> /dev/null; then
#     echo "❌ 请先安装 Docker Compose"
#     exit 1
# fi

echo "🐳 启动PostgreSQL数据库..."
docker compose up -d postgres

echo "⏳ 等待数据库初始化完成..."
sleep 5

for i in {1..30}; do
    if docker exec camping_db pg_isready -U admin -d camping_db -q 2>/dev/null; then
        echo "✅ 数据库已就绪"
        break
    fi
    sleep 1
    if [ $i -eq 30 ]; then
        echo "❌ 数据库启动超时"
        exit 1
    fi
done

echo "📦 检查Python环境..."
if ! command -v python3 &> /dev/null; then
    echo "❌ 请先安装 Python 3.8+"
    exit 1
fi

if ! command -v pip3 &> /dev/null; then
    echo "❌ 请先安装 pip3"
    exit 1
fi

echo "🐍 安装后端依赖..."
cd "$PROJECT_DIR/backend"
if [ ! -d "venv" ]; then
    python3 -m venv venv
fi
source venv/bin/activate
pip install -r requirements.txt

echo "📁 创建上传目录..."
mkdir -p uploads

echo "🌐 检查Node.js环境..."
if ! command -v node &> /dev/null; then
    echo "❌ 请先安装 Node.js 18+"
    exit 1
fi

if ! command -v npm &> /dev/null; then
    echo "❌ 请先安装 npm"
    exit 1
fi

echo "📦 安装前端依赖..."
cd "$PROJECT_DIR/frontend"
npm install

echo "🎉 项目启动完成！"
echo ""
echo "📋 启动步骤："
echo "1. 启动后端 (端口 5000):"
echo "   cd $PROJECT_DIR/backend"
echo "   source venv/bin/activate"
echo "   python app.py"
echo ""
echo "2. 启动前端 (端口 3000):"
echo "   cd $PROJECT_DIR/frontend"
echo "   npm run dev"
echo ""
echo "🔐 默认管理员账号:"
echo "   用户名: admin"
echo "   密码: admin123"
echo ""
echo "🌐 访问地址:"
echo "   前端: http://localhost:3000"
echo "   后端API: http://localhost:5000"
echo ""
