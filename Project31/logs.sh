#!/bin/bash

echo "=============================================="
echo "  书法艺术培训机构管理系统日志查看脚本"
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

echo "📋 可选服务："
echo "   1. mysql - 数据库服务"
echo "   2. backend - 后端服务"
echo "   3. frontend - 前端服务"
echo "   4. all - 所有服务"
echo ""

read -p "请选择要查看日志的服务 (默认: backend): " SERVICE

SERVICE=${SERVICE:-"backend"}

if [ "$SERVICE" = "4" ] || [ "$SERVICE" = "all" ]; then
    echo ""
    echo "📜 正在查看所有服务日志..."
    $DOCKER_COMPOSE_CMD logs -f --tail=100
else
    echo ""
    echo "📜 正在查看 $SERVICE 服务日志..."
    $DOCKER_COMPOSE_CMD logs -f --tail=100 $SERVICE
fi