# Tails 培训机构学员管理系统 - 完整技术文档

## 📋 项目概述

**项目名称：** Tails 培训机构学员管理系统  
**项目类型：** 前后端分离的 Web 应用  
**开发语言：** Java（后端）+ Vue 3（前端）  
**用途：** 大四毕业设计项目  
**核心功能：** 学员管理、员工管理、考勤管理、班级管理、数据导出、系统监控、AI 智能助手

---

## 🏗️ 系统架构

### 整体架构图
```
┌─────────────────────────────────────────────────────────────┐
│                     前端（Vue 3 + Vite）                      │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ 页面层：登录、首页、学员管理、员工管理、考勤、报表等  │   │
│  │ 状态管理：Pinia（权限、用户信息）                    │   │
│  │ 路由：Vue Router（权限控制、动态菜单）              │   │
│  │ UI 框架：Element Plus（组件库）                     │   │
│  │ 图表：ECharts（数据可视化）                         │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↕ HTTP/HTTPS
┌─────────────────────────────────────────────────────────────┐
│                  后端（Spring Boot 3.4.7）                    │
│  ┌──────────────────────────────────────────────────────┐   │
│  │ 控制层：LoginController、EmpController 等            │   │
│  │ 业务层：EmpService、ExportService 等                │   │
│  │ 数据层：MyBatis + MySQL 数据库                      │   │
│  │ 缓存层：Redis（Token、公告缓存）                    │   │
│  │ 工具层：JWT、Excel 导出、系统监控                   │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                            ↕
┌─────────────────────────────────────────────────────────────┐
│                    外部服务集成                               │
│  ├─ MySQL 数据库（学员、员工、考勤等数据）                  │
│  ├─ Redis 缓存（Token、公告、会话管理）                     │
│  ├─ 阿里云 OSS（视频、文件存储）                           │
│  ├─ DeepSeek AI API（智能问答）                            │
│  └─ WebSocket（实时通知、请假申请推送）                    │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔐 认证与授权系统

### 1. 登录流程

#### 后端登录处理（EmpServiceImpl.login）
```
用户输入用户名/密码
    ↓
检查 SuperAdmin 表（超级管理员）
    ↓ 如果存在
生成 JWT Token（包含 id、username、role、roleType）
    ↓
保存 Token 到 Redis（key: "token:{token}", 过期时间：12小时）
    ↓
返回 LogInfo（包含用户信息、权限列表、Token）
    ↓
检查 Emp 表（普通员工）
    ↓ 如果存在
获取员工的 roleType（班主任、讲师、学工主管等）
    ↓
根据 roleType 从 Permission 表查询权限列表
    ↓
生成 JWT Token 并保存到 Redis
    ↓
返回 LogInfo
```

#### 前端登录处理
```javascript
// 1. 发送登录请求
POST /api/login
{
  "username": "lujunyi1",
  "password": "123456"
}

// 2. 后端返回
{
  "code": 1,
  "msg": "success",
  "data": {
    "id": 1,
    "username": "lujunyi1",
    "name": "陆俊义",
    "role": "员工",
    "roleType": "超级管理员",
    "clazzId": null,
    "permissions": ["emp_manage", "stu_manage", "clazz_manage", ...],
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}

// 3. 前端保存到 localStorage
localStorage.setItem('loginUser', JSON.stringify(data))

// 4. 后续请求自动携带 Token
headers: {
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

### 2. JWT Token 技术

**文件：** `JwtUtils.java`

```java
// 密钥
private static final String SIGNING_KEY = "bGlqaW5n";

// 过期时间：12小时
private static final long EXPIRATION_TIME = 12 * 60 * 60 * 1000L;

// Token 生成
String token = Jwts.builder()
    .addClaims(claims)  // 包含 id、username、role、roleType
    .setExpiration(expirationDate)
    .signWith(SignatureAlgorithm.HS256, SIGNING_KEY)
    .compact();

// Token 解析
Claims claims = Jwts.parser()
    .setSigningKey(SIGNING_KEY)
    .parseClaimsJws(token)
    .getBody();
```

**Token 结构：**
- **Header：** `{"alg":"HS256","typ":"JWT"}`
- **Payload：** `{"id":1,"username":"lujunyi1","role":"员工","roleType":"超级管理员","exp":1711353600}`
- **Signature：** HMAC-SHA256 签名

### 3. Token 拦截器（TokenInterceptor）

```java
@Component
public class TokenInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, ...) {
        // 1. 放行登录请求
        if (requestURI.contains("/login")) return true;
        
        // 2. 从请求头获取 Token
        String token = request.getHeader("token");
        
        // 3. 验证 Token 有效性
        if (!tokenService.validateToken(token)) {
            response.setStatus(401);  // Unauthorized
            return false;
        }
        
        // 4. 从 Token 提取用户信息
        Integer userId = tokenService.getUserIdFromToken(token);
        String username = tokenService.getUsernameFromToken(token);
        String role = tokenService.getRoleFromToken(token);
        
        // 5. 保存到 ThreadLocal（CurrentHolder）
        CurrentHolder.setCurrentId(userId);
        CurrentHolder.setCurrentName(username);
        CurrentHolder.setCurrentRole(role);
        
        // 6. 刷新 Token 过期时间
        tokenService.refreshToken(token);
        
        return true;
    }
}
```

### 4. Redis Token 存储

**文件：** `TokenServiceImpl.java`

```java
// Token 保存到 Redis
public void saveToken(String token, Integer userId, String username, String role) {
    String key = "token:" + token;
    redisTemplate.opsForHash().put(key, "userId", userId);
    redisTemplate.opsForHash().put(key, "username", username);
    redisTemplate.opsForHash().put(key, "role", role);
    redisTemplate.expire(key, 12, TimeUnit.HOURS);  // 12小时过期
}

// Token 验证
public boolean validateToken(String token) {
    try {
        Claims claims = JwtUtils.parseToken(token);
        String key = "token:" + token;
        return redisTemplate.hasKey(key);  // 检查 Redis 中是否存在
    } catch (Exception e) {
        return false;
    }
}

// Token 刷新（延长过期时间）
public void refreshToken(String token) {
    String key = "token:" + token;
    redisTemplate.expire(key, 12, TimeUnit.HOURS);
}

// Token 删除（登出）
public void removeToken(String token) {
    String key = "token:" + token;
    redisTemplate.delete(key);
}
```

### 5. 权限管理系统

**权限表结构：**
```sql
-- 角色权限表
CREATE TABLE role_permission (
    id INT PRIMARY KEY,
    role_type VARCHAR(50),  -- 超级管理员、普通员工、班主任等
    permission_code VARCHAR(50)  -- emp_manage、stu_manage、clazz_manage 等
);
```

**权限检查流程：**
```
用户登录
    ↓
根据 roleType 查询 role_permission 表
    ↓
获取该角色的所有权限代码列表
    ↓
保存到 LogInfo 返回给前端
    ↓
前端 Pinia Store 保存权限列表
    ↓
路由守卫检查权限
    ↓
页面组件检查权限显示/隐藏菜单项
```

**前端权限检查（permission.js）：**
```javascript
// Pinia Store
export const usePermissionStore = defineStore('permission', () => {
  const permissions = ref([]);  // 权限代码列表
  const userInfo = ref(null);   // 用户信息
  
  // 检查是否有某个权限
  const hasPermission = (permissionCode) => {
    return permissions.value.includes(permissionCode);
  };
  
  // 检查是否是超级管理员
  const isSuperAdmin = computed(() => {
    return userInfo.value?.roleType === '超级管理员';
  });
});

// 路由守卫
router.beforeEach((to, from, next) => {
  const permissionStore = usePermissionStore();
  const requiredPermission = to.meta.requiresPermission;
  
  if (requiredPermission && !permissionStore.hasPermission(requiredPermission)) {
    ElMessage.error('权限不足');
    next(false);
  } else {
    next();
  }
});
```

---

## 💾 Redis 缓存系统

### 1. Redis 配置（RedisConfig.java）

```java
@Configuration
public class RedisConfig {
    
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        
        // 使用 Jackson2JsonRedisSerializer 序列化
        Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer = 
            new Jackson2JsonRedisSerializer<>(Object.class);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.activateDefaultTyping(
            LaissezFaireSubTypeValidator.instance, 
            ObjectMapper.DefaultTyping.NON_FINAL, 
            JsonTypeInfo.As.PROPERTY
        );
        jackson2JsonRedisSerializer.setObjectMapper(objectMapper);
        
        // Key 使用 String 序列化
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setValueSerializer(jackson2JsonRedisSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setHashValueSerializer(jackson2JsonRedisSerializer);
        
        return template;
    }
}
```

**序列化方案说明：**
- **Key 序列化：** StringRedisSerializer（字符串）
- **Value 序列化：** Jackson2JsonRedisSerializer（JSON）
- **优点：** 保留类型信息，支持复杂对象序列化/反序列化

### 2. Redis 缓存用途

| 缓存 Key | 用途 | 过期时间 | 数据结构 |
|---------|------|---------|---------|
| `token:{token}` | 用户 Token 存储 | 12 小时 | Hash（userId、username、role） |
| `notice:top5` | 首页系统公告（Top 5） | 24 小时 | List<Notice> |
| `user:{userId}` | 用户信息缓存 | 1 小时 | User 对象 |
| `permission:{roleType}` | 角色权限列表 | 24 小时 | List<String> |

### 3. RedisUtil 工具类

```java
@Component
public class RedisUtil {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // 设置缓存
    public void setCacheObject(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }
    
    // 设置缓存并指定过期时间
    public void setCacheObject(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }
    
    // 获取缓存
    public Object getCacheObject(String key) {
        return redisTemplate.opsForValue().get(key);
    }
    
    // 设置 List 缓存
    public void setCacheList(String key, List<?> dataList) {
        Long size = redisTemplate.opsForList().size(key);
        if (size == null || size == 0) {
            redisTemplate.opsForList().rightPushAll(key, dataList.toArray());
        }
    }
    
    // 获取 List 缓存
    public <T> List<T> getCacheList(String key) {
        return redisTemplate.opsForList().range(key, 0, -1);
    }
    
    // 删除缓存
    public void deleteObject(String key) {
        redisTemplate.delete(key);
    }
    
    // 设置过期时间
    public void expire(String key, long timeout, TimeUnit unit) {
        redisTemplate.expire(key, timeout, unit);
    }
}
```

---

## 📊 数据导出系统

### 1. 导出功能架构

```
前端（导出按钮）
    ↓
调用 exportApi（export.js）
    ↓
发送 GET 请求到后端
    ↓
ExportController 接收请求
    ↓
ExportService 获取数据
    ↓
ExportMapper 查询数据库
    ↓
ExcelExportUtil 生成 Excel 文件
    ↓
返回 byte[] 给前端
    ↓
前端下载文件
```

### 2. 导出接口列表

| 接口 | 功能 | 参数 | 返回 |
|------|------|------|------|
| GET /export/students | 导出学员信息 | clazzId、name | Excel 文件 |
| GET /export/employees | 导出员工信息 | deptId、name | Excel 文件 |
| GET /export/attendance | 导出考勤记录 | name、date | Excel 文件 |
| GET /export/classes | 导出班级信息 | 无 | Excel 文件 |
| GET /export/depts | 导出部门信息 | 无 | Excel 文件 |
| GET /export/forums | 导出论坛数据 | 无 | Excel 文件 |
| GET /export/logs | 导出操作日志 | 无 | Excel 文件 |

### 3. Excel 导出工具（ExcelExportUtil.java）

```java
public class ExcelExportUtil {
    
    public static byte[] generateExcel(
        String sheetName, 
        List<String> headers, 
        List<Map<String, Object>> dataList
    ) throws IOException {
        // 1. 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(sheetName);
        
        // 2. 创建表头行
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers.get(i));
            cell.setCellStyle(createHeaderStyle(workbook));  // 蓝色背景、加粗
            sheet.autoSizeColumn(i);
        }
        
        // 3. 填充数据行（按表头顺序）
        int rowIndex = 1;
        for (Map<String, Object> dataMap : dataList) {
            Row row = sheet.createRow(rowIndex);
            for (int colIndex = 0; colIndex < headers.size(); colIndex++) {
                Cell cell = row.createCell(colIndex);
                // 关键：按表头顺序从 Map 取值，保证列对齐
                Object value = dataMap.get(headers.get(colIndex));
                setCellValue(cell, value);
                cell.setCellStyle(createDataStyle(workbook));
            }
            rowIndex++;
        }
        
        // 4. 调整列宽
        for (int i = 0; i < headers.size(); i++) {
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1024);
        }
        
        // 5. 写入字节数组
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return outputStream.toByteArray();
    }
}
```

**关键点：**
- 使用 Apache POI 5.2.3 生成 XLSX 文件
- 表头样式：蓝色背景、白色加粗字体、居中对齐
- 数据行样式：边框、居中对齐
- **重要修复：** 按表头顺序从 Map 取值，防止列错位

### 4. 导出数据处理（ExportServiceImpl.java）

```java
@Override
public List<Map<String, Object>> getStudentExportData(Integer clazzId, String name) {
    // 1. 查询数据库
    List<Map<String, Object>> students = exportMapper.exportStudents(clazzId, name);
    
    // 2. 数据格式转换
    for (int i = 0; i < students.size(); i++) {
        Map<String, Object> student = students.get(i);
        
        // 添加序号
        student.put("序号", i + 1);
        
        // 转换性别（1=男、2=女）
        Integer gender = (Integer) student.get("性别");
        if (gender != null) {
            student.put("性别", gender == 1 ? "男" : "女");
        }
        
        // 转换学历（1=初中、2=高中、3=大专、4=本科、5=硕士、6=博士）
        Integer degree = (Integer) student.get("学历");
        if (degree != null) {
            String degreeStr = switch (degree) {
                case 1 -> "初中";
                case 2 -> "高中";
                case 3 -> "大专";
                case 4 -> "本科";
                case 5 -> "硕士";
                case 6 -> "博士";
                default -> "其他";
            };
            student.put("学历", degreeStr);
        }
    }
    
    return students;
}
```

### 5. 导出 SQL 查询（ExportMapper.xml）

```xml
<!-- 导出学员信息 -->
<select id="exportStudents" resultType="java.util.Map">
    SELECT
        s.name AS '姓名',
        s.no AS '学号',
        s.gender AS '性别',
        s.phone AS '手机号',
        s.id_card AS '身份证号',
        s.degree AS '学历',
        c.name AS '班级',
        s.graduation_date AS '入学日期',
        s.violation_count AS '违纪次数',
        s.violation_score AS '违纪扣分'
    FROM student s
    LEFT JOIN clazz c ON s.clazz_id = c.id
    WHERE 1=1
    <if test="clazzId != null">
        AND s.clazz_id = #{clazzId}
    </if>
    <if test="name != null and name != ''">
        AND s.name LIKE CONCAT('%', #{name}, '%')
    </if>
    ORDER BY s.id
</select>
```

---

## 📈 系统监控仪表盘

### 1. 监控功能架构

```
前端（monitor/index.vue）
    ↓
定时请求（5秒刷新）
    ↓
MonitorController 接收请求
    ↓
调用 OSHI 库获取系统信息
    ↓
调用 Redis 获取缓存信息
    ↓
调用 JMX 获取 JVM 信息
    ↓
调用数据库连接池获取连接信息
    ↓
返回 JSON 数据
    ↓
前端 ECharts 渲染图表
```

### 2. 监控接口列表

| 接口 | 功能 | 返回数据 |
|------|------|---------|
| GET /monitor/server | 服务器性能 | CPU、内存、磁盘使用率 |
| GET /monitor/jvm | JVM 信息 | 堆内存、线程数、加载类数 |
| GET /monitor/database | 数据库连接池 | 活跃连接、空闲连接、总连接数 |
| GET /monitor/redis | Redis 缓存 | 连接状态、版本、内存、Key 数量、命中率 |
| GET /monitor/info | 系统信息 | OS、Java 版本、CPU 核心数 |

### 3. 系统监控实现（MonitorController.java）

```java
@RestController
@RequestMapping("/monitor")
public class MonitorController {
    
    @Autowired
    private DataSource dataSource;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final SystemInfo systemInfo = new SystemInfo();
    
    /**
     * 获取服务器性能信息
     */
    @GetMapping("/server")
    public Result getServerInfo() {
        Map<String, Object> serverInfo = new HashMap<>();
        
        // CPU 信息
        HardwareAbstractionLayer hardware = systemInfo.getHardware();
        CentralProcessor processor = hardware.getProcessor();
        
        // 获取系统负载（1分钟平均值）
        double systemLoad = processor.getSystemLoadAverage(1)[0];
        int cpuCount = processor.getLogicalProcessorCount();
        
        // 计算 CPU 使用率
        double cpuUsage = 0;
        if (systemLoad > 0) {
            cpuUsage = (systemLoad / cpuCount) * 100;
            cpuUsage = Math.min(cpuUsage, 100.0);
        } else {
            // Windows 系统备用方案：用线程数估算
            ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
            int threadCount = threadBean.getThreadCount();
            cpuUsage = Math.min((threadCount * 100.0 / cpuCount) * 0.1, 100.0);
        }
        
        serverInfo.put("cpuUsage", Math.round(cpuUsage * 100.0) / 100.0);
        serverInfo.put("cpuCore", cpuCount);
        serverInfo.put("cpuName", processor.getProcessorIdentifier().getName());
        
        // 内存信息
        GlobalMemory memory = hardware.getMemory();
        long totalMemory = memory.getTotal();
        long usedMemory = totalMemory - memory.getAvailable();
        double memoryUsage = (double) usedMemory / totalMemory * 100;
        
        serverInfo.put("totalMemory", formatBytes(totalMemory));
        serverInfo.put("usedMemory", formatBytes(usedMemory));
        serverInfo.put("memoryUsage", Math.round(memoryUsage * 100.0) / 100.0);
        
        // 磁盘信息
        OperatingSystem os = systemInfo.getOperatingSystem();
        FileSystem fileSystem = os.getFileSystem();
        
        long totalDisk = 0;
        long usedDisk = 0;
        for (OSFileStore fileStore : fileSystem.getFileStores()) {
            totalDisk += fileStore.getTotalSpace();
            usedDisk += fileStore.getTotalSpace() - fileStore.getUsableSpace();
        }
        
        double diskUsage = (double) usedDisk / totalDisk * 100;
        serverInfo.put("totalDisk", formatBytes(totalDisk));
        serverInfo.put("usedDisk", formatBytes(usedDisk));
        serverInfo.put("diskUsage", Math.round(diskUsage * 100.0) / 100.0);
        
        // 系统运行时间
        long uptime = os.getSystemUptime();
        serverInfo.put("systemUptime", formatUptime(uptime));
        
        return Result.success(serverInfo);
    }
    
    /**
     * 获取 JVM 信息
     */
    @GetMapping("/jvm")
    public Result getJvmInfo() {
        Map<String, Object> jvmInfo = new HashMap<>();
        
        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapMemory = memoryBean.getHeapMemoryUsage();
        
        long maxMemory = heapMemory.getMax();
        long usedMemory = heapMemory.getUsed();
        double heapUsage = (double) usedMemory / maxMemory * 100;
        
        jvmInfo.put("jvmName", ManagementFactory.getRuntimeMXBean().getVmName());
        jvmInfo.put("jvmVersion", ManagementFactory.getRuntimeMXBean().getVmVersion());
        jvmInfo.put("maxMemory", formatBytes(maxMemory));
        jvmInfo.put("usedMemory", formatBytes(usedMemory));
        jvmInfo.put("heapUsage", Math.round(heapUsage * 100.0) / 100.0);
        
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        jvmInfo.put("threadCount", threadBean.getThreadCount());
        jvmInfo.put("peakThreadCount", threadBean.getPeakThreadCount());
        
        ClassLoadingMXBean classBean = ManagementFactory.getClassLoadingMXBean();
        jvmInfo.put("loadedClassCount", classBean.getLoadedClassCount());
        
        return Result.success(jvmInfo);
    }
    
    /**
     * 获取数据库连接池信息
     */
    @GetMapping("/database")
    public Result getDatabaseInfo() {
        Map<String, Object> dbInfo = new HashMap<>();
        
        try {
            // 获取连接池信息（HikariCP）
            if (dataSource instanceof com.zaxxer.hikari.HikariDataSource) {
                com.zaxxer.hikari.HikariDataSource hikariDataSource = 
                    (com.zaxxer.hikari.HikariDataSource) dataSource;
                
                dbInfo.put("connectionStatus", "正常");
                dbInfo.put("activeConnections", hikariDataSource.getHikariPoolMXBean().getActiveConnections());
                dbInfo.put("idleConnections", hikariDataSource.getHikariPoolMXBean().getIdleConnections());
                dbInfo.put("totalConnections", hikariDataSource.getHikariPoolMXBean().getTotalConnections());
                dbInfo.put("maximumPoolSize", hikariDataSource.getMaximumPoolSize());
            }
        } catch (Exception e) {
            dbInfo.put("connectionStatus", "异常: " + e.getMessage());
        }
        
        return Result.success(dbInfo);
    }
    
    /**
     * 获取 Redis 信息
     */
    @GetMapping("/redis")
    public Result getRedisInfo() {
        Map<String, Object> redisInfo = new HashMap<>();
        
        try {
            if (redisTemplate != null) {
                // 测试连接
                try {
                    String result = redisTemplate.getConnectionFactory().getConnection().ping();
                    redisInfo.put("connectionStatus", "正常".equals(result) ? "正常" : result);
                } catch (Exception e) {
                    redisInfo.put("connectionStatus", "异常: " + e.getMessage());
                }
                
                // 获取 Redis 详细信息
                try {
                    Properties info = (Properties) redisTemplate.execute((RedisCallback<Object>) connection -> {
                        return connection.info();
                    });
                    
                    if (info != null) {
                        redisInfo.put("redisVersion", info.getProperty("redis_version"));
                        redisInfo.put("usedMemory", info.getProperty("used_memory_human"));
                        redisInfo.put("connectedClients", info.getProperty("connected_clients"));
                        
                        // 获取 Key 数量
                        Long dbSize = (Long) redisTemplate.execute((RedisCallback<Object>) connection -> {
                            return connection.dbSize();
                        });
                        redisInfo.put("keyCount", dbSize);
                        
                        // 计算缓存命中率
                        String keyspaceHits = info.getProperty("keyspace_hits");
                        String keyspaceMisses = info.getProperty("keyspace_misses");
                        long hits = Long.parseLong(keyspaceHits != null ? keyspaceHits : "0");
                        long misses = Long.parseLong(keyspaceMisses != null ? keyspaceMisses : "0");
                        double hitRate = (hits + misses) > 0 ? (double) hits / (hits + misses) * 100 : 0;
                        redisInfo.put("hitRate", Math.round(hitRate * 100.0) / 100.0);
                    }
                } catch (Exception e) {
                    redisInfo.put("error", "无法获取详细信息: " + e.getMessage());
                }
            } else {
                redisInfo.put("connectionStatus", "未配置");
            }
        } catch (Exception e) {
            redisInfo.put("connectionStatus", "异常: " + e.getMessage());
        }
        
        return Result.success(redisInfo);
    }
}
```

### 4. 前端监控页面（monitor/index.vue）

```vue
<script setup>
import { ref, onMounted, onBeforeUnmount } from "vue";
import * as echarts from "echarts";
import { getServerInfoApi, getJvmInfoApi, getDatabaseInfoApi, getRedisInfoApi } from "@/api/monitor";

const serverInfo = ref({});
const jvmInfo = ref({});
const dbInfo = ref({});
const redisInfo = ref({});

let cpuChart = null;
let memoryChart = null;
let jvmMemoryChart = null;
let refreshTimer = null;

// 加载监控数据
const loadMonitorData = async () => {
  const [serverRes, jvmRes, dbRes, redisRes] = await Promise.all([
    getServerInfoApi(),
    getJvmInfoApi(),
    getDatabaseInfoApi(),
    getRedisInfoApi(),
  ]);
  
  serverInfo.value = serverRes.data;
  jvmInfo.value = jvmRes.data;
  dbInfo.value = dbRes.data;
  redisInfo.value = redisRes.data;
  
  // 初始化图表
  initCpuChart();
  initMemoryChart();
  initJvmMemoryChart();
};

// 初始化 CPU 使用率仪表盘
const initCpuChart = () => {
  if (!cpuChart) {
    cpuChart = echarts.init(document.getElementById("cpuChart"));
  }
  
  const usage = serverInfo.value.cpuUsage || 0;
  const option = {
    series: [
      {
        name: "CPU使用率",
        type: "gauge",
        radius: "90%",
        min: 0,
        max: 100,
        itemStyle: {
          color: usage > 80 ? "#f56c6c" : usage > 60 ? "#e6a23c" : "#67c23a",
        },
        progress: { show: true, width: 20 },
        detail: {
          valueAnimation: true,
          formatter: "{value}%",
          fontSize: 28,
          fontWeight: "bold",
        },
        data: [{ value: usage.toFixed(1), name: "CPU使用率" }],
      },
    ],
  };
  
  cpuChart.setOption(option);
};

// 定时刷新（5秒）
onMounted(() => {
  loadMonitorData();
  refreshTimer = setInterval(loadMonitorData, 5000);
});

onBeforeUnmount(() => {
  if (refreshTimer) clearInterval(refreshTimer);
  if (cpuChart) cpuChart.dispose();
  if (memoryChart) memoryChart.dispose();
  if (jvmMemoryChart) jvmMemoryChart.dispose();
});
</script>

<template>
  <div class="monitor-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card cpu-card">
          <div class="stat-value">{{ serverInfo.cpuUsage || 0 }}%</div>
          <div class="stat-label">CPU使用率</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card memory-card">
          <div class="stat-value">{{ serverInfo.memoryUsage || 0 }}%</div>
          <div class="stat-label">内存使用率</div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">CPU使用率</div>
          </template>
          <div id="cpuChart" style="height: 250px"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 数据库和 Redis 信息 -->
    <el-row :gutter="20" class="info-row">
      <el-col :span="12">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">数据库连接池</div>
          </template>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="连接状态">
              <el-tag :type="dbInfo.connectionStatus === '正常' ? 'success' : 'danger'">
                {{ dbInfo.connectionStatus || '未知' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="活跃连接">{{ dbInfo.activeConnections || 0 }}</el-descriptions-item>
            <el-descriptions-item label="空闲连接">{{ dbInfo.idleConnections || 0 }}</el-descriptions-item>
            <el-descriptions-item label="总连接数">{{ dbInfo.totalConnections || 0 }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">Redis 缓存</div>
          </template>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="连接状态">
              <el-tag :type="redisInfo.connectionStatus === '正常' ? 'success' : 'danger'">
                {{ redisInfo.connectionStatus || '未知' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="Redis 版本">{{ redisInfo.redisVersion || '-' }}</el-descriptions-item>
            <el-descriptions-item label="已用内存">{{ redisInfo.usedMemory || '-' }}</el-descriptions-item>
            <el-descriptions-item label="Key 数量">{{ redisInfo.keyCount || 0 }}</el-descriptions-item>
            <el-descriptions-item label="命中率">
              <el-tag :type="redisInfo.hitRate > 80 ? 'success' : 'warning'">
                {{ redisInfo.hitRate || 0 }}%
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.monitor-container {
  padding: 20px;
  background: #f5f7fa;
}

.stat-card {
  padding: 20px;
  border-radius: 12px;
  color: white;
  text-align: center;
}

.cpu-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.memory-card {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  margin-top: 5px;
  opacity: 0.9;
}

.chart-card {
  border-radius: 12px;
}

.info-card {
  border-radius: 12px;
}
</style>
```

---

## 🎯 核心技术栈总结

### 后端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| **Spring Boot** | 3.4.7 | 核心框架 |
| **Java** | 17 | 编程语言 |
| **MyBatis** | 3.0.4 | ORM 框架 |
| **MySQL** | 8.0+ | 数据库 |
| **Redis** | 6.0+ | 缓存、Token 存储 |
| **JWT** | 0.9.1 | 身份认证 |
| **Apache POI** | 5.2.3 | Excel 导出 |
| **OSHI** | 6.4.0 | 系统监控 |
| **PageHelper** | 1.4.7 | 分页插件 |
| **Lombok** | 1.18.30 | 代码生成 |
| **Jackson** | 2.15+ | JSON 序列化 |
| **WebSocket** | Spring Boot | 实时通知 |
| **Aliyun OSS** | 3.17.4 | 文件存储 |
| **OkHttp** | 4.10.0 | HTTP 客户端（DeepSeek API） |

### 前端技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| **Vue** | 3.2.38 | 前端框架 |
| **Vite** | 3.0.9 | 构建工具 |
| **Vue Router** | 4.1.5 | 路由管理 |
| **Pinia** | 2.0.21 | 状态管理 |
| **Element Plus** | 2.4.4 | UI 组件库 |
| **Axios** | 1.7.2 | HTTP 客户端 |
| **ECharts** | 5.5.1 | 数据可视化 |
| **JavaScript** | ES6+ | 编程语言 |

---

## 🗄️ 数据库表结构

### 核心表

```sql
-- 员工表
CREATE TABLE emp (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(100),
    name VARCHAR(50),
    gender INT,  -- 1=男、2=女
    phone VARCHAR(20),
    job INT,  -- 职位：1=班主任、2=讲师等
    dept_id INT,
    role_type VARCHAR(50),  -- 超级管理员、普通员工等
    entry_date DATE,
    create_time DATETIME,
    update_time DATETIME
);

-- 学员表
CREATE TABLE student (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    no VARCHAR(50),  -- 学号
    gender INT,
    phone VARCHAR(20),
    id_card VARCHAR(20),
    degree INT,  -- 学历
    clazz_id INT,
    graduation_date DATE,
    violation_count INT,
    violation_score INT,
    create_time DATETIME,
    update_time DATETIME
);

-- 班级表
CREATE TABLE clazz (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    begin_date DATE,
    end_date DATE,
    master_id INT,  -- 班主任 ID
    subject INT,
    create_time DATETIME,
    update_time DATETIME
);

-- 考勤表
CREATE TABLE attendance (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT,
    attendance_date DATE,
    check_in_time DATETIME,
    check_out_time DATETIME,
    create_time DATETIME
);

-- 部门表
CREATE TABLE dept (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    create_time DATETIME,
    update_time DATETIME
);

-- 超级管理员表
CREATE TABLE super_admin (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(100),
    name VARCHAR(50),
    create_time DATETIME
);

-- 角色权限表
CREATE TABLE role_permission (
    id INT PRIMARY KEY AUTO_INCREMENT,
    role_type VARCHAR(50),
    permission_code VARCHAR(50)
);

-- 权限表
CREATE TABLE permission (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50),
    name VARCHAR(50),
    description VARCHAR(200)
);

-- 操作日志表
CREATE TABLE operate_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    operate_emp_id INT,
    class_name VARCHAR(100),
    method_name VARCHAR(100),
    method_params TEXT,
    cost_time BIGINT,
    operate_time DATETIME
);

-- 系统公告表
CREATE TABLE notice (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100),
    content TEXT,
    create_user_id INT,
    create_user_name VARCHAR(50),
    create_time DATETIME,
    update_time DATETIME
);

-- 视频信息表
CREATE TABLE sys_video_info (
    id INT PRIMARY KEY AUTO_INCREMENT,
    video_title VARCHAR(100),
    category_id INT,
    video_oss_url VARCHAR(500),  -- 阿里云 OSS URL
    cover_url VARCHAR(500),
    video_duration INT,
    file_size BIGINT,
    upload_user_id INT,
    upload_time DATETIME,
    status INT,  -- 1=已发布、0=草稿
    del_flag INT  -- 0=未删除、1=已删除
);
```

---

## 🚀 项目启动与部署

### 后端启动

```bash
# 1. 进入项目目录
cd D:\Student\Java\Tails\tails-admin

# 2. Maven 编译
mvn clean compile

# 3. 运行 Spring Boot 应用
mvn spring-boot:run

# 或在 IDE 中运行 TailsApplication.java
```

### 前端启动

```bash
# 1. 进入项目目录
cd D:\Student\Java\Tails\ui

# 2. 安装依赖
npm install

# 3. 开发模式运行
npm run dev

# 4. 生产构建
npm run build
```

### 环境要求

- **Java：** JDK 17+
- **Node.js：** v14+
- **MySQL：** 8.0+
- **Redis：** 6.0+
- **Maven：** 3.6+

---

## 📝 API 文档示例

### 登录 API

```
POST /api/login
Content-Type: application/json

{
  "username": "lujunyi1",
  "password": "123456"
}

Response:
{
  "code": 1,
  "msg": "success",
  "data": {
    "id": 1,
    "username": "lujunyi1",
    "name": "陆俊义",
    "role": "员工",
    "roleType": "超级管理员",
    "clazzId": null,
    "permissions": ["emp_manage", "stu_manage", ...],
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

### 学员列表 API

```
GET /api/stu/page?page=1&pageSize=10&name=&clazzId=
Authorization: token={token}

Response:
{
  "code": 1,
  "msg": "success",
  "data": {
    "total": 100,
    "rows": [
      {
        "id": 1,
        "name": "张三",
        "no": "2024001",
        "gender": 1,
        "phone": "13800138000",
        "idCard": "110101199001011234",
        "degree": 4,
        "clazzName": "Java 班级 01",
        "graduationDate": "2024-12-31",
        "violationCount": 0,
        "violationScore": 0
      }
    ]
  }
}
```

### 导出学员信息 API

```
GET /api/export/students?clazzId=1&name=
Authorization: token={token}

Response: Excel 文件（二进制）
```

---

## 🎓 毕设亮点功能

### 1. 完整的 RBAC 权限系统
- 三层权限模型：超级管理员 → 普通员工 → 学员
- 细粒度权限控制（emp_manage、stu_manage 等）
- 动态菜单显示/隐藏

### 2. 数据导出功能
- 支持 7 种数据导出（学员、员工、考勤、班级、部门、论坛、日志）
- 自动格式转换（性别、学历、职位等）
- 美观的 Excel 样式（蓝色表头、自动列宽）

### 3. 实时系统监控仪表盘
- CPU、内存、磁盘使用率监控
- JVM 堆内存、线程数监控
- 数据库连接池监控
- Redis 缓存监控（命中率、Key 数量）
- 5 秒自动刷新

### 4. AI 智能问答系统
- 集成 DeepSeek AI API
- 支持多轮对话
- 自动意图识别（跳转到相关页面）
- 会话历史管理

### 5. WebSocket 实时通知
- 请假申请实时推送
- 系统消息实时提醒

---

## 📚 项目文件结构

```
tails-admin/
├── src/main/java/org/lj/tails/
│   ├── controller/          # 控制层
│   │   ├── LoginController.java
│   │   ├── EmpController.java
│   │   ├── ExportController.java
│   │   ├── MonitorController.java
│   │   └── ...
│   ├── service/             # 业务层
│   │   ├── EmpService.java
│   │   ├── ExportService.java
│   │   └── ...
│   ├── mapper/              # 数据层
│   │   ├── EmpMapper.java
│   │   ├── ExportMapper.java
│   │   └── ...
│   ├── pojo/                # 实体类
│   │   ├── Emp.java
│   │   ├── Student.java
│   │   ├── LogInfo.java
│   │   └── ...
│   ├── utils/               # 工具类
│   │   ├── JwtUtils.java
│   │   ├── ExcelExportUtil.java
│   │   ├── RedisUtil.java
│   │   └── ...
│   ├── config/              # 配置类
│   │   ├── RedisConfig.java
│   │   └── ...
│   └── Interceptor/         # 拦截器
│       └── TokenInterceptor.java
├── src/main/resources/
│   ├── mapper/              # MyBatis XML 映射文件
│   │   ├── EmpMapper.xml
│   │   ├── ExportMapper.xml
│   │   └── ...
│   └── application.yml      # 配置文件
└── pom.xml                  # Maven 依赖配置

ui/
├── src/
│   ├── views/               # 页面组件
│   │   ├── login/
│   │   ├── index/
│   │   ├── emp/
│   │   ├── stu/
│   │   ├── monitor/
│   │   └── ...
│   ├── api/                 # API 接口
│   │   ├── login.js
│   │   ├── emp.js
│   │   ├── export.js
│   │   ├── monitor.js
│   │   └── ...
│   ├── stores/              # Pinia 状态管理
│   │   └── permission.js
│   ├── router/              # 路由配置
│   │   └── index.js
│   ├── utils/               # 工具函数
│   │   ├── request.js       # Axios 配置
│   │   └── auth.js
│   └── main.js              # 入口文件
├── package.json
└── vite.config.js
```

---

## 🔧 常见问题排查

### 1. 登录失败
- 检查用户名/密码是否正确
- 检查 Redis 是否正常运行
- 查看后端日志中的错误信息

### 2. Token 过期
- Token 有效期为 12 小时
- 每次请求会自动刷新 Token 过期时间
- 如果 Token 过期，需要重新登录

### 3. 导出文件列错位
- 确保 ExcelExportUtil 按表头顺序从 Map 取值
- 检查 SQL 查询的列别名是否与表头一致

### 4. 系统监控数据为 0
- Windows 系统下 CPU 使用率可能为 0（系统负载 API 不支持）
- 使用备用方案：线程数估算
- 检查 Redis 连接是否正常

### 5. 权限不足
- 检查用户的 roleType 是否正确
- 检查 role_permission 表中是否配置了权限
- 检查路由的 meta.requiresPermission 是否设置

---

## 📞 技术支持

如有问题，请查看：
- 后端日志：`tails-admin/logs/`
- 前端控制台：浏览器 F12 → Console
- 数据库日志：MySQL 错误日志

---

**项目完成时间：** 2026-03-26  
**最后更新：** 2026-03-26 19:38 GMT+8
