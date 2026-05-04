#!/bin/bash

echo "=========================================="
echo "  零食电商小店 - 前端开发启动脚本"
echo "=========================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/frontend"

echo ""
echo "[1/3] 检查 Node.js 是否已安装..."
if ! command -v node &> /dev/null; then
    echo "❌ 错误: Node.js 未安装，请先安装 Node.js 18+"
    echo "   下载地址: https://nodejs.org/"
    exit 1
fi

echo "✅ Node.js 版本: $(node --version)"

echo ""
echo "[2/3] 安装依赖..."
if [ ! -d "node_modules" ]; then
    npm install
else
    echo "依赖已存在，跳过安装"
fi

echo ""
echo "[3/3] 启动前端开发服务器..."
echo ""
echo "=========================================="
echo "  前端服务信息"
echo "=========================================="
echo "📌 前端地址: http://localhost:3000"
echo "📌 API 代理: /api -> http://localhost:8000"
echo ""
echo "⚠️  请确保后端服务已启动 (运行 ./start.sh)"
echo ""
echo "按 Ctrl+C 停止服务"
echo "=========================================="
echo ""

npm run dev
