#!/bin/bash

echo "========================================"
echo "问卷调研系统启动脚本"
echo "========================================"

cd "$(dirname "$0")"

echo "[1/5] 检查Docker环境..."
if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "错误: Docker Compose未安装，请先安装Docker Compose"
    exit 1
fi

echo "[2/5] 停止现有服务..."
docker-compose down 2>/dev/null

echo "[3/5] 构建并启动服务（后台运行）..."
docker-compose up -d --build

echo "[4/5] 等待服务启动..."
echo "正在等待MySQL初始化完成（这可能需要几分钟）..."

for i in {1..60}; do
    if docker exec survey-mysql mysqladmin ping -h localhost -uroot -pld123456 --silent 2>/dev/null; then
        break
    fi
    echo "等待MySQL... ($i/60)"
    sleep 2
done

echo "[5/5] 检查服务状态..."
sleep 10

echo ""
echo "========================================"
echo "服务启动完成！"
echo "========================================"
echo ""
echo "访问地址:"
echo "  - 前端: http://localhost"
echo "  - 后端API: http://localhost:8080"
echo ""
echo "默认账号:"
echo "  - 管理员: admin / 123456"
echo "  - 测试用户: user1 / 123456"
echo ""
echo "常用命令:"
echo "  - 查看日志: docker-compose logs -f"
echo "  - 停止服务: docker-compose down"
echo "  - 重启服务: docker-compose restart"
echo ""
