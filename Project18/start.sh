#!/bin/bash

echo "=========================================="
echo "二手数码产品交易系统 - 启动脚本"
echo "=========================================="

check_command() {
    if ! command -v $1 &> /dev/null; then
        echo "❌ 错误: $1 未安装"
        echo "请先安装 $1 后再运行此脚本"
        exit 1
    fi
}

echo "📋 检查环境依赖..."
check_command docker
check_command docker-compose
echo "✅ Docker 环境已就绪"

echo ""
echo "🐳 启动 Docker 容器..."
cd docker
docker-compose up -d

if [ $? -eq 0 ]; then
    echo "✅ Docker 容器启动成功"
else
    echo "❌ Docker 容器启动失败"
    exit 1
fi

echo ""
echo "⏳ 等待数据库初始化 (约 30 秒)..."
sleep 30

echo ""
echo "📊 检查容器状态..."
docker-compose ps

echo ""
echo "=========================================="
echo "🚀 系统启动完成！"
echo "=========================================="
echo ""
echo "📌 服务地址："
echo "   - 后端 API: http://localhost:5000"
echo "   - MySQL: localhost:3306"
echo "   - Redis: localhost:6379"
echo ""
echo "📌 默认账号："
echo "   - 管理员: admin / admin123"
echo "   - 普通用户: user1 / 123456"
echo ""
echo "📌 UniApp 运行方式："
echo "   1. 使用 HBuilderX 打开 mobile 目录"
echo "   2. 运行到浏览器或模拟器"
echo ""
echo "📌 后台管理系统："
echo "   1. cd admin"
echo "   2. npm install"
echo "   3. npm run dev"
echo "   4. 访问 http://localhost:3000"
echo ""
echo "📌 常用命令："
echo "   - 查看日志: docker-compose logs -f"
echo "   - 停止服务: docker-compose down"
echo "   - 重启服务: docker-compose restart"
echo ""
echo "=========================================="
