# LangChain4j 教学指南

## 1. 先理解这个项目在做什么

这个 Demo 不是一个“只会聊天”的程序，而是一个具备以下能力的研发知识助手：

- 根据问题决定是否调用工具
- 记住同一个会话里的上下文
- 检索本地知识库并把片段注入 Prompt
- 对外暴露标准 REST API，方便演示和扩展

它的目标是帮助有 Java 后端经验的开发者，快速建立 LangChain4j 的工程化认知。

## 2. LangChain4j 的四个核心概念

### 2.1 AiServices

在这个项目里，`DeveloperKnowledgeAssistant` 是一个普通 Java 接口，但 LangChain4j 会为它动态生成实现类。

你只需要关注：

- 方法签名
- `@SystemMessage`
- `@UserMessage`
- `@MemoryId`

这非常适合 Java 开发者，因为它保留了强类型接口的体验。

### 2.2 Tool

Tool 是 Agent “可执行能力”的来源。

本项目中有三个工具：

- `RequirementAnalysisTool`
- `ApiDesignTool`
- `TechOptionTool`

每个工具都用 `@Tool` 标记，LangChain4j 会自动把它暴露给模型。模型在适当时候会请求调用工具，调用完成后再继续组织最终回答。

### 2.3 Memory

这里使用的是 `MessageWindowChatMemory`。

核心思想是：

- 每个 `sessionId` 对应一段独立对话
- 只保留最近 N 条消息
- 这样既能保留上下文，又不会让 Prompt 无限增长

本项目通过 `SessionMemoryManager` 管理这些会话窗口。

### 2.4 RAG

RAG 的最小闭环是：

1. 读取本地 Markdown 文档
2. 切分成小片段
3. 为片段生成 embedding
4. 存入 embedding store
5. 用户提问时做相似度检索
6. 把检索到的内容注入 Prompt

在这个项目里，这一套逻辑都在 `KnowledgeBaseService` 和 `CoreAgentConfiguration` 中。

## 3. 代码阅读顺序

推荐按照下面顺序阅读：

1. `agent-demo-api/src/main/java/.../AgentDemoApplication.java`
2. `agent-demo-core/src/main/java/.../config/CoreAgentConfiguration.java`
3. `agent-demo-core/src/main/java/.../assistant/DeveloperKnowledgeAssistant.java`
4. `agent-demo-core/src/main/java/.../tool/*.java`
5. `agent-demo-core/src/main/java/.../memory/SessionMemoryManager.java`
6. `agent-demo-core/src/main/java/.../rag/KnowledgeBaseService.java`
7. `agent-demo-api/src/main/java/.../controller/*.java`

这样可以从“应用入口”一路读到“Agent 组装”和“具体能力”。

## 4. 这个项目是如何组装 Agent 的

`CoreAgentConfiguration` 中做了几件关键事情：

- 创建 `OpenAiChatModel`
- 创建 `OpenAiEmbeddingModel`
- 创建 `InMemoryEmbeddingStore`
- 通过 `EmbeddingStoreContentRetriever` 创建检索器
- 通过 `DefaultRetrievalAugmentor` 组装 RAG
- 通过 `AiServices.builder(...)` 生成两个 Assistant

为什么要两个 Assistant？

- 一个开启 RAG
- 一个关闭 RAG

这样接口层就可以根据 `useRag` 参数切换，而不需要把复杂判断写进控制器。

## 5. 为什么这里没有上数据库

因为首版目标是学习 LangChain4j，而不是先陷入环境复杂度。

当前方案的好处：

- 下载后容易看懂
- 依赖少
- 非常适合作为简历项目的第一版

后续你完全可以把：

- `InMemoryEmbeddingStore` 换成 `PgVector`
- 会话记忆换成 `Redis`
- 本地知识文件换成数据库或对象存储

## 6. 如何自己继续扩展

### 6.1 加一个新工具

步骤：

1. 在 `agent-demo-core/.../tool` 下新增一个类
2. 给方法加 `@Tool`
3. 在 `CoreAgentConfiguration` 中把它注册到 `AiServices.builder(...).tools(...)`

### 6.2 增加新知识源

当前项目从 `knowledge/` 读取 Markdown。

你可以进一步扩展为：

- 读取团队研发规范
- 读取接口文档
- 读取系统设计文档
- 读取面试题或个人技术笔记

### 6.3 增加更像真实业务的能力

可以新增这些 Tool：

- 查询 Jira 任务
- 查询 GitLab 合并请求
- 生成接口模板
- 生成单元测试建议
- 分析异常日志

## 7. 学习时最重要的三个观察点

### 7.1 观察 Tool 是否真的被调用

调用 `/api/chat` 后，返回值里有 `toolCalls` 字段。

这能帮助你确认：

- 模型是否选择了工具
- 调用了哪个工具
- 传了什么参数
- 工具返回了什么内容

### 7.2 观察 RAG 是否生效

返回值里有 `sources` 字段。

如果有数据，说明：

- 检索器找到了相关片段
- 这些片段已经参与了回答

### 7.3 观察 Memory 是否生效

连续使用同一个 `sessionId` 多轮提问，然后查看：

```http
GET /api/sessions/{sessionId}/history
```

你能看到当前记忆窗口里的消息列表。

## 8. 建议你下一步怎么练

建议顺序：

1. 先跑通当前 Demo
2. 手动调几次 `/api/chat`
3. 改 Prompt，观察效果变化
4. 改 Tool 输出结构，观察模型如何利用工具结果
5. 替换知识库文件，体验 RAG
6. 最后再接入数据库、Redis、前端页面

## 9. 如果你准备把它写进简历

重点不要写成“调用了大模型 API”。

应该写成：

- 基于 LangChain4j 构建可扩展的 Java Agent Demo
- 具备工具调用、会话记忆、轻量 RAG 和 REST API 能力
- 按模块化结构解耦模型层、知识库层和接口层
- 支持切换 OpenAI 兼容模型接口与本地知识库

具体写法见 [简历描述建议](简历描述建议.md)。
