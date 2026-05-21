# Tails 培训机构学员管理系统 — 完整技术文档

> 本文档供 AI（豆包）学习使用，涵盖项目全部技术细节，可用于回答毕设答辩、代码理解、功能实现等相关问题。

---

## 一、项目概述

**Tails** 是一个面向培训机构场景的**双端学员管理系统**，采用前后端分离架构。

### 三端架构

| 端 | 技术栈 | 用途 |
|---|---|---|
| 后端服务 | Spring Boot 3.4.7 + MyBatis + MySQL + Redis | 提供 RESTful API |
| Web 管理端 | Vue 3 + Vite + Element Plus | 管理员/教师使用的后台管理界面 |
| 微信小程序 | 微信原生框架 (WXML/WXSS/JS) | 学生使用的移动端 |

### 核心业务模块

1. **学员管理** — 学生信息 CRUD、班级分配
2. **员工管理** — 教职工信息管理、部门分配
3. **班级管理** — 班级创建、班主任指定、学科设置
4. **部门管理** — 机构内部部门组织
5. **考勤管理** — 学生签到/签退、迟到/缺勤统计
6. **请假管理** — 学生请假申请、审批流程
7. **论坛互动** — 发帖、评论、点赞、通知
8. **学习站** — 视频课程管理、播放进度同步、学习统计
9. **数据报表** — 员工/学生数据统计、ECharts 可视化
10. **学生画像** — 学生综合信息展示、预警机制
11. **系统监控** — 服务器 CPU/内存/磁盘监控（OSHI）
12. **数据导出** — Excel/PDF 导出（Apache POI / OpenPDF）
13. **AI 助手** — 集成 DeepSeek 大模型的智能问答
14. **公告管理** — 系统公告发布
15. **权限管理** — 基于 RBAC 的权限控制（超级管理员/普通员工/学员）
16. **操作日志** — 关键操作审计日志

---

## 二、技术栈详解

### 后端 (tails-admin)

| 技术 | 版本 | 用途 |
|---|---|---|
| Java | 17 | 编程语言 |
| Spring Boot | 3.4.7 | 应用框架 |
| MyBatis | 3.0.4 | ORM 持久层 |
| MySQL | 8.0.42 | 关系型数据库 |
| Redis | - | Token 存储、缓存 |
| JWT (jjwt) | 0.9.1 | 身份认证令牌 |
| PageHelper | 1.4.7 | MyBatis 分页插件 |
| SpringDoc OpenAPI | 2.3.0 | Swagger UI 接口文档 |
| Apache POI | 5.2.3 | Excel 导出 |
| OpenPDF | 1.3.30 | PDF 导出 |
| OSHI | 6.4.0 | 系统监控（CPU/内存/磁盘） |
| 阿里云 OSS SDK | 3.17.4 | 文件上传（头像、视频） |
| OkHttp | 4.10.0 | HTTP 客户端（调用 AI API） |
| WebSocket | - | 实时通信 |
| Spring Actuator | - | 应用健康监控 |
| Lombok | 1.18.30 | 简化 Java 代码 |
| Jackson JSR310 | - | LocalDateTime JSON 序列化 |

### Web 管理端 (ui)

| 技术 | 版本 | 用途 |
|---|---|---|
| Vue | 3.2.38 | 前端框架 |
| Vite | 3.0.9 | 构建工具 |
| Element Plus | 2.4.4 | UI 组件库 |
| Pinia | 2.0.21 | 状态管理 |
| Vue Router | 4.1.5 | 路由管理 |
| Axios | 1.7.2 | HTTP 请求 |
| ECharts | 5.5.1 | 数据可视化图表 |

### 微信小程序 (wechat-miniapp)

| 技术 | 用途 |
|---|---|
| 微信原生框架 | 小程序开发 |
| WXML / WXSS | 页面结构与样式 |
| JavaScript | 业务逻辑 |

---

## 三、项目目录结构

```
D:\student\java\tails\
├── tails-admin/                    # Spring Boot 后端
│   ├── src/main/java/org/lj/tails/
│   │   ├── anno/                   # 自定义注解
│   │   ├── aspect/                 # AOP 切面（操作日志）
│   │   ├── config/                 # 配置类
│   │   │   ├── AiModelConfig.java      # AI 模型配置
│   │   │   ├── PageHelperConfig.java   # 分页配置
│   │   │   ├── RedisConfig.java        # Redis 配置
│   │   │   ├── SwaggerConfig.java      # Swagger 配置
│   │   │   ├── WebConfig.java          # Web 配置（拦截器注册）
│   │   │   └── WebSocketConfig.java    # WebSocket 配置
│   │   ├── controller/             # 控制器层（25个）
│   │   ├── exception/              # 全局异常处理
│   │   ├── filter/                 # 过滤器（TokenFilter）
│   │   ├── Interceptor/            # 拦截器（TokenInterceptor）
│   │   ├── mapper/                 # MyBatis Mapper 接口（20个）
│   │   ├── pojo/                   # 实体类/DTO/VO（50+个）
│   │   ├── service/                # 业务逻辑层（16个）
│   │   │   └── Impl/               # 服务实现类
│   │   ├── utils/                  # 工具类
│   │   └── websocket/              # WebSocket 处理
│   ├── src/main/resources/
│   │   ├── application.yml         # 主配置（激活 dev）
│   │   └── application-dev.yml     # 开发环境配置
│   └── pom.xml                     # Maven 依赖
│
├── ui/                             # Vue 3 Web 管理端
│   ├── src/
│   │   ├── api/                    # 接口封装（15个文件）
│   │   ├── assets/                 # 静态资源
│   │   ├── components/             # 公共组件
│   │   ├── router/                 # 路由配置
│   │   ├── stores/                 # Pinia 状态管理
│   │   ├── utils/                  # 工具函数
│   │   └── views/                  # 页面视图（18个模块）
│   ├── package.json
│   └── vite.config.js
│
├── wechat-miniapp/                 # 微信小程序学生端
│   ├── app.js                      # 全局逻辑、登录态、baseUrl
│   ├── app.json                    # 页面注册、tabBar
│   ├── app.wxss                    # 全局样式
│   ├── pages/
│   │   ├── login/                  # 登录页
│   │   └── student/
│   │       ├── home/               # 首页
│   │       ├── study/              # 学习站列表
│   │       ├── study-play/         # 视频播放（断点续播）
│   │       ├── leave/              # 请假申请
│   │       ├── forum/              # 论坛
│   │       ├── forum-detail/       # 帖子详情
│   │       ├── ai-chat/            # AI 助手
│   │       └── profile/            # 个人中心
│   ├── components/                 # 公共组件
│   └── utils/                      # 工具函数
│
├── sql/
│   └── tails.sql                   # 完整数据库建表脚本
│
├── AGENTS.md                       # 项目说明（给 AI 用）
├── CLAUDE.md                       # Claude 配置
└── 时序图.md                       # 业务时序图
```

---

## 四、数据库设计

### 数据库名：`tails`，字符集：`utf8mb4`

### 4.1 核心业务表

#### student（学生表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| name | varchar(10) | 学生姓名 |
| no | char(10) | 学号 |
| gender | tinyint unsigned | 性别（1男 2女） |
| phone | varchar(11) | 手机号 |
| id_card | char(18) | 身份证号 |
| is_college | tinyint unsigned | 是否大专（1是 0否） |
| address | varchar(100) | 地址 |
| degree | tinyint unsigned | 学历（1本科 2专科 等） |
| graduation_date | date | 毕业日期 |
| clazz_id | int unsigned | 班级ID（外键→clazz） |
| username | varchar(20) | 登录用户名 |
| password | varchar(32) | 登录密码（MD5） |
| violation_count | tinyint unsigned | 违纪次数 |
| violation_score | tinyint unsigned | 违纪扣分 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

#### emp（员工表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| username | varchar(20) | 登录用户名 |
| password | varchar(32) | 密码（MD5） |
| name | varchar(10) | 姓名 |
| gender | tinyint unsigned | 性别 |
| phone | char(11) | 手机号 |
| job | tinyint unsigned | 职位编码 |
| salary | int unsigned | 薪资 |
| image | varchar(255) | 头像URL（阿里云OSS） |
| entry_date | date | 入职日期 |
| dept_id | int unsigned | 部门ID（外键→dept） |
| clazz_id | int unsigned | 负责班级ID |
| role_type | varchar(50) | 角色类型（超级管理员/普通员工） |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

#### clazz（班级表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| name | varchar(30) | 班级名称 |
| room | varchar(20) | 教室 |
| begin_date | date | 开班日期 |
| end_date | date | 结班日期 |
| master_id | int unsigned | 班主任ID（外键→emp） |
| subject | tinyint unsigned | 学科编码 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

#### dept（部门表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| name | varchar(10) | 部门名称 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

### 4.2 考勤与请假表

#### attendance（考勤记录表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| student_id | int unsigned | 学生ID |
| student_name | varchar(10) | 学生姓名 |
| clazz_name | varchar(30) | 班级名称 |
| attendance_date | date | 考勤日期 |
| check_in_time | datetime | 签到时间 |
| check_out_time | datetime | 签退时间 |

索引：`idx_student_date(student_id, attendance_date)`

#### attendance_config（考勤配置表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| work_start_time | varchar(10) | 上班时间（如 09:00） |
| work_end_time | varchar(10) | 下班时间（如 18:00） |

#### leave_apply（请假申请表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| student_id | int unsigned | 学生ID |
| student_name | varchar(10) | 学生姓名 |
| start_time | datetime | 请假开始时间 |
| end_time | datetime | 请假结束时间 |
| reason | varchar(500) | 请假原因 |
| status | tinyint unsigned | 状态（0待审批 1已通过 2已驳回） |
| create_time | datetime | 创建时间 |

### 4.3 论坛表

#### forum_post（论坛帖子表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int, PK, 自增 | 主键 |
| title | varchar(200) | 帖子标题 |
| content | text | 帖子内容 |
| student_id | int | 发帖学生ID |
| student_name | varchar(100) | 发帖学生姓名 |
| category_id | int | 分类ID（外键→forum_category） |
| images | text | 图片URL列表 |
| view_count | int | 浏览数 |
| comment_count | int | 评论数 |
| like_count | int | 点赞数 |
| status | int | 状态（1正常 0隐藏） |
| is_top | tinyint | 是否置顶 |
| is_essence | tinyint | 是否精华 |
| create_time | datetime | 创建时间 |
| update_time | datetime | 更新时间 |

#### forum_category（论坛分类表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| name | varchar(50) | 分类名称 |
| display_order | int unsigned | 显示排序 |
| create_time | datetime | 创建时间 |

默认分类：学习资源、生活日常、失物招领、灌水

#### forum_comment（论坛评论表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| post_id | int unsigned | 帖子ID |
| parent_id | int unsigned | 父评论ID（支持嵌套回复） |
| content | text | 评论内容 |
| image | varchar(255) | 评论图片 |
| student_id | int unsigned | 评论学生ID |
| student_name | varchar(10) | 评论学生姓名 |
| reply_to_user_id | int unsigned | 被回复用户ID |
| reply_to_user_name | varchar(20) | 被回复用户名 |
| create_time | datetime | 创建时间 |
| status | int | 状态 |

#### forum_like（论坛点赞表）

记录学生对帖子的点赞关系。

#### forum_notification（论坛通知表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int unsigned, PK, 自增 | 主键 |
| user_id | int unsigned | 接收通知的用户ID |
| type | varchar(20) | 通知类型（comment/like） |
| post_id | int unsigned | 相关帖子ID |
| comment_id | int unsigned | 相关评论ID |
| from_user_id | int unsigned | 触发通知的用户ID |
| from_user_name | varchar(20) | 触发通知的用户名 |
| content_preview | varchar(120) | 内容预览 |
| is_read | tinyint | 是否已读 |
| create_time | datetime | 创建时间 |

#### forum_student_permission / forum_user_permission（论坛权限表）

控制学生/用户的论坛访问权限。

### 4.4 学习站表

#### sys_video_category（视频分类表）

视频课程的分类管理。

#### sys_video_info（视频信息表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int, PK, 自增 | 主键 |
| title | varchar | 视频标题 |
| url | varchar | 视频URL（阿里云OSS） |
| category_id | int | 分类ID |
| cover_url | varchar | 封面图URL |
| duration | int | 视频时长（秒） |
| 其他字段 | - | 描述、排序等 |

#### sys_video_study_progress（学习进度表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int, PK, 自增 | 主键 |
| student_id | int | 学生ID |
| video_id | int | 视频ID |
| progress | int | 播放进度（秒） |
| completed | tinyint | 是否完成 |
| update_time | datetime | 更新时间 |

**关键逻辑：** 小程序播放视频时实时上报进度 → 后端更新此表 → 管理端可查看学习统计。

### 4.5 系统管理表

#### notice（公告表）

| 字段 | 类型 | 说明 |
|---|---|---|
| id | int, PK, 自增 | 主键 |
| title | varchar(50) | 公告标题 |
| content | text | 公告内容 |
| create_user_id | int | 创建者ID |
| create_user_name | varchar(50) | 创建者姓名 |
| create_time | datetime | 创建时间 |
| status | tinyint | 状态 |

#### operate_log（操作日志表）

通过 AOP 切面自动记录关键操作（增删改）的日志。

#### performance_log（绩效日志表）

记录员工/学生的绩效数据。

#### super_admin（超级管理员表）

独立的超级管理员账号表，与普通员工表分离。

#### permission / role_permission（权限表）

RBAC 权限模型，控制菜单和按钮级别的访问权限。

---

## 五、后端架构详解

### 5.1 分层架构

```
Controller（控制器） → Service（业务逻辑） → Mapper（数据访问） → MySQL
       ↑                    ↑
  接收HTTP请求          事务管理、业务编排
```

### 5.2 认证流程

1. **登录：** 用户提交 username/password → 后端校验 → 生成 JWT Token → 存入 Redis → 返回 Token + 用户信息
2. **请求认证：** 前端请求携带 Token → TokenFilter 拦截 → 从 Redis 验证 Token 有效性 → 解析用户信息
3. **登出：** 前端请求登出 → 后端删除 Redis 中的 Token

**Token 存储：** Redis，key 为 token 字符串，value 为用户信息。

### 5.3 控制器清单（25个）

| 控制器 | 路径前缀 | 功能 |
|---|---|---|
| LoginController | /login | 登录、登出 |
| StudentController | /student | 学生 CRUD |
| EmpController | /emp | 员工 CRUD |
| ClassController | /clazz | 班级管理 |
| DeptController | /dept | 部门管理 |
| AttendanceController | /attendance | 考勤管理 |
| LeaveController | /leave | 请假管理 |
| ForumController | /forum | 论坛（学生端） |
| AdminForumController | /admin/forum | 论坛管理（管理端） |
| PostAdminController | /admin/post | 帖子管理 |
| CommentAdminController | /admin/comment | 评论管理 |
| NoticeController | /notice | 公告管理 |
| VideoAdminController | /admin/video | 视频管理（管理端） |
| VideoStudentController | /student/video | 视频学习（学生端） |
| ReportController | /report | 数据报表 |
| EmpReportController | /report/emp | 员工报表 |
| PortraitController | /portrait | 学生画像 |
| MonitorController | /monitor | 系统监控 |
| CoreAdminController | /core-admin | 超级管理员管理 |
| LogController | /log | 操作日志 |
| ExportController | /export | 数据导出 |
| UploadController | /upload | 文件上传 |
| AIController | /ai | AI 助手 |
| WeatherController | /weather | 天气查询 |
| PerformanceController | /performance | 绩效管理 |

### 5.4 服务层清单（16个）

| 服务 | 职责 |
|---|---|
| EmpService | 员工管理、登录验证 |
| StudentService | 学生管理 |
| ClassService | 班级管理 |
| DeptService | 部门管理 |
| AttendanceService | 考勤签到/签退 |
| LeaveService | 请假申请/审批 |
| NoticeService | 公告管理 |
| VideoService | 视频管理、进度同步 |
| ReportService | 数据统计报表 |
| PortraitService | 学生画像 |
| ExportService | Excel/PDF 导出 |
| TokenService | Token 生成/验证/删除 |
| SuperAdminService | 超级管理员管理 |
| PermissionService | 权限管理 |
| OperateLogService | 操作日志 |

### 5.5 配置类

| 配置类 | 作用 |
|---|---|
| WebConfig | 注册拦截器、CORS 配置 |
| RedisConfig | Redis 序列化配置 |
| PageHelperConfig | 分页插件配置 |
| SwaggerConfig | Swagger UI 配置 |
| WebSocketConfig | WebSocket 端点注册 |
| AiModelConfig | AI 模型 API 配置 |

### 5.6 AOP 切面

通过自定义注解 + AOP 实现操作日志自动记录。在 Controller 方法上添加注解，切面自动捕获：
- 操作人
- 操作类型（增/删/改）
- 操作模块
- 请求参数
- 响应结果
- 操作时间

---

## 六、Web 管理端详解

### 6.1 路由结构

```
/login                    → 登录页
/                         → 主布局（侧边栏 + 顶部导航）
  /index                  → 首页（数据概览）
  /dept                   → 部门管理
  /clazz                  → 班级管理
  /emp                    → 员工管理
  /stu                    → 学生管理
  /attendance             → 考勤管理
  /log                    → 操作日志
  /report/emp             → 员工报表
  /report/stu             → 学生报表
  /portrait               → 学生画像
  /admin/study            → 学习站管理
  /forum                  → 论坛管理
  /notice                 → 公告管理
  /monitor                → 系统监控（超级管理员）
  /core-admin             → 核心管理员管理（超级管理员）

/student                  → 学生端布局
  /student/home           → 学生首页
  /student/study          → 学习站
  /student/forum          → 论坛
  /student/leave          → 请假
  /student/profile        → 个人中心
  /student/study/play/:id → 视频播放
  /student/forum/post/:id → 帖子详情
  /student/forum/create   → 发帖
  /student/forum/mine     → 我的帖子
  /student/ai-chat        → AI 助手
```

### 6.2 权限控制

**路由守卫（router/index.js）：**
- 未登录 → 跳转 /login
- 学员角色 → 只能访问 /student/* 路径
- 员工角色 → 根据 permissions 数组控制菜单访问
- 超级管理员 → 可访问 /monitor 和 /core-admin

**权限字段：**
- `role`: "学员" 或其他
- `roleType`: "超级管理员" 或 "普通员工"
- `permissions`: 权限字符串数组，如 ["dept_manage", "emp_manage", "stu_manage"]

### 6.3 API 封装层（ui/src/api/）

| 文件 | 对应后端 |
|---|---|
| login.js | /login |
| stu.js | /student |
| emp.js | /emp |
| clazz.js | /clazz |
| dept.js | /dept |
| report.js | /report |
| portrait.js | /portrait |
| study.js | /student/video |
| forum.js | /forum |
| notice.js | /notice |
| log.js | /log |
| monitor.js | /monitor |
| coreAdmin.js | /core-admin |
| export.js | /export |
| studentMobile.js | 学生端移动端接口 |

### 6.4 状态管理（Pinia）

- `counter.js` — 通用计数器
- `permission.js` — 权限状态管理

---

## 七、微信小程序详解

### 7.1 全局配置（app.js）

```javascript
App({
  globalData: {
    baseUrl: "http://localhost:8081",  // 后端地址
    loginUser: null,                    // 登录用户信息
    token: ""                           // JWT Token
  }
})
```

### 7.2 页面结构

| 页面 | 路径 | 功能 |
|---|---|---|
| 登录 | /pages/login/index | 学生登录 |
| 首页 | /pages/student/home | 数据概览、快捷入口 |
| 学习站 | /pages/student/study | 视频课程列表 |
| 视频播放 | /pages/student/study-play | 视频播放、断点续播 |
| 请假申请 | /pages/student/leave | 提交请假 |
| 论坛 | /pages/student/forum | 浏览帖子、发帖 |
| 帖子详情 | /pages/student/forum-detail | 查看帖子、评论 |
| AI 助手 | /pages/student/ai-chat | 智能问答 |
| 个人中心 | /pages/student/profile | 个人信息 |

### 7.3 TabBar

小程序底部有 5 个 Tab：
1. 首页
2. 学习站
3. 请假
4. 论坛
5. 我的

### 7.4 登录态管理

1. 小程序启动时（onLaunch）从本地存储恢复 `loginUser` 和 `token`
2. 登录成功后调用 `setLoginUser()` 保存到 globalData 和 localStorage
3. 所有 API 请求在 header 中携带 `token`
4. 登出时调用 `clearLoginUser()` 清除所有状态

### 7.5 学习站进度同步

**核心闭环：**
1. 学生在小程序播放视频
2. 播放过程中定期上报进度到后端（`POST /student/video/progress`）
3. 后端更新 `sys_video_study_progress` 表
4. 小程序本地也缓存进度（用于断点续播）
5. 管理端可查看每个学生的学习进度、完成情况

---

## 八、关键业务流程

### 8.1 学生登录流程

```
学生输入用户名密码
    → POST /login
    → StudentService.login()
    → 校验 username + password (MD5)
    → 生成 JWT Token
    → Token 存入 Redis (key=token, value=学生信息)
    → 返回 { token, user: { id, name, role:"学员", ... } }
    → 前端保存到 localStorage
```

### 8.2 员工登录流程

```
员工输入用户名密码
    → POST /login
    → EmpService.login()
    → 校验 username + password
    → 查询 role_type（超级管理员/普通员工）
    → 查询权限列表 permissions
    → 生成 JWT Token
    → 返回 { token, user: { id, name, role, roleType, permissions } }
```

### 8.3 考勤流程

```
学生扫码/点击签到
    → POST /attendance/check-in
    → 记录 student_id, attendance_date, check_in_time
    → 判断是否迟到（对比 attendance_config 的 work_start_time）

学生签退
    → POST /attendance/check-out
    → 更新 check_out_time
```

### 8.4 请假审批流程

```
学生提交请假
    → POST /leave/apply
    → 插入 leave_apply（status=0 待审批）

管理员审批
    → PUT /leave/approve/{id}
    → 更新 status（1通过 / 2驳回）
```

### 8.5 论坛发帖流程

```
学生发帖
    → POST /forum/post
    → 插入 forum_post
    → 返回帖子详情

其他学生评论
    → POST /forum/comment
    → 插入 forum_comment
    → 更新 forum_post.comment_count
    → 插入 forum_notification（通知发帖人）

其他学生点赞
    → POST /forum/like
    → 插入 forum_like
    → 更新 forum_post.like_count
    → 插入 forum_notification
```

---

## 九、接口文档

项目集成了 **SpringDoc OpenAPI**，启动后端后可访问：

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`

### 主要接口分组

| 分组 | 接口前缀 | 说明 |
|---|---|---|
| 01-登录认证 | /login | 登录、登出 |
| 02-学生管理 | /student | 学生 CRUD |
| 03-员工管理 | /emp | 员工 CRUD |
| 04-班级管理 | /clazz | 班级 CRUD |
| 05-部门管理 | /dept | 部门 CRUD |
| 06-考勤管理 | /attendance | 签到/签退/统计 |
| 07-请假管理 | /leave | 请假申请/审批 |
| 08-公告管理 | /notice | 公告 CRUD |
| 09-论坛管理 | /forum, /admin/forum | 发帖/评论/管理 |
| 10-学习站 | /student/video, /admin/video | 视频/进度 |
| 11-数据报表 | /report | 统计图表 |
| 12-学生画像 | /portrait | 画像查询 |
| 13-系统监控 | /monitor | 服务器状态 |
| 14-数据导出 | /export | Excel/PDF |
| 15-AI助手 | /ai | 智能问答 |

---

## 十、配置文件说明

### application.yml

```yaml
spring:
  profiles:
    active: dev    # 激活开发环境配置
```

### application-dev.yml 关键配置

```yaml
server:
  port: 8081                    # 服务端口

spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/tails
    username: root
    password: 123456
  redis:
    host: 127.0.0.1
    port: 6379
    database: 0

mybatis:
  configuration:
    map-underscore-to-camel-case: true   # 驼峰命名转换

pagehelper:
  helper-dialect: mysql

aliyun:
  oss:
    endpoint: https://oss-cn-beijing.aliyuncs.com
    bucketName: java-kay
    region: cn-beijing

ai:
  models:
    deepseek:
      api-key: your-deepseek-api-key-here
      api-url: https://api.deepseek.com/v1/chat/completions
      model: deepseek-v4-flash
```

---

## 十一、运行与部署

### 启动后端

```bash
cd tails-admin
mvn spring-boot:run
# 或
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

启动后访问：
- API: http://localhost:8081
- Swagger: http://localhost:8081/swagger-ui.html

### 启动 Web 管理端

```bash
cd ui
npm install
npm run dev
```

### 启动微信小程序

使用微信开发者工具导入 `wechat-miniapp/` 目录。

### 前置依赖

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis
- Node.js 16+

---

## 十二、技术亮点（答辩重点）

### 1. 前后端分离架构
- 后端提供 RESTful API，前端通过 Axios 调用
- 三端独立开发部署，解耦清晰

### 2. JWT + Redis 双重认证
- JWT 无状态令牌 + Redis 有状态存储
- 支持主动登出（删除 Redis 中的 Token）
- 支持 Token 过期自动失效

### 3. RBAC 权限模型
- 超级管理员 / 普通员工 / 学员 三级角色
- 菜单级别 + 按钮级别的权限控制
- 前端路由守卫 + 后端接口拦截双重保障

### 4. 学习进度闭环
- 小程序播放 → 实时上报 → 后端存储 → 管理端查看
- 本地缓存 + 云端同步，支持断点续播

### 5. AOP 操作日志
- 自定义注解 + AOP 切面
- 自动记录关键操作，无需手动打日志

### 6. 系统监控
- 基于 OSHI 获取真实服务器信息
- CPU、内存、磁盘使用率实时监控

### 7. 多格式数据导出
- Apache POI 导出 Excel
- OpenPDF 导出 PDF
- 支持员工/学生数据导出

### 8. AI 智能助手
- 集成 DeepSeek 大模型
- OkHttp 调用 AI API
- 支持上下文对话

### 9. WebSocket 实时通信
- 支持实时消息推送
- 论坛通知等场景

### 10. 阿里云 OSS 集成
- 头像、视频等文件上传
- 签名直传，减轻服务器压力

---

## 十三、常见答辩问题预备

### Q: 为什么选择前后端分离？
**A:** 前后端分离可以并行开发，提高效率；后端只提供 API，可被 Web 端、小程序端、甚至移动端复用；部署灵活，前端可以独立更新。

### Q: JWT 和 Session 的区别？为什么选 JWT？
**A:** Session 存储在服务器端，有状态；JWT 存储在客户端，无状态。JWT 适合分布式系统，不需要服务端存储会话。本项目用 Redis 存储 Token，兼顾了 JWT 的无状态特性和服务端可控性。

### Q: 如何实现权限控制？
**A:** 采用 RBAC 模型，用户关联角色，角色关联权限。登录时返回权限列表，前端根据权限动态渲染菜单和路由守卫，后端通过拦截器验证接口权限。

### Q: 学习站进度同步的实现？
**A:** 小程序播放视频时定时上报进度到后端，后端更新数据库。小程序同时在本地缓存进度，实现断点续播。管理端通过接口查询进度数据进行统计展示。

### Q: 如何保证数据安全？
**A:** 1) 密码 MD5 加密存储；2) JWT Token 认证；3) 接口拦截器验证；4) 前端路由守卫；5) 超级管理员独立管理。

### Q: 为什么用 Redis 存 Token？
**A:** 1) 支持主动登出（删除 Token）；2) 支持 Token 黑名单；3) 读取速度快；4) 支持过期时间。

### Q: 分页怎么实现的？
**A:** 使用 PageHelper 插件，在 Mapper 查询前设置 PageHelper.startPage(pageNum, pageSize)，插件自动拦截 SQL 添加 LIMIT 子句，返回 PageInfo 对象包含分页信息。

### Q: 文件上传怎么做的？
**A:** 前端获取阿里云 OSS 签名后直传 OSS，不经过后端服务器，减轻服务器压力。后端只负责生成上传签名和保存文件 URL。

---

## 十四、数据库 ER 关系

```
dept (1) ──── (N) emp
clazz (1) ──── (N) student
emp (1) ──── (N) clazz (作为班主任)
student (1) ──── (N) attendance
student (1) ──── (N) leave_apply
student (1) ──── (N) forum_post
student (1) ──── (N) forum_comment
forum_category (1) ──── (N) forum_post
forum_post (1) ──── (N) forum_comment
forum_post (1) ──── (N) forum_like
student (1) ──── (N) sys_video_study_progress
sys_video_info (1) ──── (N) sys_video_study_progress
```

---

> **文档生成时间：** 2026-05-21
> **项目路径：** D:\student\java\tails
> **数据库：** tails (MySQL 8.0)
> **后端端口：** 8081
