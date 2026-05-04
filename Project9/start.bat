@echo off
chcp 65001 >nul
echo =====================================
echo   汽车维修保养管理系统 - 启动脚本
echo =====================================
echo.

REM 检查Docker是否安装
docker --version >nul 2>&1
if errorlevel 1 (
    echo 错误: 请先安装 Docker 和 Docker Compose
    pause
    exit /b 1
)

REM 停止旧容器
echo 正在停止旧容器...
docker-compose down 2>nul

REM 构建并启动
echo.
echo 正在构建并启动服务...
echo 这可能需要几分钟时间，请耐心等待...
echo.

docker-compose up -d --build

REM 等待服务启动
echo.
echo 正在等待服务启动完成...
timeout /t 15 /nobreak >nul

REM 检查容器状态
echo.
echo 服务状态:
docker-compose ps

echo.
echo =====================================
echo   启动完成!
echo =====================================
echo.
echo 访问地址:
echo   前端页面: http://localhost
echo   后端API:  http://localhost:8080
echo   API文档:  http://localhost:8080/doc.html
echo.
echo 数据库信息:
echo   主机: localhost:3306
echo   数据库: carmaint
echo   用户名: root
echo   密码: ld123456
echo.
echo 登录账号:
echo   管理员账号: admin
echo   密码: admin123
echo.
echo 常用命令:
echo   查看日志: docker-compose logs -f
echo   停止服务: docker-compose down
echo   重启服务: docker-compose restart
echo.
pause
