<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Refresh, Search } from "@element-plus/icons-vue";
import { getStudentCategoryListApi, getStudentVideoPageApi } from "@/api/study";
import {
  buildStudyProgressInfo,
  formatStudyDuration,
} from "@/utils/studyProgress";

const router = useRouter();
const loading = ref(false);
const categoryLoading = ref(false);
const refreshing = ref(false);
const loadingMore = ref(false);
const keyword = ref("");
const categoryList = ref([]);
const activeCategoryId = ref("");
const videoList = ref([]);
const page = ref(1);
const pageSize = ref(10);
const total = ref(0);
const finished = ref(false);
const listWrapRef = ref(null);

const fallbackCover = computed(
  () =>
    'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="720" height="420" viewBox="0 0 720 420"><rect width="720" height="420" rx="32" fill="%23eef4ff"/><circle cx="254" cy="182" r="74" fill="%239ec5ff" opacity="0.45"/><polygon points="304,130 304,234 408,182" fill="%232f7cf6"/><rect x="56" y="290" width="276" height="28" rx="14" fill="%23d9e7ff"/><rect x="56" y="334" width="188" height="22" rx="11" fill="%23e5edfb"/></svg>'
);

const isSuccess = (res) => res && (res.code === 1 || res.code === 200);

const currentCategoryName = computed(
  () =>
    categoryList.value.find((item) => item.id === activeCategoryId.value)
      ?.name || "请选择分类"
);

const normalizeCategoryList = (data) => {
  const rawList = Array.isArray(data)
    ? data
    : Array.isArray(data?.rows)
    ? data.rows
    : Array.isArray(data?.list)
    ? data.list
    : [];

  return rawList.map((item, index) => ({
    id: `${item.id ?? item.categoryId ?? item.ID ?? index}`,
    name: item.name || item.categoryName || item.typeName || `分类${index + 1}`,
  }));
};

const normalizePageData = (data) => {
  if (Array.isArray(data?.rows)) {
    return {
      rows: data.rows,
      total: Number(data.total || data.rows.length || 0),
    };
  }

  if (Array.isArray(data?.list)) {
    return {
      rows: data.list,
      total: Number(data.total || data.list.length || 0),
    };
  }

  if (Array.isArray(data)) {
    return { rows: data, total: data.length };
  }

  return { rows: [], total: 0 };
};

const formatUploadTime = (value) => {
  const text = `${value || ""}`
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .trim();
  return text ? text.slice(0, 16) : "";
};

const pickRemoteProgress = (item) => ({
  lastPositionSeconds: item.lastPositionSeconds,
  maxPositionSeconds: item.maxPositionSeconds,
  progressPercent: item.progressPercent,
  completed: item.completed,
  lastStudyAt: item.lastStudyAt,
  durationSeconds:
    item.videoDuration || item.duration || item.durationSeconds || 0,
});

const normalizeVideoRow = (item, index) => {
  const id = `${
    item.id || item.videoId || item.ID || `${page.value}-${index}`
  }`;
  const duration = Number(
    item.videoDuration || item.duration || item.durationSeconds || 0
  );
  const progressInfo = buildStudyProgressInfo(
    id,
    duration,
    pickRemoteProgress(item)
  );

  return {
    id,
    title:
      item.videoTitle ||
      item.title ||
      item.name ||
      item.fileName ||
      "未命名视频",
    coverUrl:
      item.coverUrl || item.cover || item.thumbnail || item.poster || "",
    categoryName:
      item.categoryName || item.category || item.typeName || "未分类",
    duration,
    durationText: formatStudyDuration(duration),
    uploadTime: formatUploadTime(
      item.uploadTime || item.createTime || item.updateTime || ""
    ),
    ...progressInfo,
  };
};

const resetPaging = () => {
  page.value = 1;
  videoList.value = [];
  total.value = 0;
  finished.value = false;
};

const fetchCategoryList = async () => {
  categoryLoading.value = true;
  try {
    const res = await getStudentCategoryListApi();
    if (!isSuccess(res)) {
      categoryList.value = [];
      return;
    }
    categoryList.value = normalizeCategoryList(res.data);
    if (!activeCategoryId.value && categoryList.value.length > 0) {
      activeCategoryId.value = categoryList.value[0].id;
    }
  } catch (error) {
    categoryList.value = [];
    ElMessage.error("分类加载失败");
  } finally {
    categoryLoading.value = false;
  }
};

const loadVideoList = async ({ append = false, silent = false } = {}) => {
  if (!activeCategoryId.value) return;

  if (!silent) {
    loading.value = !append;
    loadingMore.value = append;
  }

  try {
    const res = await getStudentVideoPageApi({
      page: page.value,
      pageSize: pageSize.value,
      categoryId: activeCategoryId.value,
      keyword: keyword.value.trim() || undefined,
    });

    if (!isSuccess(res)) {
      throw new Error(res?.msg || "视频列表加载失败");
    }

    const pageData = normalizePageData(res.data);
    const rows = pageData.rows.map(normalizeVideoRow);
    videoList.value = append ? [...videoList.value, ...rows] : rows;
    total.value = Number(pageData.total || 0);
    finished.value =
      videoList.value.length >= total.value || rows.length < pageSize.value;
  } catch (error) {
    if (!append) {
      videoList.value = [];
      total.value = 0;
    }
    finished.value = true;
    ElMessage.error(error?.message || "视频列表加载失败");
  } finally {
    loading.value = false;
    loadingMore.value = false;
    refreshing.value = false;
  }
};

const searchKeyword = async () => {
  resetPaging();
  await loadVideoList();
};

const handleCategoryChange = async (id) => {
  const nextCategoryId = `${id}`;
  if (nextCategoryId === activeCategoryId.value) return;
  activeCategoryId.value = nextCategoryId;
  if (listWrapRef.value) {
    listWrapRef.value.scrollTop = 0;
  }
};

const handleRefresh = async () => {
  refreshing.value = true;
  resetPaging();
  await loadVideoList({ silent: true });
};

const handleLoadMore = async () => {
  if (loading.value || loadingMore.value || finished.value) return;
  page.value += 1;
  await loadVideoList({ append: true });
};

const handleScroll = () => {
  const el = listWrapRef.value;
  if (!el || loading.value || loadingMore.value || finished.value) return;
  const reachBottom = el.scrollTop + el.clientHeight >= el.scrollHeight - 24;
  if (reachBottom) {
    handleLoadMore();
  }
};

const openPlayer = (video) => {
  router.push(`/student/study/play/${video.id}`);
};

watch(activeCategoryId, async (value, oldValue) => {
  if (!value || value === oldValue) return;
  resetPaging();
  await loadVideoList();
});

onMounted(async () => {
  await fetchCategoryList();
  if (listWrapRef.value) {
    listWrapRef.value.addEventListener("scroll", handleScroll);
  }
});

onBeforeUnmount(() => {
  if (listWrapRef.value) {
    listWrapRef.value.removeEventListener("scroll", handleScroll);
  }
});
</script>

<template>
  <div class="study-panel">
    <div class="study-hero">
      <div class="study-hero__badge">学习站</div>
      <h2>视频学习</h2>
      <p>按分类查看课程视频，支持本地续学和进度提示。</p>
    </div>

    <div class="study-card">
      <section class="study-section">
        <div class="section-title">搜索内容</div>
        <div class="search-section">
          <el-input
            v-model="keyword"
            class="search-input"
            placeholder="搜索当前分类已加载视频"
            :prefix-icon="Search"
            clearable
            @keyup.enter="searchKeyword"
            @clear="searchKeyword"
          />
        </div>
      </section>

      <section class="study-section">
        <div class="section-title">学习分类</div>
        <div class="category-section" v-loading="categoryLoading">
          <button
            v-for="item in categoryList"
            :key="item.id"
            type="button"
            class="category-chip"
            :class="{ active: activeCategoryId === item.id }"
            @click="handleCategoryChange(item.id)"
          >
            {{ item.name }}
          </button>
        </div>
      </section>

      <section class="study-section">
        <div class="section-header">
          <div class="section-title">视频列表</div>
          <div class="section-extra">{{ currentCategoryName }}</div>
        </div>

        <div class="refresh-bar">
          <el-button
            class="refresh-btn"
            text
            :icon="Refresh"
            :loading="refreshing"
            @click="handleRefresh"
          >
            刷新
          </el-button>
        </div>

        <div
          :key="`video-section-${activeCategoryId}`"
          ref="listWrapRef"
          class="video-section"
          v-loading="loading"
        >
          <div
            v-for="(item, index) in videoList"
            :key="`${activeCategoryId}-${item.id}-${index}`"
            class="video-card"
            role="button"
            tabindex="0"
            @click="openPlayer(item)"
            @keydown.enter="openPlayer(item)"
            @keydown.space.prevent="openPlayer(item)"
          >
            <div class="cover-wrap">
              <img
                :src="item.coverUrl || fallbackCover"
                :alt="item.title"
                class="video-cover"
              />
              <div class="duration-tag">{{ item.durationText }}</div>
            </div>

            <div class="video-body">
              <div class="video-title">{{ item.title }}</div>
              <div class="video-meta">
                <div class="video-chip">{{ item.categoryName }}</div>
                <div class="video-time">{{ item.uploadTime || "--" }}</div>
              </div>
              <div
                class="video-progress"
                :class="{
                  active: !item.completed && item.progress > 0,
                  done: item.completed,
                }"
              >
                {{ item.progressStatus }}
              </div>
              <div class="video-hint">{{ item.progressHint }}</div>
              <div class="video-action">{{ item.progressAction }}</div>
            </div>
          </div>

          <el-empty
            v-if="!loading && videoList.length === 0"
            description="当前分类下暂无可学习视频"
          />

          <div v-if="videoList.length > 0" class="load-more-wrap">
            <el-button
              v-if="!finished"
              class="load-more-btn"
              plain
              :loading="loadingMore"
              @click="handleLoadMore"
            >
              加载更多
            </el-button>
            <div v-else class="load-more-tip">已经到底了</div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.study-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 4px 0 8px;
}

.study-hero {
  padding: 18px 16px 20px;
  color: #fff;
  border-radius: 18px;
  background: linear-gradient(135deg, #2f7cf6 0%, #5da5ff 100%);
  box-shadow: 0 12px 28px rgba(47, 124, 246, 0.16);
}

.study-hero__badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  opacity: 0.88;
}

.study-hero h2 {
  margin: 8px 0 6px;
  font-size: 24px;
  line-height: 1.2;
}

.study-hero p {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
  opacity: 0.92;
}

.study-card {
  display: flex;
  flex-direction: column;
  gap: 22px;
  background: transparent;
  box-shadow: none;
  border-radius: 0;
  padding: 0;
}

.study-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.search-section {
  margin: 0;
}

.search-input :deep(.el-input__wrapper) {
  min-height: 44px;
  padding: 0 16px;
  border-radius: 16px;
  background: #fff;
  box-shadow: 0 6px 18px rgba(31, 49, 88, 0.06);
}

.search-input :deep(.el-input__inner) {
  color: #4a5874;
}

.category-section {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  white-space: nowrap;
  padding-bottom: 4px;
}

.category-section::-webkit-scrollbar {
  display: none;
}

.category-chip,
.video-card {
  border: none;
  cursor: pointer;
}

.category-chip {
  flex: 0 0 auto;
  padding: 7px 14px;
  border-radius: 999px;
  color: #828ea3;
  font-size: 13px;
  line-height: 18px;
  background: #fff;
  box-shadow: 0 4px 14px rgba(31, 49, 88, 0.05);
}

.category-chip.active {
  color: #fff;
  background: linear-gradient(135deg, #4d95ff, #5b8dff);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.section-title {
  font-size: 16px;
  font-weight: 700;
  color: #28323f;
}

.section-extra {
  color: #909399;
  font-size: 12px;
}

.refresh-bar {
  display: flex;
  justify-content: flex-end;
  margin: -4px 0 0;
}

.refresh-btn,
.load-more-btn {
  border-radius: 18px;
}

.refresh-btn {
  padding: 0;
  color: #909399;
}

.video-section {
  display: flex;
  flex-direction: column;
  gap: 14px;
  max-height: 58vh;
  overflow-y: auto;
  padding-right: 2px;
}

.video-card {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  width: 100%;
  overflow: hidden;
  text-align: left;
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(31, 49, 88, 0.06);
}

.video-card:focus-visible {
  outline: 2px solid #5a8bff;
  outline-offset: 2px;
}

.cover-wrap {
  position: relative;
  aspect-ratio: 16 / 9;
  min-height: 176px;
  background: #eef3ff;
  overflow: hidden;
}

.video-cover {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.duration-tag {
  position: absolute;
  right: 12px;
  bottom: 12px;
  padding: 5px 10px;
  border-radius: 999px;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
}

.video-body {
  padding: 14px 16px 16px;
}

.video-title {
  color: #303133;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.45;
}

.video-meta {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.video-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 4px 10px;
  border-radius: 999px;
  background: #ecf5ff;
  color: #2f7cf6;
  font-size: 12px;
}

.video-time {
  flex: 1;
  color: #909399;
  font-size: 12px;
  text-align: right;
}

.video-progress {
  margin-top: 12px;
  color: #606266;
  font-size: 13px;
  font-weight: 700;
}

.video-progress.active {
  color: #2f7cf6;
}

.video-progress.done {
  color: #67c23a;
}

.video-hint {
  margin-top: 6px;
  color: #909399;
  font-size: 12px;
  line-height: 1.6;
}

.video-action {
  margin-top: 10px;
  color: #2f7cf6;
  font-size: 13px;
  font-weight: 700;
}

.load-more-wrap {
  padding: 4px 0 8px;
  display: flex;
  justify-content: center;
}

.load-more-tip {
  color: #909399;
  font-size: 12px;
}

@media (max-width: 640px) {
  .study-hero h2 {
    font-size: 22px;
  }

  .video-section {
    max-height: none;
  }

  .cover-wrap {
    min-height: 156px;
  }

  .video-body {
    padding: 16px;
  }
}

/* Web layout: grid of video cards */
@media (min-width: 980px) {
  .video-section {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 18px;
    max-height: none;
    padding-right: 0;
  }

  .video-card {
    width: auto;
  }

  .cover-wrap {
    min-height: 200px;
  }
}

@media (min-width: 1280px) {
  .video-section {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}
</style>
