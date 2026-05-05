#!/bin/bash

echo "======================================"
echo "  自习室座位预约管理系统启动脚本"
echo "======================================"
echo ""

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
fi

# 检查Docker Compose是否安装
if ! command -v docker-compose &> /dev/null; then
    if ! docker compose version &> /dev/null; then
        echo "错误: Docker Compose未安装，请先安装Docker Compose"
        exit 1
    fi
fi

echo "[1/4] 停止现有服务..."
docker-compose down 2>/dev/null || true

echo ""
echo "[2/4] 清理旧的镜像和卷（可选）..."
read -p "是否清理旧的Docker镜像和数据卷? (y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    docker-compose down --rmi all --volumes --remove-orphans
fi

echo ""
echo "[3/4] 构建并启动服务..."
echo "这可能需要几分钟时间，请耐心等待..."
echo ""

if command -v docker-compose &> /dev/null; then
    docker-compose up -d --build
else
    docker compose up -d --build
fi

echo ""
echo "[4/4] 等待服务启动..."
echo "正在等待MySQL和后端服务启动..."

# 等待后端服务启动
for i in {1..30}; do
    if curl -s http://localhost:8080/api/auth/login -X POST -H "Content-Type: application/json" -d '{}' >/dev/null 2>&1 || [ $? -eq 7 ]; then
        break
    fi
    echo -n "."
    sleep 2
done

echo ""
echo ""
echo "======================================"
echo "  服务启动完成！"
echo "======================================"
echo ""
echo "访问地址："
echo "  前端页面: http://localhost:3000"
echo "  后端API:  http://localhost:8080"
echo "  MySQL:    localhost:3306"
echo ""
echo "默认账号："
echo "  管理员账号: admin / admin123"
echo "  普通用户账号: user1 / user123"
echo "  普通用户账号: user2 / user123"
echo ""
echo "常用命令："
echo "  查看日志: docker-compose logs -f"
echo "  停止服务: docker-compose down"
echo "  重启服务: docker-compose restart"
echo ""
