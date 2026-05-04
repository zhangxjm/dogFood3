#!/bin/bash

echo "=============================================="
echo "    在线错题本学习平台 - 停止脚本"
echo "=============================================="
echo ""

# 停止后端服务
if [ -f ".backend.pid" ]; then
    BACKEND_PID=$(cat .backend.pid)
    if kill -0 $BACKEND_PID 2>/dev/null; then
        echo "停止后端服务 (PID: $BACKEND_PID)..."
        kill $BACKEND_PID 2>/dev/null
    fi
    rm -f .backend.pid
else
    # 尝试通过端口查找
    BACKEND_PID=$(lsof -ti:8000 2>/dev/null)
    if [ -n "$BACKEND_PID" ]; then
        echo "停止后端服务 (端口 8000)..."
        kill $BACKEND_PID 2>/dev/null
    fi
fi

# 停止前端服务
if [ -f ".frontend.pid" ]; then
    FRONTEND_PID=$(cat .frontend.pid)
    if kill -0 $FRONTEND_PID 2>/dev/null; then
        echo "停止前端服务 (PID: $FRONTEND_PID)..."
        kill $FRONTEND_PID 2>/dev/null
    fi
    rm -f .frontend.pid
else
    # 尝试通过端口查找
    FRONTEND_PID=$(lsof -ti:3000 2>/dev/null)
    if [ -n "$FRONTEND_PID" ]; then
        echo "停止前端服务 (端口 3000)..."
        kill $FRONTEND_PID 2>/dev/null
    fi
fi

echo ""
echo "✅ 服务已停止"
echo ""
