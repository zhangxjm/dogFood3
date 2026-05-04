# 剧本杀门店预约管理系统

一个基于 Django + DRF + Vue3 + Element Plus 的全栈剧本杀门店预约管理系统。

## 技术栈

### 后端
- Django 4.2
- Django REST Framework (DRF)
- djangorestframework-simplejwt (JWT 认证)
- django-cors-headers (跨域处理)
- django-filter (过滤功能)
- MySQL 8.0

### 前端
- Vue 3
- Vue Router 4
- Pinia (状态管理)
- Element Plus (UI 组件库)
- Axios (HTTP 客户端)
- Vite (构建工具)

## 项目结构

```
Project14/
├── backend/                    # 后端项目
│   ├── apps/                   # Django 应用
│   │   ├── users/              # 用户管理
│   │   ├── scripts/            # 剧本管理
│   │   ├── sessions/           # 场次管理
│   │   ├── bookings/           # 预约管理
│   │   ├── rooms/              # 包间管理
│   │   └── reviews/            # 评价管理
│   ├── config/                 # Django 配置
│   │   ├── settings.py         # 配置文件
│   │   ├── urls.py             # 路由配置
│   │   ├── wsgi.py
│   │   └── asgi.py
│   ├── manage.py               # Django 管理脚本
│   ├── requirements.txt        # Python 依赖
│   └── init.sql                # 数据库初始化
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/                # API 接口
│   │   ├── layouts/            # 布局组件
│   │   ├── store/              # 状态管理
│   │   ├── styles/             # 样式文件
│   │   ├── utils/              # 工具函数
│   │   ├── views/              # 页面组件
│   │   ├── App.vue             # 根组件
│   │   └── main.js             # 入口文件
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── docker-compose.yml          # Docker 配置
├── start.sh                    # 启动脚本
└── README.md
```

## 核心功能

### 玩家端
- **剧本浏览**: 查看剧本列表、分类、详情、评分
- **场次预约**: 查看可预约场次、在线拼车
- **包间展示**: 查看门店包间信息
- **个人中心**: 预约记录、消费记录、我的场次、评价管理

### 管理端
- **剧本管理**: 剧本增删改查、分类管理、标签管理
- **场次管理**: 场次排期、编辑、状态管理
- **包间管理**: 包间信息管理
- **预约管理**: 预约审核、状态更新
- **用户管理**: 用户信息查看、角色管理
- **评价管理**: 评价审核、回复

## 快速开始

### 环境要求

- Docker & Docker Compose
- Python 3.8+
- Node.js 16+
- npm 或 yarn

### 方式一：使用启动脚本（推荐）

```bash
# 给脚本添加执行权限
chmod +x start.sh

# 运行启动脚本
./start.sh
```

### 方式二：手动启动

#### 1. 启动 MySQL 数据库

```bash
# 启动 MySQL 容器
docker-compose up -d mysql

# 等待 MySQL 初始化完成（约30秒）
sleep 30
```

#### 2. 后端配置

```bash
# 进入后端目录
cd backend

# 创建虚拟环境
python3 -m venv venv

# 激活虚拟环境
# macOS/Linux:
source venv/bin/activate
# Windows:
# venv\Scripts\activate

# 安装依赖
pip install -r requirements.txt

# 数据库迁移
python manage.py makemigrations
python manage.py migrate

# 初始化测试数据
python manage.py init_data

# 启动后端服务
python manage.py runserver 0.0.0.0:8000
```

#### 3. 前端配置

```bash
# 进入前端目录（新开一个终端）
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 访问地址

- **前端页面**: http://localhost:3000
- **后端 API**: http://localhost:8000
- **Django 管理后台**: http://localhost:8000/admin
- **phpMyAdmin**: http://localhost:8080

### 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 超级管理员 | admin | admin123456 |

## API 接口

### 认证接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/users/login/ | 用户登录 |
| POST | /api/users/register/ | 用户注册 |
| GET | /api/users/me/ | 获取当前用户信息 |
| PUT | /api/users/update_profile/ | 更新用户信息 |
| POST | /api/token/refresh/ | 刷新 Token |

### 剧本接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/scripts/ | 剧本列表 |
| GET | /api/scripts/{id}/ | 剧本详情 |
| POST | /api/scripts/ | 创建剧本（管理员） |
| PUT | /api/scripts/{id}/ | 更新剧本（管理员） |
| DELETE | /api/scripts/{id}/ | 删除剧本（管理员） |
| GET | /api/scripts/hot/ | 热门剧本 |
| GET | /api/scripts/recommended/ | 推荐剧本 |
| GET | /api/scripts/new/ | 新上架剧本 |
| GET | /api/scripts/categories/ | 剧本分类列表 |
| GET | /api/scripts/tags/ | 标签列表 |

### 场次接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/sessions/ | 场次列表 |
| GET | /api/sessions/{id}/ | 场次详情 |
| POST | /api/sessions/ | 创建场次（管理员） |
| PUT | /api/sessions/{id}/ | 更新场次（管理员） |
| DELETE | /api/sessions/{id}/ | 删除场次（管理员） |
| GET | /api/sessions/available/ | 可预约场次 |
| GET | /api/sessions/my_sessions/ | 我的场次 |
| POST | /api/sessions/{id}/join/ | 加入场次 |
| POST | /api/sessions/{id}/leave/ | 退出场次 |

### 预约接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/bookings/ | 预约列表 |
| GET | /api/bookings/{id}/ | 预约详情 |
| POST | /api/bookings/ | 创建预约 |
| POST | /api/bookings/{id}/confirm/ | 确认预约 |
| POST | /api/bookings/{id}/cancel/ | 取消预约 |
| POST | /api/bookings/{id}/pay/ | 支付预约 |
| GET | /api/bookings/my_bookings/ | 我的预约 |
| GET | /api/bookings/consumption_records/ | 消费记录 |

### 评价接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/reviews/ | 评价列表 |
| GET | /api/reviews/{id}/ | 评价详情 |
| POST | /api/reviews/ | 创建评价 |
| POST | /api/reviews/{id}/like/ | 点赞/取消点赞 |
| POST | /api/reviews/{id}/reply/ | 回复评价（管理员） |
| GET | /api/reviews/my_reviews/ | 我的评价 |

## 数据模型

### User (用户)
- username: 用户名
- password: 密码
- email: 邮箱
- phone: 手机号
- role: 角色（player/admin/super_admin）
- nickname: 昵称
- avatar: 头像
- balance: 余额

### Category (剧本分类)
- name: 分类名称
- description: 分类描述
- sort_order: 排序

### Tag (标签)
- name: 标签名称
- color: 标签颜色

### Script (剧本)
- title: 剧本名称
- description: 剧本描述
- category: 分类
- tags: 标签
- difficulty: 难度（easy/medium/hard/extreme）
- min_players: 最少人数
- max_players: 最多人数
- duration: 预计时长
- price: 单价
- cover_image: 封面图片
- status: 状态
- is_hot: 是否热门
- is_recommended: 是否推荐
- view_count: 浏览次数
- play_count: 游玩次数
- average_rating: 平均评分
- review_count: 评价数量

### Room (包间)
- name: 包间名称
- description: 包间描述
- capacity: 容纳人数
- equipment: 设备配置
- image: 包间图片
- status: 状态

### Session (场次)
- script: 关联剧本
- room: 关联包间
- host: 主持人
- start_time: 开始时间
- end_time: 结束时间
- current_players: 当前人数
- min_players: 最少人数
- max_players: 最多人数
- price: 单价
- total_price: 总价格
- status: 状态（pending/in_progress/completed/cancelled）
- is_carpool: 是否拼车

### Booking (预约)
- user: 关联用户
- session: 关联场次
- script: 关联剧本
- booking_no: 预约编号
- player_count: 预约人数
- contact_name: 联系人姓名
- contact_phone: 联系电话
- price: 单价
- total_price: 总价
- paid_amount: 已支付金额
- status: 状态（pending/confirmed/paid/completed/cancelled/refunded）
- payment_method: 支付方式
- note: 备注

### Review (评价)
- user: 关联用户
- script: 关联剧本
- session: 关联场次
- rating: 评分
- content: 评价内容
- images: 图片
- is_anonymous: 是否匿名
- status: 状态
- like_count: 点赞数
- reply: 商家回复

## 开发说明

### 后端开发

```bash
cd backend
source venv/bin/activate

# 创建新应用
python manage.py startapp app_name

# 创建迁移文件
python manage.py makemigrations

# 执行迁移
python manage.py migrate

# 创建超级用户
python manage.py createsuperuser

# 运行开发服务器
python manage.py runserver
```

### 前端开发

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build
```

## 注意事项

1. 本项目仅供学习和开发使用，生产环境请修改安全配置
2. 请修改 `backend/config/settings.py` 中的 `SECRET_KEY`
3. 生产环境请关闭 `DEBUG` 模式
4. 数据库密码请使用强密码

## 许可证

MIT License
