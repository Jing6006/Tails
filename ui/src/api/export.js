import request from "@/utils/request";

/**
 * 数据导出 API
 */

// 导出学员信息
export const exportStudentsApi = (params) => {
  return request.get("/export/students", {
    params,
    responseType: "blob",
  });
};

// 导出员工信息
export const exportEmployeesApi = (params) => {
  return request.get("/export/employees", {
    params,
    responseType: "blob",
  });
};

// 导出考勤记录
export const exportAttendanceApi = (params) => {
  return request.get("/export/attendance", {
    params,
    responseType: "blob",
  });
};

// 导出班级信息
export const exportClassesApi = () => {
  return request.get("/export/classes", {
    responseType: "blob",
  });
};

// 导出部门信息
export const exportDeptsApi = () => {
  return request.get("/export/depts", {
    responseType: "blob",
  });
};

// 导出论坛帖子
export const exportForumsApi = () => {
  return request.get("/export/forums", {
    responseType: "blob",
  });
};

// 导出论坛帖子（别名）
export const exportForumApi = () => {
  return request.get("/export/forums", {
    responseType: "blob",
  });
};

// 导出操作日志
export const exportLogsApi = () => {
  return request.get("/export/logs", {
    responseType: "blob",
  });
};

// 下载文件的通用方法
export const downloadFile = (data, filename) => {
  const blob = new Blob([data]);
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  window.URL.revokeObjectURL(url);
};
