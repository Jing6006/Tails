# Tails 培训管理系统

> 一个面向培训机构、课程学习和学生服务场景的全栈管理系统。项目包含 Spring Boot 后端、Vue 管理端与微信小程序学生端，覆盖学员管理、考勤签到、请假审批、学习站、论坛互动、数据看板与 AI 助手等核心能力。

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-17-007396?style=flat-square" />
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.4.7-6DB33F?style=flat-square" />
  <img alt="Vue" src="https://img.shields.io/badge/Vue-3-42B883?style=flat-square" />
  <img alt="Vite" src="https://img.shields.io/badge/Vite-3-646CFF?style=flat-square" />
  <img alt="MySQL" src="https://img.shields.io/badge/MySQL-8.x-4479A1?style=flat-square" />
  <img alt="Redis" src="https://img.shields.io/badge/Redis-Ready-DC382D?style=flat-square" />
  <img alt="Mini Program" src="https://img.shields.io/badge/WeChat-Mini%20Program-07C160?style=flat-square" />
</p>

## 项目定位

Tails 是一个毕业设计友好、功能完整、结构清晰的培训管理系统。它不是单一后台模板，而是围绕“培训机构日常运营”做了完整业务闭环：

- 管理端负责学员、员工、班级、课程、考勤、请假、论坛、报表与系统监控。
- 学生端提供微信小程序与 Web 学生主页，用于签到、学习视频、申请请假、参与论坛和查看个人数据。
- 后端统一承载认证、权限、数据查询、导出、WebSocket 通知、AI 助手、位置签到校验等能力。

适合作为：

- Java Web / Spring Boot 毕设项目
- 前后端分离系统练手项目
- Vue 3 + Element Plus 管理端示例
- 微信小程序与 Spring Boot 联调案例
- 培训机构 / 教务管理系统二次开发基础

## 核心功能

| 模块 | 能力说明 |
| --- | --- |
| 账号与权限 | 登录认证、JWT、Redis 会话、角色权限、菜单权限控制 |
| 学员管理 | 学员档案、班级归属、违纪分、画像统计 |
| 员工管理 | 员工信息、部门管理、岗位与基础资料维护 |
| 班级管理 | 班级列表、班级学员、班级数据统计 |
| 考勤签到 | 普通签到、位置签到、高德定位校验、签到/签退记录、月度统计 |
| 请假审批 | 学生提交请假、管理端审批、WebSocket 实时提醒 |
| 学习站 | 视频课程、学习进度、断点续播、完成率统计 |
| 论坛互动 | 帖子、评论、点赞、收藏、学生交流社区 |
| 数据看板 | ECharts 图表、运营概览、业务指标汇总 |
| 数据导出 | 考勤、学员等数据 Excel 导出 |
| AI 助手 | 管理端智能问答与业务数据辅助分析 |
| 系统监控 | Actuator、OSHI、服务运行状态与基础资源监控 |

## 技术架构

```text
Tails
├── tails-admin/          Spring Boot 后端服务
├── ui/                   Vue 3 Web 管理端与学生 Web 页面
├── wechat-miniapp/       微信小程序学生端
├── sql/                  初始化 SQL 与升级脚本
└── 项目详情/              项目文档、答辩资料、论文补充材料
```

### 后端

- Java 17
- Spring Boot 3.4.7
- MyBatis + PageHelper
- MySQL
- Redis
- JWT
- WebSocket
- SpringDoc OpenAPI / Swagger UI
- Apache POI
- OSHI
- 阿里云 OSS SDK
- OkHttp

### Web 管理端

- Vue 3
- Vite 3
- Element Plus
- Vue Router
- Pinia
- Axios
- ECharts
- ESLint + Prettier

### 微信小程序

- 微信小程序原生框架
- JavaScript
- WXML / WXSS
- `wx.request` 请求封装
- `wx.getLocation` 位置签到

## 快速启动

### 1. 准备环境

建议版本：

- JDK 17
- Maven 3.8+
- Node.js 16+
- MySQL 8.x
- Redis 6+
- 微信开发者工具

### 2. 初始化数据库

先创建数据库，再导入 SQL：

```sql
CREATE DATABASE tails DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

```bash
mysql -u root -p tails < sql/tails.sql
```

如果你是从旧版本升级，并且已有考勤表，可额外执行：

```bash
mysql -u root -p tails < sql/attendance_location_upgrade.sql
```

### 3. 启动后端

```bash
cd tails-admin
mvn spring-boot:run
```

默认服务地址：

- 后端 API：`http://localhost:8081`
- Swagger UI：`http://localhost:8081/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8081/v3/api-docs`

### 4. 启动 Web 管理端

```bash
cd ui
npm install
npm run dev
```

如需打包：

```bash
npm run build
```

### 5. 启动微信小程序

使用微信开发者工具导入：

```text
wechat-miniapp/
```

小程序默认后端地址位于：

```text
wechat-miniapp/app.js
```

默认配置：

```js
baseUrl: "http://localhost:8081"
```

## 环境配置

### 后端配置

重点检查：

- MySQL 连接地址、账号、密码
- Redis 地址与端口
- JWT 密钥配置
- OSS 配置
- 高德地图 Web 服务 Key：`amap.key`

位置签到如果需要后端自动补全地址，需要配置高德 Web 服务 Key。

### Web 管理端配置

管理端高德地图选点依赖：

```env
VITE_AMAP_KEY=你的高德 JS API Key
VITE_AMAP_SECURITY_CODE=你的高德安全密钥
```

如果不使用位置签到，普通签到不依赖高德地图配置。

### 小程序配置

小程序位置签到使用 `wx.getLocation` 获取 GCJ-02 坐标，并提交给后端做半径校验。

请确认：

- `app.json` 已声明 `scope.userLocation`
- 微信开发者工具允许定位权限
- 真实手机调试时已授权定位

## 关键业务说明

### 考勤签到

当前支持两种打卡模式：

- 普通签到：按签到/签退时间记录考勤。
- 位置签到：学生端获取当前位置，后端按配置的签到点和允许半径进行二次校验。

核心字段：

- `attendance_config.sign_mode`
- `attendance_config.longitude`
- `attendance_config.latitude`
- `attendance_config.allowed_radius`
- `attendance.check_in_distance`
- `attendance.check_out_distance`
- `attendance.check_in_result`
- `attendance.check_out_result`

### 学习站

学习站是项目中最完整的学生行为闭环之一：

- 管理端维护视频课程。
- 学生端播放视频并同步进度。
- 后端记录学习时长、完成状态和进度。
- 管理端查看课程学习人数、平均进度、完成率和学员明细。

### 请假审批

请假模块包含实时提醒：

- 学生端提交请假申请。
- 管理端审批待办展示申请。
- WebSocket 推送新申请提醒。

## 常用开发命令

### 后端

```bash
cd tails-admin
mvn -q -DskipTests compile
mvn spring-boot:run
```

### Web 管理端

```bash
cd ui
npm install
npm run dev
npm run build
```

### 小程序

```bash
cd wechat-miniapp
node --check pages/student/home/index.js
```

## 开源前建议

发布到 Gitee 前，建议检查：

- 删除本地 IDE 私有配置，如 `.idea/`、`.vscode/`。
- 确认 `node_modules/`、`target/`、`dist/` 不进入仓库。
- 删除真实数据库账号、OSS Key、高德 Key、JWT 密钥等敏感信息。
- 为仓库补充 `README.md`、`LICENSE`、`.gitignore`。
- 如仓库包含论文、答辩材料，确认是否需要公开。
- 用示例配置替代真实配置，例如 `application-example.yml`、`.env.example`。

## 协作约定

### 后端

- 保持 `controller` / `service` / `mapper` / `pojo` 分层清晰。
- 新增接口时保持统一返回结构。
- 变更字段时同步 SQL、POJO、Mapper、前端消费代码。
- 涉及 Redis 缓存的配置项，保存后要同步刷新缓存。

### Web 管理端

- 页面放在 `ui/src/views/`。
- 接口封装优先放在 `ui/src/api/`。
- 公共工具放在 `ui/src/utils/`。
- 交互风格优先遵循 Element Plus 组件体系。

### 微信小程序

- 页面路径需要在 `wechat-miniapp/app.json` 注册。
- 请求统一通过 `wechat-miniapp/utils/request.js`。
- 学生端功能不要只改 Web 页面，需要同时确认小程序页面。

## 给 AI 协作者的指引

如果你是 Claude、Codex 或其他 AI 编程助手，请优先遵守这些规则：

1. 先判断需求影响范围：后端、Web 管理端、小程序，还是三端联动。
2. 不要把 `ui/` 管理端和 `wechat-miniapp/` 学生端混为一谈。
3. 涉及接口字段时，同时检查 Java POJO、Mapper SQL、Vue 页面、小程序请求。
4. 涉及考勤、学习站、请假、论坛等业务时，优先搜索对应模块的双端实现。
5. 不要随意改端口、接口前缀、登录态存储和 token 请求头。
6. 保持现有代码风格，避免与需求无关的大范围重构。
7. 修改后尽量运行最小验证命令：后端编译、前端构建、小程序 JS 语法检查。

## 目录速查

```text
tails-admin/src/main/java/org/lj/tails/controller      后端接口
tails-admin/src/main/java/org/lj/tails/service         业务服务
tails-admin/src/main/java/org/lj/tails/mapper          MyBatis Mapper
tails-admin/src/main/java/org/lj/tails/pojo            实体与 DTO
tails-admin/src/main/resources                         后端配置
ui/src/views                                           Web 页面
ui/src/api                                             Web 接口封装
ui/src/utils                                           Web 工具函数
wechat-miniapp/pages/student/home                      小程序首页与签到
wechat-miniapp/pages/student/study                     小程序学习站
wechat-miniapp/pages/student/leave                     小程序请假
wechat-miniapp/pages/student/forum                     小程序论坛
wechat-miniapp/pages/student/profile                   小程序个人中心
sql                                                    数据库脚本
```

## Roadmap

- Docker Compose 一键启动
- 更完整的接口文档与在线演示截图
- 管理端主题配置
- 课程学习数据分析增强
- 考勤异常申诉流程
- 更细粒度的角色权限配置
- 小程序订阅消息提醒

## 致谢

Tails 适合学习、二次开发和毕业设计参考。如果这个项目帮到了你，欢迎在 Gitee 点亮 Star，也欢迎提交 Issue 和 Pull Request 一起完善它。

