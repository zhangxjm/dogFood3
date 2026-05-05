#!/bin/bash

echo "=============================================="
echo "  书法艺术培训机构管理系统 - H2模式启动"
echo "=============================================="
echo ""
echo "📋 说明："
echo "   此模式使用H2内存数据库，无需安装MySQL"
echo "   适用于快速测试和开发"
echo ""

# 检查Maven是否安装
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven 未安装，请先安装 Maven"
    exit 1
fi

echo "🚀 使用H2数据库配置启动后端服务..."
echo ""

mvn spring-boot:run -Dspring.profiles.active=h2