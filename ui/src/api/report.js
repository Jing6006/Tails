import request from "@/utils/request";

//统计各个职位员工的人数
export const queryEmpJobDataApi = () => request.get(`/report/empJobData`);

//统计员工性别信息
export const queryEmpGenderDataApi = () => request.get(`/report/empGenderData`);

//统计每一个班级的人数
export const queryStudentCountDataApi = () =>
  request.get(`/report/studentCountData`);

//统计学员的学历信息
export const queryStudentDegreeDataApi = () =>
  request.get(`/report/studentDegreeData`);

// AI 问答接口 - 设置60秒超时，AI响应通常需要较长时间
export const askAIApi = (question) =>
  request.post("/ai/ask", { question }, { timeout: 60000 });

// 获取员工负责班级的学员统计
export const queryEmpClassStudentCountApi = (clazzId) =>
  request.get(`/report/empClassStudentCount`, { params: { clazzId } });

// 获取员工负责班级的学员学历分布
export const queryEmpClassStudentDegreeApi = (clazzId) =>
  request.get(`/report/empClassStudentDegree`, { params: { clazzId } });
