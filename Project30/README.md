# 校园跑腿代办平台

基于 Node.js 全栈技术栈开发的校园跑腿代办平台，支持订单发布、跑腿接单、进度跟踪、订单结算、评价系统和管理员审核等完整功能。

## 技术栈

- **后端**: Express.js + MySQL
- **前端**: Vue 3 + Element Plus
- **构建工具**: Vite
- **状态管理**: Pinia
- **HTTP 客户端**: Axios
- **容器化**: Docker + Docker Compose

## 项目结构

```
Project30/
├── server/                 # 后端项目
│   ├── config/            # 配置文件
│   ├── database/          # 数据库初始化脚本
│   ├── middleware/        # 中间件
│   ├── routes/            # 路由
│   ├── utils/             # 工具函数
│   ├── app.js             # 主应用入口
│   ├── package.json
│   ├── .env               # 环境变量
│   └── Dockerfile
├── client/                 # 前端项目
│   ├── src/
│   │   ├── api/           # API 接口
│   │   ├── components/    # 公共组件
│   │   ├── router/        # 路由配置
│   │   ├── stores/        # 状态管理
│   │   ├── utils/         # 工具函数
│   │   ├── views/         # 页面组件
│   │   │   ├── admin/    # 管理后台页面
│   │   │   ├── Login.vue
│   │   │   ├── Register.vue
│   │   │   ├── Home.vue
│   │   │   ├── Orders.vue
│   │   │   ├── OrderDetail.vue
│   │   │   ├── PublishOrder.vue
│   │   │   ├── MyOrders.vue
│   │   │   └── Profile.vue
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   ├── package.json
│   └── Dockerfile
├── docker-compose.yml     # Docker Compose 配置
├── start.sh               # 启动脚本
├── stop.sh                # 停止脚本
└── README.md
```

## 核心功能

### 用户功能

1. **用户认证**: 注册、登录、退出登录
2. **订单发布**: 发布跑腿订单，设置报酬、地点、联系方式等
3. **订单大厅**: 浏览可接订单，支持筛选和搜索
4. **订单管理**: 查看发布的订单和接单的订单
5. **接单功能**: 接取待接单状态的订单
6. **进度跟踪**: 更新订单进度，查看订单状态流转
7. **订单结算**: 标记完成、确认结算
8. **评价系统**: 订单完成后进行评价
9. **个人中心**: 查看和编辑个人信息，查看统计数据

### 管理员功能

1. **仪表盘**: 查看平台整体数据统计
2. **用户管理**: 管理用户状态和角色
3. **订单管理**: 查看和审核所有订单
4. **分类管理**: 管理订单分类

## 订单状态流转

```
published (待接单) → accepted (进行中) → completed (待确认) → confirmed (已完成)
                          ↓
                       cancelled (已取消)
```

## 角色权限

| 权限 | 普通用户 | 跑腿用户 | 管理员 |
|------|---------|---------|-------|
| 发布订单 | ✅ | ✅ | ✅ |
| 接取订单 | ✅ | ✅ | ✅ |
| 管理自己的订单 | ✅ | ✅ | ✅ |
| 管理所有用户 | ❌ | ❌ | ✅ |
| 管理所有订单 | ❌ | ❌ | ✅ |
| 管理分类 | ❌ | ❌ | ✅ |

## 快速开始

### 方式一：使用 Docker（推荐）

#### 前置要求

- Docker
- Docker Compose

#### 启动步骤

1. **给启动脚本添加执行权限**
```bash
chmod +x start.sh stop.sh
```

2. **启动所有服务**
```bash
./start.sh
```

3. **访问应用**
   - 前端界面: http://localhost:5173
   - 后端API:  http://localhost:3000

4. **停止服务**
```bash
./stop.sh
```

### 方式二：本地开发启动

#### 前置要求

- Node.js 18+
- MySQL 8.0+

#### 后端启动

1. **进入后端目录**
```bash
cd server
```

2. **安装依赖**
```bash
npm install
```

3. **配置数据库**
   - 创建 MySQL 数据库 `campus_errand`
   - 执行 `database/init.sql` 初始化数据
   - 修改 `.env` 文件中的数据库连接配置

4. **启动后端服务**
```bash
npm run dev
```

后端服务将在 http://localhost:3000 启动

#### 前端启动

1. **进入前端目录**
```bash
cd client
```

2. **安装依赖**
```bash
npm install
```

3. **启动开发服务器**
```bash
npm run dev
```

前端应用将在 http://localhost:5173 启动

## 默认账户

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员 |
| 普通用户 | student1 | 123456 | 测试用户 |
| 跑腿用户 | student2 | 123456 | 测试跑腿用户 |

## API 接口文档

### 认证接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | /api/auth/register | 用户注册 | ❌ |
| POST | /api/auth/login | 用户登录 | ❌ |
| GET | /api/auth/profile | 获取用户信息 | ✅ |
| PUT | /api/auth/profile | 更新用户信息 | ✅ |

### 订单接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/orders | 获取订单列表 | ✅ |
| GET | /api/orders/:id | 获取订单详情 | ✅ |
| POST | /api/orders | 创建订单 | ✅ |
| POST | /api/orders/:id/take | 接单 | ✅ |
| POST | /api/orders/:id/progress | 更新进度 | ✅ |
| POST | /api/orders/:id/complete | 标记完成 | ✅ |
| POST | /api/orders/:id/confirm | 确认结算 | ✅ |
| POST | /api/orders/:id/cancel | 取消订单 | ✅ |

### 评价接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/reviews | 获取评价列表 | ✅ |
| GET | /api/reviews/user/:id | 获取用户评价 | ❌ |
| POST | /api/reviews | 创建评价 | ✅ |

### 管理员接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/admin/dashboard | 获取统计数据 | ✅ (管理员) |
| GET | /api/admin/users | 获取用户列表 | ✅ (管理员) |
| PUT | /api/admin/users/:id/status | 更新用户状态 | ✅ (管理员) |
| PUT | /api/admin/users/:id/role | 更新用户角色 | ✅ (管理员) |
| GET | /api/admin/categories | 获取分类列表 | ✅ (管理员) |
| POST | /api/admin/categories | 创建分类 | ✅ (管理员) |
| PUT | /api/admin/categories/:id | 更新分类 | ✅ (管理员) |
| DELETE | /api/admin/categories/:id | 删除分类 | ✅ (管理员) |
| GET | /api/admin/orders/audit | 获取订单审核列表 | ✅ (管理员) |

### 公共接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| GET | /api/health | 健康检查 | ❌ |
| GET | /api/categories | 获取分类列表 | ❌ |

## 环境变量配置

### 后端环境变量

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| PORT | 3000 | 服务端口 |
| DB_HOST | localhost | 数据库主机 |
| DB_PORT | 3306 | 数据库端口 |
| DB_USER | root | 数据库用户名 |
| DB_PASSWORD | password | 数据库密码 |
| DB_NAME | campus_errand | 数据库名 |
| JWT_SECRET | your_jwt_secret | JWT 密钥 |
| JWT_EXPIRES_IN | 7d | JWT 过期时间 |
| FRONTEND_URL | http://localhost:5173 | 前端地址（用于 CORS） |

## 技术特点

1. **前后端分离**: 清晰的前后端架构，独立部署
2. **状态管理**: 使用 Pinia 进行状态管理
3. **路由守卫**: 完善的路由权限控制
4. **API 封装**: 统一的 API 请求封装和错误处理
5. **数据库事务**: 关键操作使用事务保证数据一致性
6. **容器化部署**: 支持 Docker Compose 一键部署
7. **跨域配置**: 后端已配置 CORS 支持

## 开发规范

### 代码风格

- 使用 ES6+ 语法
- 统一使用 `const` 和 `let` 代替 `var`
- 使用箭头函数
- 异步操作优先使用 async/await

### 命名规范

- 文件名: 小写 + 中划线 (如 `user-profile.vue`)
- 组件名: PascalCase (如 `UserProfile`)
- 变量名: camelCase (如 `userProfile`)
- 常量名: 大写 + 下划线 (如 `MAX_COUNT`)

## License

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！
