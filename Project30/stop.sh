#!/bin/bash

echo "========================================"
echo "  校园跑腿代办平台 - 停止脚本"
echo "========================================"
echo ""

echo "停止所有服务..."
docker-compose down

echo ""
echo "✅ 服务已停止"
echo ""
