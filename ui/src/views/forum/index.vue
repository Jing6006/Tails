<script setup>
import { ref, onMounted, computed } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  ChatLineRound,
  Search,
  Refresh,
  Delete,
  View,
  User,
  Warning,
  Lock,
  Unlock,
  Setting,
  Document,
  ChatDotSquare,
  Plus,
  Edit,
  Download,
} from "@element-plus/icons-vue";
import {
  getPostPageApi,
  deletePostApi,
  updatePostStatusApi,
  batchDeletePostsApi,
  getCommentPageApi,
  deleteCommentApi,
  getForumStudentsApi,
  getStudentPermissionApi,
  updateStudentPermissionApi,
  unbanStudentApi,
  getForumStatsApi,
  getCategoryListApi,
  getForumModerationSettingsApi,
  updateForumModerationSettingsApi,
  getForumKeywordPageApi,
  createForumKeywordApi,
  updateForumKeywordApi,
  deleteForumKeywordApi,
} from "@/api/forum";
import { exportForumApi } from "@/api/export";

// 导出论坛数据
const handleExport = async () => {
  try {
    ElMessage.info("正在导出，请稍候...");
    const res = await exportForumApi();

    const blob = new Blob([res]);
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `论坛数据_${new Date().toLocaleDateString()}.xlsx`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);

    ElMessage.success("导出成功");
  } catch (error) {
    console.error("导出失败:", error);
    ElMessage.error("导出失败");
  }
};

// ==================== 状态定义 ====================
const activeTab = ref("posts");
const loading = ref(false);
const studentsLoading = ref(false);
const commentsLoading = ref(false);
const moderationLoading = ref(false);
const moderationSettingsLoading = ref(false);
const keywordSaving = ref(false);

// 帖子相关
const postTable = ref([]);
const postPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0,
});
const postSearch = ref({
  keyword: "",
  categoryId: "",
  status: "",
});
const selectedPosts = ref([]);
const postDetailVisible = ref(false);
const currentPost = ref({});

// 评论相关
const commentTable = ref([]);
const commentPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0,
});
const commentSearch = ref({
  keyword: "",
  postId: "",
});

// 关键词拦截相关：设置区和关键词列表分开维护，避免保存设置时影响当前分页状态。
const keywordTable = ref([]);
const keywordPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0,
});
const keywordSearch = ref({
  keyword: "",
});
const moderationSettings = ref({
  autoBanEnabled: 1,
  violationThreshold: 3,
});
const keywordDialogVisible = ref(false);
const keywordDialogMode = ref("create");
const keywordForm = ref({
  id: "",
  keyword: "",
  status: 1,
});
const keywordDialogTitle = computed(() =>
  keywordDialogMode.value === "create" ? "新增拦截关键词" : "编辑拦截关键词"
);

// 学生权限相关
const studentTable = ref([]);
const studentPagination = ref({
  page: 1,
  pageSize: 10,
  total: 0,
});
const studentSearch = ref({
  keyword: "",
  status: "", // banned / normal
});
const permissionDialogVisible = ref(false);
const currentStudent = ref({
  id: "",
  name: "",
  className: "",
});
const permissionForm = ref({
  isBanned: 0,
  canPost: 1,
  canComment: 1,
  canView: 1,
  banReason: "",
  banEndTime: "",
});

const createDefaultPermissionForm = () => ({
  isBanned: 0,
  canPost: 1,
  canComment: 1,
  canView: 1,
  banReason: "",
  banEndTime: "",
});

// 分类列表
const categoryList = ref([]);

// 统计数据
const stats = ref({
  totalPosts: 0,
  totalComments: 0,
  totalStudents: 0,
  bannedStudents: 0,
});

// ==================== 帖子管理方法 ====================
const loadPosts = async () => {
  loading.value = true;
  try {
    const res = await getPostPageApi({
      page: postPagination.value.page,
      pageSize: postPagination.value.pageSize,
      ...postSearch.value,
    });
    if (res && res.code === 1) {
      // 兼容后端返回 data.list 或 data.rows
      const rawList = res.data.list || res.data.rows || [];
      // 字段名适配：后端 authorName -> 前端 studentName
      postTable.value = rawList.map((item) => ({
        ...item,
        studentName: item.studentName || item.authorName || "",
        studentId: item.studentId || item.authorId,
        categoryName: item.categoryName || item.category || "未分类",
      }));
      postPagination.value.total = res.data.total || 0;
    }
  } catch (error) {
    console.error("加载帖子失败:", error);
    ElMessage.error("加载帖子列表失败");
  } finally {
    loading.value = false;
  }
};

const handlePostSearch = () => {
  postPagination.value.page = 1;
  loadPosts();
};

const handlePostPageChange = (page) => {
  postPagination.value.page = page;
  loadPosts();
};

const handlePostSizeChange = (size) => {
  postPagination.value.pageSize = size;
  postPagination.value.page = 1;
  loadPosts();
};

const handlePostSelectionChange = (selection) => {
  selectedPosts.value = selection;
};

const viewPostDetail = async (row) => {
  currentPost.value = row;
  postDetailVisible.value = true;
};

const deletePost = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除帖子《${row.title}》吗？`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    const res = await deletePostApi(row.id);
    if (res && res.code === 1) {
      ElMessage.success("删除成功");
      loadPosts();
      loadStats();
    } else {
      ElMessage.error(res.msg || "删除失败");
    }
  } catch (error) {
    if (error !== "cancel") {
      console.error("删除帖子失败:", error);
    }
  }
};

const batchDeletePosts = async () => {
  if (selectedPosts.value.length === 0) {
    ElMessage.warning("请先选择要删除的帖子");
    return;
  }
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedPosts.value.length} 篇帖子吗？`,
      "提示",
      {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      }
    );
    const ids = selectedPosts.value.map((p) => p.id);
    const res = await batchDeletePostsApi(ids);
    if (res && res.code === 1) {
      ElMessage.success("批量删除成功");
      loadPosts();
      loadStats();
    } else {
      ElMessage.error(res.msg || "删除失败");
    }
  } catch (error) {
    if (error !== "cancel") {
      console.error("批量删除失败:", error);
    }
  }
};

const togglePostStatus = async (row, field) => {
  const newValue = row[field] === 1 ? 0 : 1;
  const fieldNames = {
    status: "显示状态",
    isTop: "置顶",
    isEssence: "精华",
  };
  try {
    const res = await updatePostStatusApi(row.id, { [field]: newValue });
    if (res && res.code === 1) {
      ElMessage.success(`${fieldNames[field]}已更新`);
      loadPosts();
    } else {
      ElMessage.error(res.msg || "操作失败");
    }
  } catch (error) {
    console.error("更新帖子状态失败:", error);
  }
};

const resetPostSearch = () => {
  postSearch.value = { keyword: "", categoryId: "", status: "" };
  handlePostSearch();
};

// ==================== 评论管理方法 ====================
const loadComments = async () => {
  commentsLoading.value = true;
  try {
    const res = await getCommentPageApi({
      page: commentPagination.value.page,
      pageSize: commentPagination.value.pageSize,
      ...commentSearch.value,
    });
    if (res && res.code === 1) {
      // 兼容后端返回 data.list 或 data.rows
      commentTable.value = res.data.list || res.data.rows || [];
      commentPagination.value.total = res.data.total || 0;
    }
  } catch (error) {
    console.error("加载评论失败:", error);
    ElMessage.error("加载评论列表失败");
  } finally {
    commentsLoading.value = false;
  }
};

const handleCommentSearch = () => {
  commentPagination.value.page = 1;
  loadComments();
};

const handleCommentPageChange = (page) => {
  commentPagination.value.page = page;
  loadComments();
};

const deleteComment = async (row) => {
  try {
    await ElMessageBox.confirm("确定要删除该评论吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    const res = await deleteCommentApi(row.id);
    if (res && res.code === 1) {
      ElMessage.success("删除成功");
      loadComments();
      loadStats();
    } else {
      ElMessage.error(res.msg || "删除失败");
    }
  } catch (error) {
    if (error !== "cancel") {
      console.error("删除评论失败:", error);
    }
  }
};

// ==================== 关键词拦截方法 ====================
// 加载自动封禁配置，后端固定返回 id=1 的全局配置记录。
const loadModerationSettings = async () => {
  moderationSettingsLoading.value = true;
  try {
    const res = await getForumModerationSettingsApi();
    if (res && res.code === 1 && res.data) {
      moderationSettings.value = {
        autoBanEnabled: Number(res.data.autoBanEnabled ?? 1),
        violationThreshold: Number(res.data.violationThreshold ?? 3),
      };
    }
  } catch (error) {
    console.error("加载关键词拦截设置失败:", error);
    ElMessage.error("加载关键词拦截设置失败");
  } finally {
    moderationSettingsLoading.value = false;
  }
};

// 保存自动封禁开关和阈值；阈值先在前端校验，后端 service 仍会再次兜底。
const saveModerationSettings = async () => {
  const threshold = Number(moderationSettings.value.violationThreshold);
  if (!Number.isInteger(threshold) || threshold < 1) {
    ElMessage.warning("自动封禁阈值必须大于0");
    return;
  }

  try {
    const res = await updateForumModerationSettingsApi({
      autoBanEnabled: Number(moderationSettings.value.autoBanEnabled),
      violationThreshold: threshold,
    });
    if (res && res.code === 1) {
      ElMessage.success("关键词拦截设置已保存");
      moderationSettings.value = {
        autoBanEnabled: Number(
          res.data?.autoBanEnabled ?? moderationSettings.value.autoBanEnabled
        ),
        violationThreshold: Number(res.data?.violationThreshold ?? threshold),
      };
    } else {
      ElMessage.error(res.msg || "保存设置失败");
    }
  } catch (error) {
    console.error("保存关键词拦截设置失败:", error);
    ElMessage.error("保存设置失败");
  }
};

// 分页加载拦截关键词，后端返回 list/total，兼容 rows 字段是为了保持旧分页写法一致。
const loadKeywords = async () => {
  moderationLoading.value = true;
  try {
    const res = await getForumKeywordPageApi({
      page: keywordPagination.value.page,
      pageSize: keywordPagination.value.pageSize,
      keyword: keywordSearch.value.keyword,
    });
    if (res && res.code === 1) {
      keywordTable.value = res.data?.list || res.data?.rows || [];
      keywordPagination.value.total = res.data?.total || 0;
    }
  } catch (error) {
    console.error("加载拦截关键词失败:", error);
    ElMessage.error("加载拦截关键词失败");
  } finally {
    moderationLoading.value = false;
  }
};

const handleKeywordSearch = () => {
  keywordPagination.value.page = 1;
  loadKeywords();
};

const resetKeywordSearch = () => {
  keywordSearch.value = { keyword: "" };
  handleKeywordSearch();
};

const handleKeywordPageChange = (page) => {
  keywordPagination.value.page = page;
  loadKeywords();
};

const handleKeywordSizeChange = (size) => {
  keywordPagination.value.pageSize = size;
  keywordPagination.value.page = 1;
  loadKeywords();
};

const openCreateKeywordDialog = () => {
  keywordDialogMode.value = "create";
  keywordForm.value = {
    id: "",
    keyword: "",
    status: 1,
  };
  keywordDialogVisible.value = true;
};

const openEditKeywordDialog = (row) => {
  keywordDialogMode.value = "edit";
  keywordForm.value = {
    id: row.id,
    keyword: row.keyword || "",
    status: Number(row.status ?? 1),
  };
  keywordDialogVisible.value = true;
};

// 新增和编辑共用一个弹窗，通过 keywordDialogMode 决定调用 post 还是 put。
const saveKeyword = async () => {
  const keyword = keywordForm.value.keyword.trim();
  if (!keyword) {
    ElMessage.warning("请输入拦截关键词");
    return;
  }

  keywordSaving.value = true;
  try {
    const payload = {
      keyword,
      status: Number(keywordForm.value.status),
    };
    const res =
      keywordDialogMode.value === "create"
        ? await createForumKeywordApi(payload)
        : await updateForumKeywordApi(keywordForm.value.id, payload);

    if (res && res.code === 1) {
      ElMessage.success(
        keywordDialogMode.value === "create" ? "新增成功" : "保存成功"
      );
      keywordDialogVisible.value = false;
      loadKeywords();
    } else {
      ElMessage.error(res.msg || "保存失败");
    }
  } catch (error) {
    console.error("保存拦截关键词失败:", error);
    ElMessage.error("保存失败");
  } finally {
    keywordSaving.value = false;
  }
};

// 删除关键词后立即刷新当前页，让后台列表和实际拦截规则保持同步。
const deleteKeyword = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除关键词“${row.keyword}”吗？`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    const res = await deleteForumKeywordApi(row.id);
    if (res && res.code === 1) {
      ElMessage.success("删除成功");
      loadKeywords();
    } else {
      ElMessage.error(res.msg || "删除失败");
    }
  } catch (error) {
    if (error !== "cancel") {
      console.error("删除拦截关键词失败:", error);
    }
  }
};

const handleKeywordDialogClose = () => {
  keywordForm.value = {
    id: "",
    keyword: "",
    status: 1,
  };
};

// ==================== 学生权限管理方法 ====================
const loadStudents = async () => {
  studentsLoading.value = true;
  try {
    const res = await getForumStudentsApi({
      page: studentPagination.value.page,
      pageSize: studentPagination.value.pageSize,
      ...studentSearch.value,
    });
    if (res && res.code === 1) {
      // 兼容后端返回 data.list 或 data.rows
      studentTable.value = res.data.list || res.data.rows || [];
      studentPagination.value.total = res.data.total || 0;
    }
  } catch (error) {
    console.error("加载学生列表失败:", error);
    ElMessage.error("加载学生列表失败");
  } finally {
    studentsLoading.value = false;
  }
};

const handleStudentSearch = () => {
  studentPagination.value.page = 1;
  loadStudents();
};

const handleStudentPageChange = (page) => {
  studentPagination.value.page = page;
  loadStudents();
};

const openPermissionDialog = async (row) => {
  currentStudent.value = {
    id: row?.id ?? "",
    name: row?.name || row?.studentName || "-",
    className: row?.className || "-",
  };
  permissionForm.value = createDefaultPermissionForm();
  permissionDialogVisible.value = true;
  try {
    const res = await getStudentPermissionApi(currentStudent.value.id);
    if (res && res.code === 1 && res.data) {
      permissionForm.value = {
        isBanned: Number(res.data.isBanned ?? 0),
        canPost: Number(res.data.canPost ?? 1),
        canComment: Number(res.data.canComment ?? 1),
        canView: Number(res.data.canView ?? 1),
        banReason: res.data.banReason || "",
        banEndTime: res.data.banEndTime || "",
      };
    }
  } catch (error) {
    console.error("获取权限详情失败:", error);
  }
};

const savePermission = async () => {
  try {
    const res = await updateStudentPermissionApi(
      currentStudent.value.id,
      permissionForm.value
    );
    if (res && res.code === 1) {
      ElMessage.success("权限设置成功");
      permissionDialogVisible.value = false;
      loadStudents();
      loadStats();
    } else {
      ElMessage.error(res.msg || "设置失败");
    }
  } catch (error) {
    console.error("保存权限失败:", error);
    ElMessage.error("保存权限失败");
  }
};

const unbanStudent = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要解封学生 ${row.name} 的账号吗？`,
      "提示",
      {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "info",
      }
    );
    const res = await unbanStudentApi(row.id);
    if (res && res.code === 1) {
      ElMessage.success("解封成功");
      loadStudents();
      loadStats();
    } else {
      ElMessage.error(res.msg || "解封失败");
    }
  } catch (error) {
    if (error !== "cancel") {
      console.error("解封失败:", error);
    }
  }
};

const resetStudentSearch = () => {
  studentSearch.value = { keyword: "", status: "" };
  handleStudentSearch();
};

const handlePermissionDialogClose = () => {
  currentStudent.value = {
    id: "",
    name: "",
    className: "",
  };
  permissionForm.value = createDefaultPermissionForm();
};

// ==================== 统计与分类 ====================
const loadStats = async () => {
  try {
    const res = await getForumStatsApi();
    console.log("[Forum] stats接口响应:", res);
    if (res && res.code === 1 && res.data) {
      // 字段映射：后端返回字段名 -> 前端期望字段名
      stats.value = {
        totalPosts: res.data.postCount || 0,
        totalComments: res.data.commentCount || 0,
        totalStudents: res.data.activeUsers || 0,
        bannedStudents: res.data.bannedUsers || 0,
      };
      console.log("[Forum] stats映射后:", stats.value);
    }
  } catch (error) {
    console.error("加载统计数据失败:", error);
  }
};

const loadCategories = async () => {
  try {
    const res = await getCategoryListApi();
    console.log("[Forum] categories接口响应:", res);
    if (res && res.code === 1) {
      categoryList.value = res.data || [];
      console.log("[Forum] 分类列表:", categoryList.value);
    }
  } catch (error) {
    console.error("加载分类失败:", error);
  }
};

// ==================== 工具方法 ====================
const formatDate = (dateStr) => {
  if (!dateStr) return "-";
  return new Date(dateStr).toLocaleString();
};

const truncate = (str, len = 50) => {
  if (!str) return "";
  return str.length > len ? str.substring(0, len) + "..." : str;
};

// Tab切换时加载数据
const handleTabChange = (tab) => {
  if (tab === "posts" && postTable.value.length === 0) {
    loadPosts();
  } else if (tab === "students" && studentTable.value.length === 0) {
    loadStudents();
  } else if (tab === "comments" && commentTable.value.length === 0) {
    loadComments();
  } else if (tab === "moderation") {
    loadModerationSettings();
    loadKeywords();
  }
};

onMounted(() => {
  loadCategories();
  loadStats();
  loadPosts();
});
</script>

<template>
  <div class="page-shell">
    <!-- 页面标题 -->
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Forum · 论坛</div>
        <h1 class="page-header__title">论坛管理</h1>
        <p class="page-header__desc">管理帖子、评论及学生论坛权限。</p>
      </div>
    </header>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card stat-posts">
          <div class="stat-content">
            <el-icon class="stat-icon"><Document /></el-icon>
            <div class="stat-info">
              <div class="stat-count">{{ stats.totalPosts || 0 }}</div>
              <div class="stat-label small-caps">帖子总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-comments">
          <div class="stat-content">
            <el-icon class="stat-icon"><ChatDotSquare /></el-icon>
            <div class="stat-info">
              <div class="stat-count">{{ stats.totalComments || 0 }}</div>
              <div class="stat-label small-caps">评论总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-students">
          <div class="stat-content">
            <el-icon class="stat-icon"><User /></el-icon>
            <div class="stat-info">
              <div class="stat-count">{{ stats.totalStudents || 0 }}</div>
              <div class="stat-label small-caps">发帖学生</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-banned">
          <div class="stat-content">
            <el-icon class="stat-icon"><Lock /></el-icon>
            <div class="stat-info">
              <div class="stat-count">{{ stats.bannedStudents || 0 }}</div>
              <div class="stat-label small-caps">封禁账号</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主内容区域 -->
    <el-card class="main-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 帖子管理 Tab -->
        <el-tab-pane label="帖子管理" name="posts">
          <!-- 搜索栏 -->
          <div class="search-bar">
            <el-input
              v-model="postSearch.keyword"
              placeholder="搜索帖子标题/内容"
              :prefix-icon="Search"
              clearable
              style="width: 250px"
              @keyup.enter="handlePostSearch"
            />
            <el-select
              v-model="postSearch.categoryId"
              placeholder="选择分类"
              clearable
              style="width: 150px"
            >
              <el-option
                v-for="cat in categoryList"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
            <el-select
              v-model="postSearch.status"
              placeholder="帖子状态"
              clearable
              style="width: 120px"
            >
              <el-option label="正常" :value="1" />
              <el-option label="隐藏" :value="0" />
            </el-select>
            <el-button type="primary" @click="handlePostSearch">搜索</el-button>
            <el-button @click="resetPostSearch">重置</el-button>
            <el-button type="warning" :icon="Download" @click="handleExport"
              >导出Excel</el-button
            >
            <el-button
              type="danger"
              :icon="Delete"
              :disabled="selectedPosts.length === 0"
              @click="batchDeletePosts"
            >
              批量删除 ({{ selectedPosts.length }})
            </el-button>
          </div>

          <!-- 帖子表格 -->
          <el-table
            :data="postTable"
            v-loading="loading"
            stripe
            border
            @selection-change="handlePostSelectionChange"
          >
            <el-table-column type="selection" width="50" />
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="title" label="标题" min-width="180">
              <template #default="{ row }">
                <div class="post-title">
                  <el-tag v-if="row.isTop === 1" type="danger" size="small"
                    >置顶</el-tag
                  >
                  <el-tag v-if="row.isEssence === 1" type="warning" size="small"
                    >精华</el-tag
                  >
                  <span>{{ row.title }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="studentName" label="发布者" width="100" />
            <el-table-column prop="categoryName" label="分类" width="100" />
            <el-table-column label="数据" width="120">
              <template #default="{ row }">
                <span class="data-badge"
                  ><el-icon><View /></el-icon> {{ row.viewCount || 0 }}</span
                >
                <span class="data-badge"
                  ><el-icon><ChatDotSquare /></el-icon>
                  {{ row.commentCount || 0 }}</span
                >
                <span class="data-badge"
                  ><el-icon><Warning /></el-icon> {{ row.likeCount || 0 }}</span
                >
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">
                  {{ row.status === 1 ? "正常" : "隐藏" }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="发布时间" width="160">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="260" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  link
                  @click="viewPostDetail(row)"
                >
                  查看
                </el-button>
                <el-button
                  size="small"
                  :type="row.isTop === 1 ? 'warning' : 'default'"
                  link
                  @click="togglePostStatus(row, 'isTop')"
                >
                  {{ row.isTop === 1 ? "取消置顶" : "置顶" }}
                </el-button>
                <el-button
                  size="small"
                  :type="row.isEssence === 1 ? 'warning' : 'default'"
                  link
                  @click="togglePostStatus(row, 'isEssence')"
                >
                  {{ row.isEssence === 1 ? "取消精华" : "加精" }}
                </el-button>
                <el-button
                  size="small"
                  :type="row.status === 1 ? 'info' : 'success'"
                  link
                  @click="togglePostStatus(row, 'status')"
                >
                  {{ row.status === 1 ? "隐藏" : "显示" }}
                </el-button>
                <el-button
                  size="small"
                  type="danger"
                  link
                  @click="deletePost(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="postPagination.page"
              v-model:page-size="postPagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="postPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handlePostSizeChange"
              @current-change="handlePostPageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 评论管理 Tab -->
        <el-tab-pane label="评论管理" name="comments">
          <div class="search-bar">
            <el-input
              v-model="commentSearch.keyword"
              placeholder="搜索评论内容"
              :prefix-icon="Search"
              clearable
              style="width: 250px"
              @keyup.enter="handleCommentSearch"
            />
            <el-button type="primary" @click="handleCommentSearch"
              >搜索</el-button
            >
          </div>

          <el-table
            :data="commentTable"
            v-loading="commentsLoading"
            stripe
            border
          >
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="content" label="评论内容" min-width="250">
              <template #default="{ row }">
                {{ truncate(row.content, 80) }}
              </template>
            </el-table-column>
            <el-table-column prop="authorName" label="评论者" width="100" />
            <el-table-column prop="postId" label="所属帖子ID" width="100" />
            <el-table-column prop="createTime" label="评论时间" width="160">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="danger"
                  link
                  @click="deleteComment(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="commentPagination.page"
              v-model:page-size="commentPagination.pageSize"
              :total="commentPagination.total"
              layout="total, prev, pager, next"
              @current-change="handleCommentPageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 关键词拦截 Tab -->
        <el-tab-pane label="关键词拦截" name="moderation">
          <div
            class="moderation-settings-panel"
            v-loading="moderationSettingsLoading"
          >
            <div class="moderation-settings-header">
              <div>
                <h3>自动封禁设置</h3>
                <p>
                  学员发布内容命中启用关键词时记录违规次数，达到阈值后自动封禁账号。
                </p>
              </div>
              <el-button
                type="primary"
                :icon="Setting"
                @click="saveModerationSettings"
              >
                保存设置
              </el-button>
            </div>
            <el-form
              :model="moderationSettings"
              label-width="110px"
              class="moderation-settings-form"
            >
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="自动封禁">
                    <el-switch
                      v-model="moderationSettings.autoBanEnabled"
                      :active-value="1"
                      :inactive-value="0"
                      active-text="开启"
                      inactive-text="关闭"
                    />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="封禁阈值">
                    <el-input-number
                      v-model="moderationSettings.violationThreshold"
                      :min="1"
                      :step="1"
                      controls-position="right"
                    />
                    <span class="form-help-text">次违规后封禁</span>
                  </el-form-item>
                </el-col>
              </el-row>
            </el-form>
          </div>

          <div class="search-bar">
            <el-input
              v-model="keywordSearch.keyword"
              placeholder="搜索拦截关键词"
              :prefix-icon="Search"
              clearable
              style="width: 240px"
              @keyup.enter="handleKeywordSearch"
            />
            <el-button type="primary" @click="handleKeywordSearch"
              >搜索</el-button
            >
            <el-button :icon="Refresh" @click="resetKeywordSearch"
              >重置</el-button
            >
            <el-button
              type="success"
              :icon="Plus"
              @click="openCreateKeywordDialog"
            >
              新增关键词
            </el-button>
          </div>

          <el-table
            :data="keywordTable"
            v-loading="moderationLoading"
            stripe
            border
          >
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="keyword" label="拦截关键词" min-width="220">
              <template #default="{ row }">
                <el-tag type="warning">{{ row.keyword }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'">
                  {{ row.status === 1 ? "启用" : "停用" }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="160">
              <template #default="{ row }">
                {{ formatDate(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="160">
              <template #default="{ row }">
                {{ formatDate(row.updateTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  link
                  :icon="Edit"
                  @click="openEditKeywordDialog(row)"
                >
                  编辑
                </el-button>
                <el-button
                  size="small"
                  type="danger"
                  link
                  :icon="Delete"
                  @click="deleteKeyword(row)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="keywordPagination.page"
              v-model:page-size="keywordPagination.pageSize"
              :page-sizes="[10, 20, 50]"
              :total="keywordPagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleKeywordSizeChange"
              @current-change="handleKeywordPageChange"
            />
          </div>
        </el-tab-pane>

        <!-- 学生权限管理 Tab -->
        <el-tab-pane label="学生权限" name="students">
          <div class="search-bar">
            <el-input
              v-model="studentSearch.keyword"
              placeholder="搜索学生姓名"
              :prefix-icon="Search"
              clearable
              style="width: 200px"
              @keyup.enter="handleStudentSearch"
            />
            <el-select
              v-model="studentSearch.status"
              placeholder="账号状态"
              clearable
              style="width: 120px"
            >
              <el-option label="正常" value="normal" />
              <el-option label="已封禁" value="banned" />
            </el-select>
            <el-button type="primary" @click="handleStudentSearch"
              >搜索</el-button
            >
            <el-button @click="resetStudentSearch">重置</el-button>
          </div>

          <el-table
            :data="studentTable"
            v-loading="studentsLoading"
            stripe
            border
          >
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="学生姓名" width="100" />
            <el-table-column prop="className" label="所属班级" width="150" />
            <el-table-column prop="postCount" label="发帖数" width="80" />
            <el-table-column prop="commentCount" label="评论数" width="80" />
            <el-table-column label="权限状态" min-width="180">
              <template #default="{ row }">
                <div class="permission-tags">
                  <el-tag v-if="row.isBanned === 1" type="danger" size="small"
                    >已封禁</el-tag
                  >
                  <el-tag
                    v-if="row.canPost === 0"
                    type="warning"
                    size="small"
                    style="margin-left: 4px"
                    >禁止发帖</el-tag
                  >
                  <el-tag
                    v-if="row.canComment === 0"
                    type="warning"
                    size="small"
                    style="margin-left: 4px"
                    >禁止评论</el-tag
                  >
                  <el-tag
                    v-if="row.canView === 0"
                    type="warning"
                    size="small"
                    style="margin-left: 4px"
                    >禁止查看</el-tag
                  >
                  <span
                    v-if="
                      row.isBanned !== 1 &&
                      row.canPost !== 0 &&
                      row.canComment !== 0 &&
                      row.canView !== 0
                    "
                    class="normal-status"
                    >正常</span
                  >
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="lastPostTime" label="最后发帖" width="160">
              <template #default="{ row }">
                {{ formatDate(row.lastPostTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  link
                  :icon="Setting"
                  @click="openPermissionDialog(row)"
                >
                  权限设置
                </el-button>
                <el-button
                  v-if="row.isBanned === 1"
                  size="small"
                  type="success"
                  link
                  :icon="Unlock"
                  @click="unbanStudent(row)"
                >
                  解封
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="studentPagination.page"
              v-model:page-size="studentPagination.pageSize"
              :total="studentPagination.total"
              layout="total, prev, pager, next"
              @current-change="handleStudentPageChange"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 帖子详情弹窗 -->
    <el-dialog
      v-model="postDetailVisible"
      title="帖子详情"
      width="700px"
      destroy-on-close
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="帖子ID">{{
          currentPost.id
        }}</el-descriptions-item>
        <el-descriptions-item label="发布者">{{
          currentPost.studentName
        }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{
          currentPost.categoryName
        }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{
          formatDate(currentPost.createTime)
        }}</el-descriptions-item>
        <el-descriptions-item label="浏览量">{{
          currentPost.viewCount || 0
        }}</el-descriptions-item>
        <el-descriptions-item label="评论数">{{
          currentPost.commentCount || 0
        }}</el-descriptions-item>
        <el-descriptions-item label="点赞数">{{
          currentPost.likeCount || 0
        }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentPost.status === 1 ? 'success' : 'info'">
            {{ currentPost.status === 1 ? "正常" : "隐藏" }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{
          currentPost.title
        }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div class="post-content-preview">
            {{ currentPost.content }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentPost.images" label="图片" :span="2">
          <div class="post-images">
            <el-image
              v-for="(img, idx) in currentPost.images.split(',')"
              :key="idx"
              :src="img"
              :preview-src-list="currentPost.images.split(',')"
              fit="cover"
              class="post-image"
            />
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 关键词弹窗 -->
    <el-dialog
      v-model="keywordDialogVisible"
      :title="keywordDialogTitle"
      width="460px"
      destroy-on-close
      @closed="handleKeywordDialogClose"
    >
      <el-form :model="keywordForm" label-width="100px">
        <el-form-item label="关键词">
          <el-input
            v-model="keywordForm.keyword"
            maxlength="100"
            show-word-limit
            placeholder="例如：测试违禁词1"
            @keyup.enter="saveKeyword"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="keywordForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="keywordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="keywordSaving" @click="saveKeyword">
          保存
        </el-button>
      </template>
    </el-dialog>

    <!-- 权限设置弹窗 -->
    <el-dialog
      v-model="permissionDialogVisible"
      title="学生论坛权限设置"
      width="500px"
      destroy-on-close
      @closed="handlePermissionDialogClose"
    >
      <div class="student-info">
        <span>学生：{{ currentStudent.name }}</span>
        <span style="margin-left: 20px"
          >班级：{{ currentStudent.className }}</span
        >
      </div>
      <el-form
        :model="permissionForm"
        label-width="100px"
        style="margin-top: 20px"
      >
        <el-form-item label="账号状态">
          <el-radio-group v-model="permissionForm.isBanned">
            <el-radio :label="0">正常</el-radio>
            <el-radio :label="1">封禁</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="permissionForm.isBanned === 1" label="封号原因">
          <el-input
            v-model="permissionForm.banReason"
            type="textarea"
            :rows="2"
            placeholder="请输入封号原因"
          />
        </el-form-item>
        <el-form-item v-if="permissionForm.isBanned === 1" label="解封时间">
          <el-date-picker
            v-model="permissionForm.banEndTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择解封时间（留空为永久）"
            style="width: 100%"
          />
        </el-form-item>
        <el-divider content-position="left">功能权限</el-divider>
        <el-form-item label="发帖权限">
          <el-radio-group v-model="permissionForm.canPost">
            <el-radio :label="1">允许</el-radio>
            <el-radio :label="0">禁止</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="评论权限">
          <el-radio-group v-model="permissionForm.canComment">
            <el-radio :label="1">允许</el-radio>
            <el-radio :label="0">禁止</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="查看权限">
          <el-radio-group v-model="permissionForm.canView">
            <el-radio :label="1">允许</el-radio>
            <el-radio :label="0">禁止</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePermission">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.stats-row {
  margin-bottom: var(--space-5);
}

.stat-card {
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  background: var(--color-card);
  transition: box-shadow var(--duration-base) var(--ease-out),
    transform var(--duration-base) var(--ease-out);
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
}

.stat-card.stat-banned {
  border-top-color: var(--color-danger);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-2);
}

.stat-icon {
  font-size: 28px;
  color: var(--color-accent);
  background: var(--color-accent-soft);
  border-radius: var(--radius-md);
  padding: 12px;
  flex-shrink: 0;
}

.stat-card.stat-banned .stat-icon {
  color: var(--color-danger);
  background: rgba(176, 52, 52, 0.08);
}

.stat-info {
  flex: 1;
}

.stat-count {
  font-family: var(--font-serif);
  font-size: 28px;
  font-weight: 400;
  letter-spacing: -0.02em;
  color: var(--color-foreground);
  line-height: 1;
}

.stat-label {
  margin-top: 6px;
  font-size: 10px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
}

.main-card {
  border-radius: var(--radius-lg);
}

.search-bar {
  display: flex;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
  flex-wrap: wrap;
}

.moderation-settings-panel {
  padding: var(--space-4);
  margin-bottom: var(--space-4);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  background: var(--color-muted);
}

.moderation-settings-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: var(--space-4);
  margin-bottom: var(--space-3);
}

.moderation-settings-header h3 {
  margin: 0 0 6px;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-foreground);
}

.moderation-settings-header p {
  margin: 0;
  font-size: 13px;
  color: var(--color-muted-foreground);
}

.moderation-settings-form {
  max-width: 760px;
}

.form-help-text {
  margin-left: 8px;
  color: var(--color-muted-foreground);
  font-size: 13px;
}

.post-title {
  display: flex;
  align-items: center;
  gap: 6px;
}

.data-badge {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  margin-right: 8px;
  font-size: 12px;
  color: var(--color-muted-foreground);
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: var(--space-4);
}

.permission-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.normal-status {
  color: var(--color-success);
  font-size: 12px;
}

.post-content-preview {
  max-height: 200px;
  overflow-y: auto;
  white-space: pre-wrap;
  word-break: break-all;
  line-height: var(--leading-relaxed);
}

.post-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.post-image {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-md);
  cursor: pointer;
}

.student-info {
  padding: var(--space-3);
  background: var(--color-muted);
  border-radius: var(--radius-md);
  color: var(--color-foreground);
}

@media (max-width: 768px) {
  .moderation-settings-header {
    flex-direction: column;
  }
}
</style>
