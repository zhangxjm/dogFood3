# 二手数码产品交易系统

一个基于 Flask + SQLAlchemy + MySQL + UniApp + Vue3 的全栈二手数码交易平台。

## 技术栈

### 后端
- **框架**: Flask 2.3.3
- **ORM**: Flask-SQLAlchemy 3.1.1
- **认证**: Flask-JWT-Extended 4.5.3
- **跨域**: Flask-CORS 4.0.0
- **数据库**: MySQL 8.0
- **缓存**: Redis 7
- **图片处理**: Pillow 10.0.1

### 前端 - 移动端 (UniApp)
- **框架**: UniApp (Vue3)
- **状态管理**: Vuex
- **UI**: UniApp 原生组件

### 前端 - 后台管理 (Vue3)
- **框架**: Vue 3.3.4
- **路由**: Vue Router 4.2.4
- **状态管理**: Pinia 2.1.6
- **UI**: Element Plus 2.3.12
- **HTTP**: Axios 1.5.0

### 容器化
- Docker + Docker Compose

---

## 项目结构

```
Project18/
├── backend/                    # Flask 后端
│   ├── app/
│   │   ├── models/            # 数据模型
│   │   │   ├── user.py        # 用户模型
│   │   │   ├── product.py     # 商品模型
│   │   │   ├── category.py    # 分类模型
│   │   │   ├── transaction.py # 交易模型
│   │   │   ├── favorite.py    # 收藏模型
│   │   │   └── chat.py        # 聊天模型
│   │   ├── routes/            # API 路由
│   │   │   ├── auth.py        # 用户认证
│   │   │   ├── product.py     # 商品管理
│   │   │   ├── category.py    # 分类管理
│   │   │   ├── transaction.py # 交易管理
│   │   │   ├── favorite.py    # 收藏管理
│   │   │   ├── chat.py        # 聊天管理
│   │   │   ├── search.py      # 搜索功能
│   │   │   ├── admin.py       # 管理员接口
│   │   │   ├── upload.py      # 上传接口
│   │   │   └── user.py        # 用户相关
│   │   └── __init__.py
│   ├── config.py              # 配置文件
│   ├── requirements.txt       # Python 依赖
│   ├── run.py                 # 入口文件
│   └── Dockerfile
├── mobile/                     # UniApp 移动端
│   ├── pages/                 # 页面
│   │   ├── index/             # 首页
│   │   ├── category/          # 分类页
│   │   ├── product/           # 商品页
│   │   ├── publish/           # 发布页
│   │   ├── message/           # 消息页
│   │   ├── chat/              # 聊天页
│   │   ├── search/            # 搜索页
│   │   └── user/              # 用户页
│   ├── api/                   # API 封装
│   ├── store/                 # Vuex 状态管理
│   ├── utils/                 # 工具函数
│   ├── App.vue
│   ├── main.js
│   ├── manifest.json
│   ├── pages.json
│   └── package.json
├── admin/                      # Vue3 后台管理
│   ├── src/
│   │   ├── views/             # 页面
│   │   │   ├── Login.vue      # 登录
│   │   │   ├── Layout.vue     # 布局
│   │   │   ├── Dashboard.vue  # 仪表盘
│   │   │   ├── Products.vue   # 商品管理
│   │   │   ├── PendingProducts.vue # 待审核
│   │   │   ├── Users.vue      # 用户管理
│   │   │   ├── Categories.vue # 分类管理
│   │   │   └── Transactions.vue # 交易记录
│   │   ├── api/               # API 接口
│   │   ├── store/             # Pinia 状态管理
│   │   ├── utils/             # 工具函数
│   │   ├── router/            # 路由配置
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
├── docker/                     # Docker 配置
│   └── docker-compose.yml
└── start.sh                    # 一键启动脚本
```

---

## 核心功能

### 用户端 (UniApp 移动端)
1. **商品浏览**
   - 首页轮播、分类导航
   - 同城推荐、最新商品
   - 商品详情页

2. **搜索与筛选**
   - 关键词搜索
   - 价格区间筛选
   - 成色筛选
   - 同城筛选
   - 排序功能

3. **商品发布**
   - 多图上传（最多9张）
   - 分类选择
   - 价格设置（售价/原价）
   - 品牌型号、成色选择
   - 商品描述

4. **互动功能**
   - 商品收藏
   - 卖家私聊
   - 商品浏览记录

5. **交易功能**
   - 创建订单
   - 订单支付
   - 确认收货
   - 订单状态追踪

6. **个人中心**
   - 我的发布
   - 我买到的
   - 我的收藏
   - 我的消息

### 管理端 (Vue3 后台)
1. **仪表盘**
   - 用户统计
   - 商品统计
   - 交易统计
   - 待审核提醒

2. **商品管理**
   - 商品列表
   - 商品详情
   - 上架/下架
   - 删除商品

3. **审核功能**
   - 待审核商品列表
   - 审核通过/拒绝
   - 拒绝原因记录

4. **用户管理**
   - 用户列表
   - 用户详情
   - 封禁/解封用户

5. **分类管理**
   - 分类列表（树形结构）
   - 添加/编辑/删除分类
   - 排序调整

6. **交易管理**
   - 交易记录列表
   - 订单详情
   - 状态统计

---

## 快速开始

### 环境要求
- Docker & Docker Compose
- Node.js 16+ (用于运行后台管理系统)
- HBuilderX (用于运行 UniApp 移动端)

### 方式一：一键启动 (推荐)

```bash
# 1. 进入项目目录
cd Project18

# 2. 给启动脚本添加执行权限
chmod +x start.sh

# 3. 运行启动脚本
./start.sh
```

### 方式二：手动启动

```bash
# 1. 启动 Docker 容器
cd docker
docker-compose up -d

# 2. 等待数据库初始化完成 (约 30 秒)
sleep 30

# 3. 查看容器状态
docker-compose ps
```

---

## 各端运行方式

### 1. 后端服务

后端服务已通过 Docker 启动，访问地址：
- API: http://localhost:5000
- 健康检查: http://localhost:5000/health

### 2. UniApp 移动端运行教程

#### 方式一：HBuilderX 运行（推荐）

1. **下载安装 HBuilderX**
   - 访问 [HBuilderX 官网](https://www.dcloud.io/hbuilderx.html)
   - 下载 App 开发版

2. **导入项目**
   - 打开 HBuilderX
   - 选择「文件」→「导入」→「从本地目录导入」
   - 选择 `mobile` 文件夹

3. **安装依赖**
   ```bash
   cd mobile
   npm install
   ```

4. **运行到浏览器**
   - 在 HBuilderX 中选中项目
   - 点击「运行」→「运行到浏览器」→「Chrome」
   - 浏览器会自动打开

5. **运行到手机模拟器**
   - 安装夜神模拟器/雷电模拟器
   - 在模拟器中安装 HBuilderX 真机运行基座
   - 点击「运行」→「运行到手机或模拟器」→「运行到 Android App 基座」

6. **运行到真机**
   - 手机开启「开发者模式」和「USB 调试」
   - 连接电脑 USB
   - 点击「运行」→「运行到手机或模拟器」→「运行到 Android App 基座」

#### 方式二：命令行运行

```bash
cd mobile

# 安装依赖
npm install

# 运行到浏览器
npm run dev:h5

# 构建 H5
npm run build:h5

# 构建 App
npm run build:app-plus
```

### 3. 后台管理系统运行

```bash
cd admin

# 安装依赖
npm install

# 开发模式运行
npm run dev

# 访问 http://localhost:3000
# 默认账号: admin / admin123

# 构建生产版本
npm run build
```

---

## 默认账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 后台管理系统登录 |
| 普通用户 | user1 | 123456 | 移动端测试用户 |
| 普通用户 | user2 | 123456 | 移动端测试用户 |

---

## API 接口说明

### 认证相关
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出
- `GET /api/auth/me` - 获取当前用户信息
- `PUT /api/auth/profile` - 更新用户资料

### 商品相关
- `GET /api/products` - 商品列表
- `GET /api/products/:id` - 商品详情
- `POST /api/products` - 发布商品
- `PUT /api/products/:id` - 更新商品
- `DELETE /api/products/:id` - 删除商品
- `GET /api/products/recommended` - 推荐商品
- `GET /api/products/latest` - 最新商品

### 分类相关
- `GET /api/categories` - 分类列表
- `GET /api/categories/tree` - 分类树形结构

### 搜索相关
- `GET /api/search` - 关键词搜索
- `GET /api/search/hot-keywords` - 热门关键词
- `GET /api/search/same-city` - 同城推荐

### 交易相关
- `GET /api/transactions/my-buys` - 我的购买
- `GET /api/transactions/my-sells` - 我的卖出
- `POST /api/transactions` - 创建交易
- `POST /api/transactions/:id/pay` - 支付订单
- `POST /api/transactions/:id/confirm` - 确认收货
- `POST /api/transactions/:id/cancel` - 取消订单

### 收藏相关
- `GET /api/favorites` - 收藏列表
- `POST /api/favorites/toggle` - 切换收藏状态
- `DELETE /api/favorites/batch` - 批量取消收藏

### 聊天相关
- `GET /api/chat/sessions` - 会话列表
- `GET /api/chat/sessions/:id/messages` - 消息列表
- `POST /api/chat/messages` - 发送消息

### 上传相关
- `POST /api/upload/image` - 上传图片
- `POST /api/upload/images` - 批量上传图片
- `POST /api/upload/avatar` - 上传头像

### 管理员相关
- `GET /api/admin/stats` - 统计数据
- `GET /api/admin/products` - 商品列表（管理）
- `GET /api/admin/products/pending` - 待审核商品
- `POST /api/admin/products/:id/approve` - 审核通过
- `POST /api/admin/products/:id/reject` - 审核拒绝
- `POST /api/admin/products/:id/offline` - 违规下架
- `GET /api/admin/users` - 用户列表
- `POST /api/admin/users/:id/ban` - 封禁用户
- `POST /api/admin/users/:id/unban` - 解封用户

---

## 常用 Docker 命令

```bash
# 进入 docker 目录
cd docker

# 启动容器
docker-compose up -d

# 停止容器
docker-compose down

# 重启容器
docker-compose restart

# 查看容器状态
docker-compose ps

# 查看日志
docker-compose logs -f

# 查看特定容器日志
docker-compose logs -f backend

# 进入 MySQL 容器
docker exec -it secondhand_mysql mysql -uroot -pld123456

# 清理所有数据（谨慎使用）
docker-compose down -v
```

---

## 配置说明

### 数据库配置
- 主机: localhost (容器内: mysql)
- 端口: 3306
- 用户名: root
- 密码: ld123456
- 数据库: secondhand_market

### Redis 配置
- 主机: localhost (容器内: redis)
- 端口: 6379

### 后端配置文件 (`backend/config.py`)
```python
SQLALCHEMY_DATABASE_URI = 'mysql+pymysql://root:ld123456@mysql:3306/secondhand_market'
SECRET_KEY = 'secondhand-market-secret-key-2024'
JWT_SECRET_KEY = 'jwt-secret-key-2024'
UPLOAD_FOLDER = 'app/static/uploads'
MAX_CONTENT_LENGTH = 10 * 1024 * 1024  # 10MB
```

### UniApp 代理配置 (`mobile/manifest.json`)
```json
"h5": {
  "devServer": {
    "proxy": {
      "/api": {
        "target": "http://localhost:5000",
        "changeOrigin": true
      }
    }
  }
}
```

### 后台管理代理配置 (`admin/vite.config.js`)
```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:5000',
      changeOrigin: true
    }
  }
}
```

---

## 常见问题

### 1. Docker 容器启动失败
- 检查端口 3306、6379、5000 是否被占用
- 运行 `docker-compose down` 后重新启动
- 查看日志: `docker-compose logs`

### 2. 数据库连接失败
- 等待 MySQL 初始化完成（约 30 秒）
- 检查密码是否正确: ld123456
- 检查容器是否健康: `docker ps`

### 3. UniApp 运行报错
- 确保已安装依赖: `npm install`
- 检查 Node.js 版本是否为 16+
- 清理缓存后重新运行

### 4. 图片上传失败
- 检查上传目录权限
- 检查文件大小是否超过 10MB
- 检查后端服务是否正常运行

---

## 技术特性

### 后端特性
- ✅ RESTful API 设计
- ✅ JWT Token 认证
- ✅ 权限控制（普通用户/管理员）
- ✅ 跨域配置 (CORS)
- ✅ 图片上传与压缩
- ✅ 数据库事务处理
- ✅ 搜索功能（关键词/价格/同城）
- ✅ 实时聊天功能

### 前端特性
- ✅ 移动端适配
- ✅ 组件化开发
- ✅ 状态管理 (Vuex/Pinia)
- ✅ 请求拦截与响应处理
- ✅ 下拉刷新与上拉加载
- ✅ 图片预览
- ✅ 表单验证

### 架构优势
- ✅ 前后端分离
- ✅ 容器化部署 (Docker)
- ✅ 统一错误处理
- ✅ 数据库迁移
- ✅ 日志记录

---

## 更新日志

### v1.0.0 (2024)
- 完成后端 Flask 核心开发
- 完成 UniApp 移动端开发
- 完成 Vue3 后台管理系统
- 实现商品发布、审核、交易等核心功能
- 实现搜索、筛选、推荐功能
- 实现聊天与收藏功能
- 实现用户权限管理
- 容器化部署支持

---

## 许可证

本项目仅供学习交流使用。

---

## 技术支持

如有问题，请检查：
1. Docker 容器是否正常运行
2. 各端依赖是否正确安装
3. 端口是否被占用
4. 网络连接是否正常
