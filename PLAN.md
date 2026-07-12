# EchoGarden - AI 互动式个人博客系统

## 项目愿景

打破传统个人博客"单向阅读"的死板体验。博主无需开发后台管理系统，直接使用 Notion 作为创作和发布端。前端向访客提供传统的文章列表沉淀，同时通过集成的 RAG Agent（AI 分身）全天候接待访客，提供全站知识检索、长文自动摘要以及划词/局部代码答疑功能。

---

## 技术栈

| 层 | 技术选型 |
|---|---|
| 前端 | Vue 3 + Nuxt 3 + Tailwind CSS |
| 后端 | Java 17 + Spring Boot 3.x + Spring AI |
| 数据库 | PostgreSQL + pgvector |
| 大模型 | DeepSeek-V3 / DeepSeek-R1（配置化可切换） |
| 嵌入模型 | 质谱 / 阿里 text-embedding-v3（配置化） |
| 知识源 | Notion API（headless CMS 模式） |
| 部署 | 2核2G Linux 云服务器，已有域名和 HTTPS |

---

## 前端设计

### 页面结构

```
/                        → 首页（文章列表 + 标签筛选）
/article/:slug           → 文章详情
/chat                    → 全站 AI 导师
```

### 首页 `/`

- HeroSection：顶部欢迎语 / 个人介绍卡片
- TagFilter：标签筛选栏
- ArticleCardList：文章卡片网格（封面、标题、摘要、标签、日期）
- Pagination：分页

### 文章详情 `/article/:slug`

**布局：**
```
┌─────────────────────────────────────────────┐
│  右上角：头像 + 昵称 + 联系(邮件) + 打赏      │
├──────────┬──────────────────────────────────┤
│          │                                  │
│  目录     │   Markdown 正文                  │
│  (30%)   │   (70%)                          │
│  抽屉式   │                                  │
│          │                                  │
├──────────┴──────────────────────────────────┤
│  文章 Meta（标签、发布时间、阅读量）            │
└─────────────────────────────────────────────┘
                              ┌─────────────┐
                              │ 💬 AI 助手   │  ← 右下角悬浮气泡
                              └─────────────┘
```

**交互：**
- 左侧目录：抽屉样式，点击可收起
- AI 精读助手：右下角悬浮气泡，点击展开对话框
- 划词问 AI：选中文字后出现"问 AI"按钮，自动填入问题
- AI 回答：SSE 流式输出（打字机效果）

### AI 导师 `/chat`

- ChatWindow：对话窗口（消息气泡、流式输出）
- MessageBubble：单条消息，AI 回答带"参考文章"链接卡片

### 全局功能

- 亮/暗双色主题切换
- 个人信息写死在前端配置（头像、昵称、邮件、打赏二维码）

---

## 后端设计

### 模块划分

```
src/main/java/com/jycicy/echogarden/
├── config/
│   ├── AiConfig.java             # Spring AI ChatClient 配置
│   ├── WebConfig.java            # CORS、静态资源
│   └── RateLimitConfig.java      # 限流配置
├── controller/
│   ├── ArticleController.java    # 博客展示 API
│   └── AiController.java         # AI 交互 API（SSE）
├── service/
│   ├── ArticleService.java
│   ├── NotionSyncService.java    # Notion 同步核心逻辑
│   ├── AiChatService.java        # 全站导师
│   └── ArticleChatService.java   # 文章精读
├── entity/
│   └── Article.java
├── mapper/
│   └── ArticleMapper.java        # MyBatis-Plus
├── dto/
│   ├── ArticleListResponse.java
│   ├── ArticleDetailResponse.java
│   ├── AiChatRequest.java
│   └── SseEvent.java
├── interceptor/
│   └── RateLimitInterceptor.java # IP 限流
└── util/
    └── NotionBlockParser.java    # Notion Blocks → Markdown
```

### 三大业务流

#### 1. 后台数据自动化同步流（Notion Ingestion Pipeline）

- **触发**：Spring Boot 定时任务（每 10 分钟）或手动触发
- **流程**：
  1. 调用 Notion API，增量查询 `Is_Published == true` 且 `last_edited_time` 有更新的文章
  2. 解析 Notion Blocks → 标准 Markdown
  3. 图片转存：下载 Notion 临时 S3 链接 → 存本地服务器静态目录，替换 Markdown 中的链接
  4. 持久化：文章信息存 `article` 表
  5. 向量化：Spring AI TokenTextSplitter 切片 → VectorStore.add() 存入 pgvector

#### 2. 前台标准博客展示流（Content Delivery API）

- 纯只读 RESTful 接口
- 文章列表：分页 + 标签筛选，返回标题、摘要、Meta
- 文章详情：根据 slug 返回完整 Markdown，阅读量自增

#### 3. 前台 AI Agent 智能交互流（Spring AI RAG）

- **全站 AI 导师**：QuestionAnswerAdvisor 拦截提问 → pgvector 相似度检索 → 组装 Prompt → DeepSeek 生成带"参考文章出处链接"的回答，支持多轮对话
- **文章精读课代表**：接收文章 ID + 可选划词文本，全文作为上下文，实时解答
- **流控**：IP 限流拦截器 + 敏感词过滤

---

## API 接口设计

### 博客展示 API

```
GET  /api/articles?tag={tag}&page={page}&size={size}
GET  /api/articles/{slug}
GET  /api/tags
```

**文章列表响应：**
```json
{
  "records": [
    {
      "id": 1,
      "slug": "spring-ai-guide",
      "title": "Spring AI 入门指南",
      "summary": "本文介绍如何使用 Spring AI 构建 RAG 应用...",
      "coverUrl": "/images/covers/spring-ai.jpg",
      "tags": ["Java", "AI"],
      "viewCount": 128,
      "createdAt": "2026-06-15T10:00:00Z"
    }
  ],
  "total": 42,
  "page": 1,
  "size": 10
}
```

**文章详情响应：**
```json
{
  "id": 1,
  "slug": "spring-ai-guide",
  "title": "Spring AI 入门指南",
  "summary": "...",
  "contentMd": "# 完整的 Markdown 正文...",
  "coverUrl": "/images/covers/spring-ai.jpg",
  "tags": ["Java", "AI"],
  "viewCount": 129,
  "createdAt": "2026-06-15T10:00:00Z",
  "updatedAt": "2026-06-20T08:00:00Z"
}
```

### AI 交互 API

```
POST /api/ai/chat               → 全站 AI 导师（SSE）
POST /api/ai/article-chat       → 文章精读助手（SSE）
```

**全站导师请求：**
```json
{
  "sessionId": "uuid-xxx",
  "message": "Spring AI 和 LangChain 有什么区别？"
}
```

**文章精读请求：**
```json
{
  "sessionId": "uuid-xxx",
  "articleId": 1,
  "message": "这段代码的 @Retryable 注解是什么意思？"
}
```

**SSE 响应流：**
```
data: {"type":"token","content":"Spring"}
data: {"type":"token","content":" AI"}
data: {"type":"token","content":" 是"}
...
data: {"type":"reference","articles":[{"id":1,"slug":"...","title":"..."}]}
data: {"type":"done"}
```

---

## 数据库设计

### 1. article — 文章主表

```sql
CREATE TABLE article (
    id              BIGSERIAL PRIMARY KEY,
    notion_id       VARCHAR(64) NOT NULL UNIQUE,
    title           VARCHAR(500) NOT NULL,
    slug            VARCHAR(200) NOT NULL UNIQUE,
    summary         TEXT,
    content_md      TEXT,
    cover_url       VARCHAR(1000),
    tags            VARCHAR(500)[],
    view_count      INT NOT NULL DEFAULT 0,
    is_published    BOOLEAN NOT NULL DEFAULT TRUE,
    notion_created  TIMESTAMPTZ,
    notion_updated  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_article_published ON article(is_published, notion_updated DESC);
CREATE INDEX idx_article_tags ON article USING GIN(tags);
```

### 2. vector_store — Spring AI pgvector 表

Spring AI `PgVectorStore` 自动创建和管理：

```sql
CREATE TABLE vector_store (
    id          VARCHAR(255) PRIMARY KEY,
    content     TEXT,
    metadata    JSONB,
    embedding   VECTOR(1536)
);

CREATE INDEX ON vector_store USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);
```

`metadata` 存 `article_id`，检索到 chunk 后关联回原文生成出处链接。

### 3. ai_conversation — 对话历史

```sql
CREATE TABLE ai_conversation (
    id              BIGSERIAL PRIMARY KEY,
    session_id      VARCHAR(64) NOT NULL,
    role            VARCHAR(20) NOT NULL,
    content         TEXT NOT NULL,
    article_id      BIGINT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_conv_session ON ai_conversation(session_id, created_at);
```

---

## 限流策略

| 接口 | 限制 |
|---|---|
| 全站导师 `/api/ai/chat` | 10 次/分钟，100 次/天 |
| 文章精读 `/api/ai/article-chat` | 20 次/分钟，200 次/天 |
| 博客展示接口 | 不限流 |

---

## 开发顺序

```
1. 项目脚手架搭建
   → Spring Boot 3.x 项目初始化 + 依赖配置
   → Nuxt 3 项目初始化 + Tailwind CSS
   → 验证：两端项目能启动

2. 数据库 + 基础 CRUD
   → PostgreSQL 建表（article + ai_conversation）
   → Article Entity / Mapper / Service
   → 验证：能手动插入和查询文章

3. Notion 同步模块
   → Notion API 对接 + Block 解析 + 图片转存
   → 定时任务配置
   → 验证：能从 Notion 拉一篇文章入库

4. 向量化 + RAG
   → Spring AI + DeepSeek + pgvector 配置
   → article 表内容切片 → vector_store
   → 验证：能问一个问题，返回带出处的回答

5. 前台博客 API
   → 文章列表 + 详情接口
   → 验证：Postman 能调通

6. AI 交互接口
   → 全站导师 + 文章精读（SSE）
   → IP 限流拦截器
   → 验证：对话功能完整

7. 前端开发
   → 首页（文章列表 + 标签筛选 + 分页）
   → 文章详情（Markdown 渲染 + 抽屉目录 + AI 气泡 + 划词问 AI）
   → AI 导师对话页
   → 亮/暗主题切换
   → 响应式适配

8. 联调 + 部署
   → 前后端联调
   → Docker 打包
   → 服务器部署 + Nginx 反向代理 + HTTPS
```

---

## 待定事项

- [ ] Notion 数据库字段映射（后续确认）
- [ ] 嵌入模型最终选择（质谱 / 阿里）
- [ ] 前端样式风格细节
- [ ] 异常处理和日志策略
