#!/bin/bash

# IntelliTask AI 快速启动脚本

set -e

echo "========================================="
echo "  IntelliTask AI Docker 部署脚本"
echo "========================================="
echo ""

# 检查 Docker 是否运行
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker 未运行，请先启动 Docker"
    exit 1
fi

echo "✅ Docker 运行正常"
echo ""

# 检查外部容器是否存在
echo "🔍 检查外部容器..."
POSTGRES_EXISTS=$(docker ps -a --format '{{.Names}}' | grep -c "^withpostgres-n8n-1$" || true)
REDIS_EXISTS=$(docker ps -a --format '{{.Names}}' | grep -c "^wegent-redis$" || true)

if [ "$POSTGRES_EXISTS" -eq 1 ] && [ "$REDIS_EXISTS" -eq 1 ]; then
    echo "✅ 外部容器存在"
    echo "   - PostgreSQL: withpostgres-n8n-1"
    echo "   - Redis: wegent-redis"
    echo ""
    
    # 检查外部容器是否正在运行
    POSTGRES_RUNNING=$(docker ps --format '{{.Names}}' | grep -c "^withpostgres-n8n-1$" || true)
    REDIS_RUNNING=$(docker ps --format '{{.Names}}' | grep -c "^wegent-redis$" || true)
    
    if [ "$POSTGRES_RUNNING" -eq 1 ] && [ "$REDIS_RUNNING" -eq 1 ]; then
        echo "✅ 外部容器正在运行"
        echo ""
        
        # 询问用户是否使用外部容器
        read -p "是否使用外部容器？(Y/n): " use_external
        use_external=${use_external:-Y}
        
        if [[ $use_external =~ ^[Yy]$ ]]; then
            echo ""
            echo "🚀 使用外部容器启动应用..."
            echo ""
            
            # 停止之前的容器
            echo "🛑 停止之前的容器..."
            docker compose down 2>/dev/null || true
            
            # 使用外部容器配置启动
            echo "🔨 构建并启动应用..."
            docker compose -f docker-compose.yaml up -d --build app-external
            
            echo ""
            echo "✅ 应用已启动！"
            echo ""
            echo "📊 服务信息："
            echo "   - 应用地址: http://localhost:8081"
            echo "   - PostgreSQL: withpostgres-n8n-1 (外部)"
            echo "   - Redis: wegent-redis (外部)"
            echo ""
            echo "📝 查看日志: docker compose logs -f app-external"
            echo "🛑 停止服务: docker compose down"
            echo ""
            exit 0
        fi
    else
        echo "⚠️  外部容器未运行"
        echo "   请先启动外部容器："
        echo "   - docker start withpostgres-n8n-1"
        echo "   - docker start wegent-redis"
        echo ""
    fi
fi

echo "📦 使用简化配置启动..."
echo ""

# 停止之前的容器
echo "🛑 停止之前的容器..."
docker compose down 2>/dev/null || true

# 使用简化配置启动
echo "🔨 构建并启动服务..."
docker compose -f docker-compose.simple.yml up -d --build

echo ""
echo "✅ 服务已启动！"
echo ""
echo "📊 服务信息："
echo "   - 应用地址: http://localhost:8080"
echo "   - PostgreSQL: localhost:5432"
echo "   - Redis: localhost:6379"
echo ""
echo "📝 查看日志: docker compose -f docker-compose.simple.yml logs -f"
echo "🛑 停止服务: docker compose -f docker-compose.simple.yml down"
echo ""
