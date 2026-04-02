# Tails Swagger 接口文档使用指南

**创建时间：** 2026-03-26  
**版本：** v1.0

---

## 🎯 Swagger 简介

Swagger 是一个 API 文档生成工具，可以自动生成交互式 API 文档。

**优点：**
- ✅ 自动生成 API 文档
- ✅ 在线测试 API 接口
- ✅ 查看接口参数和返回值
- ✅ 支持 JWT Token 认证
- ✅ 毕设答辩神器

---

## 📖 访问地址

项目启动后，访问以下地址：

```
http://localhost:端口号/swagger-ui.html
```

例如：`http://localhost:8080/swagger-ui.html`

---

## 🔧 技术实现

### 1. 引入依赖（已添加）

```xml
<!-- Swagger / OpenAPI 3 接口文档 -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.3.0</version>
</dependency>
```

### 2. 配置文件

Spring Boot 2.7+ 版本无需额外配置，自动生效。

### 3. 核心注解

#### @Tag - Controller 分组
```java
@Tag(name = "01-登录认证", description = "用户登录、登出、Token刷新")
@RestController
@RequestMapping("/login")
public class LoginController {
    // ...
}
```

#### @Operation - 方法说明
```java
@Operation(summary = "用户登录", description = "支持超级管理员和普通员工登录")
@PostMapping
public Result login(@RequestBody Emp emp) {
    // ...
}
```

#### @Parameter - 参数说明
```java
@Operation(summary = "导出学员信息", description = "导出学员信息为Excel文件")
@GetMapping("/students")
public ResponseEntity<byte[]> exportStudents(
    @Parameter(description = "班级ID") 
    @RequestParam(required = false) Integer clazzId,
    @Parameter(description = "学员姓名（模糊查询）") 
    @RequestParam(required = false) String name) {
    // ...
}
```

---

## 📱 界面预览

### Swagger UI 主界面

```
┌─────────────────────────────────────────────────────────┐
│  Tails 培训机构管理系统 API                         [?] │
├─────────────────────────────────────────────────────────┤
│                                                         │
│  👤 01-登录认证                                        │
│     POST /login - 用户登录                             │
│     POST /login/logout - 用户登出                       │
│                                                         │
│  📊 02-学员管理                                        │
│     GET  /stu/page - 分页查询学员                       │
│     POST /stu/save - 新增学员                          │
│     PUT  /stu/update - 更新学员                        │
│     DELETE /stu/{id} - 删除学员                        │
│                                                         │
│  👨‍💼 03-员工管理                                        │
│     GET  /emp/page - 分页查询员工                       │
│     POST /emp/save - 新增员工                          │
│     PUT  /emp/update - 更新员工                        │
│     DELETE /emp/{id} - 删除员工                        │
│                                                         │
│  📚 04-班级管理                                        │
│     ...                                                │
│                                                         │
│  ⏰ 05-考勤管理                                        │
│     ...                                                │
│                                                         │
│  📈 06-数据报表                                        │
│     ...                                                │
│                                                         │
│  🔧 07-系统监控                                        │
│     GET  /monitor/server - 获取服务器性能信息           │
│     GET  /monitor/jvm - 获取JVM信息                   │
│     GET  /monitor/database - 获取数据库连接池信息      │
│     GET  /monitor/redis - 获取Redis缓存信息            │
│     GET  /monitor/info - 获取系统基本信息              │
│                                                         │
│  📥 08-数据导出                                        │
│     GET  /export/students - 导出学员信息              │
│     GET  /export/employees - 导出员工信息              │
│     GET  /export/attendance - 导出考勤记录            │
│     GET  /export/classes - 导出班级信息              │
│     GET  /export/depts - 导出部门信息                │
│     GET  /export/forums - 导出论坛帖子                │
│     GET  /export/logs - 导出操作日志                  │
│                                                         │
│  🤖 AI智能助手                                        │
│     POST /ai/ask - 提问AI助手                        │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

---

## 🔐 认证方式

### 1. 登录获取 Token

在 **01-登录认证** → **POST /login** 接口中：

**请求示例：**
```json
{
  "username": "lujunyi1",
  "password": "123456"
}
```

**响应示例：**
```json
{
  "code": 1,
  "msg": "success",
  "data": {
    "id": 1,
    "username": "lujunyi1",
    "name": "陆俊义",
    "role": "员工",
    "roleType": "超级管理员",
    "permissions": ["emp_manage", "stu_manage", ...],
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

### 2. 在 Swagger 中配置 Token

1. 点击右上角的 **Authorize** 按钮 🔓
2. 在弹窗中输入 Token：`eyJhbGciOiJIUzI1NiJ9...`
3. 点击 **Authorize** → **Close**

### 3. 测试需要认证的接口

配置 Token 后，就可以测试所有需要认证的接口了。

---

## 📝 已添加 Swagger 注解的 Controller

| Controller | 模块 | 状态 |
|------------|------|------|
| LoginController | 登录认证 | ✅ 已添加 |
| MonitorController | 系统监控 | ✅ 已添加 |
| ExportController | 数据导出 | ✅ 已添加 |
| EmpController | 员工管理 | ⏳ 待添加 |
| StudentController | 学员管理 | ⏳ 待添加 |
| ClassController | 班级管理 | ⏳ 待添加 |
| AttendanceController | 考勤管理 | ⏳ 待添加 |
| NoticeController | 系统公告 | ⏳ 待添加 |
| ForumController | 论坛管理 | ⏳ 待添加 |
| LeaveController | 请假管理 | ⏳ 待添加 |
| VideoAdminController | 视频管理 | ⏳ 待添加 |
| AIController | AI助手 | ⏳ 待添加 |

---

## 🎓 毕设答辩话术

### 为什么使用 Swagger？

> "我使用了 SpringDoc（Swagger 3）来自动生成 API 文档。相比传统的 Word 文档，Swagger 具有以下优点：
> 1. **自动化**：代码和文档保持同步，不需要手动维护
> 2. **可交互**：可以直接在文档中测试接口
> 3. **标准化**：符合 OpenAPI 3.0 规范
> 4. **团队协作**：前后端可以基于同一份文档进行开发"

### 如何展示？

答辩时可以打开浏览器演示：

1. 打开 Swagger UI：`http://localhost:8080/swagger-ui.html`
2. 展示登录接口
3. 输入用户名密码登录
4. 展示返回的 Token
5. 配置 Token
6. 演示查询学员接口
7. 演示导出接口

---

## ⚙️ 自定义配置

### 修改 API 文档信息

修改 `SwaggerConfig.java` 中的配置：

```java
@Bean
public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .info(new Info()
            .title("Tails 培训机构管理系统 API")
            .version("1.0.0")
            .description("项目描述...")
            .contact(new Contact()
                .name("开发者")
                .email("developer@example.com")));
}
```

### 禁用 Swagger

生产环境建议禁用 Swagger：

```yaml
# application.yml
springdoc:
  api-docs:
    enabled: false
  swagger-ui:
    enabled: false
```

---

## 🔗 相关资源

- **Swagger UI：** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON：** http://localhost:8080/v3/api-docs
- **Swagger Editor：** https://editor.swagger.io/

---

**创建时间：** 2026-03-26  
**最后更新：** 2026-03-26 20:10 GMT+8
