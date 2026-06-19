import request from "@/utils/request";

export const aiAskApi = (question) => request.post("/ai/ask", { question });

export const studentForumPermissionApi = (userId) =>
  request.get(`/mobile/forum/permission/${userId}`);

export const studentForumCategoriesApi = () =>
  request.get("/mobile/forum/categories");

export const studentForumStatsApi = (params) =>
  request.get("/mobile/forum/stats", { params });

export const studentForumPostsApi = (params) =>
  request.get("/mobile/forum/posts", { params });

export const studentForumPostDetailApi = (id) =>
  request.get(`/mobile/forum/posts/${id}`);

export const studentForumCommentsApi = (postId) =>
  request.get(`/mobile/forum/comments/${postId}`);

export const studentForumCreatePostApi = (data) =>
  request.post("/mobile/forum/posts", data);

export const studentForumCreateCommentApi = (data) =>
  request.post("/mobile/forum/comments", data);

export const studentForumLikeApi = (data) =>
  request.post("/mobile/forum/posts/like", data);

export const studentForumDeletePostApi = (id, studentId) =>
  request.delete(`/mobile/forum/posts/${id}`, { params: { studentId } });

export const studentForumDeleteCommentApi = (id, studentId) =>
  request.delete(`/mobile/forum/comments/${id}`, { params: { studentId } });

export const studentForumMinePostsApi = (params) =>
  request.get("/mobile/forum/mine/posts", { params });

export const studentForumMineCommentsApi = (params) =>
  request.get("/mobile/forum/mine/comments", { params });

export const studentAttendanceConfigApi = () =>
  request.get("/mobile/attendance/config");

export const studentAttendanceTodayApi = (studentId) =>
  request.get(`/mobile/attendance/today`, { params: { studentId } });

export const studentAttendanceStatsApi = (params) =>
  request.get("/mobile/attendance/stats", { params });

export const studentAttendanceCheckApi = (data) =>
  request.post("/mobile/attendance/check", data);

export const studentNoticesApi = (params) =>
  request.get("/notices", { params });

export const studentLatestNoticesApi = () => request.get("/notices/latest");
