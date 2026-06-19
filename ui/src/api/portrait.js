import request from "@/utils/request";

export const queryPortraitOverviewApi = (params) =>
  request.get("/portrait/overview", { params });

export const queryPortraitRiskDistributionApi = (params) =>
  request.get("/portrait/risk-distribution", { params });

export const queryPortraitClazzRiskRankApi = (params) =>
  request.get("/portrait/clazz-risk-rank", { params });

export const queryPortraitWarningTrendApi = (params) =>
  request.get("/portrait/warning-trend", { params });

export const queryPortraitStudentsApi = (params) =>
  request.get("/portrait/students", { params });

export const queryPortraitStudentDetailApi = (studentId, params) =>
  request.get(`/portrait/students/${studentId}`, { params });

export const queryPortraitWarningsApi = (params) =>
  request.get("/portrait/warnings", { params });

export const handlePortraitWarningApi = (data) =>
  request.put("/portrait/warnings/handle", data);
