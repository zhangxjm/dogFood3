# 问卷调研系统

## 项目简介

一个基于Spring Boot 3 + Vue 3 + Element Plus的全栈问卷调研系统，支持自定义创建问卷、在线填写、数据统计等功能。

## 技术栈

### 后端
- Spring Boot 3.2.0
- MyBatis-Plus 3.5.5
- MySQL 8.0
- JWT (JSON Web Token)
- FastJSON2

### 前端
- Vue 3
- Vue Router 4
- Pinia
- Element Plus
- ECharts 5
- Axios

### 容器化
- Docker
- Docker Compose

## 核心功能

1. **用户管理**
   - 用户注册/登录
   - JWT令牌认证
   - 普通用户/管理员角色权限

2. **问卷管理**
   - 创建/编辑问卷
   - 支持单选/多选/填空三种题型
   - 问卷发布/关闭/删除
   - 分享链接生成

3. **问卷填写**
   - 公开访问（无需登录）
   - 在线填写问卷
   - 必填项校验

4. **数据统计**
   - 访问/回答统计
   - 选项百分比计算
   - ECharts图表可视化（饼图、柱状图）
   - 填空题答案列表

5. **我的问卷**
   - 查看已创建的问卷
   - 查看已填写的问卷
   - 分页查询

6. **管理员功能**
   - 查看所有问卷
   - 全局问卷管理

## 项目结构

```
Project3/
├── survey-backend/           # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/survey/
│   │   │   │   ├── common/          # 通用类
│   │   │   │   ├── config/          # 配置类
│   │   │   │   ├── controller/      # 控制器
│   │   │   │   ├── dto/             # 数据传输对象
│   │   │   │   ├── entity/          # 实体类
│   │   │   │   ├── mapper/          # Mapper接口
│   │   │   │   └── service/         # 服务层
│   │   │   └── resources/
│   │   │       ├── application.yml  # 配置文件
│   │   │       └── db/
│   │   │           └── init.sql     # 数据库初始化脚本
│   ├── pom.xml
│   └── Dockerfile
│
├── survey-frontend/          # 前端项目
│   ├── src/
│   │   ├── api/              # API接口
│   │   ├── router/           # 路由配置
│   │   ├── stores/           # 状态管理
│   │   ├── utils/            # 工具类
│   │   └── views/            # 页面组件
│   ├── package.json
│   ├── vite.config.js
│   ├── nginx.conf
│   └── Dockerfile
│
├── docker-compose.yml        # Docker编排文件
├── start.sh                  # 启动脚本
└── README.md
```

## 快速开始

### 方式一：Docker启动（推荐）

1. 确保已安装Docker和Docker Compose

2. 执行启动脚本：
```bash
chmod +x start.sh
./start.sh
```

或手动执行：
```bash
docker-compose up -d --build
```

3. 访问系统：
   - 前端: http://localhost
   - 后端API: http://localhost:8080

### 方式二：本地开发启动

#### 后端启动

1. 创建MySQL数据库并执行初始化脚本：
```sql
-- 执行 survey-backend/src/main/resources/db/init.sql
```

2. 修改数据库配置（如需要）：
   - 文件: `survey-backend/src/main/resources/application.yml`

3. 启动后端：
```bash
cd survey-backend
mvn spring-boot:run
```

#### 前端启动

1. 安装依赖：
```bash
cd survey-frontend
npm install
```

2. 启动开发服务器：
```bash
npm run dev
```

3. 访问: http://localhost:3000

## 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 管理员 |
| user1 | 123456 | 普通用户 |

## API接口

### 认证接口
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `GET /api/auth/info` - 获取当前用户信息

### 问卷接口
- `POST /api/survey/save` - 保存问卷
- `POST /api/survey/publish/{id}` - 发布问卷
- `POST /api/survey/close/{id}` - 关闭问卷
- `DELETE /api/survey/{id}` - 删除问卷
- `GET /api/survey/my` - 获取我的问卷列表
- `GET /api/survey/all` - 获取所有问卷（管理员）
- `GET /api/survey/detail/{id}` - 获取问卷详情
- `GET /api/survey/statistics/{id}` - 获取问卷统计
- `GET /api/survey/answered` - 获取我已填的问卷

### 公开接口（无需登录）
- `GET /api/survey/public/{id}` - 获取公开问卷详情
- `POST /api/survey/public/submit` - 提交问卷回答

## 数据库设计

### 用户表 (user)
- id: 主键
- username: 用户名
- password: 密码（MD5加密）
- role: 角色（admin/user）

### 问卷表 (survey)
- id: 主键
- title: 问卷标题
- description: 问卷描述
- creator_id: 创建者ID
- creator_name: 创建者名称
- status: 状态（draft/published/closed）
- questions: 问题JSON
- visit_count: 访问次数
- answer_count: 回答次数

### 问卷回答表 (survey_response)
- id: 主键
- survey_id: 问卷ID
- user_id: 回答者ID
- respondent_name: 回答者名称
- answers: 回答内容JSON

## 特性说明

### 动态问卷题型
问题以JSON格式存储，支持灵活扩展：
```json
[
  {
    "order": 1,
    "type": "single",
    "title": "问题标题",
    "required": true,
    "options": [
      {"label": "A", "content": "选项A"},
      {"label": "B", "content": "选项B"}
    ]
  }
]
```

### 权限控制
- JWT拦截器保护需要登录的接口
- 管理员可访问所有问卷
- 普通用户只能访问自己创建的问卷

### 数据统计算法
- 选项计数：遍历所有回答统计每个选项被选中的次数
- 百分比计算：(选项计数 / 总回答数) * 100
- 支持单选和多选题的不同统计逻辑

## 开发规范

### 后端规范
- 使用Lombok简化代码
- 统一响应格式 `Result<T>`
- 全局异常处理
- 跨域配置

### 前端规范
- Vue 3 Composition API
- Pinia状态管理
- Element Plus UI组件库
- Axios请求拦截器

## 许可证

MIT License
