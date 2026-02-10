# Docker Compose 部署说明

本项目提供了三种 Docker Compose 配置方式，根据您的需求选择合适的配置。

## 配置文件说明

### 1. docker-compose.yaml（完整配置）
包含所有服务的完整配置：
- PostgreSQL 数据库
- Redis 缓存
- Nacos 服务发现
- MySQL（用于 Nacos）
- Seata 分布式事务
- 应用服务

### 2. docker-compose.simple.yml（简化配置）
只包含核心服务：
- PostgreSQL 数据库
- Redis 缓存
- 应用服务

### 3. docker-compose.external.yml（外部容器配置）
使用 Docker 中已存在的外部容器：
- 使用外部 PostgreSQL 容器（withpostgres-n8n-1）
- 使用外部 Redis 容器（wegent-redis）
- 只启动应用服务

## 使用方式

### 方式一：使用外部容器（推荐）

如果您已经运行了 PostgreSQL 和 Redis 容器，使用此方式：

```bash
# 停止之前的容器
docker compose down

# 使用外部容器配置启动
docker compose -f docker-compose.yaml up -d --build app-external

# 查看日志
docker compose logs -f app-external
```

**注意**：此配置使用以下外部容器：
- PostgreSQL: `withpostgres-n8n-1` (端口 5678)
- Redis: `wegent-redis` (端口 6379)

### 方式二：使用简化配置

如果您只想启动核心服务，使用此方式：

```bash
# 停止之前的容器
docker compose down

# 使用简化配置启动
docker compose -f docker-compose.simple.yml up -d --build

# 查看日志
docker compose -f docker-compose.simple.yml logs -f app
```

### 方式三：使用完整配置

如果您需要所有服务（包括 Nacos 和 Seata），使用此方式：

```bash
# 停止之前的容器
docker compose down

# 使用完整配置启动（standalone profile）
docker compose --profile standalone up -d --build

# 查看日志
docker compose logs -f app
```

## 环境变量配置

创建 `.env` 文件来配置 AI 服务密钥：

```bash
cp .env.example .env
```

编辑 `.env` 文件，填入您的 API 密钥：

```env
# OpenAI 配置
OPENAI_API_KEY=your_openai_api_key_here
OPENAI_BASE_URL=https://api.openai.com/v1

# Ollama 配置
OLLAMA_BASE_URL=http://localhost:11434
OLLAMA_DEFAULT_MODEL=llama3

# HuggingFace 配置
HUGGINGFACE_API_KEY=your_huggingface_api_key_here
```

## 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| 应用服务 | 8080/8081 | Spring Boot 应用 |
| PostgreSQL | 5432 | 数据库 |
| Redis | 6379 | 缓存 |
| Nacos | 8848, 9848 | 服务发现 |
| Seata | 8091, 7091 | 分布式事务 |

## 验证服务

### 检查容器状态

```bash
docker compose ps
```

### 检查数据库连接

```bash
# PostgreSQL
docker exec intelli-task-postgres pg_isready -U admin -d intelli_task

# Redis
docker exec intelli-task-redis redis-cli ping
```

### 测试应用健康状态

```bash
curl http://localhost:8080/actuator/health
```

### 测试认证接口

```bash
# 1. 注册用户
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "email": "test@example.com",
    "nickname": "测试用户",
    "grade": "高一"
  }'

# 2. 登录
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'

# 3. 使用 token 访问受保护接口
curl -X GET http://localhost:8080/api/v1/user_profiles/testuser \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

## 常见问题

### 1. 端口冲突

如果端口被占用，修改 docker-compose 文件中的端口映射：

```yaml
ports:
  - "8081:8080"  # 改为其他端口
```

### 2. 外部容器连接失败

确保外部容器正在运行：

```bash
docker ps | grep -E "withpostgres-n8n-1|wegent-redis"
```

### 3. 网络连接问题

确保应用容器连接到正确的网络：

```bash
docker network ls
docker network inspect withpostgres_default
docker network inspect wegent-network
```

### 4. 数据库初始化

如果使用外部 PostgreSQL 容器，需要手动创建数据库：

```bash
docker exec -it withpostgres-n8n-1 psql -U admin -c "CREATE DATABASE intelli_task;"
```

## 停止服务

```bash
# 停止所有服务
docker compose down

# 停止并删除数据卷
docker compose down -v

# 停止特定服务
docker compose stop app
```

## 查看日志

```bash
# 查看所有服务日志
docker compose logs

# 查看特定服务日志
docker compose logs app

# 实时查看日志
docker compose logs -f app

# 查看最近 100 行日志
docker compose logs --tail=100 app
```

## 重启服务

```bash
# 重启所有服务
docker compose restart

# 重启特定服务
docker compose restart app
```

## 更新服务

```bash
# 重新构建并启动
docker compose up -d --build

# 只重新构建特定服务
docker compose build app
docker compose up -d app
```
