# 户外露营场地预订平台

一个基于 Flask + Vue3 + Element Plus 的全栈户外露营场地预订平台。

## 技术栈

### 后端
- Python 3.8+
- Flask 3.0
- Flask-SQLAlchemy
- Flask-JWT-Extended
- PostgreSQL
- Docker

### 前端
- Vue 3.4
- Vue Router 4
- Pinia
- Element Plus
- Axios
- ECharts
- Vite

## 功能特性

### 用户端
- 🏕️ 营地浏览与搜索
- 📅 场次选择与预订
- 🎒 装备租赁
- 📋 订单管理
- ⭐ 评价系统
- 👤 用户认证

### 管理端
- 📊 数据统计仪表盘
- 🏕️ 营地管理
- 📅 场次管理
- 🎒 装备管理
- 📋 订单管理
- 👥 用户管理
- ⭐ 评价管理

## 项目结构

```
Project26/
├── backend/                    # 后端代码
│   ├── app.py                 # Flask应用入口
│   ├── config.py              # 配置文件
│   ├── models.py              # 数据库模型
│   ├── requirements.txt       # Python依赖
│   ├── .env                   # 环境变量
│   ├── routes/                # API路由
│   │   ├── __init__.py
│   │   ├── auth.py           # 认证
│   │   ├── campsites.py      # 营地
│   │   ├── sessions.py       # 场次
│   │   ├── equipment.py      # 装备
│   │   ├── orders.py         # 订单
│   │   ├── reviews.py        # 评价
│   │   ├── stats.py          # 统计
│   │   └── upload.py         # 上传
│   └── uploads/              # 上传文件目录
├── frontend/                  # 前端代码
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js           # 入口文件
│       ├── App.vue           # 根组件
│       ├── router/           # 路由
│       ├── stores/           # 状态管理
│       ├── api/              # API服务
│       ├── components/       # 公共组件
│       ├── styles/           # 样式
│       └── views/            # 页面组件
├── docker-compose.yml        # Docker配置
├── init-db.sql              # 数据库初始化脚本
└── start.sh                 # 启动脚本
```

## 快速开始

### 环境要求
- Docker & Docker Compose
- Python 3.8+
- Node.js 18+
- npm

### 安装步骤

1. **启动数据库**
```bash
docker-compose up -d postgres
```

2. **安装后端依赖**
```bash
cd backend
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
```

3. **安装前端依赖**
```bash
cd frontend
npm install
```

4. **启动后端服务**
```bash
cd backend
source venv/bin/activate
python app.py
```
后端将在 http://localhost:5000 启动

5. **启动前端服务**
```bash
cd frontend
npm run dev
```
前端将在 http://localhost:3000 启动

### 默认账号

- 管理员
  - 用户名: `admin`
  - 密码: `admin123`

## API文档

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/auth/profile` - 获取用户信息
- `PUT /api/auth/profile` - 更新用户信息

### 营地接口
- `GET /api/campsites` - 获取营地列表
- `GET /api/campsites/:id` - 获取营地详情
- `POST /api/campsites` - 创建营地 (管理员)
- `PUT /api/campsites/:id` - 更新营地 (管理员)
- `DELETE /api/campsites/:id` - 删除营地 (管理员)

### 场次接口
- `GET /api/sessions` - 获取场次列表
- `POST /api/sessions` - 创建场次 (管理员)
- `POST /api/sessions/batch` - 批量创建场次 (管理员)

### 装备接口
- `GET /api/equipment` - 获取装备列表
- `GET /api/equipment/categories` - 获取装备分类
- `POST /api/equipment` - 创建装备 (管理员)
- `PUT /api/equipment/:id` - 更新装备 (管理员)
- `DELETE /api/equipment/:id` - 删除装备 (管理员)

### 订单接口
- `GET /api/orders` - 获取订单列表
- `GET /api/orders/:id` - 获取订单详情
- `POST /api/orders` - 创建订单
- `POST /api/orders/:id/pay` - 支付订单
- `POST /api/orders/:id/cancel` - 取消订单

### 评价接口
- `GET /api/reviews` - 获取评价列表
- `POST /api/reviews` - 创建评价
- `DELETE /api/reviews/:id` - 删除评价

### 统计接口
- `GET /api/stats/overview` - 获取统计概览 (管理员)
- `GET /api/stats/revenue` - 获取营收趋势 (管理员)
- `GET /api/stats/top-campsites` - 获取热门营地 (管理员)
- `GET /api/stats/equipment-stats` - 获取装备统计 (管理员)

### 上传接口
- `POST /api/upload/image` - 上传单张图片
- `POST /api/upload/images` - 上传多张图片
- `GET /api/uploads/:filename` - 访问上传的图片

## 数据库模型

### Users
- id, username, email, password_hash, role, avatar, phone, created_at, updated_at

### Campsites
- id, name, description, location, price_per_session, capacity, amenities, images, status, rating, review_count

### Sessions
- id, campsite_id, date, time_slot, available_slots, price, status

### Equipment
- id, name, description, category, price_per_day, stock, available_quantity, image, status

### Orders
- id, order_no, user_id, total_amount, status, payment_method, paid_at, contact_name, contact_phone, remark

### OrderItems
- id, order_id, item_type, session_id, equipment_id, quantity, price, subtotal, rental_days

### Reviews
- id, user_id, campsite_id, order_id, rating, content, images, status

## 许可证

MIT License
