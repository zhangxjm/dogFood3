@echo off
echo ==========================================
echo   个人记账理财管理平台 - 一键启动脚本
echo ==========================================

set PROJECT_DIR=%~dp0
set BACKEND_DIR=%PROJECT_DIR%backend
set FRONTEND_DIR=%PROJECT_DIR%frontend

echo.
echo 📁 项目目录: %PROJECT_DIR%
echo.

echo 🔍 检查环境...
python --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Python 未安装，请先安装 Python 3.10+
    pause
    exit /b 1
)
echo ✅ Python 已安装

node --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Node.js 未安装，请先安装 Node.js 18+
    pause
    exit /b 1
)
echo ✅ Node.js 已安装

echo.
echo 📦 安装后端依赖...
cd %BACKEND_DIR%
if not exist "venv" (
    echo 🔧 创建虚拟环境...
    python -m venv venv
)
call venv\Scripts\activate.bat
pip install --upgrade pip
pip install -r requirements.txt -i https://pypi.tuna.tsinghua.edu.cn/simple
echo ✅ 后端依赖安装完成

echo.
echo 📦 安装前端依赖...
cd %FRONTEND_DIR%
if not exist "node_modules" (
    npm install --registry=https://registry.npmmirror.com
)
echo ✅ 前端依赖安装完成

echo.
echo 🗄️  初始化数据库...
cd %BACKEND_DIR%
call venv\Scripts\activate.bat
python -c "from app import create_app, db; app = create_app(); ctx = app.app_context(); ctx.push(); db.create_all(); print('数据库表创建成功')"
echo ✅ 数据库初始化完成

echo.
echo ==========================================
echo   🚀 启动服务
echo ==========================================
echo.
echo 📌 后端服务将在: http://localhost:5000
echo 📌 前端服务将在: http://localhost:3000
echo.
echo 📝 使用说明:
echo   1. 打开浏览器访问: http://localhost:3000
echo   2. 点击「注册」创建新账户
echo   3. 登录后即可开始记账
echo.

start "后端服务" cmd /k "cd %BACKEND_DIR% && call venv\Scripts\activate.bat && python run.py"
start "前端服务" cmd /k "cd %FRONTEND_DIR% && npm run dev"

echo.
echo 🎉 初始化完成！请在浏览器中访问 http://localhost:3000
echo.
pause
