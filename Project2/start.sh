#!/bin/bash

echo "=========================================="
echo "  零食电商小店 - 启动脚本"
echo "=========================================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo ""
echo "[1/5] 检查 Docker 是否已安装..."
if ! command -v docker &> /dev/null; then
    echo "❌ 错误: Docker 未安装，请先安装 Docker 和 Docker Compose"
    echo "   安装指南: https://docs.docker.com/get-docker/"
    exit 1
fi

echo "✅ Docker 已安装"

echo ""
echo "[2/5] 检查 Docker 是否已运行..."
if ! docker info &> /dev/null; then
    echo "❌ 错误: Docker 未运行，请启动 Docker"
    exit 1
fi

echo "✅ Docker 正在运行"

echo ""
echo "[3/5] 启动 MySQL 容器 (如果尚未运行)..."

MYSQL_CONTAINER=$(docker ps -a --filter "name=snack_shop_mysql" --format "{{.Names}}")

if [ -z "$MYSQL_CONTAINER" ]; then
    echo "创建并启动 MySQL 容器..."
    docker run -d \
        --name snack_shop_mysql \
        -e MYSQL_ROOT_PASSWORD=ld123456 \
        -e MYSQL_DATABASE=snack_shop \
        -e MYSQL_CHARACTER_SET_SERVER=utf8mb4 \
        -e MYSQL_COLLATION_SERVER=utf8mb4_unicode_ci \
        -p 3306:3306 \
        --restart always \
        mysql:8.0
    
    echo "等待 MySQL 初始化完成 (约 30 秒)..."
    sleep 30
elif [ -z "$(docker ps --filter "name=snack_shop_mysql" --format "{{.Names}}")" ]; then
    echo "启动已存在的 MySQL 容器..."
    docker start snack_shop_mysql
    echo "等待 MySQL 就绪..."
    sleep 10
else
    echo "✅ MySQL 容器已在运行"
fi

echo ""
echo "[4/5] 等待 MySQL 完全就绪..."
for i in {1..30}; do
    if docker exec snack_shop_mysql mysql -uroot -p'ld123456' -e "SELECT 1" &> /dev/null; then
        echo "✅ MySQL 已就绪"
        break
    fi
    if [ $i -eq 30 ]; then
        echo "❌ 错误: MySQL 无法在预期时间内就绪"
        exit 1
    fi
    sleep 2
    echo "  等待中... ($i/30)"
done

echo ""
echo "[5/5] 安装后端依赖并启动后端服务..."
cd "$SCRIPT_DIR/backend"

if [ ! -d "venv" ]; then
    echo "创建 Python 虚拟环境..."
    python3 -m venv venv
fi

echo "激活虚拟环境..."
source venv/bin/activate

echo "安装 Python 依赖..."
pip install -r requirements.txt -q

echo ""
echo "=========================================="
echo "  启动服务..."
echo "=========================================="
echo ""
echo "📌 后端服务将在: http://localhost:8000"
echo "📌 API 文档: http://localhost:8000/docs"
echo "📌 前端服务需要单独启动，详见说明"
echo ""
echo "🔑 默认管理员账号: admin / admin123"
echo ""
echo "按 Ctrl+C 停止服务"
echo "=========================================="
echo ""

cd "$SCRIPT_DIR/backend"
source venv/bin/activate
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
