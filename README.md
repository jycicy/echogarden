# EchoGarden

AI 互动式个人博客系统

## 项目结构

```
echogarden/
├── backend/                  # Spring Boot 后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/echogarden/
│   │   │   │   ├── config/         # 配置类
│   │   │   │   ├── controller/     # 控制器
│   │   │   │   ├── service/        # 业务逻辑
│   │   │   │   ├── entity/         # 实体类
│   │   │   │   ├── mapper/         # MyBatis-Plus Mapper
│   │   │   │   └── util/           # 工具类
│   │   │   └── resources/
│   │   │       ├── application.yml # 配置文件
│   │   │       └── schema.sql      # 数据库初始化脚本
│   │   └── test/
│   └── pom.xml
│
├── frontend/                 # Nuxt 3 前端
│   ├── pages/                # 页面
│   │   ├── index.vue         # 首页
│   │   ├── article/[slug].vue # 文章详情
│   │   └── chat.vue          # AI 导师
│   ├── layouts/              # 布局
│   ├── components/           # 组件
│   ├── composables/          # 组合式函数
│   ├── assets/css/           # 样式
│   ├── nuxt.config.ts
│   └── package.json
│
└── PLAN.md                   # 项目规划文档
```

## 快速开始

### 前置要求

- Java 17+
- Node.js 18+
- PostgreSQL 14+ (with pgvector extension)

### 数据库初始化

```bash
# 创建数据库
createdb echogarden

# 启用 pgvector 扩展
psql -d echogarden -c "CREATE EXTENSION IF NOT EXISTS vector;"

# 执行初始化脚本
psql -d echogarden -f backend/src/main/resources/schema.sql
```

### 后端启动

```bash
cd backend

# 设置环境变量
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export DEEPSEEK_API_KEY=your_api_key
export NOTION_API_TOKEN=your_notion_token
export NOTION_DATABASE_ID=your_database_id
export ADMIN_USERNAME=admin
export ADMIN_PASSWORD='<at-least-12-characters>'
export JWT_SECRET='<at-least-32-random-characters>'

# 启动
./mvnw spring-boot:run
```

`JWT_SECRET` 必填且至少 32 个字符；首次启动创建管理员时 `ADMIN_PASSWORD` 必填且至少 12 个字符。已有管理员的数据库重启时可不再提供 `ADMIN_PASSWORD`，但不要把真实密钥提交到仓库。

后端将在 http://localhost:8080 启动

### 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端将在 http://localhost:3000 启动

## API 文档

### 博客展示 API

- `GET /api/articles` - 文章列表（支持分页和标签筛选）
- `GET /api/articles/{slug}` - 文章详情
- `GET /api/tags` - 所有标签

### AI 交互 API

- `POST /api/ai/chat` - 全站 AI 导师（SSE）
- `POST /api/ai/article-chat` - 文章精读助手（SSE）

### 健康检查

- `GET /api/health` - 服务状态

## 技术栈

- **后端**: Java 17, Spring Boot 3.3, Spring AI
- **前端**: Vue 3, Nuxt 3, Tailwind CSS
- **数据库**: PostgreSQL + pgvector
- **AI**: DeepSeek API

## 部署

详见 [PLAN.md](./PLAN.md) 中的部署章节。
