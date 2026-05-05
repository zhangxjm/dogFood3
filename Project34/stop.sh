#!/bin/bash

echo "======================================"
echo "  咖啡门店收银系统停止脚本"
echo "======================================"
echo ""

# 停止后端
if [ -f .backend_pid ]; then
    PID=$(cat .backend_pid)
    echo "🛑 停止后端服务 (PID: $PID)..."
    kill $PID 2>/dev/null || true
    rm -f .backend_pid
    echo "✅ 后端服务已停止"
fi

# 停止前端
if [ -f .frontend_pid ]; then
    PID=$(cat .frontend_pid)
    echo "🛑 停止前端服务 (PID: $PID)..."
    kill $PID 2>/dev/null || true
    rm -f .frontend_pid
    echo "✅ 前端服务已停止"
fi

# 停止MySQL
echo "🛑 停止MySQL数据库..."
docker-compose down

echo ""
echo "======================================"
echo "  ✅ 所有服务已停止"
echo "======================================"