#!/bin/bash

echo "========================================"
echo "  校园跑腿代办平台 - 启动脚本"
echo "========================================"
echo ""

echo "检查 Docker 是否安装..."
if ! command -v docker &> /dev/null; then
    echo "❌ 错误: Docker 未安装，请先安装 Docker"
    exit 1
fi

echo "检查 Docker Compose 是否安装..."
if ! command -v docker-compose &> /dev/null; then
    echo "❌ 错误: Docker Compose 未安装，请先安装 Docker Compose"
    exit 1
fi

echo "✅ Docker 环境检查通过"
echo ""

echo "停止并清理旧容器..."
docker-compose down 2>/dev/null
echo ""

echo "构建并启动所有服务..."
echo "这可能需要几分钟时间，请耐心等待..."
echo ""

docker-compose up --build -d

echo ""
echo "等待服务启动完成..."
sleep 10

echo ""
echo "检查服务状态..."
docker-compose ps

echo ""
echo "========================================"
echo "  服务启动完成！"
echo "========================================"
echo ""
echo "访问地址："
echo "  前端界面: http://localhost:5173"
echo "  后端API:  http://localhost:3000"
echo ""
echo "默认账户："
echo "  管理员账号: admin / admin123"
echo "  测试用户1:  student1 / 123456"
echo "  测试用户2:  student2 / 123456"
echo ""
echo "其他命令："
echo "  查看日志: docker-compose logs -f"
echo "  停止服务: docker-compose down"
echo "  重启服务: docker-compose restart"
echo ""
