#!/bin/bash

echo "======================================"
echo "在线贺卡制作分享系统 - 开发模式启动"
echo "======================================"
echo ""

BASE_DIR=$(pwd)

echo "检查 Python 环境..."
if ! command -v python3 &> /dev/null; then
    echo "❌ Python3 未安装，请先安装 Python3"
    exit 1
fi

if ! command -v pip3 &> /dev/null; then
    echo "❌ pip3 未安装，请先安装 pip3"
    exit 1
fi

echo "✅ Python 环境检查完成"
echo ""

echo "检查 Node.js 环境..."
if ! command -v node &> /dev/null; then
    echo "❌ Node.js 未安装，请先安装 Node.js (建议 v18+)"
    exit 1
fi

if ! command -v npm &> /dev/null; then
    echo "❌ npm 未安装，请先安装 npm"
    exit 1
fi

echo "✅ Node.js 环境检查完成"
echo ""

echo "创建必要的目录..."
mkdir -p uploads
mkdir -p backend/uploads
echo "✅ 目录创建完成"
echo ""

echo "======================================"
echo "安装后端依赖..."
echo "======================================"
cd "$BASE_DIR/backend"
pip3 install -r requirements.txt

if [ $? -ne 0 ]; then
    echo "❌ 后端依赖安装失败"
    exit 1
fi
echo "✅ 后端依赖安装完成"
echo ""

echo "======================================"
echo "初始化数据库..."
echo "======================================"
python3 init_db.py

if [ $? -ne 0 ]; then
    echo "❌ 数据库初始化失败"
    exit 1
fi
echo "✅ 数据库初始化完成"
echo ""

echo "======================================"
echo "安装前端依赖..."
echo "======================================"
cd "$BASE_DIR/frontend"
npm install

if [ $? -ne 0 ]; then
    echo "❌ 前端依赖安装失败"
    exit 1
fi
echo "✅ 前端依赖安装完成"
echo ""

echo "======================================"
echo "🚀 启动服务..."
echo "======================================"
echo ""
echo "📌 服务将在以下地址运行："
echo "   - 后端 API: http://localhost:8000"
echo "   - 前端页面: http://localhost:3000"
echo "   - API 文档: http://localhost:8000/docs"
echo ""
echo "👤 默认账户："
echo "   - 管理员: admin / admin123"
echo "   - 测试用户: test / test123"
echo ""
echo "⏳ 启动中..."
echo ""

cd "$BASE_DIR/backend"
python3 -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload &
BACKEND_PID=$!

sleep 3

cd "$BASE_DIR/frontend"
npm run dev &
FRONTEND_PID=$!

echo "✅ 服务已启动！"
echo ""
echo "📌 按 Ctrl+C 停止所有服务"
echo ""

trap "echo ''; echo '🛑 正在停止服务...'; kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; echo '✅ 服务已停止'; exit 0" INT

wait
