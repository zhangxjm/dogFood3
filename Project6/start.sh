#!/bin/bash

echo "=============================================="
echo "    在线错题本学习平台 - 启动脚本"
echo "    技术栈: Django + DRF + SQLite + Vue3 + Element Plus"
echo "=============================================="
echo ""

# 检查 Python 和 Node.js 是否安装
check_dependencies() {
    echo "检查依赖环境..."
    
    # 检查 Python
    if ! command -v python3 &> /dev/null; then
        echo "❌ 错误: 未找到 python3，请先安装 Python 3.8+"
        exit 1
    fi
    echo "✅ Python3: $(python3 --version)"
    
    # 检查 Node.js
    if ! command -v node &> /dev/null; then
        echo "❌ 错误: 未找到 node，请先安装 Node.js 16+"
        exit 1
    fi
    echo "✅ Node.js: $(node --version)"
    echo "✅ npm: $(npm --version)"
    echo ""
}

# 安装后端依赖
setup_backend() {
    echo "=============================================="
    echo "步骤 1/4: 配置后端环境"
    echo "=============================================="
    
    cd backend
    
    # 创建虚拟环境
    if [ ! -d "venv" ]; then
        echo "创建 Python 虚拟环境..."
        python3 -m venv venv
    fi
    
    # 激活虚拟环境
    source venv/bin/activate
    
    # 安装依赖
    echo "安装 Python 依赖..."
    pip install -r requirements.txt -q
    
    # 数据库迁移
    echo "执行数据库迁移..."
    python manage.py makemigrations
    python manage.py migrate
    
    # 创建默认管理员账户
    echo ""
    echo "创建默认管理员账户 (admin/admin123)..."
    python manage.py shell << EOF
from apps.users.models import User
if not User.objects.filter(username='admin').exists():
    User.objects.create_superuser('admin', 'admin@example.com', 'admin123')
    print('✅ 管理员账户创建成功: admin / admin123')
else:
    print('✅ 管理员账户已存在')
EOF
    
    cd ..
    echo ""
}

# 安装前端依赖
setup_frontend() {
    echo "=============================================="
    echo "步骤 2/4: 配置前端环境"
    echo "=============================================="
    
    cd frontend
    
    echo "安装 npm 依赖 (这可能需要几分钟)..."
    npm install
    
    cd ..
    echo ""
}

# 启动服务
start_services() {
    echo "=============================================="
    echo "步骤 3/4: 启动服务"
    echo "=============================================="
    
    # 启动后端
    echo "启动 Django 后端服务 (端口: 8000)..."
    cd backend
    source venv/bin/activate
    python manage.py runserver 0.0.0.0:8000 &
    BACKEND_PID=$!
    cd ..
    
    # 等待后端启动
    sleep 3
    
    # 启动前端
    echo "启动 Vue3 前端服务 (端口: 3000)..."
    cd frontend
    npm run dev &
    FRONTEND_PID=$!
    cd ..
    
    echo ""
    echo "=============================================="
    echo "步骤 4/4: 服务启动完成！"
    echo "=============================================="
    echo ""
    echo "🌐 访问地址:"
    echo "   前端地址: http://localhost:3000"
    echo "   后端地址: http://localhost:8000"
    echo "   API 文档: http://localhost:8000/api/"
    echo "   管理后台: http://localhost:8000/admin/"
    echo ""
    echo "👤 默认账户:"
    echo "   管理员: admin / admin123"
    echo ""
    echo "📋 功能列表:"
    echo "   ✅ 用户注册/登录 (JWT认证)"
    echo "   ✅ 按学科/知识点收录错题"
    echo "   ✅ 手动录入错题"
    echo "   ✅ 错题分类、标签管理"
    echo "   ✅ 错题收藏"
    echo "   ✅ 错题重做、隐藏答案、反复练习"
    echo "   ✅ 学习进度统计"
    echo "   ✅ 错题薄弱知识点分析"
    echo "   ✅ 学生个人中心"
    echo "   ✅ 错题批量操作"
    echo ""
    echo "⏹️  停止服务: 按 Ctrl+C 或执行 stop.sh"
    echo ""
    echo "进程信息:"
    echo "   后端 PID: $BACKEND_PID"
    echo "   前端 PID: $FRONTEND_PID"
    echo ""
    
    # 保存 PID 到文件
    echo "$BACKEND_PID" > .backend.pid
    echo "$FRONTEND_PID" > .frontend.pid
    
    # 等待用户中断
    trap "echo '正在停止服务...'; kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; rm -f .backend.pid .frontend.pid; echo '服务已停止。'; exit 0" INT
    
    while true; do
        sleep 1
    done
}

# 主流程
check_dependencies
setup_backend
setup_frontend
start_services
