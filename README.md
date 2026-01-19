# IntelliTask AI 系统

基于 Spring AI Alibaba 框架的 DDD 领域设计分层项目

## 项目架构

### 1. 业务逻辑

该系统构建了一个闭环的“采集-批改-反馈-提升”教育路径：

- **账号与同步**：多账号切换、云端持久化、本地缓存、国际化
- **作业采集**：IM群聊提取、手动录入、任务状态流转
- **AI 批改扫描**：OCR 文字识别、逻辑评估与打分、强弱项分析、知识点掌握度建模
- **自适应学习**：深度学情剖析、按作业切换计划、阶梯式任务
- **数据可视化**：趋势分析、能力图谱、漏洞预警

### 2. 领域驱动设计 (DDD) 分层架构

#### 2.1 领域模型层 (Domain Model)

核心实体：
- `UserProfile`：用户资料聚合根
- `HomeworkTask`：作业任务实体
- `LearningPlan`：学习计划实体
- `AppSettings`：应用设置实体

#### 2.2 领域服务层 (Domain Service)

- `AIService`：AI 智能服务，包括作业内容提取、智能批改扫描、自适应学习路径生成

#### 2.3 应用服务层 (Application Service)

- `UserService`：用户服务，处理用户资料和应用设置
- `HomeworkService`：作业服务，处理作业任务的创建、提交、批改
- `LearningPlanService`：学习计划服务，处理学习计划的生成和管理

#### 2.4 基础设施层 (Infrastructure)

- **仓储层**：基于 Spring Data JPA 的数据持久化
- **控制器层**：RESTful API 接口实现
- **DTO 层**：数据传输对象，用于 API 请求和响应

### 3. 技术栈

- **框架**：Spring Boot 3.2.0
- **AI 框架**：Spring AI 0.8.0
- **微服务**：Spring Cloud Alibaba 2023.0.0.0
- **数据库**：PostgreSQL (支持 JSONB)
- **ORM**：Spring Data JPA
- **AI 模型**：支持 OpenAI、Ollama、HuggingFace

## 项目结构

```
├── src/main/java/com/intellitask/
│   ├── application/          # 应用服务层
│   │   ├── service/         # 服务接口
│   │   └── impl/            # 服务实现
│   ├── domain/              # 领域层
│   │   ├── model/           # 领域模型
│   │   └── service/         # 领域服务
│   └── infrastructure/      # 基础设施层
│       ├── controller/      # 控制器
│       ├── dto/             # 数据传输对象
│       └── repository/      # 仓储接口
├── src/main/resources/
│   └── application.yml      # 配置文件
└── pom.xml                  # Maven 依赖
```

## API 接口

### 1. 数据持久化层 (REST API)

| 功能模块 | 动作 | 接口路径 | 核心参数 | 返回类型 |
|---------|------|---------|---------|---------|
| 用户资料 | Upsert | POST /rest/v1/user_profiles | UserProfileDTO | 201 Created |
| 作业列表 | Get | GET /rest/v1/homework_tasks?user_id=eq.{uid} | user_id | HomeworkTask[] |
| 保存作业 | Upsert | POST /rest/v1/homework_tasks | HomeworkTaskDTO | 201 Created |
| 获取计划 | Get | GET /rest/v1/learning_plans?source_task_id=eq.{tid} | source_task_id | LearningPlan |
| 云端设置 | Get | GET /rest/v1/app_settings?id=eq.{uid} | id | AppSettings |

### 2. AI 智能服务层 (API)

| 功能 | 接口路径 | 核心参数 | 返回类型 |
|------|---------|---------|---------|
| 作业内容提取 | POST /api/ai/extract-homework | message, lang | JSON |
| 智能批改扫描 | POST /api/ai/grade-submission | imageBuffer, prompt, lang | JSON |
| 自适应学习路径生成 | POST /api/ai/generate-plan | weaknesses, lang | JSON |

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- PostgreSQL 13+

### 2. 配置修改

编辑 `src/main/resources/application.yml` 文件，配置数据库连接和 AI 服务：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/intelli_task?useSSL=false&serverTimezone=UTC
    username: postgres
    password: 123456
  
  ai:
    openai:
      api-key: ${OPENAI_API_KEY:}
    ollama:
      base-url: http://localhost:11434
      default-model: llama3
```

### 3. 启动项目

```bash
mvn spring-boot:run
```

## 核心功能

### 1. 作业采集与提取

- 从 IM 群聊消息中智能提取作业信息
- 支持手动录入作业，AI 辅助生成
- 作业状态自动流转：Pending → Submitted → Graded

### 2. AI 智能批改

- 支持 OCR 文字识别
- 逻辑评估与自动打分
- 分析强弱项和知识点掌握度

### 3. 自适应学习计划

- 基于作业批改结果生成个性化学习计划
- 深度学情剖析，提供专家视角建议
- 阶梯式任务设计：基础/进阶/挑战

### 4. 数据可视化

- 学习趋势分析
- 能力雷达图
- 核心知识漏洞预警

## 技术亮点

1. **DDD 领域设计**：清晰的分层架构，领域模型驱动
2. **Spring AI 集成**：支持多 AI 模型提供商
3. **微服务架构**：基于 Spring Cloud Alibaba，支持服务发现和分布式事务
4. **JSONB 支持**：灵活存储 AI 分析结果和复杂数据结构
5. **RESTful API**：遵循 REST 设计规范，易于集成

## 开发指南

### 代码风格

- 遵循 Spring Boot 编码规范
- 使用 Lombok 简化代码
- 采用构造函数注入
- 事务管理使用 `@Transactional` 注解

### 测试

```bash
mvn test
```

### 构建

```bash
mvn clean package -DskipTests
```

## 部署

### Docker 部署

```bash
docker build -t intelli-task-ai .
docker run -p 8080:8080 --env-file .env intelli-task-ai
```

### Kubernetes 部署

参考 `k8s` 目录下的部署配置文件。

## 许可证

Apache License 2.0
