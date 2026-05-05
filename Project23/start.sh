#!/bin/bash

echo "===================================="
echo "  企业员工培训在线考试系统启动脚本"
echo "===================================="
echo ""

# 检查 Docker 是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    exit 1
fi

# 检查 Docker Compose 是否安装
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose 未安装，请先安装 Docker Compose"
    exit 1
fi

echo "📋 检查数据库初始化脚本..."
if [ -f "database/schema.sql" ]; then
    echo "✅ 数据库初始化脚本已就绪"
else
    echo "❌ 数据库初始化脚本不存在"
    exit 1
fi

echo ""
echo "🚀 开始启动服务..."
echo ""

# 停止已存在的容器
echo "⏹️  停止已存在的容器..."
docker-compose down 2>/dev/null

# 构建并启动容器
echo "🔨 构建并启动所有服务..."
docker-compose up -d --build

echo ""
echo "⏳ 等待服务启动完成..."
sleep 10

# 检查容器状态
echo ""
echo "📊 检查容器状态:"
docker-compose ps

echo ""
echo "===================================="
echo "✅ 服务启动完成！"
echo ""
echo "🌐 访问地址:"
echo "   - 前端页面: http://localhost"
echo "   - 后端 API: http://localhost:8080"
echo ""
echo "🔑 默认账号:"
echo "   - 管理员: admin / admin123"
echo "   - 员工: employee / 123456"
echo ""
echo "📋 常用命令:"
echo "   - 查看日志: docker-compose logs -f"
echo "   - 停止服务: docker-compose down"
echo "   - 重启服务: docker-compose restart"
echo "===================================="
