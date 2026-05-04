# 校园兼职招聘接单系统

基于 Flask + Vue3 全栈的校园兼职招聘平台，支持学生和企业两种角色，实现岗位发布、简历投递、兼职接单、评价管理等完整功能。

## 技术栈

### 后端
- **Python 3.8+**
- **Flask 2.3.3** - Web 框架
- **Flask-SQLAlchemy 3.0.5** - ORM 框架
- **Flask-JWT-Extended 4.5.2** - JWT 身份认证
- **Flask-Bcrypt 1.0.1** - 密码加密
- **Flask-CORS 4.0.0** - 跨域处理
- **PyMySQL 1.1.0** - MySQL 驱动
- **MySQL 8.0** - 数据库

### 前端
- **Vue 3.3.4** - 前端框架
- **Vue Router 4.2.4** - 路由管理
- **Pinia 2.1.6** - 状态管理
- **Element Plus 2.3.12** - UI 组件库
- **Axios 1.5.0** - HTTP 客户端
- **Vite 4.4.9** - 构建工具
- **Sass** - CSS 预处理器

## 功能特性

### 学生用户
- ✅ 浏览岗位列表、搜索筛选岗位
- ✅ 查看岗位详情和企业信息
- ✅ 投递简历申请兼职岗位
- ✅ 管理个人简历信息
- ✅ 收藏感兴趣的岗位
- ✅ 查看申请记录和状态
- ✅ 完成兼职后进行评价
- ✅ 个人中心管理

### 企业用户
- ✅ 发布兼职岗位信息
- ✅ 管理已发布的岗位
- ✅ 查看岗位申请列表
- ✅ 审核简历（录用/拒绝）
- ✅ 管理兼职工作流程
- ✅ 回复学生评价
- ✅ 企业信息管理

### 公共功能
- ✅ 用户注册/登录（支持学生/企业两种角色）
- ✅ JWT 无状态身份认证
- ✅ 岗位分类管理
- ✅ 热门岗位推荐
- ✅ 岗位搜索和筛选
- ✅ 薪资展示（时薪/日薪/月薪）
- ✅ 文件上传（头像、岗位图片）
- ✅ 系统评价体系（1-5星评分）

## 项目结构

```
Project8/
├── backend/                     # 后端目录
│   ├── app.py                   # Flask 应用入口
│   ├── config.py                # 配置文件
│   ├── requirements.txt         # Python 依赖
│   ├── models/                  # 数据模型
│   │   ├── __init__.py          # 模型初始化
│   │   ├── user.py              # 用户模型
│   │   ├── category.py          # 岗位分类模型
│   │   ├── job.py               # 岗位模型
│   │   ├── resume.py            # 简历模型
│   │   ├── application.py       # 申请记录模型
│   │   ├── favorite.py          # 收藏模型
│   │   └── review.py            # 评价模型
│   ├── routes/                  # 路由模块
│   │   ├── __init__.py          # 路由注册
│   │   ├── auth.py              # 认证路由
│   │   ├── user.py              # 用户路由
│   │   ├── category.py          # 分类路由
│   │   ├── job.py               # 岗位路由
│   │   ├── application.py       # 申请路由
│   │   ├── favorite.py          # 收藏路由
│   │   ├── review.py            # 评价路由
│   │   └── upload.py            # 上传路由
│   ├── utils/                   # 工具函数
│   │   ├── __init__.py
│   │   ├── decorators.py        # 装饰器（权限控制）
│   │   └── helpers.py           # 辅助函数
│   └── uploads/                  # 文件上传目录（自动创建）
│       ├── avatars/             # 用户头像
│       ├── jobs/                # 岗位图片
│       └── resumes/             # 简历文件
├── frontend/                     # 前端目录
│   ├── index.html               # 入口 HTML
│   ├── package.json             # Node 依赖
│   ├── vite.config.js           # Vite 配置
│   ├── src/
│   │   ├── main.js              # 入口文件
│   │   ├── App.vue              # 根组件
│   │   ├── router/              # 路由配置
│   │   │   └── index.js
│   │   ├── stores/              # 状态管理（Pinia）
│   │   │   └── user.js          # 用户状态
│   │   ├── api/                 # API 封装
│   │   │   └── index.js
│   │   ├── styles/              # 全局样式
│   │   │   └── index.scss
│   │   ├── layouts/             # 布局组件
│   │   │   └── MainLayout.vue
│   │   └── views/               # 页面组件
│   │       ├── Home.vue         # 首页
│   │       ├── auth/            # 认证页面
│   │       │   ├── Login.vue
│   │       │   └── Register.vue
│   │       ├── jobs/            # 岗位页面
│   │       │   ├── JobList.vue
│   │       │   └── JobDetail.vue
│   │       └── user/            # 用户页面
│   │           └── Profile.vue
├── start.sh                     # 一键启动脚本
└── README.md                    # 本文档
```

## 快速开始

### 环境要求

- Python 3.8+
- Node.js 16+
- MySQL 8.0（推荐使用 Docker）
- Docker（可选，用于运行 MySQL）

### 方式一：使用启动脚本（推荐）

#### 1. 准备数据库

**方式 A：使用 Docker（推荐）**

```bash
# 启动 MySQL 容器
docker run -d --name mysql -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=ld123456 \
  -e MYSQL_DATABASE=campus_job \
  mysql:8.0
```

**方式 B：手动创建数据库**

```sql
CREATE DATABASE IF NOT EXISTS campus_job 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;
```

#### 2. 运行启动脚本

```bash
# 给脚本添加执行权限
chmod +x start.sh

# 运行启动脚本
./start.sh
```

#### 3. 按照菜单选择操作

菜单选项：
- `1` - 安装所有依赖（后端 + 前端）
- `4` - 初始化数据库
- `5` - 启动后端服务
- `6` - 启动前端服务（需要新开一个终端）

### 方式二：手动启动

#### 1. 启动后端

```bash
cd backend

# 创建虚拟环境（可选）
python3 -m venv venv
source venv/bin/activate

# 安装依赖
pip install -r requirements.txt

# 初始化数据库
python3 -c "
from app import create_app
from models import db
app = create_app()
with app.app_context():
    db.create_all()
    print('数据库初始化完成')
"

# 启动服务
python3 app.py
```

后端服务将在 `http://localhost:5000` 运行。

#### 2. 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:5173` 运行。

## 访问地址

- **前端页面**: http://localhost:5173
- **后端 API**: http://localhost:5000
- **API 文档**: http://localhost:5000/ （根路径返回 API 说明）

## 数据库模型

### 用户表 (users)
- 支持学生/企业两种角色
- 密码使用 bcrypt 加密存储
- 包含头像、电话、邮箱等信息

### 岗位表 (jobs)
- 岗位标题、描述、要求、福利
- 薪资类型（时薪/日薪/月薪）
- 工作时间、地点、联系方式
- 支持热门、推荐标记

### 申请记录表 (applications)
- 状态流转：待审核 → 审核中 → 已录用 → 工作中 → 已完成
- 支持学生申请信息记录

### 评价表 (reviews)
- 1-5 星评分
- 支持匿名评价
- 企业可回复评价

## API 接口

### 认证接口
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/refresh` - 刷新 Token
- `GET /api/auth/profile` - 获取个人资料
- `PUT /api/auth/profile` - 更新个人资料
- `PUT /api/auth/password` - 修改密码

### 岗位接口
- `GET /api/jobs` - 获取岗位列表
- `GET /api/jobs/:id` - 获取岗位详情
- `POST /api/jobs` - 发布岗位（企业）
- `PUT /api/jobs/:id` - 更新岗位（企业）
- `DELETE /api/jobs/:id` - 删除岗位（企业）
- `GET /api/jobs/hot` - 热门岗位
- `GET /api/jobs/recommended` - 推荐岗位

### 申请接口
- `GET /api/applications/my` - 我的申请（学生）
- `POST /api/applications` - 申请岗位（学生）
- `PUT /api/applications/:id/status` - 更新申请状态
- `GET /api/applications/job/:job_id` - 岗位申请列表（企业）

### 收藏接口
- `GET /api/favorites` - 获取收藏列表
- `POST /api/favorites/toggle/:job_id` - 切换收藏状态
- `GET /api/favorites/check/:job_id` - 检查是否收藏

### 评价接口
- `GET /api/reviews` - 获取评价列表
- `POST /api/reviews` - 创建评价
- `PUT /api/reviews/:id/reply` - 回复评价
- `GET /api/reviews/stats/:job_id` - 评价统计

## 配置说明

### 后端配置 (`backend/config.py`)

```python
# 数据库配置
SQLALCHEMY_DATABASE_URI = 'mysql+pymysql://root:ld123456@localhost:3306/campus_job'

# JWT 配置
JWT_SECRET_KEY = 'your-secret-key-change-in-production'
JWT_ACCESS_TOKEN_EXPIRES = timedelta(hours=24)

# 文件上传配置
UPLOAD_FOLDER = 'uploads'
MAX_CONTENT_LENGTH = 16 * 1024 * 1024  # 16MB
```

### 前端配置 (`frontend/vite.config.js`)

```javascript
// API 代理配置
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:5000',
      changeOrigin: true
    }
  }
}
```

## 默认分类数据

系统启动时会自动创建以下岗位分类：
- 校园服务
- 家教辅导
- 传单派发
- 餐饮服务
- 促销导购
- 礼仪模特
- 客服文员
- 技术开发

## 开发说明

### 前端路由守卫

前端已实现路由守卫，未登录用户访问需要权限的页面会自动跳转到登录页。

### 后端权限控制

后端使用装饰器进行权限控制：
- `@login_required` - 需要登录
- `@role_required('student')` - 需要学生角色
- `@role_required('company')` - 需要企业角色

### 文件上传

- 支持图片上传（头像、岗位图片）
- 文件存储在 `backend/uploads/` 目录
- 支持通过 URL 直接访问上传的文件

## 生产部署建议

1. **修改 JWT 密钥**：在 `config.py` 中修改 `JWT_SECRET_KEY`
2. **使用生产级 WSGI 服务器**：使用 Gunicorn 或 uWSGI
3. **配置 HTTPS**：使用 Nginx 反向代理并配置 SSL
4. **数据库优化**：配置连接池、添加索引
5. **日志记录**：配置生产级日志记录
6. **静态资源**：前端打包后由 Nginx 提供服务

## 常见问题

### 1. 数据库连接失败

检查：
- MySQL 服务是否启动
- 端口是否为 3306
- 用户名密码是否正确（root/ld123456）
- 数据库 `campus_job` 是否存在

### 2. 前端无法访问后端 API

检查：
- 后端服务是否在 5000 端口运行
- 前端代理配置是否正确
- 浏览器控制台是否有跨域错误

### 3. 文件上传失败

检查：
- `backend/uploads/` 目录是否存在
- 目录权限是否正确
- 上传文件大小是否超过限制

## 许可证

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！
