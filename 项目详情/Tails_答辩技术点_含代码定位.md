# Tails 毕业答辩技术点整理（含“为什么这样实现”与代码定位）

## 1. 先把项目说对

### 1.1 项目一句话定义

Tails 不是单纯的后台 CRUD，而是一个面向培训机构场景的双端协同管理系统：

- 管理端：老师/员工/超级管理员使用的 Web 管理后台
- 学生端：微信小程序
- 后端：统一业务服务、权限校验、数据处理和统计分析

答辩时建议你优先这样表述：

> 我的项目是一个培训机构学员管理系统，采用前后端分离架构，包含 Vue 3 管理端、微信小程序学生端，以及 Spring Boot 后端。系统围绕培训机构真实场景实现了学员管理、考勤打卡、请假审批、学习进度追踪、论坛互动、系统监控和 AI 辅助等功能，重点体现的是双端协同、业务闭环和工程化实现能力。

### 1.2 最安全的演示主线

建议你答辩时按照下面顺序演示：

1. 管理端登录
2. 配置考勤规则
3. 学生端签到或学习
4. 管理端查看统计结果

这样最能体现“配置 -> 执行 -> 反馈 -> 统计”的闭环。

## 2. 项目实际技术栈

### 2.1 后端

- Java 17
- Spring Boot 3.4.7
- MyBatis
- MySQL
- Redis
- JWT
- PageHelper
- WebSocket
- OSS
- OSHI
- Swagger / OpenAPI

代码依据：

- 后端依赖配置：[pom.xml](/D:/Student/Java/Tails/tails-admin/pom.xml:1)

### 2.2 前端

- Vue 3
- Vite
- Element Plus
- Pinia
- Vue Router
- Axios
- ECharts

代码依据：

- 管理端依赖配置：[package.json](/D:/Student/Java/Tails/ui/package.json:1)

### 2.3 学生端

- 微信小程序原生框架
- 调用统一后端接口
- 支持定位、学习进度、签到、请假、论坛等

代码依据：

- 小程序页面配置：[app.json](/D:/Student/Java/Tails/wechat-miniapp/app.json:1)

## 3. 核心技术点：为什么这样实现 + 代码在哪

## 3.1 前后端分离 + 双端协同

### 为什么这样实现

- 管理员和学生的使用场景完全不同，拆成 Web 管理端和微信小程序更符合真实业务
- 前后端分离后，后端可以复用同一套业务接口，降低重复开发
- 学生高频操作放在小程序端，老师和管理员的配置、审核、统计放在 Web 端，职责清晰

### 代码在哪

- 项目启动入口：[TailsApplication.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/TailsApplication.java:7)
- 管理端主页角色分流：[index.vue](/D:/Student/Java/Tails/ui/src/views/index/index.vue:24)
- 小程序首页：[home/index.js](/D:/Student/Java/Tails/wechat-miniapp/pages/student/home/index.js:118)
- 学生视频接口：[VideoStudentController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/VideoStudentController.java:18)
- 管理端视频接口：[VideoAdminController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/VideoAdminController.java:20)

### 答辩可直接回答

> 我采用的是前后端分离加双端协同的设计。因为培训机构里老师和学生的使用场景差异很大，老师更适合 Web 后台做配置和统计，学生更适合微信小程序做签到、学习和请假。后端则统一提供接口，这样既提高了复用率，也更接近真实项目形态。

## 3.2 认证与权限：JWT + Redis + 统一上下文

### 为什么这样实现

- 只用 Session 不利于前后端分离和多端调用
- 只用 JWT 虽然轻量，但不方便做主动失效、退出登录、续签控制
- 所以项目实际采用的是“JWT 负责身份载荷，Redis 负责会话校验与续签”的组合方式
- 为了避免每个 Controller 都手工解析 token，我把登录态解析统一前置，在请求进入业务前完成
- 把当前用户信息写入 `CurrentHolder`，后续业务层就可以直接取当前用户角色、班级、ID

### 实际认证链路

1. 登录时生成 JWT
2. 同时把 token 相关信息写入 Redis
3. 请求到达时先经过 `TokenFilter`
4. 校验 JWT 是否可解析、Redis 中 token 是否存在、是否需要自动续签
5. 将当前用户信息写入 `CurrentHolder`
6. 控制器和服务层通过 `CurrentHolder` 获取当前登录人信息

### 代码在哪

- 启动类开启 Servlet 组件扫描：[TailsApplication.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/TailsApplication.java:7)
- 登录接口：[LoginController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/LoginController.java:23)
- 登录生成 JWT 并保存 Redis：[EmpServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/EmpServiceImpl.java:108)
- JWT 生成与解析：[JwtUtils.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/utils/JwtUtils.java:23)
- Redis Token 存储与续签：[TokenServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/TokenServiceImpl.java:23)
- Filter 层校验 Token：[TokenFilter.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/filter/TokenFilter.java:47)
- MVC 拦截器校验入口：[WebConfig.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/config/WebConfig.java:34)
- 拦截器实现：[TokenInterceptor.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/Interceptor/TokenInterceptor.java:19)
- 当前登录人上下文：[CurrentHolder.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/utils/CurrentHolder.java:3)

### 你要特别会答的点

#### 老师问：为什么不是只用 JWT？

可以这样答：

> 因为我不仅要识别身份，还要支持退出登录、Token 过期控制和自动续签。纯 JWT 一旦签发，很难主动失效，所以我在项目里加入 Redis 做服务端校验，这样退出登录时可以直接删除 Redis 中的 token，控制力更强。

#### 老师问：为什么还要 `CurrentHolder`？

可以这样答：

> 因为很多业务都需要当前用户 ID、角色、班级 ID。如果每个接口都从请求里重复解析 token，会造成大量重复代码。我把这些信息统一放进 `ThreadLocal`，让业务层直接读取，代码会更清晰。

### 说明

当前仓库里同时保留了 `TokenFilter` 和 `TokenInterceptor` 两层前置校验代码。答辩时你可以说：

> 当前项目采用统一前置认证校验，核心目标是把 token 校验、Redis 续签和用户上下文写入集中处理。仓库中既有 Filter 层实现，也有 MVC Interceptor 层实现，体现了认证链路的逐步完善过程。

如果老师继续深问，你就补一句：

> 后续还可以进一步收敛成单一入口，减少重复逻辑。

## 3.3 角色控制与首页分流

### 为什么这样实现

- 超级管理员要看全局数据
- 普通教师更关心自己班级的数据
- 学生只需要自己的签到、学习、请假等
- 所以系统不是简单地“登录后都看同一个首页”，而是按角色和班级做数据范围控制

### 代码在哪

- 登录返回角色信息：[LogInfo.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/pojo/LogInfo.java:13)
- 登录写入 `roleType`、`clazzId`：[EmpServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/EmpServiceImpl.java:135)
- 主页判断超级管理员和教师视图：[index.vue](/D:/Student/Java/Tails/ui/src/views/index/index.vue:24)
- 教师首页请求本班考勤数据：[index.vue](/D:/Student/Java/Tails/ui/src/views/index/index.vue:779)
- 后端按班级返回当日考勤：[AttendanceController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/AttendanceController.java:102)
- 服务层按 `clazzId` 统计：[AttendanceServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AttendanceServiceImpl.java:192)
- 视频模块角色权限控制：[VideoPermissionHelper.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/utils/VideoPermissionHelper.java:10)

### 答辩可直接回答

> 我在项目里做了基于角色和班级范围的数据控制。超级管理员看全局大盘，教师看自己班级的数据，学生只能访问自己的功能页面。这样做比简单的页面隐藏更合理，因为后端数据范围也做了约束。

## 3.4 可配置考勤：时间签到 + 位置签到

### 为什么这样实现

- 一开始的考勤如果写死在代码里，扩展性差
- 培训机构不同场景下，有的只需要按时间签到，有的要求到指定地点签到
- 所以我把签到规则从“代码硬编码”改成了“后台可配置”
- 管理员可以配置签到模式、地点、半径、地图供应商
- 学生端和管理端都读取同一套配置
- 真正的签到判定放在后端，避免前端被绕过

### 这块最关键的设计思想

- 配置数据驱动，而不是写死规则
- 前端负责采集位置和展示
- 后端负责最终判定
- 数据库存储签到时的经纬度、地址、距离、结果，方便追踪和统计

### 代码在哪

- 数据库升级脚本：[attendance_location_upgrade.sql](/D:/Student/Java/Tails/sql/attendance_location_upgrade.sql:1)
- 考勤配置读取与保存：[AttendanceController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/AttendanceController.java:33)
- 签到主入口：[AttendanceController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/AttendanceController.java:65)
- 配置标准化与校验：[AttendanceController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/AttendanceController.java:122)
- 签到业务主逻辑：[AttendanceServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AttendanceServiceImpl.java:75)
- 后端地理围栏判定：[AttendanceServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AttendanceServiceImpl.java:268)
- 后端距离计算工具：[GeoUtils.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/utils/GeoUtils.java:10)
- 管理端考勤配置页面：[attendance/index.vue](/D:/Student/Java/Tails/ui/src/views/attendance/index.vue:34)
- 管理端地图初始化与选点：[attendance/index.vue](/D:/Student/Java/Tails/ui/src/views/attendance/index.vue:170)
- 高德地图封装：[amap.js](/D:/Student/Java/Tails/ui/src/utils/amap.js:26)
- 小程序读取配置和定位：[home/index.js](/D:/Student/Java/Tails/wechat-miniapp/pages/student/home/index.js:224)
- 小程序签到前校验距离：[home/index.js](/D:/Student/Java/Tails/wechat-miniapp/pages/student/home/index.js:376)

### 老师高频追问 1：为什么前端算了距离，后端还要再算一遍？

可以这样答：

> 前端算距离主要是为了给用户即时反馈，比如提示“超出范围多少米”；但真正决定能不能签到，必须在后端再算一遍。因为前端逻辑可以被篡改，只有后端校验才是真正安全的业务判定。

### 老师高频追问 2：为什么要把签到地点、距离、结果也存库？

可以这样答：

> 因为签到不是只要知道“成功或失败”就够了，后续还可能要做审计、异常排查和统计分析，所以我把签到时的经纬度、地址、距离和判定结果都保存在数据库里，便于追溯。

## 3.5 学习进度跟踪：本地缓存 + 后端持久化 + 最大进度原则

### 为什么这样实现

- 只在前端存进度，换设备就丢失
- 只在后端存进度，频繁上报会增加请求压力，体验也不够流畅
- 所以项目用了“双层策略”：
  - 本地缓存保证秒级体验
  - 后端持久化保证跨设备和管理端统计
- 为了防止进度倒退，我采用了“取最大进度”的设计，而不是简单覆盖

### 关键设计点

- 学生播放视频时本地实时记录
- 定时向后端同步
- 同步时提交 `lastPositionSeconds` 和 `maxPositionSeconds`
- 后端用 `upsert` 更新
- 恢复播放时比较本地和远端，优先较大进度

### 代码在哪

- 学生端视频接口：[VideoStudentController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/VideoStudentController.java:29)
- 管理端视频统计接口：[VideoAdminController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/VideoAdminController.java:42)
- 学习进度核心服务：[VideoServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/VideoServiceImpl.java:190)
- 学习进度上报：[VideoServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/VideoServiceImpl.java:232)
- 进度入库 `upsert`：[VideoServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/VideoServiceImpl.java:270)
- 百分比计算：[VideoServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/VideoServiceImpl.java:405)
- 小程序播放页进度同步：[study-play/index.js](/D:/Student/Java/Tails/wechat-miniapp/pages/student/study-play/index.js:276)
- 小程序加载本地与远端进度合并：[study-play/index.js](/D:/Student/Java/Tails/wechat-miniapp/pages/student/study-play/index.js:124)

### 老师高频追问：为什么不是直接保存当前播放时间，而是还保存最大进度？

可以这样答：

> 因为当前播放时间可能会回退，比如用户拖动进度条重新看前面内容。如果只保存当前时间，进度就会倒退，不利于统计真实学习情况。所以我把“当前停留位置”和“历史最大观看位置”分开存，既能支持断点续播，也能保证统计更稳定。

## 3.6 WebSocket 实时通知

### 为什么这样实现

- 请假审批、论坛互动这类场景，如果完全靠前端轮询，效率低、实时性差
- 所以我在项目里加入了 WebSocket，用于老师端和学生端的即时通知

### 代码在哪

- WebSocket 处理器：[LeaveWebSocketHandler.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/websocket/LeaveWebSocketHandler.java:23)
- 建立连接：[LeaveWebSocketHandler.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/websocket/LeaveWebSocketHandler.java:32)
- 注册角色：[LeaveWebSocketHandler.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/websocket/LeaveWebSocketHandler.java:38)
- 通知老师新请假：[LeaveWebSocketHandler.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/websocket/LeaveWebSocketHandler.java:77)
- 通知学生审批结果：[LeaveWebSocketHandler.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/websocket/LeaveWebSocketHandler.java:82)
- 通知学生论坛事件：[LeaveWebSocketHandler.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/websocket/LeaveWebSocketHandler.java:87)

### 答辩可直接回答

> 我这里的 WebSocket 主要不是做复杂聊天，而是解决通知实时性问题。比如学生提交请假后，老师端可以收到新申请；老师审批后，学生端也能收到结果提示。相比轮询，WebSocket 的实时性更好，也更节省请求。

## 3.7 操作日志与可追溯性

### 为什么这样实现

- 后台管理系统里，增删改操作需要可追踪
- 如果没有操作日志，出了问题很难知道是谁在什么时间做了什么操作
- 所以我通过注解 + AOP 的方式，把日志记录从业务代码里抽离出来

### 代码在哪

- 日志注解：[OperateLog.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/anno/OperateLog.java:10)
- AOP 记录切面：[OperateLogAspect.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/aspect/OperateLogAspect.java:17)
- 切点定义：[OperateLogAspect.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/aspect/OperateLogAspect.java:28)
- 环绕通知记录日志：[OperateLogAspect.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/aspect/OperateLogAspect.java:32)
- 典型使用位置，例如员工、班级、学生等控制器中的 `@OperateLog`：[EmpController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/EmpController.java:46)

### 老师高频追问：为什么不用在每个接口手写日志？

可以这样答：

> 因为手写日志会造成重复代码，而且容易漏。我用了 AOP 统一切面处理，只要在需要记录的方法上加注解，就能自动记录操作人、方法名、参数、返回结果和耗时，这样可维护性更好。

## 3.8 文件与视频上传：OSS 存储

### 为什么这样实现

- 视频和图片不适合直接存数据库
- 存本地磁盘也不利于扩展和统一访问
- 所以我使用了 OSS 做对象存储
- 普通文件上传用统一上传接口
- 视频上传则做了更工程化的签名上传，适合大文件场景

### 代码在哪

- 普通上传控制器：[UploadController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/UploadController.java:14)
- OSS 上传工具：[AliyunOSSOperator.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/utils/AliyunOSSOperator.java:18)
- 视频上传签名生成：[VideoServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/VideoServiceImpl.java:85)
- 视频信息保存：[VideoServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/VideoServiceImpl.java:126)

### 答辩可直接回答

> 我把大文件放到 OSS，而不是数据库或本地磁盘。这样做的好处是存储更合适、访问更方便，也更利于后续扩展。视频上传这块我还做了上传签名，避免把完整上传过程都压在后端服务器上。

## 3.9 AI 助手：角色隔离 + 二次确认

### 为什么这样实现

- AI 如果能直接修改数据库，风险很高
- 所以我没有把 AI 做成“谁都能查、谁都能改”
- 我把 AI 能力分成两类：
  - 普通问答
  - 数据查询/更新
- 普通账号只能做普通问答
- 超级管理员才允许做数据库查询或修改
- 如果涉及修改，必须先生成待确认操作，再通过确认接口执行

### 这块的安全点很重要

- 角色限制
- 待执行缓存
- 二次确认
- 审计日志
- 执行后清缓存

### 代码在哪

- AI 接口入口：[AIController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/AIController.java:18)
- 问答接口 `/ai/ask`：[AIController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/AIController.java:23)
- 确认接口 `/ai/confirm`：[AIController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/AIController.java:37)
- AI 服务核心：[AiAssistantServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AiAssistantServiceImpl.java:53)
- 读取当前角色：[AiAssistantServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AiAssistantServiceImpl.java:149)
- 限制普通账号只做问答：[AiAssistantServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AiAssistantServiceImpl.java:170)
- 生成待确认操作：[AiAssistantServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AiAssistantServiceImpl.java:310)
- 待确认缓存前缀：[AiAssistantServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AiAssistantServiceImpl.java:82)
- 执行确认操作：[AiAssistantServiceImpl.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/service/Impl/AiAssistantServiceImpl.java:191)
- AI 统计与日志接口：[CoreAdminController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/CoreAdminController.java:301)

### 老师高频追问：为什么要做二次确认？

可以这样答：

> 因为 AI 在管理系统里如果直接执行更新操作，风险太高，容易误修改数据。所以我把更新操作设计成“先识别意图，生成待确认任务，再由管理员确认执行”，这样安全性更高，也便于审计。

## 3.10 系统监控与工程化能力

### 为什么这样实现

- 毕设如果只做业务页面，工程化深度不够
- 所以我补充了系统监控能力，展示服务器、JVM、数据库连接池和 Redis 的运行状态
- 这样既能体现项目完整性，也更能说明我不仅关注功能，还考虑运行状态和维护能力

### 代码在哪

- 监控控制器：[MonitorController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/MonitorController.java:39)
- 服务器信息：[MonitorController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/MonitorController.java:56)
- JVM 信息：[MonitorController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/MonitorController.java:132)
- 数据库连接池信息：[MonitorController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/MonitorController.java:189)
- 系统基础信息：[MonitorController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/MonitorController.java:236)
- Redis 监控：[MonitorController.java](/D:/Student/Java/Tails/tails-admin/src/main/java/org/lj/tails/controller/MonitorController.java:262)

### 技术点说明

- 服务器硬件信息用了 OSHI
- 数据库连接池监控读取了 HikariCP 指标
- Redis 监控统计了连接数、内存、Key 数量、命中率

### 答辩可直接回答

> 我把系统监控也纳入了项目，不只是为了“功能多”，而是因为后台系统上线后必须考虑可运行性。通过监控接口，我可以看到服务器资源、JVM 状态、数据库连接池和 Redis 状态，这体现了系统的工程化能力。

## 3.11 前端工程细节：统一请求封装与 401 弹窗去重

### 为什么这样实现

- 前端如果每个页面都自己处理 token、报错、登录失效，代码会很乱
- 所以我统一封装了 Axios 请求
- 多个请求同时 401 时，如果每个请求都弹一个“登录失效”，用户体验会很差
- 所以我专门做了 `authErrorPromise` 去重，让并发 401 只弹一次

### 代码在哪

- 请求封装：[request.js](/D:/Student/Java/Tails/ui/src/utils/request.js:7)
- 401 统一处理：[request.js](/D:/Student/Java/Tails/ui/src/utils/request.js:45)
- 认证管理器：[auth.js](/D:/Student/Java/Tails/ui/src/utils/auth.js:5)
- 登录失效弹窗去重：[auth.js](/D:/Student/Java/Tails/ui/src/utils/auth.js:66)

### 老师高频追问：这个细节有什么意义？

可以这样答：

> 这个点主要体现前端工程化能力。不是功能能跑就够了，还要考虑异常场景和用户体验。像并发 401 去重，看起来是小细节，但真实项目里非常常见，也很影响使用体验。

## 3.12 地图封装与定位能力

### 为什么这样实现

- 位置签到不能直接把第三方地图代码散落在页面里
- 所以我把高德地图加载、逆地理编码、浏览器定位、距离计算抽到了工具层
- 这样管理端地图选点和学生端定位逻辑更清晰，也方便复用

### 代码在哪

- 高德脚本加载：[amap.js](/D:/Student/Java/Tails/ui/src/utils/amap.js:26)
- 安全配置注入：[amap.js](/D:/Student/Java/Tails/ui/src/utils/amap.js:44)
- 高德授权错误提示：[amap.js](/D:/Student/Java/Tails/ui/src/utils/amap.js:53)
- 逆地理编码：[amap.js](/D:/Student/Java/Tails/ui/src/utils/amap.js:93)
- 前端距离计算：[amap.js](/D:/Student/Java/Tails/ui/src/utils/amap.js:116)
- 浏览器定位：[amap.js](/D:/Student/Java/Tails/ui/src/utils/amap.js:136)

### 答辩可直接回答

> 我没有把地图能力直接写死在页面里，而是做成了工具模块，这样一方面页面更清晰，另一方面也方便统一处理高德加载、逆地理编码和异常提示。

## 4. 高频答辩问题与参考回答

## 4.1 为什么选 Spring Boot？

> 因为这个项目业务模块较多，Spring Boot 在依赖整合、接口开发、配置管理和工程化方面更成熟，适合快速搭建后台系统。同时它和 MyBatis、Redis、WebSocket、Swagger 的整合也比较方便。

## 4.2 为什么选 MyBatis，而不是 JPA？

> 因为我的项目里有很多统计查询、分页查询和定制化 SQL，比如考勤统计、学习进度统计、画像和大盘数据，这类查询用 MyBatis 对 SQL 的可控性更强，更适合当前项目。

## 4.3 为什么选 Vue 3？

> 因为管理端页面较多，Vue 3 的组件化开发和响应式能力适合中后台系统。再配合 Element Plus 和 ECharts，可以比较高效地完成表单、表格、统计图和后台交互页面。

## 4.4 为什么学生端要做成微信小程序？

> 因为学生端使用频率高，典型场景是签到、学习、请假、论坛互动。小程序的获取成本低、使用门槛低，而且天然适合移动场景。

## 4.5 为什么考勤要做成后台可配置？

> 因为培训机构不同场景下考勤规则不同，如果写死在代码里，后期一变就要改程序。做成后台可配置后，管理员可以自己切换时间签到或位置签到，扩展性更好。

## 4.6 为什么学习进度要同时存本地和后端？

> 本地存是为了体验流畅，后端存是为了跨设备同步和管理端统计，两者结合可以同时兼顾体验和可靠性。

## 4.7 为什么要做角色分流，而不是所有管理员都看同一个后台？

> 因为不同角色关注的数据范围不同。超级管理员看全局，教师更关心自己班级。如果不做范围控制，会造成信息冗余，甚至出现权限过大问题。

## 4.8 为什么 AI 不能直接给所有人开放查库和改库？

> 因为这样风险太高。普通账号只做问答，超级管理员才允许查改数据，而且修改还要二次确认，这样安全性更高。

## 4.9 为什么要引入 Redis？

> Redis 在我的项目里主要做两件事：一是管理 token 登录态和自动续签，二是缓存高频数据，比如考勤配置和统计信息。这样既提高了性能，也增强了会话控制能力。

## 4.10 你的项目有哪些工程化体现？

> 主要体现在统一认证、权限控制、操作日志、监控接口、文件上传、WebSocket 实时通知、AI 审计和前端请求封装这些方面。也就是说，这个项目不只是把功能做出来，还考虑了可维护性和可运行性。

## 4.11 你的项目遇到过哪些难点？

可以按下面三类回答：

1. 考勤从单纯时间签到扩展到位置签到，不只是前端加地图，还涉及数据库字段升级、后端判定、学生端定位和管理端配置联动。
2. 学习进度不能简单存一个当前时间，否则会出现进度倒退，所以设计了本地缓存 + 后端同步 + 最大进度原则。
3. AI 功能要避免误操作，所以不是直接执行，而是做了角色隔离、待确认缓存和审计记录。

## 4.12 如果继续优化，你会怎么做？

你可以这样答：

1. 进一步统一认证入口，收敛 Filter 和 Interceptor 的重复逻辑。
2. 给更多核心模块补充单元测试和集成测试。
3. 对 AI 能力继续细化权限模型和 SQL 执行白名单。
4. 对学习进度、考勤等统计接口加入更完善的缓存失效策略。
5. 后续如果业务再扩大，可以考虑把通知、学习、考勤模块进一步服务化。

## 5. 最值得你背下来的 10 个技术点

1. 项目是前后端分离的双端协同系统，不是单一后台。
2. 认证链路是 JWT + Redis，而不是纯 JWT。
3. 当前用户信息通过 `CurrentHolder` 统一传递到业务层。
4. 首页不是统一页面，而是按角色和班级范围分流。
5. 考勤规则是后台可配置的数据驱动模式。
6. 位置签到以前端采集位置、后端 `GeoUtils` 作为最终判定。
7. 学习进度采用本地缓存 + 后端持久化 + 最大进度原则。
8. WebSocket 主要解决请假审批和论坛通知的实时性问题。
9. AI 功能采用角色限制 + 二次确认 + 审计日志。
10. 系统监控体现了项目的工程化能力，而不只是业务功能。

## 6. 容易答错的点

1. 不要把项目说成完整的微服务架构。当前更准确的说法是前后端分离的双端协同管理系统。
2. 不要说“前端判断在范围内就能签到”。真正的最终判定在后端。
3. 不要说“系统是纯 JWT 登录”。项目实际是 JWT + Redis。
4. 不要说“AI 所有人都能查改数据库”。当前是超级管理员受控使用。
5. 不要把教师视图和超级管理员视图混成一套。当前代码里是分开的。

## 7. 你答辩时最推荐的结束总结

> 这个项目的重点不只是完成了学员管理、考勤、请假、学习、论坛这些功能，而是围绕培训机构真实场景，做出了双端协同、权限控制、学习进度跟踪、位置签到、实时通知、监控和 AI 辅助这些更接近真实系统的设计。我在实现过程中不仅关注功能是否能跑，也关注了系统的可维护性、安全性和扩展性。
