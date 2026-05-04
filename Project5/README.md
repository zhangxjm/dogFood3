# 社区便民服务管理系统

## 项目简介

社区便民服务管理系统是一个基于 SpringBoot3 + Vue3 + Element Plus 开发的全栈应用系统，为社区居民提供一站式便民服务平台。

## 技术栈

### 后端技术
- **Spring Boot 3.2.5** - 核心框架
- **Spring Security + JWT** - 安全认证
- **MyBatis-Plus 3.5.5** - ORM框架
- **MySQL 8.0** - 数据库
- **Hutool** - 工具类库
- **FastJSON2** - JSON处理

### 前端技术
- **Vue 3.4** - 前端框架
- **Vue Router 4** - 路由管理
- **Pinia** - 状态管理
- **Element Plus** - UI组件库
- **Axios** - HTTP客户端
- **Vite** - 构建工具

## 项目结构

```
Project5/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/community/
│   │   │   │   ├── CommunityServiceApplication.java
│   │   │   │   ├── common/          # 通用类
│   │   │   │   │   ├── Result.java
│   │   │   │   │   ├── PageResult.java
│   │   │   │   │   ├── PageQuery.java
│   │   │   │   │   └── BusinessException.java
│   │   │   │   ├── config/          # 配置类
│   │   │   │   │   ├── MybatisPlusConfig.java
│   │   │   │   │   └── WebMvcConfig.java
│   │   │   │   ├── controller/      # 控制器
│   │   │   │   │   ├── AuthController.java
│   │   │   │   │   ├── NoticeController.java
│   │   │   │   │   ├── ActivityController.java
│   │   │   │   │   └── ...
│   │   │   │   ├── dto/             # 数据传输对象
│   │   │   │   │   ├── LoginDTO.java
│   │   │   │   │   ├── LoginVO.java
│   │   │   │   │   ├── RegisterDTO.java
│   │   │   │   │   └── UpdatePasswordDTO.java
│   │   │   │   ├── entity/          # 实体类
│   │   │   │   │   ├── BaseEntity.java
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Notice.java
│   │   │   │   │   └── ...
│   │   │   │   ├── handler/         # 处理器
│   │   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   │   └── MyMetaObjectHandler.java
│   │   │   │   ├── mapper/          # Mapper接口
│   │   │   │   │   ├── UserMapper.java
│   │   │   │   │   ├── NoticeMapper.java
│   │   │   │   │   └── ...
│   │   │   │   ├── security/        # 安全模块
│   │   │   │   │   ├── JwtTokenUtil.java
│   │   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   └── ...
│   │   │   │   └── service/         # 服务层
│   │   │   │       ├── NoticeService.java
│   │   │   │       ├── ActivityService.java
│   │   │   │       └── ...
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── sql/init.sql     # 初始化脚本
│   │   └── test/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/                 # API接口
│   │   ├── assets/              # 静态资源
│   │   ├── components/          # 公共组件
│   │   ├── layout/              # 布局组件
│   │   ├── router/              # 路由配置
│   │   ├── stores/              # 状态管理
│   │   ├── styles/              # 样式文件
│   │   ├── utils/               # 工具函数
│   │   ├── views/               # 页面组件
│   │   │   ├── admin/           # 管理后台页面
│   │   │   ├── home/            # 首页
│   │   │   ├── login/           # 登录页
│   │   │   ├── notice/          # 公告页面
│   │   │   └── ...
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   ├── vite.config.js
│   ├── Dockerfile
│   └── nginx.conf
├── docker-compose.yml
└── README.md
```

## 核心功能

### 1. 信息发布模块
- **社区公告** - 支持发布、置顶、发布/下架、审核
- **便民资讯** - 生活服务、政策法规、健康养生等资讯
- **社区活动** - 活动发布、报名管理、签到管理

### 2. 居民服务模块
- **邻里求助** - 发布求助、接受帮助、评价反馈
- **便民报修** - 在线报修、派单处理、维修评价
- **投诉建议** - 投诉提交、建议反馈、处理回复

### 3. 志愿者管理模块
- **志愿者申请** - 在线申请、资格审核
- **志愿服务** - 活动报名、服务记录、时长统计
- **志愿者管理** - 志愿者信息维护、服务评价

### 4. 档案管理模块
- **楼栋管理** - 楼栋信息维护、楼层房间管理
- **住户信息** - 住户档案管理、迁入迁出记录

### 5. 系统管理模块
- **用户管理** - 用户账号管理、角色权限
- **权限控制** - 基于JWT的认证授权
- **数据审核** - 内容审核流程

## 快速启动

### 方式一：Docker Compose 启动（推荐）

#### 前置要求
- Docker 20.10+
- Docker Compose 2.0+

#### 启动步骤

1. **构建后端项目**
```bash
cd backend
mvn clean package -DskipTests
cd ..
```

2. **启动所有服务**
```bash
docker-compose up -d
```

3. **查看服务状态**
```bash
docker-compose ps
```

4. **访问系统**
- 前端地址: http://localhost
- 后端API: http://localhost:8080

5. **停止服务**
```bash
docker-compose down
```

### 方式二：本地开发启动

#### 前置要求
- JDK 17+
- Maven 3.8+
- Node.js 18+
- MySQL 8.0+

#### 后端启动

1. **创建数据库**
```sql
CREATE DATABASE community_service DEFAULT CHARACTER SET utf8mb4;
```

2. **执行初始化脚本**
```bash
# 在MySQL中执行 backend/src/main/resources/sql/init.sql
```

3. **修改配置（如需要）**
编辑 `backend/src/main/resources/application.yml`，修改数据库连接信息。

4. **启动后端**
```bash
cd backend
mvn spring-boot:run
```
后端服务将在 http://localhost:8080 启动

#### 前端启动

1. **安装依赖**
```bash
cd frontend
npm install
```

2. **启动开发服务器**
```bash
npm run dev
```
前端将在 http://localhost:3000 启动

## 默认账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员，拥有所有权限 |

## API 文档

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/auth/info` - 获取用户信息
- `PUT /api/auth/password` - 修改密码

### 公告接口
- `GET /api/notice/page` - 分页查询公告
- `GET /api/notice/latest` - 获取最新公告
- `GET /api/notice/{id}` - 获取公告详情
- `POST /api/notice` - 创建公告（管理员）
- `PUT /api/notice/{id}` - 更新公告（管理员）
- `DELETE /api/notice/{id}` - 删除公告（管理员）
- `PUT /api/notice/{id}/publish` - 发布公告（管理员）
- `PUT /api/notice/{id}/offline` - 下架公告（管理员）
- `PUT /api/notice/{id}/top` - 置顶/取消置顶（管理员）

### 文件上传
- `POST /api/upload/image` - 图片上传
- `POST /api/upload/single` - 单文件上传

## 配置说明

### 后端配置 (application.yml)

```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/community_service
    username: root
    password: ld123456

# JWT配置
jwt:
  secret: CommunityServiceJwtSecretKey2024
  expiration: 86400000  # 24小时(毫秒)

# 文件上传配置
file:
  upload:
    path: /Users/a2109164/Projects/dogFood3/Project5/uploads/
    access-path: /uploads/
```

### 前端代理配置 (vite.config.js)

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    },
    '/uploads': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 开发指南

### 后端开发规范

1. **实体类** - 使用 `@Data`、`@TableName` 注解
2. **Controller** - 统一返回 `Result<T>` 或 `PageResult<T>`
3. **Service** - 业务逻辑处理，使用 `@RequiredArgsConstructor` 注入依赖
4. **异常处理** - 使用 `BusinessException` 抛出自定义业务异常

### 前端开发规范

1. **组件命名** - 使用 PascalCase
2. **API接口** - 单独封装在 `src/api` 目录下
3. **状态管理** - 使用 Pinia，统一在 `src/stores` 目录
4. **样式** - 使用 SCSS，组件内样式使用 scoped

## 注意事项

1. **首次启动** - 确保数据库已创建并执行初始化脚本
2. **文件上传** - 确保上传目录有写入权限
3. **生产环境** - 修改 JWT secret 和数据库密码
4. **Docker** - 首次启动时，MySQL 可能需要较长时间初始化

## 版本说明

- v1.0.0 - 初始版本，包含所有核心功能

## 技术支持

如有问题，请检查：
1. 数据库连接是否正常
2. 端口是否被占用
3. 日志文件是否有错误信息
4. Docker 服务是否正常运行
