# LangChain4j Java Agent Demo

一个面向 Java 后端工程师的 `Spring Boot + LangChain4j` Agent 学习项目，主题是“研发知识助手”。

## 项目亮点

- 基于 `LangChain4j AiServices` 构建，可直观看到 `Prompt + Tools + Memory + RAG` 的组合方式。
- 采用 `Maven 多模块` 结构，分为 `agent-demo-api`、`agent-demo-core`、`agent-demo-common`，便于后续扩展。
- 提供 `REST API + Swagger`，适合演示、学习和写入简历。
- 内置 3 个常见工具能力：需求拆解、接口设计、技术选型。
- 使用本地 `knowledge/` 目录做轻量 RAG，不依赖数据库或外部向量库。
- 测试以离线方式设计，方便先学习架构，再接真实模型。

## 适合谁

- 具备 Java / Spring Boot 基础，想从传统后端开发向 AI Agent 方向转型的开发者。
- 想学习 LangChain4j 如何在企业级代码结构中落地，而不是只看单文件样例的人。

## 技术栈

- Java 17
- Spring Boot 3.5.x
- LangChain4j 1.9.1
- OpenAI-Compatible API
- SpringDoc OpenAPI / Swagger UI
- JUnit 5

## 项目结构

```text
.
├─ agent-demo-api      # 启动类、控制器、Swagger、异常处理
├─ agent-demo-core     # Agent 组装、Tools、Memory、RAG、核心服务
├─ agent-demo-common   # DTO、配置对象、统一响应
├─ docs                # 教学文档、架构说明、简历建议
└─ knowledge           # 本地知识库样例
```

## 快速启动

### 1. 准备环境

- 安装 `JDK 17+`
- 安装 `Maven 3.9+` 或使用项目自带的 `mvnw`
- 准备一个 OpenAI 兼容接口的 `base URL` 与 `API Key`

### 2. 配置环境变量

```powershell
$env:AI_BASE_URL="https://api.openai.com/v1"
$env:AI_API_KEY="your-api-key"
$env:AI_CHAT_MODEL="gpt-4o-mini"
$env:AI_EMBEDDING_MODEL="text-embedding-3-small"
```

### 3. 运行项目

```powershell
./mvnw -pl agent-demo-api -am spring-boot:run
```

启动后访问：

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- 健康检查: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)

## 主要接口

### 1. 聊天接口

```http
POST /api/chat
Content-Type: application/json

{
  "message": "帮我分析一下做一个订单查询接口需要考虑什么",
  "sessionId": "demo-session-001",
  "useRag": true
}
```

### 2. 查看会话历史

```http
GET /api/sessions/demo-session-001/history
```

### 3. 重新加载知识库

```http
POST /api/knowledge/reload
```

### 4. 查看 Agent 能力

```http
GET /api/agent/capabilities
```

## 这个 Demo 学什么

- 如何用 `AiServices` 把 Java 接口变成 Agent 能力入口
- 如何把工具调用封装成 `@Tool` 方法
- 如何为每个 `sessionId` 维护会话记忆
- 如何做一个不依赖数据库的轻量 RAG
- 如何把 Agent 项目组织成更像企业项目的结构

## 后续扩展建议

- 将 `InMemoryEmbeddingStore` 替换为 `PgVector` / `Redis` / `Elasticsearch`
- 新增多 Agent 协作或工作流编排
- 将会话记忆迁移到 Redis
- 增加前端管理台或对话页面
- 增加真实业务工具，例如 Jira、GitLab、数据库查询等

## 文档入口

- [LangChain4j 教学指南](docs/LangChain4j-教学指南.md)
- [项目架构说明](docs/项目架构说明.md)
- [简历描述建议](docs/简历描述建议.md)

## 注意事项

- 本项目要求 `Java 17+`，不兼容 Java 8。
- 若未配置 `AI_API_KEY` 或模型名，应用会在启动时明确报错。
- 当前知识库示例文件位于 `knowledge/` 目录，可自行替换为你的团队规范或个人沉淀。
