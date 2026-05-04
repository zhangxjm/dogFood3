#!/bin/bash

echo "======================================"
echo "在线贺卡制作分享系统 - Docker 启动"
echo "======================================"
echo ""

echo "检查 Docker 是否安装..."
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose 未安装，请先安装 Docker Compose"
    exit 1
fi

echo "✅ Docker 已安装"
echo ""

echo "创建必要的目录..."
mkdir -p uploads
mkdir -p backend/uploads
echo "✅ 目录创建完成"
echo ""

echo "构建并启动容器..."
docker-compose up --build -d

if [ $? -ne 0 ]; then
    echo "❌ 容器启动失败"
    exit 1
fi

echo ""
echo "等待服务启动..."
sleep 5

echo ""
echo "======================================"
echo "🚀 系统启动成功！"
echo "======================================"
echo ""
echo "📌 访问地址："
echo "   - 前端页面: http://localhost:3000"
echo "   - 后端 API: http://localhost:8000"
echo "   - API 文档: http://localhost:8000/docs"
echo ""
echo "👤 默认账户："
echo "   - 管理员: admin / admin123"
echo "   - 测试用户: test / test123"
echo ""
echo "📋 常用命令："
echo "   - 查看日志: docker-compose logs -f"
echo "   - 停止服务: docker-compose down"
echo "   - 重启服务: docker-compose restart"
echo "======================================"
