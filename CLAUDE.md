# CLAUDE.md

## 项目概览

Tails 是一个面向培训机构场景的双端学员管理系统，采用前后端分离架构，包含：

- `tails-admin/`：Spring Boot 3.4.7 后端服务，Java 17
- `ui/`：Vue 3 + Vite + Element Plus Web 管理端
- `wechat-miniapp/`：微信小程序学生端
- `项目详情/`：项目说明、答辩材料与补充文档

系统核心业务覆盖：

- 学员/员工/班级基础管理
- 考勤与请假
- 论坛互动
- 学习站视频管理与学习进度追踪
- 数据导出
- 系统监控
- AI 助手扩展

## 仓库结构

```text
Tails/
├── tails-admin/                 # Spring Boot 后端
├── ui/                          # Vue 3 Web 管理端
├── wechat-miniapp/              # 微信小程序学生端
├── 项目详情/                     # 项目文档
├── .claude/                     # Claude/Cursor 相关配置
└── CLAUDE.md                    # 本文件
```

## 技术栈

### 后端

- Java 17
- Spring Boot 3.4.7
- MyBatis
- MySQL
- Redis
- JWT
- PageHelper
- WebSocket
- Spring Actuator
- Apache POI
- OSHI
- SpringDoc OpenAPI / Swagger UI
- 阿里云 OSS SDK
- OkHttp

### Web 管理端

- Vue 3
- Vite 3
- Element Plus
- Pinia
- Vue Router
- Axios
- ECharts
- ESLint + Prettier

### 微信小程序

- 微信小程序原生框架
- JavaScript
- WXML / WXSS

## 运行方式

### 1. 启动后端

```bash
cd tails-admin
mvn spring-boot:run
```

默认端口：`8081`

可用地址：

- API：`http://localhost:8081`
- Swagger UI：`http://localhost:8081/swagger-ui.html`
- OpenAPI：`http://localhost:8081/v3/api-docs`

### 2. 启动 Web 管理端

```bash
cd ui
npm install
npm run dev
```

### 3. 启动微信小程序

使用微信开发者工具导入 `wechat-miniapp/`。

当前小程序全局配置中的后端地址位于 `wechat-miniapp/app.js`：

- `baseUrl: "http://localhost:8081"`

如果联调环境变化，优先检查这里。

## 开发约定

### 后端约定

- 项目使用 Spring Boot + MyBatis 的典型分层结构：`controller` / `service` / `mapper` / `pojo` / `config` / `utils`
- 认证采用 JWT + Redis
- 接口文档使用 SpringDoc OpenAPI
- 导出能力依赖 Apache POI
- 监控能力依赖 Actuator + OSHI

### 前端约定

- `ui/` 为管理端
- `wechat-miniapp/` 为学生端，不要与 Web 管理端混淆
- 学习站相关逻辑在两个前端都有实现：
  - 管理端：学习统计、学习明细查看
  - 小程序端：视频播放、断点续播、进度同步

### 学习站进度相关

该项目的重要特色是学习进度闭环：

- 小程序侧会缓存学习进度
- 学生播放视频时会向后端同步进度
- 管理端可查看学习人数、平均进度、已完成情况和学员明细

修改学习站逻辑时，需同时关注：

- 小程序播放页
- 小程序本地进度缓存工具
- 管理端学习站列表/详情展示
- 后端进度上报与查询接口
- 数据表 `sys_video_study_progress`

## 关键目录提示

### 后端

- `tails-admin/src/main/java/`：Java 源码
- `tails-admin/src/main/resources/`：配置与 SQL
- `tails-admin/pom.xml`：Maven 依赖配置

### Web 管理端

- `ui/src/views/`：页面
- `ui/src/api/`：接口封装
- `ui/src/utils/`：工具函数
- `ui/package.json`：前端依赖与脚本

### 微信小程序

- `wechat-miniapp/app.js`：全局启动逻辑、登录态恢复、`baseUrl`
- `wechat-miniapp/app.json`：页面注册与 tabBar
- `wechat-miniapp/pages/student/home/`：首页
- `wechat-miniapp/pages/student/study/`：学习站列表
- `wechat-miniapp/pages/student/study-play/`：视频播放与进度同步
- `wechat-miniapp/pages/student/leave/`：请假申请
- `wechat-miniapp/pages/student/forum/`：论坛
- `wechat-miniapp/pages/student/profile/`：个人中心

## 修改本项目时的建议

1. 优先判断需求影响的是：后端、Web 管理端、小程序端，还是三者联动。
2. 涉及“学生侧功能”时，优先检查 `wechat-miniapp/` 而不是 `ui/`。
3. 涉及“后台运营/统计/审核”时，优先检查 `ui/` 和 `tails-admin/`。
4. 涉及学习站、论坛、请假、考勤等模块时，注意系统存在双端协同。
5. 修改接口字段前，确认 Web 管理端与小程序端是否都在消费该接口。
6. 若新增接口，建议保持现有返回风格一致，并确保 Swagger 可见。

## 常用检查清单

### 后端改动后

- 是否能通过 Maven 编译
- Controller / Service / Mapper / SQL 是否一致
- JWT / token 拦截是否受影响
- Swagger 文档是否正常

### Web 管理端改动后

- `npm run build` 是否通过
- 相关页面是否存在 ESLint 问题
- API 字段映射是否与后端一致

### 小程序改动后

- 页面路径是否已在 `app.json` 注册
- `wx.request` 相关请求是否正确携带 token
- 登录态恢复是否受影响
- 视频播放/进度缓存逻辑是否被破坏

## 对 Claude 的工作指引

在本仓库协作时，请默认遵守以下原则：

- 先阅读相关模块，再做修改
- 不要把 Web 管理端和微信小程序学生端混为一谈
- 涉及学习站功能时，优先检查是否存在前后端双向联动
- 保持现有代码风格，避免大范围无关重构
- 非必要不要改动配置、端口、接口前缀和登录态存储方式
- 若变更接口或数据结构，需评估对 `ui/` 与 `wechat-miniapp/` 的兼容性

## 文档参考

仓库内已有较完整的项目说明文档，可作为后续理解业务的补充来源：

- `项目详情/Tails_项目完整技术文档.md`
- `项目详情/Tails_毕设高分优化指南.md`
- `项目详情/论文补充.md`
- `项目详情/开题报告_正式版.md`

## 当前已确认的重要事实

- 小程序 tab 页面包括：首页、学习站、请假申请、论坛、个人信息
- 小程序启动时会恢复本地 `loginUser` 与 token
- 小程序默认请求后端地址为 `http://localhost:8081`
- Web 管理端使用 Vue 3 + Element Plus
- 后端 Maven 工程 artifact 为 `org.tails:tails`

如果后续仓库结构或启动方式发生变化，请同步更新本文件。
