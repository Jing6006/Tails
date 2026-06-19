<script setup>
import { computed, onMounted, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Delete,
  PictureFilled,
  UploadFilled,
  VideoPlay,
} from "@element-plus/icons-vue";
import {
  deleteStudyVideoApi,
  getStudyCategoryListApi,
  getStudyUploadSignatureApi,
  getStudyVideoPageApi,
  getStudyVideoProgressPageApi,
  saveStudyVideoApi,
} from "@/api/study";

const loading = ref(false);
const uploading = ref(false);
const categoryLoading = ref(false);
const categoryList = ref([]);
const selectedCategoryId = ref("");
const videoTitle = ref(""); // 用户输入的视频标题
const coverUrl = ref(""); // 封面图片URL（可选）
const uploadFile = ref(null);
const uploadPercent = ref(0);
const tableData = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const previewVisible = ref(false);
const previewRow = ref({});
const progressVisible = ref(false);
const progressLoading = ref(false);
const progressRows = ref([]);
const progressTotal = ref(0);
const progressPage = ref(1);
const progressPageSize = ref(10);
const progressVideoId = ref("");
const progressVideoTitle = ref("");

const searchForm = ref({
  categoryId: "",
});

const acceptTypes = [
  "video/mp4",
  "video/x-msvideo",
  "video/quicktime",
  "video/x-ms-wmv",
];
const acceptExtensions = ".mp4,.avi,.mov,.wmv";
const maxFileSize = 2 * 1024 * 1024 * 1024;

const canUpload = computed(() => {
  const result =
    !!selectedCategoryId.value &&
    !!uploadFile.value &&
    !!videoTitle.value.trim() &&
    !uploading.value;
  console.log("[canUpload]", {
    selectedCategoryId: selectedCategoryId.value,
    hasFile: !!uploadFile.value,
    videoTitle: videoTitle.value,
    uploading: uploading.value,
    result,
  });
  return result;
});

const formatFileSize = (size) => {
  const value = Number(size || 0);
  if (!value) return "--";
  if (value < 1024) return `${value} B`;
  if (value < 1024 * 1024) return `${(value / 1024).toFixed(2)} KB`;
  if (value < 1024 * 1024 * 1024)
    return `${(value / 1024 / 1024).toFixed(2)} MB`;
  return `${(value / 1024 / 1024 / 1024).toFixed(2)} GB`;
};

const formatDuration = (duration) => {
  const totalSeconds = Number(duration || 0);
  if (!totalSeconds) return "--";
  const hours = Math.floor(totalSeconds / 3600);
  const minutes = Math.floor((totalSeconds % 3600) / 60);
  const seconds = Math.floor(totalSeconds % 60);
  const segments = [hours, minutes, seconds].map((item) =>
    `${item}`.padStart(2, "0")
  );
  return hours > 0 ? segments.join(":") : segments.slice(1).join(":");
};

const formatTime = (time) => {
  if (!time) return "--";
  const date = new Date(time);
  if (Number.isNaN(date.getTime())) return time;
  return `${date.getFullYear()}-${`${date.getMonth() + 1}`.padStart(
    2,
    "0"
  )}-${`${date.getDate()}`.padStart(2, "0")} ${`${date.getHours()}`.padStart(
    2,
    "0"
  )}:${`${date.getMinutes()}`.padStart(2, "0")}`;
};

const normalizeBoolean = (value) =>
  value === true || value === 1 || value === "1";

const normalizeCategoryList = (data) => {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.rows)) return data.rows;
  if (Array.isArray(data?.list)) return data.list;
  return [];
};

const normalizePageData = (data) => {
  if (data?.rows) {
    return { rows: data.rows, total: data.total || 0 };
  }
  if (Array.isArray(data?.list)) {
    return { rows: data.list, total: data.total || data.list.length || 0 };
  }
  if (Array.isArray(data)) {
    return { rows: data, total: data.length };
  }
  return { rows: [], total: 0 };
};

const normalizeVideoRow = (item) => ({
  ...item,
  id: item.id || item.videoId,
  title:
    item.title || item.videoTitle || item.name || item.fileName || "未命名视频",
  categoryName: item.categoryName || item.category || item.typeName || "--",
  duration: item.duration || item.videoDuration || item.durationSeconds || 0,
  fileSize: item.fileSize || item.size || item.fileLength || 0,
  createTime: item.createTime || item.uploadTime || item.gmtCreate || "",
  url: item.url || item.videoUrl || item.fileUrl || item.videoOssUrl || "",
  coverUrl: item.coverUrl || item.cover || item.thumbnail || "",
  learnerCount: Number(item.learnerCount || 0),
  startedCount: Number(item.startedCount || 0),
  completedCount: Number(item.completedCount || 0),
  avgProgressPercent: Number(item.avgProgressPercent || 0),
  lastStudyAt: item.lastStudyAt || "",
});

const normalizeProgressRow = (item) => ({
  ...item,
  studentId: item.studentId || item.id,
  studentName: item.studentName || item.name || "--",
  lastPositionSeconds: Number(item.lastPositionSeconds || 0),
  maxPositionSeconds: Number(item.maxPositionSeconds || 0),
  durationSeconds: Number(item.durationSeconds || 0),
  progressPercent: Number(item.progressPercent || 0),
  completed: normalizeBoolean(item.completed),
  lastStudyAt: item.lastStudyAt || "",
});

const getVideoDuration = (file) =>
  new Promise((resolve, reject) => {
    const video = document.createElement("video");
    const objectUrl = URL.createObjectURL(file);
    video.preload = "metadata";
    video.onloadedmetadata = () => {
      const duration = Math.round(video.duration || 0);
      URL.revokeObjectURL(objectUrl);
      resolve(duration);
    };
    video.onerror = () => {
      URL.revokeObjectURL(objectUrl);
      reject(new Error("读取视频时长失败"));
    };
    video.src = objectUrl;
  });

const resetUploadState = () => {
  uploadFile.value = null;
  uploadPercent.value = 0;
  videoTitle.value = "";
  coverUrl.value = "";
};

const fetchCategoryList = async () => {
  categoryLoading.value = true;
  try {
    const res = await getStudyCategoryListApi();
    if (res && (res.code === 1 || res.code === 200)) {
      categoryList.value = normalizeCategoryList(res.data);
    } else {
      categoryList.value = [];
      ElMessage.error(res?.msg || "分类加载失败");
    }
  } catch (error) {
    categoryList.value = [];
  } finally {
    categoryLoading.value = false;
  }
};

const loadData = async () => {
  loading.value = true;
  try {
    const res = await getStudyVideoPageApi({
      page: page.value,
      pageSize: pageSize.value,
      categoryId: searchForm.value.categoryId || "",
    });
    if (res && (res.code === 1 || res.code === 200)) {
      const pageData = normalizePageData(res.data);
      tableData.value = pageData.rows.map(normalizeVideoRow);
      total.value = pageData.total;
    } else {
      tableData.value = [];
      total.value = 0;
      ElMessage.error(res?.msg || "视频列表加载失败");
    }
  } catch (error) {
    tableData.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
};

const loadProgressData = async () => {
  if (!progressVideoId.value) {
    progressRows.value = [];
    progressTotal.value = 0;
    return;
  }
  progressLoading.value = true;
  try {
    const res = await getStudyVideoProgressPageApi(progressVideoId.value, {
      page: progressPage.value,
      pageSize: progressPageSize.value,
    });
    if (res && (res.code === 1 || res.code === 200)) {
      const pageData = normalizePageData(res.data);
      progressRows.value = pageData.rows.map(normalizeProgressRow);
      progressTotal.value = pageData.total;
    } else {
      progressRows.value = [];
      progressTotal.value = 0;
      ElMessage.error(res?.msg || "学习进度加载失败");
    }
  } catch (error) {
    progressRows.value = [];
    progressTotal.value = 0;
  } finally {
    progressLoading.value = false;
  }
};

const handleSearch = () => {
  page.value = 1;
  loadData();
};

const handleReset = () => {
  searchForm.value.categoryId = "";
  handleSearch();
};

const handleFileChange = (file) => {
  console.log("[handleFileChange] 触发，file:", file);
  const rawFile = file.raw;
  if (!rawFile) {
    console.log("[handleFileChange] rawFile 为空");
    return;
  }

  const isValidType =
    acceptTypes.includes(rawFile.type) ||
    acceptExtensions.includes(
      `.${rawFile.name.split(".").pop()?.toLowerCase()}`
    );
  if (!isValidType) {
    ElMessage.warning("仅支持上传 mp4/avi/mov/wmv 格式视频");
    return;
  }
  if (rawFile.size > maxFileSize) {
    ElMessage.warning("单个视频大小不能超过 2GB");
    return;
  }
  uploadFile.value = rawFile;
  uploadPercent.value = 0;
  console.log(
    "[文件选择] 已选择文件:",
    rawFile.name,
    "大小:",
    formatFileSize(rawFile.size)
  );
  console.log("[文件选择] uploadFile.value:", uploadFile.value);
};

const requestOssSignature = async (file, duration) => {
  // 根据接口文档，只需要 fileName 和 fileSize
  const payload = {
    fileName: file.name,
    fileSize: file.size,
  };
  console.log("[请求签名] payload:", payload);
  const res = await getStudyUploadSignatureApi(payload);
  if (!res || (res.code !== 1 && res.code !== 200)) {
    throw new Error(res?.msg || "获取上传签名失败");
  }
  console.log("[请求签名] 返回数据:", res.data);
  return res.data || {};
};

const uploadToOss = async (signatureData, file) => {
  // 根据接口文档，后端返回预签名 PUT URL
  const uploadUrl = signatureData.signature;
  if (!uploadUrl) {
    throw new Error("未获取到 OSS 上传签名地址");
  }

  console.log("[OSS上传] 预签名URL:", uploadUrl);
  console.log("[OSS上传] key:", signatureData.key);
  console.log("[OSS上传] file.size:", file.size);

  // 使用原生 XHR 上传，不设置任何 header
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    xhr.open("PUT", uploadUrl, true);

    // 进度回调
    xhr.upload.onprogress = (event) => {
      if (event.lengthComputable) {
        uploadPercent.value = Math.min(
          99,
          Math.round((event.loaded / event.total) * 100)
        );
      }
    };

    xhr.onload = () => {
      if (xhr.status >= 200 && xhr.status < 300) {
        uploadPercent.value = 100;
        const fileUrl = `${signatureData.host}/${signatureData.key}`;
        console.log("[OSS上传] 成功，文件地址:", fileUrl);
        resolve(fileUrl);
      } else {
        console.error("[OSS上传] 失败:", xhr.status, xhr.responseText);
        reject(new Error(`上传失败: ${xhr.status}`));
      }
    };

    xhr.onerror = () => {
      console.error("[OSS上传] 网络错误");
      reject(new Error("网络错误"));
    };

    // 直接发送文件，不设置任何 header
    xhr.send(file);
  });
};

const saveVideo = async (file, videoUrl, duration) => {
  const payload = {
    videoTitle: videoTitle.value.trim() || file.name.replace(/\.[^.]+$/, ""),
    categoryId: selectedCategoryId.value,
    videoOssUrl: videoUrl,
    coverUrl: coverUrl.value.trim() || "",
    videoDuration: duration,
    fileSize: file.size,
  };
  console.log("[保存视频] payload:", payload);
  const res = await saveStudyVideoApi(payload);
  if (!res || (res.code !== 1 && res.code !== 200)) {
    throw new Error(res?.msg || "保存视频信息失败");
  }
};

const submitUpload = async () => {
  console.log("[上传] 开始上传流程");
  console.log("[上传] videoTitle:", videoTitle.value);
  console.log("[上传] selectedCategoryId:", selectedCategoryId.value);
  console.log("[上传] uploadFile:", uploadFile.value);

  if (!videoTitle.value.trim()) {
    ElMessage.warning("请输入视频标题");
    return;
  }
  if (!selectedCategoryId.value) {
    ElMessage.warning("请选择视频分类");
    return;
  }
  if (!uploadFile.value) {
    ElMessage.warning("请选择要上传的视频文件");
    return;
  }
  uploading.value = true;
  uploadPercent.value = 0;
  try {
    const duration = await getVideoDuration(uploadFile.value);
    const signatureData = await requestOssSignature(uploadFile.value, duration);
    const videoUrl = await uploadToOss(signatureData, uploadFile.value);
    uploadPercent.value = 100;
    await saveVideo(uploadFile.value, videoUrl, duration);
    ElMessage.success("视频上传成功");
    resetUploadState();
    loadData();
  } catch (error) {
    uploadPercent.value = 0;
    ElMessage.error(error.message || "视频上传失败");
  } finally {
    uploading.value = false;
  }
};

const openPreview = (row) => {
  previewRow.value = row;
  previewVisible.value = true;
};

const openProgress = (row) => {
  progressVideoId.value = row.id;
  progressVideoTitle.value = row.title;
  progressPage.value = 1;
  progressRows.value = [];
  progressTotal.value = 0;
  progressVisible.value = true;
  loadProgressData();
};

const handleProgressPageChange = (value) => {
  progressPage.value = value;
  loadProgressData();
};

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除视频“${row.title}”吗？`, "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    });
    const res = await deleteStudyVideoApi(row.id);
    if (res && (res.code === 1 || res.code === 200)) {
      ElMessage.success("删除成功");
      if (tableData.value.length === 1 && page.value > 1) {
        page.value -= 1;
      }
      loadData();
    } else {
      ElMessage.error(res?.msg || "删除失败");
    }
  } catch (error) {
    if (error !== "cancel") {
      ElMessage.error(error.message || "删除失败");
    }
  }
};

onMounted(() => {
  fetchCategoryList();
  loadData();
});
</script>

<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Study · 学习站</div>
        <h1 class="page-header__title">学习站管理</h1>
        <p class="page-header__desc">
          上传与管理学员视频学习资源，跟踪学习进度。
        </p>
      </div>
    </header>

    <el-card class="study-card">
      <div class="upload-panel">
        <div class="upload-panel__item">
          <div class="panel-label">
            视频标题 <span class="required">*</span>
          </div>
          <el-input
            v-model="videoTitle"
            placeholder="请输入视频标题"
            maxlength="100"
            show-word-limit
            clearable
          />
        </div>

        <div class="upload-panel__item">
          <div class="panel-label">
            视频分类 <span class="required">*</span>
          </div>
          <el-select
            v-model="selectedCategoryId"
            placeholder="请选择分类"
            clearable
            filterable
            :loading="categoryLoading"
          >
            <el-option
              v-for="item in categoryList"
              :key="item.id"
              :label="item.name || item.categoryName"
              :value="item.id"
            />
          </el-select>
        </div>

        <div class="upload-panel__item">
          <div class="panel-label">封面图片</div>
          <el-input
            v-model="coverUrl"
            placeholder="封面图片URL（可选）"
            clearable
          />
        </div>

        <div class="upload-panel__item upload-panel__item--uploader">
          <div class="panel-label">视频文件</div>
          <el-upload
            drag
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            :accept="acceptExtensions"
            :on-change="handleFileChange"
            class="video-uploader"
          >
            <el-icon class="upload-icon"><UploadFilled /></el-icon>
            <div class="el-upload__text">
              拖拽视频到此处，或 <em>点击选择文件</em>
            </div>
            <div class="el-upload__tip">
              仅支持 mp4 / avi / mov / wmv，单文件最大 2GB
            </div>
            <div v-if="uploadFile" class="selected-file">
              <el-icon><PictureFilled /></el-icon>
              <span>{{ uploadFile.name }}</span>
              <span>{{ formatFileSize(uploadFile.size) }}</span>
            </div>
          </el-upload>
        </div>

        <div class="upload-panel__item upload-panel__item--action">
          <div class="panel-label">上传操作</div>
          <el-button
            type="primary"
            :disabled="!canUpload"
            :loading="uploading"
            @click="submitUpload"
          >
            上传视频
          </el-button>
        </div>
      </div>

      <el-progress
        v-if="uploading || uploadPercent > 0"
        :percentage="uploadPercent"
        :stroke-width="10"
        class="upload-progress"
      />

      <div class="filter-bar">
        <el-form :inline="true">
          <el-form-item label="分类筛选">
            <el-select
              v-model="searchForm.categoryId"
              placeholder="全部分类"
              clearable
              filterable
            >
              <el-option
                v-for="item in categoryList"
                :key="item.id"
                :label="item.name || item.categoryName"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" border stripe v-loading="loading">
        <el-table-column
          prop="title"
          label="视频标题"
          min-width="220"
          show-overflow-tooltip
        />
        <el-table-column prop="categoryName" label="所属分类" min-width="140" />
        <el-table-column label="视频时长" width="120" align="center">
          <template #default="{ row }">{{
            formatDuration(row.duration)
          }}</template>
        </el-table-column>
        <el-table-column label="学习人数" width="100" align="center">
          <template #default="{ row }">{{ row.learnerCount }}</template>
        </el-table-column>
        <el-table-column label="已开始" width="100" align="center">
          <template #default="{ row }">{{ row.startedCount }}</template>
        </el-table-column>
        <el-table-column label="已学完" width="100" align="center">
          <template #default="{ row }">{{ row.completedCount }}</template>
        </el-table-column>
        <el-table-column label="平均进度" min-width="160" align="center">
          <template #default="{ row }">
            <div class="summary-progress-cell">
              <el-progress
                :percentage="
                  Math.min(100, Math.max(0, row.avgProgressPercent || 0))
                "
                :stroke-width="8"
                :show-text="false"
              />
              <span class="summary-progress-text"
                >{{ Number(row.avgProgressPercent || 0).toFixed(1) }}%</span
              >
            </div>
          </template>
        </el-table-column>
        <el-table-column label="最近学习" min-width="180" align="center">
          <template #default="{ row }">{{
            formatTime(row.lastStudyAt)
          }}</template>
        </el-table-column>
        <el-table-column label="文件大小" width="140" align="center">
          <template #default="{ row }">{{
            formatFileSize(row.fileSize)
          }}</template>
        </el-table-column>
        <el-table-column label="上传时间" min-width="180" align="center">
          <template #default="{ row }">{{
            formatTime(row.createTime)
          }}</template>
        </el-table-column>
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="success" @click="openProgress(row)"
              >学习进度</el-button
            >
            <el-button
              link
              type="primary"
              :icon="VideoPlay"
              @click="openPreview(row)"
              >预览</el-button
            >
            <el-button
              link
              type="danger"
              :icon="Delete"
              @click="handleDelete(row)"
              >删除</el-button
            >
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无视频数据" />
        </template>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next, jumper"
          background
          @current-change="loadData"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="previewVisible"
      title="视频预览"
      width="820px"
      destroy-on-close
    >
      <div class="preview-box" v-if="previewRow.url">
        <video :src="previewRow.url" controls class="preview-video" />
      </div>
      <el-empty v-else description="当前视频暂无可播放地址" />
    </el-dialog>

    <el-dialog
      v-model="progressVisible"
      width="980px"
      destroy-on-close
      :title="`${progressVideoTitle || '当前视频'} 学习进度`"
    >
      <el-table :data="progressRows" border stripe v-loading="progressLoading">
        <el-table-column prop="studentName" label="学员姓名" min-width="160" />
        <el-table-column label="上次位置" width="140" align="center">
          <template #default="{ row }">{{
            formatDuration(row.lastPositionSeconds)
          }}</template>
        </el-table-column>
        <el-table-column label="最高进度" width="140" align="center">
          <template #default="{ row }">{{
            formatDuration(row.maxPositionSeconds)
          }}</template>
        </el-table-column>
        <el-table-column label="总时长" width="140" align="center">
          <template #default="{ row }">{{
            formatDuration(row.durationSeconds)
          }}</template>
        </el-table-column>
        <el-table-column label="学习进度" min-width="220" align="center">
          <template #default="{ row }">
            <div class="detail-progress-cell">
              <el-progress
                :percentage="
                  Math.min(100, Math.max(0, row.progressPercent || 0))
                "
                :status="row.completed ? 'success' : undefined"
                :stroke-width="10"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag
              :type="
                row.completed
                  ? 'success'
                  : row.progressPercent > 0
                  ? 'warning'
                  : 'info'
              "
            >
              {{
                row.completed
                  ? "已学完"
                  : row.progressPercent > 0
                  ? "学习中"
                  : "未开始"
              }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最近学习时间" min-width="180" align="center">
          <template #default="{ row }">{{
            formatTime(row.lastStudyAt)
          }}</template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无学习记录" />
        </template>
      </el-table>

      <div class="pagination-wrap dialog-pagination-wrap">
        <el-pagination
          v-model:current-page="progressPage"
          v-model:page-size="progressPageSize"
          :total="progressTotal"
          layout="total, prev, pager, next, jumper"
          background
          @current-change="handleProgressPageChange"
        />
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.study-card {
  border-radius: var(--radius-lg);
}

.upload-panel {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr) 180px;
  gap: var(--space-4);
  margin-bottom: var(--space-5);
  align-items: stretch;
}

.upload-panel__item {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.panel-label {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--color-muted-foreground);
}

.required {
  color: var(--color-danger);
}

.video-uploader {
  width: 100%;
}

.upload-icon {
  font-size: 28px;
  color: var(--color-accent);
}

.selected-file {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--color-accent);
  flex-wrap: wrap;
}

.upload-panel__item--action {
  justify-content: flex-start;
}

.upload-progress {
  margin-bottom: var(--space-5);
}

.filter-bar {
  margin-bottom: var(--space-4);
}

.summary-progress-cell,
.detail-progress-cell {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.summary-progress-cell :deep(.el-progress) {
  flex: 1;
}

.detail-progress-cell :deep(.el-progress) {
  width: 100%;
}

.summary-progress-text {
  font-family: var(--font-mono);
  color: var(--color-muted-foreground);
  font-size: 11px;
  white-space: nowrap;
  font-variant-numeric: tabular-nums;
}

.pagination-wrap {
  margin-top: var(--space-5);
  display: flex;
  justify-content: flex-end;
}

.dialog-pagination-wrap {
  margin-top: var(--space-4);
}

.preview-box {
  width: 100%;
}

.preview-video {
  width: 100%;
  max-height: 60vh;
  border-radius: var(--radius-md);
  background: #000;
}

@media (max-width: 1200px) {
  .upload-panel {
    grid-template-columns: 1fr;
  }
}
</style>
