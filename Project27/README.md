# 美甲美睫预约管理系统

基于 Node.js 全栈开发的美甲美睫店预约管理系统，支持项目管理、技师排班、预约下单、消费记录、会员管理、营收统计等功能。

## 技术栈

### 后端
- **Node.js**: 运行环境
- **Express**: Web 框架
- **MySQL**: 数据库
- **mysql2/promise**: 数据库驱动
- **JWT (jsonwebtoken)**: 用户认证
- **bcryptjs**: 密码加密
- **CORS**: 跨域处理
- **dotenv**: 环境变量管理

### 前端
- **Vue 3**: 前端框架
- **Vite**: 构建工具
- **Element Plus**: UI 组件库
- **Vue Router**: 路由管理
- **Pinia**: 状态管理
- **Axios**: HTTP 请求库
- **ECharts**: 图表库
- **Day.js**: 日期处理

### 运维
- **Docker**: 容器化部署
- **Docker Compose**: 服务编排
- **Nginx**: 前端静态文件服务和反向代理

## 功能模块

### 1. 用户管理
- 用户登录/登出（JWT 认证）
- 获取用户信息
- 修改密码
- 角色权限控制（管理员/员工）

### 2. 项目管理
- 服务项目的增删改查
- 服务分类（美甲/美睫/综合）
- 服务状态管理（启用/停用）
- 价格和时长设置

### 3. 技师管理
- 技师信息管理
- 技能标签
- 工作状态管理

### 4. 排班管理
- 日期排班
- 时间段设置
- 状态管理（可用/已约/休息）
- 批量排班功能

### 5. 会员管理
- 会员信息管理
- 会员等级（普通/黄金/钻石）
- 账户充值（支持赠送金额）
- 积分管理
- 会员冻结/激活

### 6. 预约管理
- 新建预约（支持会员/散客）
- 预约状态流转（待确认→已确认→已完成）
- 预约取消
- 预约详情查看
- 搜索筛选

### 7. 消费记录
- 消费记录列表
- 支付方式统计
- 消费详情查看
- 积分抵扣/赠送记录

### 8. 营收统计
- 总营收、订单数、会员数、客单价统计卡片
- 营收趋势图（折线图）
- 支付方式分布图（饼图）
- 服务项目销售排行（横向柱状图）
- 技师业绩排行（横向柱状图）
- 支持按日期范围筛选

## 项目结构

```
Project27/
├── server/                          # 后端项目
│   ├── config/
│   │   └── database.js             # 数据库连接配置
│   ├── controllers/
│   │   ├── authController.js       # 认证控制器
│   │   ├── appointmentController.js # 预约控制器
│   │   ├── consumptionController.js # 消费记录控制器
│   │   ├── memberController.js     # 会员控制器
│   │   ├── scheduleController.js   # 排班控制器
│   │   ├── serviceController.js    # 服务项目控制器
│   │   ├── statisticsController.js # 统计控制器
│   │   └── technicianController.js # 技师控制器
│   ├── db/
│   │   ├── init.js                 # 数据库初始化脚本
│   │   └── init.sql                # 数据库初始化 SQL
│   ├── middleware/
│   │   └── auth.js                 # JWT 认证中间件
│   ├── routes/
│   │   ├── auth.js                 # 认证路由
│   │   ├── appointments.js         # 预约路由
│   │   ├── consumptions.js         # 消费记录路由
│   │   ├── members.js              # 会员路由
│   │   ├── schedules.js            # 排班路由
│   │   ├── services.js             # 服务项目路由
│   │   ├── statistics.js           # 统计路由
│   │   └── technicians.js          # 技师路由
│   ├── .env                        # 环境变量
│   ├── app.js                      # 应用入口
│   ├── package.json
│   └── Dockerfile
├── client/                          # 前端项目
│   ├── src/
│   │   ├── api/
│   │   │   └── index.js            # API 接口封装
│   │   ├── layouts/
│   │   │   └── MainLayout.vue      # 主布局组件
│   │   ├── router/
│   │   │   └── index.js            # 路由配置
│   │   ├── store/
│   │   │   └── user.js             # 用户状态管理
│   │   ├── utils/
│   │   │   └── request.js          # Axios 请求封装
│   │   ├── views/
│   │   │   ├── Login.vue           # 登录页面
│   │   │   ├── Dashboard.vue       # 仪表盘页面
│   │   │   ├── services/
│   │   │   │   └── Index.vue       # 项目管理页面
│   │   │   ├── technicians/
│   │   │   │   └── Index.vue       # 技师管理页面
│   │   │   ├── schedules/
│   │   │   │   └── Index.vue       # 排班管理页面
│   │   │   ├── members/
│   │   │   │   └── Index.vue       # 会员管理页面
│   │   │   ├── appointments/
│   │   │   │   ├── Index.vue       # 预约管理页面
│   │   │   │   └── Create.vue      # 新建预约页面
│   │   │   ├── consumptions/
│   │   │   │   └── Index.vue       # 消费记录页面
│   │   │   └── statistics/
│   │   │       └── Index.vue       # 营收统计页面
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   ├── nginx.conf                  # Nginx 配置
│   ├── package.json
│   └── Dockerfile
├── docker-compose.yml              # Docker Compose 配置
└── README.md
```

## 快速开始

### 方式一：Docker 部署（推荐）

#### 环境要求
- Docker 20.10+
- Docker Compose 1.29+

#### 启动服务

```bash
# 进入项目根目录
cd Project27

# 构建并启动所有服务
docker-compose up -d --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f
```

#### 访问地址
- 前端页面: http://localhost
- 后端 API: http://localhost:3000

#### 默认账号
- 用户名: `admin`
- 密码: `admin123`

#### 停止服务

```bash
docker-compose down

# 停止并删除数据卷（清空数据库）
docker-compose down -v
```

---

### 方式二：本地开发运行

#### 环境要求
- Node.js 16+
- MySQL 8.0+
- npm 或 yarn

#### 后端配置

```bash
# 进入后端目录
cd server

# 安装依赖
npm install

# 配置环境变量（修改 .env 文件）
# DB_HOST=localhost
# DB_PORT=3306
# DB_USER=root
# DB_PASSWORD=你的密码
# DB_NAME=nail_salon
# JWT_SECRET=你的密钥
# PORT=3000

# 初始化数据库（先确保 MySQL 已启动）
npm run init-db

# 启动开发服务器
npm run dev
```

#### 前端配置

```bash
# 进入前端目录
cd client

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

#### 访问地址
- 前端开发: http://localhost:5173
- 后端 API: http://localhost:3000

## API 文档

### 认证接口

#### 登录
```
POST /api/auth/login
Content-Type: application/json

Request:
{
  "username": "admin",
  "password": "admin123"
}

Response:
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "jwt_token_here",
    "user": {
      "id": 1,
      "username": "admin",
      "name": "系统管理员",
      "role": "admin"
    }
  }
}
```

#### 获取用户信息
```
GET /api/auth/info
Authorization: Bearer {token}
```

#### 修改密码
```
PUT /api/auth/password
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
  "old_password": "admin123",
  "new_password": "newpassword"
}
```

---

### 服务项目接口

```
GET    /api/services           # 获取列表
GET    /api/services/:id       # 获取详情
POST   /api/services           # 新增
PUT    /api/services/:id       # 更新
DELETE /api/services/:id       # 删除
```

---

### 技师接口

```
GET    /api/technicians        # 获取列表
GET    /api/technicians/:id    # 获取详情
POST   /api/technicians        # 新增
PUT    /api/technicians/:id    # 更新
DELETE /api/technicians/:id    # 删除
```

---

### 排班接口

```
GET    /api/schedules          # 获取列表
POST   /api/schedules/batch    # 批量创建
PUT    /api/schedules/:id      # 更新
DELETE /api/schedules/:id      # 删除
```

---

### 会员接口

```
GET    /api/members            # 获取列表
GET    /api/members/:id        # 获取详情
GET    /api/members/phone/:phone # 按手机号查询
POST   /api/members            # 新增
PUT    /api/members/:id        # 更新
POST   /api/members/:id/recharge # 充值
```

---

### 预约接口

```
GET    /api/appointments       # 获取列表
GET    /api/appointments/:id   # 获取详情
POST   /api/appointments       # 新增
PUT    /api/appointments/:id/status # 更新状态
POST   /api/appointments/:id/cancel # 取消
```

---

### 消费记录接口

```
GET    /api/consumptions       # 获取列表
GET    /api/consumptions/:id   # 获取详情
POST   /api/consumptions       # 新增
```

---

### 统计接口

```
GET /api/statistics/summary          # 统计概览
GET /api/statistics/revenue-trend    # 营收趋势
GET /api/statistics/payment-distribution # 支付方式分布
GET /api/statistics/service-sales    # 服务销售排行
GET /api/statistics/technician-performance # 技师业绩
```

## 数据库设计

### 主要数据表

| 表名 | 说明 |
|------|------|
| users | 用户表 |
| services | 服务项目表 |
| technicians | 技师表 |
| schedules | 排班表 |
| members | 会员表 |
| appointments | 预约表 |
| consumption_records | 消费记录表 |
| recharge_records | 充值记录表 |

## 开发说明

### 后端中间件

- **auth.js**: JWT 认证中间件，用于验证用户登录状态
- 支持 `verifyToken` 和 `verifyAdmin` 两个中间件

### 前端路由守卫

- 路由配置 `meta.requiresAuth` 控制页面是否需要登录
- `meta.requiresAdmin` 控制是否需要管理员权限

### 环境变量

#### 后端 (.env)
```env
PORT=3000
DB_HOST=localhost
DB_PORT=3306
DB_USER=root
DB_PASSWORD=root123456
DB_NAME=nail_salon
JWT_SECRET=nail_salon_jwt_secret_key_2024
NODE_ENV=development
```

#### 前端 API 代理
开发环境通过 Vite 代理 `/api` 到后端 `http://localhost:3000`

## 注意事项

1. **密码安全**: 默认管理员密码 `admin123`，首次登录后请及时修改
2. **JWT 密钥**: 生产环境请务必修改 `JWT_SECRET` 为强随机字符串
3. **数据库密码**: 生产环境请修改 MySQL 密码
4. **CORS**: 后端已配置 CORS 允许跨域访问
5. **字符集**: 数据库使用 `utf8mb4` 字符集，支持 emoji

## 许可证

MIT License

## 联系方式

如有问题或建议，请提交 Issue。
