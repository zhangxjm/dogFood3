@echo off
chcp 65001 >nul
cls

echo ==============================================
echo   动漫资讯同人作品发布系统 - 启动脚本
echo ==============================================

where python >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误: 未安装 Python3，请先安装 Python 3.8+
    pause
    exit /b 1
)

where node >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误: 未安装 Node.js，请先安装 Node.js 16+
    pause
    exit /b 1
)

echo.
echo 📋 检查完成，开始安装依赖...
echo.

echo 📦 安装后端依赖...
cd backend
if not exist venv (
    python -m venv venv
)
call venv\Scripts\activate.bat
pip install -r requirements.txt -q
call venv\Scripts\deactivate.bat
cd ..

echo 📦 安装前端依赖...
cd frontend
call npm install
cd ..

echo.
echo ✅ 依赖安装完成！
echo.
echo 🚀 启动服务...
echo.

echo 🖥️  启动后端服务 (端口 8000)...
cd backend
start cmd /k "call venv\Scripts\activate.bat && python main.py"
cd ..

echo 🌐 启动前端服务 (端口 3000)...
cd frontend
start cmd /k "npm run dev"
cd ..

echo.
echo ==============================================
echo   🎉 系统启动成功！
echo ==============================================
echo.
echo 📌 访问地址：
echo   - 前端页面: http://localhost:3000
echo   - 后端API:  http://localhost:8000
echo   - API文档:  http://localhost:8000/docs
echo.
echo 👤 测试账号：
echo   - 管理员: admin / admin123
echo   - 普通用户: testuser / test123
echo.
echo ==============================================
echo.
echo 按任意键退出...
pause >nul
