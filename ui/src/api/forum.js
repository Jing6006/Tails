import request from "@/utils/request";

// ==================== 帖子管理 ====================

/**
 * 获取帖子分页列表（管理端）
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.pageSize - 每页条数
 * @param {string} params.keyword - 搜索关键词
 * @param {number} params.categoryId - 分类ID
 * @param {number} params.status - 帖子状态
 */
export const getPostPageApi = (params) => {
  return request.get("/admin/forum/posts", { params });
};

/**
 * 获取帖子详情
 * @param {number} id - 帖子ID
 */
export const getPostDetailApi = (id) => {
  return request.get(`/admin/forum/posts/${id}`);
};

/**
 * 删除帖子
 * @param {number} id - 帖子ID
 */
export const deletePostApi = (id) => {
  return request.delete(`/admin/forum/posts/${id}`);
};

/**
 * 更新帖子状态（置顶、精华等）
 * @param {number} id - 帖子ID
 * @param {Object} data - 更新数据
 * @param {number} data.status - 状态：0隐藏 1正常
 * @param {number} data.isTop - 是否置顶：0否 1是
 * @param {number} data.isEssence - 是否精华：0否 1是
 */
export const updatePostStatusApi = (id, data) => {
  return request.put(`/admin/forum/posts/${id}/status`, data);
};

/**
 * 批量删除帖子
 * @param {number[]} ids - 帖子ID数组
 */
export const batchDeletePostsApi = (ids) => {
  return request.post("/admin/forum/posts/batch-delete", { ids });
};

// ==================== 评论管理 ====================

/**
 * 获取评论分页列表
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.pageSize - 每页条数
 * @param {number} params.postId - 帖子ID（可选）
 * @param {number} params.studentId - 学生ID（可选）
 */
export const getCommentPageApi = (params) => {
  return request.get("/admin/forum/comments", { params });
};

/**
 * 删除评论
 * @param {number} id - 评论ID
 */
export const deleteCommentApi = (id) => {
  return request.delete(`/admin/forum/comments/${id}`);
};

// ==================== 关键词拦截 ====================
// 这些接口与后端 AdminForumModerationController 保持一一对应，供论坛管理页的“关键词拦截”tab 使用。

/**
 * 获取论坛关键词拦截设置
 */
export const getForumModerationSettingsApi = () => {
  return request.get("/admin/forum/moderation/settings");
};

/**
 * 更新论坛关键词拦截设置
 * @param {Object} data - 设置数据
 * @param {number} data.autoBanEnabled - 是否自动封禁：0关闭 1开启
 * @param {number} data.violationThreshold - 违规次数阈值
 */
export const updateForumModerationSettingsApi = (data) => {
  return request.put("/admin/forum/moderation/settings", data);
};

/**
 * 获取拦截关键词分页列表
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.pageSize - 每页条数
 * @param {string} params.keyword - 搜索关键词
 */
export const getForumKeywordPageApi = (params) => {
  return request.get("/admin/forum/moderation/keywords", { params });
};

/**
 * 新增拦截关键词
 * @param {Object} data - 关键词数据
 * @param {string} data.keyword - 关键词
 * @param {number} data.status - 状态：0停用 1启用
 */
export const createForumKeywordApi = (data) => {
  return request.post("/admin/forum/moderation/keywords", data);
};

/**
 * 更新拦截关键词
 * @param {number} id - 关键词ID
 * @param {Object} data - 关键词数据
 */
export const updateForumKeywordApi = (id, data) => {
  return request.put(`/admin/forum/moderation/keywords/${id}`, data);
};

/**
 * 删除拦截关键词
 * @param {number} id - 关键词ID
 */
export const deleteForumKeywordApi = (id) => {
  return request.delete(`/admin/forum/moderation/keywords/${id}`);
};

// ==================== 学生权限管理 ====================

/**
 * 获取发帖学生列表（有发帖记录的学生）
 * @param {Object} params - 查询参数
 * @param {number} params.page - 页码
 * @param {number} params.pageSize - 每页条数
 * @param {string} params.keyword - 搜索关键词
 */
export const getForumStudentsApi = (params) => {
  return request.get("/admin/forum/students", { params });
};

/**
 * 获取学生论坛权限详情
 * @param {number} studentId - 学生ID
 */
export const getStudentPermissionApi = (studentId) => {
  return request.get(`/admin/forum/students/${studentId}/permission`);
};

/**
 * 更新学生论坛权限
 * @param {number} studentId - 学生ID
 * @param {Object} data - 权限数据
 * @param {number} data.isBanned - 是否封号：0正常 1封号
 * @param {number} data.canPost - 是否允许发帖：0禁止 1允许
 * @param {number} data.canComment - 是否允许评论：0禁止 1允许
 * @param {number} data.canView - 是否允许查看帖子：0禁止 1允许
 * @param {string} data.banReason - 封号原因
 * @param {string} data.banEndTime - 封号结束时间（null表示永久）
 */
export const updateStudentPermissionApi = (studentId, data) => {
  return request.put(`/admin/forum/students/${studentId}/permission`, data);
};

/**
 * 解封学生账号
 * @param {number} studentId - 学生ID
 */
export const unbanStudentApi = (studentId) => {
  return request.put(`/admin/forum/students/${studentId}/unban`, {});
};

// ==================== 论坛统计 ====================

/**
 * 获取论坛统计数据
 */
export const getForumStatsApi = () => {
  return request.get("/admin/forum/stats");
};

// ==================== 分类管理 ====================

/**
 * 获取所有分类
 */
export const getCategoryListApi = () => {
  return request.get("/admin/forum/categories");
};

/**
 * 添加分类
 * @param {Object} data - 分类数据
 * @param {string} data.name - 分类名称
 */
export const addCategoryApi = (data) => {
  return request.post("/admin/forum/categories", data);
};

/**
 * 更新分类
 * @param {number} id - 分类ID
 * @param {Object} data - 分类数据
 */
export const updateCategoryApi = (id, data) => {
  return request.put(`/admin/forum/categories/${id}`, data);
};

/**
 * 删除分类
 * @param {number} id - 分类ID
 */
export const deleteCategoryApi = (id) => {
  return request.delete(`/admin/forum/categories/${id}`);
};
