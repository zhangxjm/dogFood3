#!/bin/bash

echo "=============================================="
echo "  动漫资讯同人作品发布系统 - 启动脚本"
echo "=============================================="

# 检查 Python 是否安装
if ! command -v python3 &> /dev/null; then
    echo "❌ 错误: 未安装 Python3，请先安装 Python 3.8+"
    exit 1
fi

# 检查 Node.js 是否安装
if ! command -v node &> /dev/null; then
    echo "❌ 错误: 未安装 Node.js，请先安装 Node.js 16+"
    exit 1
fi

echo "📋 检查完成，开始安装依赖..."

# 安装后端依赖
echo "📦 安装后端依赖..."
cd backend
if [ -d "venv" ]; then
    echo "  虚拟环境已存在，跳过创建"
else
    python3 -m venv venv
fi
source venv/bin/activate
pip install -r requirements.txt -q
deactivate
cd ..

# 安装前端依赖
echo "📦 安装前端依赖..."
cd frontend
npm install 2>/dev/null || yarn install 2>/dev/null
cd ..

echo ""
echo "✅ 依赖安装完成！"
echo ""
echo "🚀 启动服务..."
echo ""

# 启动后端服务（后台运行）
echo "🖥️  启动后端服务 (端口 8000)..."
cd backend
source venv/bin/activate
nohup python main.py > backend.log 2>&1 &
BACKEND_PID=$!
cd ..

# 等待后端启动
sleep 3

# 启动前端服务（后台运行）
echo "🌐 启动前端服务 (端口 3000)..."
cd frontend
nohup npm run dev > frontend.log 2>&1 &
FRONTEND_PID=$!
cd ..

# 等待前端启动
sleep 5

echo ""
echo "=============================================="
echo "  🎉 系统启动成功！"
echo "=============================================="
echo ""
echo "📌 访问地址："
echo "  - 前端页面: http://localhost:3000"
echo "  - 后端API:  http://localhost:8000"
echo "  - API文档:  http://localhost:8000/docs"
echo ""
echo "👤 测试账号："
echo "  - 管理员: admin / admin123"
echo "  - 普通用户: testuser / test123"
echo ""
echo "🔧 进程信息："
echo "  - 后端 PID: $BACKEND_PID"
echo "  - 前端 PID: $FRONTEND_PID"
echo ""
echo "⚠️  停止服务命令："
echo "  kill $BACKEND_PID $FRONTEND_PID"
echo ""
echo "=============================================="
