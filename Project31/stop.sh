#!/bin/bash

echo "=============================================="
echo "  书法艺术培训机构管理系统停止脚本"
echo "=============================================="
echo ""

# 确定docker-compose命令
DOCKER_COMPOSE_CMD=""
if command -v docker-compose &> /dev/null; then
    DOCKER_COMPOSE_CMD="docker-compose"
elif command -v docker compose &> /dev/null; then
    DOCKER_COMPOSE_CMD="docker compose"
else
    echo "❌ Docker Compose 未安装"
    exit 1
fi

echo "🛑 正在停止所有服务..."
$DOCKER_COMPOSE_CMD down

echo ""
echo "✅ 所有服务已停止"
echo ""