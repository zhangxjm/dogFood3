#!/bin/bash

echo "=========================================="
echo "  快递驿站管理系统 - 启动脚本"
echo "=========================================="

echo ""
echo "重要提示：如果之前运行过旧版本，请先执行以下命令清理数据："
echo "  docker-compose down -v"
echo "这会删除旧的 MySQL 数据卷，确保使用正确的字符集。"
echo ""

read -p "是否继续启动？(y/n): " confirm
if [ "$confirm" != "y" ] && [ "$confirm" != "Y" ]; then
    echo "已取消启动。"
    exit 0
fi

echo ""
echo "步骤 1: 启动 MySQL 数据库容器 (UTF-8 字符集)..."
docker-compose up -d mysql

echo ""
echo "等待 MySQL 启动完成..."
sleep 20

echo ""
echo "步骤 2: 启动后端服务 (Spring Boot 3)..."
cd express-server
mvn clean spring-boot:run &
BACKEND_PID=$!

echo ""
echo "等待后端服务启动..."
sleep 25

echo ""
echo "步骤 3: 安装前端依赖并启动 (Vue3 + Element Plus)..."
cd ../express-web
if [ ! -d "node_modules" ]; then
    npm install
fi
npm run dev &
FRONTEND_PID=$!

echo ""
echo "=========================================="
echo "  系统启动完成！"
echo "=========================================="
echo ""
echo "访问地址："
echo "  前端页面: http://localhost:3000"
echo "  后端 API: http://localhost:8080"
echo ""
echo "默认账号："
echo "  管理员: admin / admin123"
echo "  员工: staff1 / 123456"
echo ""
echo "字符编码配置："
echo "  数据库: UTF-8 (utf8mb4)"
echo "  后端: UTF-8"
echo "  前端: UTF-8"
echo ""
echo "如果中文显示乱码，请执行："
echo "  1. docker-compose down -v"
echo "  2. 重新运行此脚本"
echo ""
echo "停止命令："
echo "  后端: kill $BACKEND_PID"
echo "  前端: kill $FRONTEND_PID"
echo "  数据库: docker-compose down"
echo ""
