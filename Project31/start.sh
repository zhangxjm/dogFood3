#!/bin/bash

echo "=============================================="
echo "  书法艺术培训机构管理系统启动脚本"
echo "=============================================="
echo ""

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    exit 1
fi

# 检查Docker Compose是否安装
if ! command -v docker-compose &> /dev/null && ! command -v docker compose &> /dev/null; then
    echo "❌ Docker Compose 未安装，请先安装 Docker Compose"
    exit 1
fi

# 确定docker-compose命令
DOCKER_COMPOSE_CMD=""
if command -v docker-compose &> /dev/null; then
    DOCKER_COMPOSE_CMD="docker-compose"
elif command -v docker compose &> /dev/null; then
    DOCKER_COMPOSE_CMD="docker compose"
fi

echo "📦 检查必要的Docker镜像..."
$DOCKER_COMPOSE_CMD pull --quiet

echo ""
echo "🚀 开始启动服务..."
$DOCKER_COMPOSE_CMD up -d --build

echo ""
echo "⏳ 等待服务启动完成..."
sleep 10

echo ""
echo "✅ 服务启动状态："
$DOCKER_COMPOSE_CMD ps

echo ""
echo "=============================================="
echo "🎉 系统启动完成！"
echo "=============================================="
echo ""
echo "📌 访问地址："
echo "   - 前端页面: http://localhost"
echo "   - 后端API: http://localhost:8080/api"
echo "   - Druid监控: http://localhost:8080/api/druid"
echo ""
echo "🔐 默认账号："
echo "   - 用户名: admin"
echo "   - 密码: 123456"
echo ""
echo "📝 其他命令："
echo "   - 查看日志: ./logs.sh"
echo "   - 停止服务: ./stop.sh"
echo "   - 重启服务: ./restart.sh"
echo ""