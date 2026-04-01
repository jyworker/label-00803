# Link - 智能管理平台

## How to Run

### 使用 Docker Compose 一键启动（推荐）

```bash
# 克隆项目
git clone <repository-url>
cd link

# 启动所有服务
docker-compose up --build -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 环境变量配置（可选）

如需使用 AI 功能，请配置 OpenAI API Key：

```bash
# 创建 .env 文件
echo "OPENAI_API_KEY=your-api-key" > .env
echo "OPENAI_BASE_URL=https://api.openai.com" >> .env

# 重新启动
docker-compose up --build -d
```

### 验证镜像跨平台支持

```bash
# 验证基础镜像支持 ARM64 (Apple Silicon)
docker pull --platform linux/arm64 eclipse-temurin:21-jre-jammy
docker pull --platform linux/arm64 maven:3.9-eclipse-temurin-21
docker pull --platform linux/arm64 node:20-alpine
docker pull --platform linux/arm64 nginx:1.25-alpine
docker pull --platform linux/arm64 mysql:8.0
docker pull --platform linux/arm64 redis:7-alpine
```

---

## Services

| 服务 | 端口 | 说明 |
|------|------|------|
| frontend-admin | 8081 | 管理后台前端 |
| gateway | 8080 | API 网关 |
| system | - | 系统服务（用户/角色/菜单） |
| auth | - | 认证服务 |
| ai | - | AI 对话服务 |
| websocket | 9090 | WebSocket 服务 |
| mysql | 3306 | MySQL 数据库 |
| redis | 6379 | Redis 缓存 |

---

## 测试账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | admin123 | 超级管理员 |

---

## 题目内容

帮我使用最新的java技术，写一个带有ai框架的类似若依的那种，可以用来作为基础的项目，springboot mybatisplus ， 可以无痛接入各种登录，还有第三方，netty websocket 也要有，还有用户这些都是好的，然后前端页面设计的要炫酷有未来感一点，项目就叫link ,报名也是link,使用最新的和最流行的框架结构，类似微服务这些，前端也创建到这里，前端使用vue最新的

---

## 项目介绍

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-blue" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2-green" alt="Spring Boot 3.2">
  <img src="https://img.shields.io/badge/Vue-3.4-brightgreen" alt="Vue 3.4">
  <img src="https://img.shields.io/badge/Docker-Ready-blue" alt="Docker Ready">
</p>

Link 是一个现代化的企业级基础框架，集成了 AI 对话、多端登录、实时通信等核心能力，采用微服务架构设计，前端具有赛博朋克风格的炫酷 UI。

### ✨ 核心特性

- 🤖 **AI 框架集成** - Spring AI + OpenAI，支持流式对话
- 🔐 **多端登录** - Sa-Token + JustAuth，支持 GitHub/Gitee/微信等第三方登录
- 📡 **实时通信** - Netty WebSocket，支持消息推送和在线聊天
- 🏗️ **微服务架构** - Spring Cloud Alibaba + Nacos
- 🎨 **炫酷 UI** - Vue 3 + Element Plus，赛博朋克主题
- 🐳 **容器化部署** - Docker Compose 一键启动，支持 ARM64/AMD64

### 🛠️ 技术栈

#### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 21 | LTS 版本 |
| Spring Boot | 3.2.x | 基础框架 |
| Spring Cloud | 2023.x | 微服务框架 |
| Spring AI | 1.0.x | AI 框架 |
| MyBatis-Plus | 3.5.x | ORM 框架 |
| Sa-Token | 1.38.x | 认证授权 |
| JustAuth | 1.16.x | 第三方登录 |
| Netty | 4.1.x | WebSocket |

#### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.x | 前端框架 |
| Vite | 5.x | 构建工具 |
| TypeScript | 5.x | 类型支持 |
| Element Plus | 2.x | UI 组件库 |
| Pinia | 2.x | 状态管理 |

### 📁 项目结构

```
link/
├── backend/                      # 后端项目
│   ├── link-common/              # 公共模块
│   ├── link-system/              # 系统服务
│   ├── link-auth/                # 认证服务
│   ├── link-ai/                  # AI 服务
│   ├── link-websocket/           # WebSocket 服务
│   ├── link-gateway/             # API 网关
│   └── sql/                      # SQL 脚本
├── frontend-admin/               # 管理后台前端
├── docker-compose.yml            # Docker 编排文件
├── .gitignore                    # Git 忽略文件
└── README.md                     # 项目说明
```

### 🎨 UI 预览

系统采用赛博朋克风格设计：
- 主色调：霓虹蓝 (#00f0ff)
- 强调色：霓虹紫 (#bf00ff)
- 深色背景配合发光效果

### 📄 License

MIT License

---

**Link** - 连接未来，智能启航 🚀
