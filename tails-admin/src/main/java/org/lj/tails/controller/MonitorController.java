package org.lj.tails.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;
import org.lj.tails.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

import javax.sql.DataSource;
import java.lang.management.*;
import java.sql.Connection;
import java.util.*;

/**
 * 系统监控控制器
 * 提供服务器性能、JVM、数据库、Redis 等监控信息
 */
@Tag(name = "07-系统监控", description = "服务器性能监控、JVM监控、数据库连接池、Redis缓存监控")
@Slf4j
@RestController
@RequestMapping("/monitor")
public class MonitorController {

    @Autowired(required = false)
    private DataSource dataSource;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private static final SystemInfo systemInfo = new SystemInfo();
    private static long[] prevTicks = null;
    private static long prevTime = 0;

    /**
     * 获取服务器性能信息
     * 包括 CPU、内存、磁盘使用率等
     */
    @Operation(summary = "获取服务器性能信息", description = "获取服务器的CPU使用率、内存使用率、磁盘使用率等性能指标")
    @GetMapping("/server")
    public Result getServerInfo() {
        try {
            Map<String, Object> serverInfo = new HashMap<>();

            // CPU 信息
            HardwareAbstractionLayer hardware = systemInfo.getHardware();
            CentralProcessor processor = hardware.getProcessor();
            
            // 使用系统负载计算 CPU 使用率
            double systemLoad = processor.getSystemLoadAverage(1)[0];
            int cpuCount = processor.getLogicalProcessorCount();
            
            double cpuUsage = 0;
            if (systemLoad > 0) {
                // 系统负载 / CPU核心数 = CPU使用率
                cpuUsage = (systemLoad / cpuCount) * 100;
                cpuUsage = Math.min(cpuUsage, 100.0);
            } else {
                // 如果系统负载不可用（Windows 可能返回 -1），使用线程数估算
                // 获取当前进程的 CPU 使用情况
                ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
                int threadCount = threadBean.getThreadCount();
                // 简单估算：活跃线程数 / CPU核心数 * 10%
                cpuUsage = Math.min((threadCount * 100.0 / cpuCount) * 0.1, 100.0);
            }

            serverInfo.put("cpuUsage", Math.round(cpuUsage * 100.0) / 100.0);
            serverInfo.put("cpuCore", cpuCount);
            serverInfo.put("cpuName", processor.getProcessorIdentifier().getName());

            // 内存信息
            GlobalMemory memory = hardware.getMemory();
            long totalMemory = memory.getTotal();
            long availableMemory = memory.getAvailable();
            long usedMemory = totalMemory - availableMemory;
            double memoryUsage = (double) usedMemory / totalMemory * 100;

            serverInfo.put("totalMemory", formatBytes(totalMemory));
            serverInfo.put("usedMemory", formatBytes(usedMemory));
            serverInfo.put("availableMemory", formatBytes(availableMemory));
            serverInfo.put("memoryUsage", Math.round(memoryUsage * 100.0) / 100.0);

            // 磁盘信息
            OperatingSystem os = systemInfo.getOperatingSystem();
            FileSystem fileSystem = os.getFileSystem();
            List<OSFileStore> fileStores = fileSystem.getFileStores();

            long totalDisk = 0;
            long usedDisk = 0;
            for (OSFileStore store : fileStores) {
                totalDisk += store.getTotalSpace();
                usedDisk += store.getTotalSpace() - store.getUsableSpace();
            }
            double diskUsage = totalDisk > 0 ? (double) usedDisk / totalDisk * 100 : 0;

            serverInfo.put("totalDisk", formatBytes(totalDisk));
            serverInfo.put("usedDisk", formatBytes(usedDisk));
            serverInfo.put("diskUsage", Math.round(diskUsage * 100.0) / 100.0);

            // 系统信息
            serverInfo.put("osName", os.toString());
            serverInfo.put("osArch", System.getProperty("os.arch"));
            serverInfo.put("systemUptime", formatUptime(os.getSystemUptime()));

            return Result.success(serverInfo);
        } catch (Exception e) {
            log.error("获取服务器信息失败", e);
            return Result.error("获取服务器信息失败");
        }
    }

    /**
     * 获取 JVM 信息
     */
    @Operation(summary = "获取JVM信息", description = "获取JVM堆内存使用、线程数、类加载信息、JVM版本等")
    @GetMapping("/jvm")
    public Result getJvmInfo() {
        try {
            Map<String, Object> jvmInfo = new HashMap<>();

            // JVM 内存信息
            Runtime runtime = Runtime.getRuntime();
            long maxMemory = runtime.maxMemory();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;

            jvmInfo.put("maxMemory", formatBytes(maxMemory));
            jvmInfo.put("totalMemory", formatBytes(totalMemory));
            jvmInfo.put("usedMemory", formatBytes(usedMemory));
            jvmInfo.put("freeMemory", formatBytes(freeMemory));
            jvmInfo.put("memoryUsage", Math.round((double) usedMemory / maxMemory * 10000.0) / 100.0);

            // 堆内存信息
            MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
            MemoryUsage heapUsage = memoryMXBean.getHeapMemoryUsage();
            jvmInfo.put("heapUsed", formatBytes(heapUsage.getUsed()));
            jvmInfo.put("heapMax", formatBytes(heapUsage.getMax()));
            jvmInfo.put("heapUsage", Math.round((double) heapUsage.getUsed() / heapUsage.getMax() * 10000.0) / 100.0);

            // 线程信息
            ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
            jvmInfo.put("threadCount", threadMXBean.getThreadCount());
            jvmInfo.put("peakThreadCount", threadMXBean.getPeakThreadCount());
            jvmInfo.put("daemonThreadCount", threadMXBean.getDaemonThreadCount());

            // 类加载信息
            ClassLoadingMXBean classLoadingMXBean = ManagementFactory.getClassLoadingMXBean();
            jvmInfo.put("loadedClassCount", classLoadingMXBean.getLoadedClassCount());
            jvmInfo.put("totalLoadedClassCount", classLoadingMXBean.getTotalLoadedClassCount());
            jvmInfo.put("unloadedClassCount", classLoadingMXBean.getUnloadedClassCount());

            // JVM 信息
            RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
            jvmInfo.put("javaVersion", System.getProperty("java.version"));
            jvmInfo.put("javaVendor", System.getProperty("java.vendor"));
            jvmInfo.put("jvmName", runtimeMXBean.getVmName());
            jvmInfo.put("jvmVersion", runtimeMXBean.getVmVersion());
            jvmInfo.put("jvmUptime", formatUptime(runtimeMXBean.getUptime() / 1000));
            jvmInfo.put("jvmArgs", runtimeMXBean.getInputArguments());

            return Result.success(jvmInfo);
        } catch (Exception e) {
            log.error("获取JVM信息失败", e);
            return Result.error("获取JVM信息失败");
        }
    }

    /**
     * 获取数据库连接池信息
     */
    @Operation(summary = "获取数据库连接池信息", description = "获取数据库连接池的活跃连接、空闲连接、总连接数等状态")
    @GetMapping("/database")
    public Result getDatabaseInfo() {
        try {
            Map<String, Object> dbInfo = new HashMap<>();

            if (dataSource != null) {
                // HikariCP 连接池信息
                if (dataSource.getClass().getName().contains("HikariDataSource")) {
                    com.zaxxer.hikari.HikariDataSource hikariDataSource = 
                        (com.zaxxer.hikari.HikariDataSource) dataSource;
                    
                    dbInfo.put("poolName", hikariDataSource.getPoolName());
                    dbInfo.put("activeConnections", hikariDataSource.getHikariPoolMXBean().getActiveConnections());
                    dbInfo.put("idleConnections", hikariDataSource.getHikariPoolMXBean().getIdleConnections());
                    dbInfo.put("totalConnections", hikariDataSource.getHikariPoolMXBean().getTotalConnections());
                    dbInfo.put("threadsAwaitingConnection", hikariDataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
                    dbInfo.put("maximumPoolSize", hikariDataSource.getMaximumPoolSize());
                    dbInfo.put("minimumIdle", hikariDataSource.getMinimumIdle());
                    dbInfo.put("connectionTimeout", hikariDataSource.getConnectionTimeout());
                    dbInfo.put("idleTimeout", hikariDataSource.getIdleTimeout());
                }

                // 测试数据库连接
                try (Connection conn = dataSource.getConnection()) {
                    dbInfo.put("connectionStatus", "正常");
                    dbInfo.put("databaseProductName", conn.getMetaData().getDatabaseProductName());
                    dbInfo.put("databaseProductVersion", conn.getMetaData().getDatabaseProductVersion());
                    dbInfo.put("driverName", conn.getMetaData().getDriverName());
                    dbInfo.put("driverVersion", conn.getMetaData().getDriverVersion());
                }
            } else {
                dbInfo.put("connectionStatus", "未配置");
            }

            return Result.success(dbInfo);
        } catch (Exception e) {
            log.error("获取数据库信息失败", e);
            Map<String, Object> errorInfo = new HashMap<>();
            errorInfo.put("connectionStatus", "异常: " + e.getMessage());
            return Result.success(errorInfo);
        }
    }

    /**
     * 获取系统基本信息
     */
    @Operation(summary = "获取系统基本信息", description = "获取Spring Boot版本、Java版本、操作系统信息等")
    @GetMapping("/info")
    public Result getSystemInfo() {
        try {
            Map<String, Object> systemInfo = new HashMap<>();

            systemInfo.put("springBootVersion", org.springframework.boot.SpringBootVersion.getVersion());
            systemInfo.put("javaVersion", System.getProperty("java.version"));
            systemInfo.put("javaHome", System.getProperty("java.home"));
            systemInfo.put("osName", System.getProperty("os.name"));
            systemInfo.put("osVersion", System.getProperty("os.version"));
            systemInfo.put("osArch", System.getProperty("os.arch"));
            systemInfo.put("osUserDir", System.getProperty("user.dir"));
            systemInfo.put("userLanguage", System.getProperty("user.language"));
            systemInfo.put("availableProcessors", Runtime.getRuntime().availableProcessors());

            return Result.success(systemInfo);
        } catch (Exception e) {
            log.error("获取系统信息失败", e);
            return Result.error("获取系统信息失败");
        }
    }

    /**
     * 获取 Redis 监控信息
     */
    @Operation(summary = "获取Redis缓存信息", description = "获取Redis连接状态、版本、内存使用、连接数、Key数量、缓存命中率等")
    @GetMapping("/redis")
    public Result getRedisInfo() {
        try {
            Map<String, Object> redisInfo = new HashMap<>();

            // 检查Redis是否配置
            if (redisTemplate != null) {
                try {
                    // 获取Redis信息
                    redisInfo.put("connectionStatus", "已连接");
                    
                    // 获取Redis服务器信息
                    Properties info = redisTemplate.getRequiredConnectionFactory().getConnection().info();
                    if (info != null) {
                        redisInfo.put("redisVersion", info.getProperty("redis_version"));
                        redisInfo.put("os", info.getProperty("os"));
                        redisInfo.put("tcpPort", info.getProperty("tcp_port"));
                    }
                    
                    // 获取内存使用情况
                    String usedMemory = redisTemplate.getRequiredConnectionFactory()
                            .getConnection().info().getProperty("used_memory_human");
                    String totalMemory = redisTemplate.getRequiredConnectionFactory()
                            .getConnection().info().getProperty("maxmemory_human");
                    
                    redisInfo.put("usedMemory", usedMemory != null ? usedMemory : "未知");
                    redisInfo.put("totalMemory", totalMemory != null ? totalMemory : "未限制");
                    
                    // 获取连接数
                    String connectedClients = redisTemplate.getRequiredConnectionFactory()
                            .getConnection().info().getProperty("connected_clients");
                    redisInfo.put("connectedClients", connectedClients != null ? connectedClients : "0");
                    
                    // 获取Key数量
                    Long dbSize = redisTemplate.getRequiredConnectionFactory().getConnection().dbSize();
                    redisInfo.put("keyCount", dbSize != null ? dbSize : 0);
                    
                    // 获取缓存命中率
                    String keyspaceHits = redisTemplate.getRequiredConnectionFactory()
                            .getConnection().info().getProperty("keyspace_hits");
                    String keyspaceMisses = redisTemplate.getRequiredConnectionFactory()
                            .getConnection().info().getProperty("keyspace_misses");
                    
                    long hits = keyspaceHits != null ? Long.parseLong(keyspaceHits) : 0;
                    long misses = keyspaceMisses != null ? Long.parseLong(keyspaceMisses) : 0;
                    double hitRate = (hits + misses) > 0 ? (double) hits / (hits + misses) * 100 : 0;
                    
                    redisInfo.put("keyspaceHits", hits);
                    redisInfo.put("keyspaceMisses", misses);
                    redisInfo.put("hitRate", Math.round(hitRate * 100.0) / 100.0);
                    
                    // 获取运行时间（秒）
                    String uptimeInSeconds = redisTemplate.getRequiredConnectionFactory()
                            .getConnection().info().getProperty("uptime_in_seconds");
                    if (uptimeInSeconds != null) {
                        long seconds = Long.parseLong(uptimeInSeconds);
                        redisInfo.put("uptime", formatUptime(seconds));
                    }
                    
                } catch (Exception e) {
                    log.warn("获取Redis详细信息失败: {}", e.getMessage());
                    redisInfo.put("connectionStatus", "连接异常: " + e.getMessage());
                }
            } else {
                redisInfo.put("connectionStatus", "未配置");
            }

            return Result.success(redisInfo);
        } catch (Exception e) {
            log.error("获取Redis信息失败", e);
            Map<String, Object> errorInfo = new HashMap<>();
            errorInfo.put("connectionStatus", "异常: " + e.getMessage());
            return Result.success(errorInfo);
        }
    }

    /**
     * 格式化字节大小
     */
    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "B";
        return String.format("%.2f %s", bytes / Math.pow(1024, exp), pre);
    }

    /**
     * 格式化运行时间
     */
    private String formatUptime(long seconds) {
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("天");
        if (hours > 0) sb.append(hours).append("小时");
        if (minutes > 0) sb.append(minutes).append("分钟");
        if (secs > 0 || sb.length() == 0) sb.append(secs).append("秒");

        return sb.toString();
    }
}
