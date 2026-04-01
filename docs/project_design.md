# Link 基础框架 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend["🖥️ 前端层 (Vue 3)"]
        UI[Link Admin UI]
        WS_Client[WebSocket Client]
    end

    subgraph Gateway["🚪 网关层"]
        GW[Spring Cloud Gateway]
        Auth[认证过滤器]
    end

    subgraph Services["⚙️ 微服务层"]
        UserService[用户服务]
        AuthService[认证服务]
        AIService[AI 服务]
        WSService[WebSocket 服务]
        SystemService[系统管理服务]
    end

    subgraph Middleware["🔧 中间件层"]
        Nacos[Nacos 注册/配置中心]
        Redis[Redis 缓存]
        RabbitMQ[RabbitMQ 消息队列]
    end

    subgraph Storage["💾 存储层"]
        MySQL[(MySQL 8.0)]
        MinIO[MinIO 对象存储]
    end

    UI --> GW
    WS_Client --> WSService
    GW --> Auth
    Auth --> Services
    Services --> Nacos
    Services --> Redis
    Services --> RabbitMQ
    Services --> MySQL
    Services --> MinIO
```

## 2. ER 图

```mermaid
erDiagram
    SYS_USER ||--o{ SYS_USER_ROLE : has
    SYS_ROLE ||--o{ SYS_USER_ROLE : has
    SYS_ROLE ||--o{ SYS_ROLE_MENU : has
    SYS_MENU ||--o{ SYS_ROLE_MENU : has
    SYS_USER ||--o{ SYS_USER_SOCIAL : has
    SYS_USER ||--o{ SYS_OPERATION_LOG : creates
    SYS_USER ||--o{ AI_CONVERSATION : owns
    AI_CONVERSATION ||--o{ AI_MESSAGE : contains

    SYS_USER {
        bigint id PK
        varchar username
        varchar password
        varchar nickname
        varchar email
        varchar phone
        varchar avatar
        tinyint status
        datetime create_time
        datetime update_time
    }

    SYS_ROLE {
        bigint id PK
        varchar role_name
        varchar role_key
        tinyint status
        datetime create_time
    }

    SYS_MENU {
        bigint id PK
        varchar menu_name
        bigint parent_id
        varchar path
        varchar component
        varchar perms
        tinyint menu_type
        int sort
        tinyint status
    }

    SYS_USER_ROLE {
        bigint user_id FK
        bigint role_id FK
    }

    SYS_ROLE_MENU {
        bigint role_id FK
        bigint menu_id FK
    }

    SYS_USER_SOCIAL {
        bigint id PK
        bigint user_id FK
        varchar social_type
        varchar social_id
        varchar social_username
        datetime create_time
    }

    SYS_OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        varchar module
        varchar operation
        varchar method
        varchar params
        varchar ip
        int cost_time
        datetime create_time
    }

    AI_CONVERSATION {
        bigint id PK
        bigint user_id FK
        varchar title
        varchar model
        datetime create_time
    }

    AI_MESSAGE {
        bigint id PK
        bigint conversation_id FK
        varchar role
        text content
        datetime create_time
    }
```

## 3. 接口清单

### 3.1 认证模块 (AuthController)
| Method | Path | Description |
|--------|------|-------------|
| POST | /auth/login | 用户名密码登录 |
| POST | /auth/logout | 退出登录 |
| GET | /auth/oauth2/{type} | 第三方登录跳转 |
| GET | /auth/oauth2/{type}/callback | 第三方登录回调 |
| POST | /auth/refresh | 刷新 Token |

### 3.2 用户模块 (UserController)
| Method | Path | Description |
|--------|------|-------------|
| GET | /user/info | 获取当前用户信息 |
| PUT | /user/info | 更新用户信息 |
| PUT | /user/password | 修改密码 |
| GET | /user/list | 用户列表 (分页) |
| POST | /user | 新增用户 |
| DELETE | /user/{id} | 删除用户 |

### 3.3 角色模块 (RoleController)
| Method | Path | Description |
|--------|------|-------------|
| GET | /role/list | 角色列表 |
| POST | /role | 新增角色 |
| PUT | /role/{id} | 更新角色 |
| DELETE | /role/{id} | 删除角色 |
| PUT | /role/{id}/menus | 分配菜单权限 |

### 3.4 菜单模块 (MenuController)
| Method | Path | Description |
|--------|------|-------------|
| GET | /menu/tree | 菜单树 |
| POST | /menu | 新增菜单 |
| PUT | /menu/{id} | 更新菜单 |
| DELETE | /menu/{id} | 删除菜单 |

### 3.5 AI 模块 (AIController)
| Method | Path | Description |
|--------|------|-------------|
| POST | /ai/chat | AI 对话 |
| POST | /ai/chat/stream | AI 流式对话 |
| GET | /ai/conversations | 对话历史列表 |
| GET | /ai/conversations/{id} | 对话详情 |
| DELETE | /ai/conversations/{id} | 删除对话 |

### 3.6 WebSocket 端点
| Path | Description |
|------|-------------|
| /ws/chat | 实时聊天 |
| /ws/notify | 系统通知推送 |

## 4. UI/UX 规范

### 4.1 色彩体系 (Cyberpunk Theme)
```scss
// 主色调 - 霓虹蓝
$primary-color: #00f0ff;
$primary-light: #00f0ff33;
$primary-dark: #0099aa;

// 强调色 - 霓虹紫
$accent-color: #bf00ff;
$accent-light: #bf00ff33;

// 警告/危险
$warning-color: #ffaa00;
$danger-color: #ff0055;
$success-color: #00ff88;

// 背景色 - 深色系
$bg-dark: #0a0a0f;
$bg-card: #12121a;
$bg-hover: #1a1a25;

// 文字色
$text-primary: #ffffff;
$text-secondary: #a0a0b0;
$text-muted: #606070;

// 边框
$border-color: #2a2a3a;
$border-glow: 0 0 10px rgba(0, 240, 255, 0.3);
```

### 4.2 字体规范
```scss
$font-family: 'Inter', 'PingFang SC', sans-serif;
$font-size-xs: 12px;
$font-size-sm: 13px;
$font-size-base: 14px;
$font-size-lg: 16px;
$font-size-xl: 20px;
$font-size-xxl: 24px;
```

### 4.3 间距规范
```scss
$spacing-xs: 4px;
$spacing-sm: 8px;
$spacing-md: 16px;
$spacing-lg: 24px;
$spacing-xl: 32px;
```

### 4.4 圆角规范
```scss
$radius-sm: 4px;
$radius-md: 8px;
$radius-lg: 12px;
$radius-xl: 16px;
```

### 4.5 阴影规范
```scss
$shadow-card: 0 4px 20px rgba(0, 0, 0, 0.4);
$shadow-glow: 0 0 20px rgba(0, 240, 255, 0.2);
$shadow-hover: 0 8px 30px rgba(0, 240, 255, 0.15);
```

## 5. 技术栈详情

### 后端
- Java 21
- Spring Boot 3.2.x
- Spring Cloud 2023.x
- Spring Cloud Alibaba 2023.x
- Spring AI 1.0.x
- MyBatis-Plus 3.5.x
- Netty 4.1.x
- Sa-Token (认证授权)
- JustAuth (第三方登录)

### 前端
- Vue 3.4.x
- Vite 5.x
- TypeScript 5.x
- Element Plus 2.x
- Pinia 2.x
- Vue Router 4.x
- Axios
- SCSS

### 中间件
- Nacos 2.3.x
- Redis 7.x
- MySQL 8.0
- RabbitMQ 3.x
