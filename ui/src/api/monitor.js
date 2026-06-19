import request from "@/utils/request";

/**
 * 系统监控 API
 */

// 获取服务器性能信息
export const getServerInfoApi = () => {
  return request.get("/monitor/server");
};

// 获取 JVM 信息
export const getJvmInfoApi = () => {
  return request.get("/monitor/jvm");
};

// 获取数据库连接池信息
export const getDatabaseInfoApi = () => {
  return request.get("/monitor/database");
};

// 获取系统基本信息
export const getSystemInfoApi = () => {
  return request.get("/monitor/info");
};

// 获取 Redis 监控信息
export const getRedisInfoApi = () => {
  return request.get("/monitor/redis");
};
