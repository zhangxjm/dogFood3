#!/bin/bash

echo "=============================================="
echo "  书法艺术培训机构管理系统重启脚本"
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

echo "🔄 正在重启所有服务..."
echo ""

echo "🛑 停止服务..."
$DOCKER_COMPOSE_CMD down

echo ""
echo "🚀 启动服务..."
$DOCKER_COMPOSE_CMD up -d --build

echo ""
echo "⏳ 等待服务启动完成..."
sleep 10

echo ""
echo "✅ 服务重启完成！"
echo ""
echo "📊 服务状态："
$DOCKER_COMPOSE_CMD ps

echo ""
echo "=============================================="
echo "🎉 系统重启成功！"
echo "=============================================="