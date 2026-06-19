# Tails 培训管理系统

<p align="center">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-007396?style=flat-square" />
  <img alt="Spring Boot 3.4.7" src="https://img.shields.io/badge/Spring%20Boot-3.4.7-6DB33F?style=flat-square" />
  <img alt="Vue 3" src="https://img.shields.io/badge/Vue-3-42B883?style=flat-square" />
  <img alt="Vite 3" src="https://img.shields.io/badge/Vite-3-646CFF?style=flat-square" />
  <img alt="MySQL 8.x" src="https://img.shields.io/badge/MySQL-8.x-4479A1?style=flat-square" />
  <img alt="Redis" src="https://img.shields.io/badge/Redis-Ready-DC382D?style=flat-square" />
  <img alt="License MIT" src="https://img.shields.io/badge/License-MIT-green?style=flat-square" />
</p>

Tails 是一个面向培训机构、教务管理和学生学习服务的全栈管理系统。项目由 Spring Boot 后端、Vue 管理端/学生 Web 端、微信小程序学生端组成，覆盖学员管理、班级管理、考勤签到、请假审批、学习站、论坛互动、数据看板、导出与 AI 助手等业务。

版本信息以仓库文件为准：Java 与 Spring Boot 来自 `tails-admin/pom.xml`，Vue/Vite/Element Plus 等前端依赖来自 `ui/package.json`。

## 项目亮点

| 能力 | 说明 |
| --- | --- |
| 三端联动 | 后端 API、Web 管理端、微信小程序学生端按业务模块协同 |
| 教务闭环 | 学员、员工、班级、考勤、请假、学习进度和论坛社区形成完整流程 |
| 位置签到 | 支持普通签到和基于高德地图的定位半径校验 |
| 学习站 | 视频课程、学习进度、断点续播、完成状态和进度统计 |
| 实时提醒 | 请假申请通过 WebSocket 推送到管理端 |
| 数据分析 | ECharts 看板、学员画像、考勤统计、Excel 导出 |
| AI 助手 | 可接入 DeepSeek 等模型，辅助查询和分析业务数据 |
| 开源友好 | 敏感配置改为环境变量，示例配置与忽略规则已整理 |

## 技术栈

| 端 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3.4.7、MyBatis、PageHelper、MySQL、Redis、JWT、WebSocket、SpringDoc OpenAPI、Apache POI、OSHI、Aliyun OSS SDK、OkHttp |
| Web | Vue 3、Vite 3、Element Plus、Vue Router、Pinia、Axios、ECharts |
| 小程序 | 微信小程序原生框架、JavaScript、WXML、WXSS、`wx.request`、`wx.getLocation` |

## 目录结构

```text
Tails
├── tails-admin/          Spring Boot 后端服务
├── ui/                   Vue 3 管理端与学生 Web 页面
├── wechat-miniapp/       微信小程序学生端
├── sql/                  数据库脚本与升级脚本
├── README.md             项目介绍与启动说明
├── SECURITY.md           安全与密钥处理说明
└── LICENSE               MIT License
```

## 核心模块

| 模块 | 功能 |
| --- | --- |
| 账号与权限 | 登录认证、JWT 会话、角色权限、菜单控制 |
| 学员管理 | 学员档案、班级归属、违纪分、画像统计 |
| 员工管理 | 员工资料、部门、岗位、角色维护 |
| 班级管理 | 班级列表、班级学员、班级数据统计 |
| 考勤签到 | 签到签退、位置校验、签到点配置、月度统计 |
| 请假审批 | 学生提交、管理端审批、WebSocket 待办提醒 |
| 学习站 | 视频课程、播放记录、学习进度、完成率统计 |
| 论坛互动 | 发帖、评论、点赞、收藏、内容管理 |
| 数据看板 | 运营概览、业务指标、图表分析 |
| 数据导出 | 学员、考勤等数据导出为 Excel |
| 系统监控 | Actuator、系统资源、接口运行状态 |

## 快速启动

### 环境准备

- JDK 17
- Maven 3.8 或使用 `tails-admin/mvnw`
- Node.js 16+
- MySQL 8.x
- Redis 6+
- 微信开发者工具

工具下载地址：JDK 可参考 [Eclipse Temurin](https://adoptium.net/)，Maven 可参考 [Apache Maven](https://maven.apache.org/)，Node.js 可参考 [Node.js](https://nodejs.org/)，MySQL 可参考 [MySQL Downloads](https://dev.mysql.com/downloads/mysql/)，微信开发者工具可参考 [微信官方文档](https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html)。

### 初始化数据库

```sql
CREATE DATABASE tails DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

导入你确认已脱敏的 SQL 脚本。公开仓库建议只提交结构脚本和匿名 seed 数据：

```bash
mysql -u root -p tails < sql/your-sanitized-script.sql
```

如果使用从本地导出的备份，请先确认其中不包含真实姓名、手机号、地址、云存储 URL、聊天内容或生产数据。SQL 发布说明见 `sql/README.md`。

### 启动后端

```powershell
cd tails-admin
Copy-Item .env.example .env
```

根据本机环境填写 `.env` 或直接设置系统环境变量：

```env
TAILS_SERVER_PORT=8081
TAILS_DB_URL=jdbc:mysql://127.0.0.1:3306/tails?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
TAILS_DB_USERNAME=root
TAILS_DB_PASSWORD=your_password
TAILS_REDIS_HOST=127.0.0.1
TAILS_REDIS_PORT=6379
TAILS_REDIS_DATABASE=0
TAILS_OSS_ENDPOINT=
TAILS_OSS_BUCKET=
TAILS_OSS_REGION=cn-beijing
TAILS_OSS_ACCESS_KEY_ID=
TAILS_OSS_ACCESS_KEY_SECRET=
TAILS_AMAP_KEY=
TAILS_DEEPSEEK_API_KEY=
TAILS_DEEPSEEK_API_URL=https://api.deepseek.com/v1/chat/completions
TAILS_DEEPSEEK_MODEL=deepseek-chat
```

启动服务：

```powershell
.\mvnw.cmd spring-boot:run
```

默认访问地址：

- 后端 API：`http://localhost:8081`
- Swagger UI：`http://localhost:8081/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8081/v3/api-docs`

### 启动 Web 管理端

```powershell
cd ui
Copy-Item .env.example .env
npm install
npm run dev
```

常用配置：

```env
VITE_BACKEND_PORT=8081
VITE_AMAP_KEY=your_amap_js_api_key
VITE_AMAP_SECURITY_CODE=your_amap_security_code
```

### 启动微信小程序

使用微信开发者工具导入：

```text
wechat-miniapp/
```

本地联调时检查 `wechat-miniapp/app.js`：

```js
baseUrl: "http://localhost:8081"
```

位置签到需要在微信开发者工具和真机环境中授权定位权限。

## 开源前安全清单

- 不提交 `.env`、`.env.*`、IDE 私有配置、运行日志、`target/`、`dist/`、`node_modules/`。
- 不提交含真实个人数据的 SQL dump。推荐只提交结构脚本和匿名 seed 数据。
- 云服务 Key、地图 Key、AI API Key、数据库密码一律通过环境变量提供。
- 如果真实密钥曾进入 Git 历史，请先到对应平台轮换密钥，再考虑用历史重写工具清理公开仓库历史。
- 不公开论文、答辩材料、截图、聊天记录等未经确认可以发布的个人资料。

## 常用命令

```powershell
# 后端编译
cd tails-admin
.\mvnw.cmd -q -DskipTests compile

# 前端构建
cd ui
npm run build

# 小程序 JS 语法检查
cd wechat-miniapp
node --check pages/student/home/index.js
```

## Roadmap

- Docker Compose 一键启动
- 匿名示例数据库 seed
- 更完整的接口文档与演示截图
- 管理端主题配置
- 考勤异常申诉流程
- 小程序订阅消息提醒

## License

本项目使用 MIT License，详见 `LICENSE`。
