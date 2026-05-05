#!/bin/bash

echo "======================================"
echo "  咖啡门店收银系统启动脚本"
echo "======================================"
echo ""

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "❌ 错误: 未检测到Docker，请先安装Docker"
    echo "   安装指南: https://docs.docker.com/get-docker/"
    exit 1
fi

# 检查Docker Compose是否安装
if ! command -v docker-compose &> /dev/null; then
    echo "❌ 错误: 未检测到Docker Compose，请先安装Docker Compose"
    exit 1
fi

# 检查Node.js是否安装
if ! command -v node &> /dev/null; then
    echo "❌ 错误: 未检测到Node.js，请先安装Node.js 18+"
    echo "   安装指南: https://nodejs.org/"
    exit 1
fi

# 检查Maven是否安装
if ! command -v mvn &> /dev/null; then
    echo "❌ 错误: 未检测到Maven，请先安装Maven"
    echo "   安装指南: https://maven.apache.org/download.cgi"
    exit 1
fi

echo "✅ 环境检查通过"
echo ""

# 启动MySQL
echo "🚀 启动MySQL数据库..."
docker-compose up -d mysql

# 等待MySQL启动
echo "⏳ 等待MySQL初始化完成..."
for i in {1..30}; do
    if docker exec coffee_shop_mysql mysql -uroot -pcoffee123 -e "SELECT 1" &> /dev/null; then
        echo "✅ MySQL已就绪"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "❌ MySQL启动超时"
        exit 1
    fi
    echo "   等待中... ($i/30)"
    sleep 2
done

echo ""

# 安装前端依赖并启动
echo "📦 安装前端依赖..."
cd coffee-shop-frontend
npm install

echo "🚀 启动前端服务..."
npm run dev &
FRONTEND_PID=$!

echo "✅ 前端服务已启动: http://localhost:3000"
echo ""

# 返回项目根目录
cd ..

# 编译并启动后端
echo "📦 编译后端项目..."
cd coffee-shop-backend
mvn clean compile -DskipTests

echo "🚀 启动后端服务..."
mvn spring-boot:run &
BACKEND_PID=$!

echo "✅ 后端服务已启动: http://localhost:8080"
echo ""

# 保存PID以便后续停止
echo $FRONTEND_PID > .frontend_pid
echo $BACKEND_PID > .backend_pid

echo "======================================"
echo "  🎉 系统启动完成！"
echo "======================================"
echo ""
echo "访问地址:"
echo "  - 前端页面: http://localhost:3000"
echo "  - 后端API:  http://localhost:8080"
echo ""
echo "停止服务命令:"
echo "  - 手动停止: 按 Ctrl+C 两次"
echo "  - 或执行: ./stop.sh"
echo ""

# 等待用户输入
read -p "按 Enter 键停止所有服务..."

# 停止服务
echo ""
echo "🛑 正在停止服务..."

# 停止后端
if [ -f .backend_pid ]; then
    PID=$(cat .backend_pid)
    kill $PID 2>/dev/null || true
    rm -f .backend_pid
fi

# 停止前端
if [ -f .frontend_pid ]; then
    PID=$(cat .frontend_pid)
    kill $PID 2>/dev/null || true
    rm -f .frontend_pid
fi

# 停止MySQL
echo "🛑 停止MySQL数据库..."
docker-compose down

echo "✅ 所有服务已停止"
echo ""