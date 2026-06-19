import request from "@/utils/request";

// 添加公告
export const addNoticeApi = (data) => request.post("/notices", data);

// 获取最新公告列表（顶部 5 条）
export const getLatestNoticesApi = () => request.get("/notices/latest");

// 查询公告列表（分页）
export const queryPageApi = (page, pageSize) =>
  request.get(`/notices?page=${page}&pageSize=${pageSize}`);

// 删除公告
export const deleteNoticeApi = (ids) => request.delete(`/notices?ids=${ids}`);
