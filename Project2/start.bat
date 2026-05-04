@echo off
echo ==========================================
echo   零食电商小店 - 启动脚本 (Windows)
echo ==========================================

set SCRIPT_DIR=%~dp0
cd %SCRIPT_DIR%

echo.
echo [1/4] 检查 Docker 是否已安装...
docker --version >nul 2>&1
if errorlevel 1 (
    echo ❌ 错误: Docker 未安装，请先安装 Docker Desktop
    echo    安装指南: https://docs.docker.com/desktop/windows/install/
    pause
    exit /b 1
)
echo ✅ Docker 已安装

echo.
echo [2/4] 检查 Docker 是否已运行...
docker info >nul 2>&1
if errorlevel 1 (
    echo ❌ 错误: Docker Desktop 未运行，请启动 Docker Desktop
    pause
    exit /b 1
)
echo ✅ Docker 正在运行

echo.
echo [3/4] 启动 MySQL 容器...
docker ps -a --filter "name=snack_shop_mysql" --format "{{.Names}}" | findstr /i "snack_shop_mysql" >nul
if errorlevel 1 (
    echo 创建并启动 MySQL 容器...
    docker run -d ^
        --name snack_shop_mysql ^
        -e MYSQL_ROOT_PASSWORD=ld123456 ^
        -e MYSQL_DATABASE=snack_shop ^
        -e MYSQL_CHARACTER_SET_SERVER=utf8mb4 ^
        -e MYSQL_COLLATION_SERVER=utf8mb4_unicode_ci ^
        -p 3306:3306 ^
        --restart always ^
        mysql:8.0
    
    echo 等待 MySQL 初始化完成 (约 30 秒)...
    timeout /t 30 /nobreak >nul
) else (
    docker ps --filter "name=snack_shop_mysql" --format "{{.Names}}" | findstr /i "snack_shop_mysql" >nul
    if errorlevel 1 (
        echo 启动已存在的 MySQL 容器...
        docker start snack_shop_mysql
        echo 等待 MySQL 就绪...
        timeout /t 10 /nobreak >nul
    ) else (
        echo ✅ MySQL 容器已在运行
    )
)

echo.
echo [4/4] 等待 MySQL 完全就绪...
set MYSQL_READY=0
for /l %%i in (1,1,30) do (
    docker exec snack_shop_mysql mysql -uroot -p"ld123456" -e "SELECT 1" >nul 2>&1
    if not errorlevel 1 (
        set MYSQL_READY=1
        echo ✅ MySQL 已就绪
        goto :mysql_ready
    )
    echo   等待中... (%%i/30)
    timeout /t 2 /nobreak >nul
)

if %MYSQL_READY%==0 (
    echo ❌ 错误: MySQL 无法在预期时间内就绪
    pause
    exit /b 1
)

:mysql_ready
echo.
echo ==========================================
echo   安装后端依赖...
echo ==========================================

cd %SCRIPT_DIR%\backend

if not exist "venv" (
    echo 创建 Python 虚拟环境...
    python -m venv venv
)

echo 激活虚拟环境...
call venv\Scripts\activate.bat

echo 安装 Python 依赖...
pip install -r requirements.txt -q

echo.
echo ==========================================
echo   启动服务...
echo ==========================================
echo.
echo 📌 后端服务将在: http://localhost:8000
echo 📌 API 文档: http://localhost:8000/docs
echo 📌 前端服务需要单独启动，详见说明
echo.
echo 🔑 默认管理员账号: admin / admin123
echo.
echo 按 Ctrl+C 停止服务
echo ==========================================
echo.

cd %SCRIPT_DIR%\backend
call venv\Scripts\activate.bat
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload

pause
