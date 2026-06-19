<script setup>
import { ref, computed, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Bell,
  Plus,
  Delete,
  View,
  Refresh,
  Document,
  User,
  Calendar,
} from "@element-plus/icons-vue";
import {
  queryPageApi,
  addNoticeApi,
  deleteNoticeApi,
  getLatestNoticesApi,
} from "@/api/notice";

const loading = ref(false);
const noticeTable = ref([]);
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0,
});

const stats = ref({
  total: 0,
  published: 0,
  draft: 0,
  latestTime: "",
});

const createDialogVisible = ref(false);
const detailDialogVisible = ref(false);
const currentNotice = ref({});
const submitting = ref(false);

const createForm = ref({
  title: "",
  content: "",
  status: 1,
});

const resetCreateForm = () => {
  createForm.value = { title: "", content: "", status: 1 };
};

const formatDate = (dateStr) => {
  if (!dateStr) return "-";
  return new Date(dateStr).toLocaleString();
};

const truncate = (str, len = 60) => {
  if (!str) return "";
  return str.length > len ? str.substring(0, len) + "..." : str;
};

const loadList = async () => {
  loading.value = true;
  try {
    const res = await queryPageApi(
      pagination.value.page,
      pagination.value.pageSize
    );
    if (res && res.code === 1) {
      const rows = res.data.rows || res.data.list || [];
      noticeTable.value = rows;
      pagination.value.total = res.data.total || 0;
      computeStats(rows, res.data.total);
    } else {
      ElMessage.error(res?.msg || "加载公告列表失败");
    }
  } catch (e) {
    console.error("加载公告列表失败:", e);
    ElMessage.error("加载公告列表失败");
  } finally {
    loading.value = false;
  }
};

const computeStats = (rows, total) => {
  stats.value.total = total || 0;
  stats.value.published = rows.filter((n) => n.status === 1).length;
  stats.value.draft = rows.filter((n) => n.status === 0).length;
  if (rows.length > 0) {
    const latest = rows.reduce((a, b) =>
      new Date(a.createTime) > new Date(b.createTime) ? a : b
    );
    stats.value.latestTime = latest.createTime;
  } else {
    stats.value.latestTime = "";
  }
};

const handlePageChange = (page) => {
  pagination.value.page = page;
  loadList();
};

const handleSizeChange = (size) => {
  pagination.value.pageSize = size;
  pagination.value.page = 1;
  loadList();
};

const openCreateDialog = () => {
  resetCreateForm();
  createDialogVisible.value = true;
};

const submitCreate = async () => {
  if (!createForm.value.title.trim()) {
    ElMessage.warning("请输入公告标题");
    return;
  }
  if (!createForm.value.content.trim()) {
    ElMessage.warning("请输入公告内容");
    return;
  }
  submitting.value = true;
  try {
    const res = await addNoticeApi({
      title: createForm.value.title.trim(),
      content: createForm.value.content.trim(),
      status: createForm.value.status,
    });
    if (res && res.code === 1) {
      ElMessage.success(
        createForm.value.status === 1 ? "公告已发布" : "草稿已保存"
      );
      createDialogVisible.value = false;
      pagination.value.page = 1;
      loadList();
    } else {
      ElMessage.error(res?.msg || "发布失败");
    }
  } catch (e) {
    console.error("发布公告失败:", e);
    ElMessage.error("发布失败");
  } finally {
    submitting.value = false;
  }
};

const viewDetail = (row) => {
  currentNotice.value = row;
  detailDialogVisible.value = true;
};

const removeNotice = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除公告《${row.title}》吗？`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    const res = await deleteNoticeApi(row.id);
    if (res && res.code === 1) {
      ElMessage.success("删除成功");
      if (noticeTable.value.length === 1 && pagination.value.page > 1) {
        pagination.value.page -= 1;
      }
      loadList();
    } else {
      ElMessage.error(res?.msg || "删除失败");
    }
  } catch (e) {
    if (e !== "cancel") {
      console.error("删除公告失败:", e);
    }
  }
};

onMounted(() => {
  loadList();
});
</script>

<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Notice · 公告</div>
        <h1 class="page-header__title">公告管理</h1>
        <p class="page-header__desc">统一发布与维护面向员工/学员的系统公告。</p>
      </div>
      <div class="page-header__actions">
        <el-button :icon="Refresh" @click="loadList">刷新</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">
          发布公告
        </el-button>
      </div>
    </header>

    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon"><Document /></el-icon>
            <div class="stat-info">
              <div class="stat-count">{{ stats.total }}</div>
              <div class="stat-label small-caps">公告总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon"><Bell /></el-icon>
            <div class="stat-info">
              <div class="stat-count">{{ stats.published }}</div>
              <div class="stat-label small-caps">本页已发布</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon"><View /></el-icon>
            <div class="stat-info">
              <div class="stat-count">{{ stats.draft }}</div>
              <div class="stat-label small-caps">本页草稿</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon"><Calendar /></el-icon>
            <div class="stat-info">
              <div class="stat-count stat-count--time">
                {{ stats.latestTime ? formatDate(stats.latestTime) : "-" }}
              </div>
              <div class="stat-label small-caps">最近发布时间</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="main-card">
      <el-table
        :data="noticeTable"
        v-loading="loading"
        stripe
        border
        empty-text="暂无公告"
      >
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" min-width="220">
          <template #default="{ row }">
            <span class="notice-title" @click="viewDetail(row)">
              {{ row.title }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="内容预览" min-width="280">
          <template #default="{ row }">
            <span class="notice-content">{{ truncate(row.content, 60) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createUserName" label="发布人" width="120">
          <template #default="{ row }">
            <span class="meta-cell">
              <el-icon><User /></el-icon>
              {{ row.createUserName || "-" }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? "已发布" : "草稿" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button
              size="small"
              type="primary"
              link
              :icon="View"
              @click="viewDetail(row)"
            >
              查看
            </el-button>
            <el-button
              size="small"
              type="danger"
              link
              :icon="Delete"
              @click="removeNotice(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="createDialogVisible"
      title="发布公告"
      width="640px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="标题" required>
          <el-input
            v-model="createForm.title"
            placeholder="请输入公告标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input
            v-model="createForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入公告内容（支持换行）"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="发布状态">
          <el-radio-group v-model="createForm.status">
            <el-radio :label="1">立即发布</el-radio>
            <el-radio :label="0">保存为草稿</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">
          确定
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailDialogVisible"
      :title="currentNotice.title || '公告详情'"
      width="640px"
      destroy-on-close
    >
      <div class="detail-meta">
        <span>
          <el-icon><User /></el-icon>
          发布人：{{ currentNotice.createUserName || "-" }}
        </span>
        <span>
          <el-icon><Calendar /></el-icon>
          发布时间：{{ formatDate(currentNotice.createTime) }}
        </span>
        <el-tag
          :type="currentNotice.status === 1 ? 'success' : 'info'"
          size="small"
        >
          {{ currentNotice.status === 1 ? "已发布" : "草稿" }}
        </el-tag>
      </div>
      <el-divider />
      <div
        class="detail-content"
        v-html="(currentNotice.content || '').replace(/\n/g, '<br>')"
      ></div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: var(--space-4);
  margin-bottom: var(--space-5);
}

.page-header__actions {
  display: flex;
  gap: var(--space-2);
}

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

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-count {
  font-family: var(--font-serif);
  font-size: 28px;
  font-weight: 400;
  letter-spacing: -0.02em;
  color: var(--color-foreground);
  line-height: 1;
}

.stat-count--time {
  font-size: 14px;
  font-family: var(--font-mono);
  word-break: break-all;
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

.notice-title {
  font-weight: 500;
  color: var(--color-foreground);
  cursor: pointer;
}

.notice-title:hover {
  color: var(--color-accent);
}

.notice-content {
  color: var(--color-muted-foreground);
  font-size: 13px;
}

.meta-cell {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--color-muted-foreground);
  font-size: 13px;
}

.meta-cell .el-icon {
  color: var(--color-accent);
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: var(--space-4);
}

.detail-meta {
  display: flex;
  gap: var(--space-5);
  align-items: center;
  flex-wrap: wrap;
  color: var(--color-muted-foreground);
  font-family: var(--font-mono);
  font-size: 12px;
  letter-spacing: 0.05em;
}

.detail-meta .el-icon {
  vertical-align: middle;
  margin-right: 4px;
  color: var(--color-accent);
}

.detail-content {
  font-size: 15px;
  line-height: var(--leading-relaxed);
  color: var(--color-foreground);
  white-space: pre-line;
  word-break: break-all;
  margin-top: var(--space-2);
  min-height: 100px;
}
</style>
