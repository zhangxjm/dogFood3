#!/bin/bash

echo "=========================================="
echo "  Python全栈面试题库刷题平台启动脚本"
echo "=========================================="

echo ""
echo "[1/4] 检查Python环境..."
if ! command -v python3 &> /dev/null; then
    echo "错误: 未找到python3，请先安装Python 3.8+"
    exit 1
fi
echo "✓ Python版本: $(python3 --version)"

echo ""
echo "[2/4] 安装后端依赖..."
cd backend
if [ ! -d "venv" ]; then
    echo "创建虚拟环境..."
    python3 -m venv venv
fi

echo "激活虚拟环境并安装依赖..."
source venv/bin/activate
pip install -q --upgrade pip
pip install -q -r requirements.txt
deactivate
cd ..
echo "✓ 后端依赖安装完成"

echo ""
echo "[3/4] 检查Node.js环境..."
if ! command -v node &> /dev/null; then
    echo "错误: 未找到node，请先安装Node.js 16+"
    exit 1
fi
echo "✓ Node版本: $(node --version)"
echo "✓ npm版本: $(npm --version)"

echo ""
echo "[4/4] 安装前端依赖..."
cd frontend
if [ ! -d "node_modules" ]; then
    npm install
fi
cd ..
echo "✓ 前端依赖安装完成"

echo ""
echo "=========================================="
echo "  安装完成！正在启动服务..."
echo "=========================================="
echo ""
echo "后端服务将运行在: http://localhost:5000"
echo "前端服务将运行在: http://localhost:3000"
echo ""
echo "启动步骤:"
echo "  1. 先启动后端: cd backend && source venv/bin/activate && python -m backend.routes"
echo "  2. 再启动前端: cd frontend && npm run dev"
echo ""
echo "或者使用以下命令分别启动:"
echo ""

cd backend
source venv/bin/activate
echo "启动后端服务..."
python -m backend.routes &
BACKEND_PID=$!
echo "后端PID: $BACKEND_PID"

cd ../frontend
echo "启动前端服务..."
npm run dev &
FRONTEND_PID=$!
echo "前端PID: $FRONTEND_PID"

echo ""
echo "=========================================="
echo "  服务已启动！"
echo "=========================================="
echo ""
echo "请打开浏览器访问: http://localhost:3000"
echo ""
echo "按 Ctrl+C 停止所有服务"
echo ""

trap "echo ''; echo '正在停止服务...'; kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; echo '服务已停止'; exit 0" INT

wait
