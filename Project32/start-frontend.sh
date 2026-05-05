#!/bin/bash

echo "🌐 启动前端服务..."

FRONTEND_DIR=$(dirname "$0")/frontend

cd $FRONTEND_DIR

if [ ! -d "node_modules" ]; then
    echo "📦 安装前端依赖..."
    npm install
fi

echo "🚀 启动 Vue 开发服务器..."
echo "   前端地址: http://127.0.0.1:3000"
echo ""
npm run dev
