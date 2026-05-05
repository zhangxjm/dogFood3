# 企业会议室预约审批系统

## 项目简介

基于 Spring Boot 3 + Vue 3 的企业会议室预约审批系统，支持会议室管理、在线预约、时间冲突自动检测、角色权限管理等功能。

## 技术栈

### 后端
- Spring Boot 3.2.5
- MyBatis-Plus 3.5.5
- Spring Security
- JWT
- MySQL 8.0
- Druid 连接池
- Lombok
- Hutool 工具库

### 前端
- Vue 3
- Vue Router 4
- Pinia
- Element Plus
- Axios
- Vite

## 项目结构

```
Project19/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/meeting/
│   │   │   │   ├── common/          # 通用类（统一返回结果）
│   │   │   │   ├── config/          # 配置类
│   │   │   │   ├── controller/      # 控制器
│   │   │   │   ├── dto/             # 数据传输对象
│   │   │   │   ├── entity/          # 实体类
│   │   │   │   ├── exception/       # 异常处理
│   │   │   │   ├── mapper/          # Mapper 接口
│   │   │   │   ├── security/        # 安全配置（JWT、Security）
│   │   │   │   ├── service/         # 业务逻辑层
│   │   │   │   └── MeetingRoomApplication.java
│   │   │   └── resources/
│   │   │       ├── application.yml  # 应用配置
│   │   │       └── schema.sql       # 数据库初始化脚本
│   │   └── test/
│   └── pom.xml
├── frontend/                   # 前端项目
│   ├── src/
│   │   ├── api/               # API 接口
│   │   ├── layouts/           # 布局组件
│   │   ├── router/            # 路由配置
│   │   ├── store/             # 状态管理（Pinia）
│   │   ├── styles/            # 样式文件
│   │   ├── utils/             # 工具函数
│   │   ├── views/             # 页面组件
│   │   ├── App.vue
│   │   └── main.js
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── docker-compose.yml         # Docker 配置
```

## 核心功能

### 1. 会议室管理
- 会议室档案管理（名称、位置、容纳人数、设备配置）
- 会议室状态管理（可用、维护中、禁用）
- 支持增删改查操作

### 2. 预约管理
- 在线预约会议室
- 选择时间段预约
- 时间冲突自动检测拦截
- 我的预约记录查询
- 历史会议查询
- 预约取消功能

### 3. 预约审批
- 预约审批功能（支持自动审批通过）
- 审批意见填写
- 审批状态跟踪

### 4. 用户权限管理
- 角色权限划分（管理员、经理、普通员工）
- 用户增删改查
- 用户状态管理
- 密码重置功能

### 5. 预约统计
- 总预约数统计
- 已通过/待审批/已取消统计
- 最近预约记录查看

## 快速开始

### 前置条件
- JDK 17+
- Node.js 18+
- Maven 3.8+
- Docker & Docker Compose

### 启动步骤

#### 1. 启动 MySQL 数据库
```bash
cd /path/to/Project19
docker-compose up -d mysql
```

数据库将自动初始化，使用以下连接信息：
- 主机：localhost
- 端口：3306
- 用户名：root
- 密码：ld123456
- 数据库：meeting_room

#### 2. 启动后端服务
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务启动在 http://localhost:8080

#### 3. 启动前端服务
```bash
cd frontend
npm install
npm run dev
```

前端服务启动在 http://localhost:3000

### 测试账号

系统初始化了以下测试账号：

| 用户名 | 密码 | 角色 | 权限 |
|--------|------|------|------|
| admin | admin123 | 超级管理员 | 所有权限 |
| manager | admin123 | 部门经理 | 预约审批 |
| employee | admin123 | 普通员工 | 预约会议室 |

## 时间冲突逻辑

系统使用以下逻辑检测时间冲突：

```sql
-- 两个时间段 [s1, e1] 和 [s2, e2] 冲突的条件：
-- (s1 < e2) AND (e1 > s2)

-- SQL 查询：
SELECT COUNT(*) FROM meeting_reservation 
WHERE room_id = ? 
AND approval_status = 1 
AND deleted = 0 
AND (startTime < end_time) AND (endTime > startTime)
```

## 数据库表结构

### 主要数据表

1. **sys_user** - 用户表
2. **sys_role** - 角色表
3. **sys_user_role** - 用户角色关联表
4. **meeting_room** - 会议室表
5. **meeting_reservation** - 预约表

详细建表语句请参考 `backend/src/main/resources/schema.sql`

## 审批状态说明

| 状态码 | 状态名称 | 说明 |
|--------|----------|------|
| 0 | 待审批 | 预约已提交，等待审批 |
| 1 | 已通过 | 预约已审批通过（当前系统默认自动审批） |
| 2 | 已拒绝 | 预约被拒绝 |
| 3 | 已取消 | 用户主动取消预约 |

## API 接口文档

### 认证相关
- POST /api/auth/login - 用户登录
- GET /api/auth/me - 获取当前用户信息
- POST /api/auth/change-password - 修改密码

### 会议室相关
- GET /api/rooms - 分页查询会议室列表
- GET /api/rooms/available - 获取可用会议室列表
- GET /api/rooms/{id} - 获取会议室详情
- POST /api/rooms - 新增会议室（管理员）
- PUT /api/rooms/{id} - 更新会议室（管理员）
- DELETE /api/rooms/{id} - 删除会议室（管理员）

### 预约相关
- GET /api/reservations - 分页查询预约列表
- GET /api/reservations/{id} - 获取预约详情
- POST /api/reservations - 创建预约
- PUT /api/reservations/{id}/cancel - 取消预约
- PUT /api/reservations/approve - 审批预约（经理/管理员）
- GET /api/reservations/check-conflict - 检查时间冲突
- GET /api/reservations/statistics - 获取预约统计（管理员）
- GET /api/reservations/my-history - 获取我的预约历史

### 用户相关（管理员）
- GET /api/users - 分页查询用户列表
- GET /api/users/{id} - 获取用户详情
- POST /api/users - 新增用户
- PUT /api/users/{id} - 更新用户
- DELETE /api/users/{id} - 删除用户
- PUT /api/users/{id}/reset-password - 重置密码

## 注意事项

1. **自动审批**：当前系统配置为预约提交后自动审批通过（approval_status 默认设为 1）。如需启用人工审批流程，请修改 `MeetingReservationService.create()` 方法中 `reservation.setApprovalStatus(1)` 改为 `reservation.setApprovalStatus(0)`。

2. **密码加密**：系统使用 BCrypt 算法加密用户密码。初始化用户密码使用加密后的字符串存储。

3. **JWT Token**：登录成功后返回的 JWT Token 有效期为 24 小时，过期后需要重新登录。

4. **CORS 配置**：后端已配置跨域支持，前端开发环境通过 Vite 代理访问后端 API。

## 许可证

MIT License
