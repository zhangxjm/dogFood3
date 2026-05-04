#!/bin/bash

echo "=========================================="
echo "  幼儿园家园共育管理系统 - 启动脚本"
echo "=========================================="

echo ""
echo "正在检查Docker环境..."
if ! command -v docker &> /dev/null; then
    echo "错误: 未检测到Docker，请先安装Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "错误: 未检测到Docker Compose，请先安装Docker Compose"
    exit 1
fi

echo "Docker环境检查完成"
echo ""

echo "正在启动MySQL容器..."
docker-compose up -d mysql

echo "等待MySQL初始化完成..."
sleep 15

echo "正在启动后端服务..."
docker-compose up -d backend

echo "等待后端服务启动..."
sleep 10

echo "正在启动前端服务..."
docker-compose up -d frontend

echo ""
echo "=========================================="
echo "  系统启动完成！"
echo "=========================================="
echo ""
echo "访问地址："
echo "  前端页面: http://localhost:3000"
echo "  后端API:  http://localhost:8080"
echo ""
echo "测试账号："
echo "  管理员: admin / 123456"
echo "  老师:   teacher1 / 123456"
echo "  家长:   parent1 / 123456"
echo ""
echo "其他命令："
echo "  查看日志: docker-compose logs -f"
echo "  停止服务: docker-compose down"
echo "  重启服务: docker-compose restart"
echo ""