<script setup>
import { computed, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { Refresh, Search, VideoPlay, Star } from "@element-plus/icons-vue";
import { getStudentCategoryListApi, getStudentVideoPageApi } from "@/api/study";
import {
  buildStudyProgressInfo,
  formatStudyDuration,
} from "@/utils/studyProgress";
import { isSuccess } from "@/utils/studentHelpers";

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
const pageSize = ref(12);
const total = ref(0);
const finished = ref(false);

const fallbackCover =
  'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="720" height="420" viewBox="0 0 720 420"><rect width="720" height="420" fill="%23FAFAF8"/><rect x="40" y="40" width="640" height="340" fill="none" stroke="%23B8860B" stroke-width="1"/><circle cx="360" cy="210" r="60" fill="none" stroke="%23B8860B" stroke-width="1"/><polygon points="345,180 345,240 395,210" fill="%23B8860B"/></svg>';

const currentCategoryName = computed(
  () =>
    categoryList.value.find((item) => item.id === activeCategoryId.value)
      ?.name || "全部分类"
);

const summaryStats = computed(() => {
  const items = videoList.value;
  const completed = items.filter((v) => v.completed).length;
  const inProgress = items.filter(
    (v) => !v.completed && (v.progress || 0) > 0
  ).length;
  return {
    total: total.value || items.length,
    completed,
    inProgress,
    notStarted: items.length - completed - inProgress,
  };
});

const normalizeCategoryList = (data) => {
  const rawList = Array.isArray(data)
    ? data
    : Array.isArray(data?.rows)
    ? data.rows
    : [];
  return rawList.map((item, index) => ({
    id: `${item.id ?? item.categoryId ?? item.ID ?? index}`,
    name: item.name || item.categoryName || item.typeName || `分类${index + 1}`,
  }));
};

const normalizePageData = (data) => {
  if (Array.isArray(data?.rows))
    return { rows: data.rows, total: Number(data.total || 0) };
  if (Array.isArray(data?.list))
    return { rows: data.list, total: Number(data.total || 0) };
  if (Array.isArray(data)) return { rows: data, total: data.length };
  return { rows: [], total: 0 };
};

const formatUploadTime = (value) => {
  const text = `${value || ""}`
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .trim();
  return text ? text.slice(0, 10) : "";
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
  const id = `${item.id || item.videoId || `${page.value}-${index}`}`;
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
    title: item.videoTitle || item.title || item.name || "未命名视频",
    coverUrl: item.coverUrl || item.cover || item.thumbnail || "",
    categoryName: item.categoryName || item.typeName || "未分类",
    durationText: formatStudyDuration(duration),
    uploadTime: formatUploadTime(
      item.uploadTime || item.createTime || item.updateTime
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
    if (!isSuccess(res)) throw new Error(res?.msg || "视频列表加载失败");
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

const handleCategoryChange = (id) => {
  const next = `${id}`;
  if (next === activeCategoryId.value) return;
  activeCategoryId.value = next;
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
});
</script>

<template>
  <div class="study-page">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Study Hub · 学习站</div>
        <h1 class="page-header__title">沉浸式视频课程</h1>
        <p class="page-header__desc">
          按分类浏览课程视频，断点续学，进度同步 — 在这里完成你的每日学习闭环。
        </p>
      </div>
      <div class="page-header__actions">
        <el-button :icon="Refresh" :loading="refreshing" @click="handleRefresh"
          >刷新</el-button
        >
      </div>
    </header>

    <section class="summary-row">
      <div class="summary-card">
        <div class="summary-card__num">{{ summaryStats.total }}</div>
        <div class="summary-card__label small-caps">课程总数</div>
      </div>
      <div class="summary-card">
        <div class="summary-card__num summary-card__num--gold">
          {{ summaryStats.completed }}
        </div>
        <div class="summary-card__label small-caps">已完成</div>
      </div>
      <div class="summary-card">
        <div class="summary-card__num">{{ summaryStats.inProgress }}</div>
        <div class="summary-card__label small-caps">学习中</div>
      </div>
      <div class="summary-card">
        <div class="summary-card__num">{{ summaryStats.notStarted }}</div>
        <div class="summary-card__label small-caps">未开始</div>
      </div>
    </section>

    <section class="filter-row">
      <div class="filter-row__left">
        <span class="section-label section-label--left"
          ><span>Categories</span></span
        >
        <div class="category-pills" v-loading="categoryLoading">
          <button
            v-for="item in categoryList"
            :key="item.id"
            :class="['category-pill', { active: activeCategoryId === item.id }]"
            @click="handleCategoryChange(item.id)"
          >
            {{ item.name }}
          </button>
        </div>
      </div>
      <el-input
        v-model="keyword"
        class="search-input"
        placeholder="搜索视频标题"
        :prefix-icon="Search"
        clearable
        @keyup.enter="searchKeyword"
        @clear="searchKeyword"
      />
    </section>

    <section class="video-grid" v-loading="loading">
      <article
        v-for="item in videoList"
        :key="item.id"
        class="video-card"
        role="button"
        tabindex="0"
        @click="openPlayer(item)"
        @keydown.enter="openPlayer(item)"
      >
        <div class="video-card__cover">
          <img :src="item.coverUrl || fallbackCover" :alt="item.title" />
          <div class="video-card__overlay">
            <span class="play-circle">
              <el-icon><VideoPlay /></el-icon>
            </span>
          </div>
          <span v-if="item.completed" class="completed-flag">
            <el-icon><Star /></el-icon> 已完成
          </span>
          <span class="duration-flag">{{ item.durationText }}</span>
        </div>
        <div class="video-card__body">
          <div class="video-card__category small-caps">
            {{ item.categoryName }}
          </div>
          <h3 class="video-card__title">{{ item.title }}</h3>
          <div class="video-card__progress-wrap">
            <div class="video-card__progress-track">
              <div
                class="video-card__progress-fill"
                :class="{ done: item.completed }"
                :style="{
                  width: `${Math.min(100, Math.max(0, item.progress || 0))}%`,
                }"
              ></div>
            </div>
            <span class="video-card__progress-text">
              {{ item.progressStatus }}
            </span>
          </div>
          <div class="video-card__meta">
            <span class="video-card__time">{{
              item.uploadTime || "未知日期"
            }}</span>
            <span class="video-card__action">{{ item.progressAction }} →</span>
          </div>
        </div>
      </article>

      <el-empty
        v-if="!loading && videoList.length === 0"
        description="当前分类下暂无可学习视频"
        class="grid-empty"
      />
    </section>

    <div v-if="videoList.length > 0" class="load-more-wrap">
      <el-button
        v-if="!finished"
        plain
        :loading="loadingMore"
        @click="handleLoadMore"
      >
        加载更多
      </el-button>
      <div v-else class="load-more-tip small-caps">— 已经到底了 —</div>
    </div>
  </div>
</template>

<style scoped>
.study-page {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: var(--space-4);
}

.summary-row {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-4);
}

.summary-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  padding: var(--space-4) var(--space-5);
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.summary-card__num {
  font-family: var(--font-serif);
  font-size: 32px;
  color: var(--color-foreground);
  letter-spacing: -0.02em;
  line-height: 1;
}

.summary-card__num--gold {
  color: var(--color-accent);
}

.summary-card__label {
  font-size: 10px;
  letter-spacing: 0.18em;
  color: var(--color-muted-foreground);
}

.filter-row {
  display: flex;
  align-items: center;
  gap: var(--space-5);
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-4) var(--space-5);
}

.filter-row__left {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.category-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.category-pill {
  border: 1px solid var(--color-border);
  background: transparent;
  color: var(--color-muted-foreground);
  padding: 6px 14px;
  font-family: var(--font-sans);
  font-size: 13px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.category-pill:hover {
  border-color: var(--color-accent);
  color: var(--color-accent);
}

.category-pill.active {
  background: var(--color-foreground);
  color: var(--color-card);
  border-color: var(--color-foreground);
}

.search-input {
  width: 260px;
  flex-shrink: 0;
}

.search-input :deep(.el-input__wrapper) {
  background: var(--color-background);
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: var(--space-5);
}

.grid-empty {
  grid-column: 1 / -1;
}

.video-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  text-align: left;
  display: flex;
  flex-direction: column;
  transition: all var(--duration-base) var(--ease-out);
}

.video-card:hover {
  border-color: var(--color-accent);
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.video-card__cover {
  position: relative;
  aspect-ratio: 16 / 9;
  background: var(--color-muted);
  overflow: hidden;
}

.video-card__cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform var(--duration-slow) var(--ease-out);
}

.video-card:hover .video-card__cover img {
  transform: scale(1.04);
}

.video-card__overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(26, 26, 26, 0);
  transition: background var(--duration-base) var(--ease-out);
}

.video-card:hover .video-card__overlay {
  background: rgba(26, 26, 26, 0.35);
}

.play-circle {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: rgba(250, 250, 248, 0.92);
  color: var(--color-accent);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  opacity: 0;
  transition: opacity var(--duration-base) var(--ease-out),
    transform var(--duration-base) var(--ease-out);
  transform: scale(0.85);
}

.video-card:hover .play-circle {
  opacity: 1;
  transform: scale(1);
}

.completed-flag {
  position: absolute;
  top: 10px;
  left: 10px;
  background: var(--color-accent);
  color: var(--color-card);
  font-size: 11px;
  padding: 3px 8px;
  letter-spacing: 0.08em;
  border-radius: 2px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.duration-flag {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background: rgba(26, 26, 26, 0.75);
  color: var(--color-card);
  font-family: var(--font-mono);
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 2px;
  letter-spacing: 0.05em;
}

.video-card__body {
  padding: var(--space-4);
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  flex: 1;
}

.video-card__category {
  font-size: 10px;
  letter-spacing: 0.18em;
  color: var(--color-accent);
}

.video-card__title {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 500;
  color: var(--color-foreground);
  line-height: 1.35;
  letter-spacing: -0.01em;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  min-height: 48px;
}

.video-card__progress-wrap {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.video-card__progress-track {
  flex: 1;
  height: 4px;
  background: var(--color-muted);
  position: relative;
  overflow: hidden;
}

.video-card__progress-fill {
  position: absolute;
  inset: 0 auto 0 0;
  background: var(--color-accent);
}

.video-card__progress-fill.done {
  background: linear-gradient(90deg, var(--color-accent), #d9a93f);
}

.video-card__progress-text {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-muted-foreground);
  white-space: nowrap;
}

.video-card__meta {
  margin-top: auto;
  padding-top: var(--space-2);
  border-top: 1px dashed var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
}

.video-card__time {
  color: var(--color-muted-foreground);
  font-family: var(--font-mono);
}

.video-card__action {
  color: var(--color-accent);
  letter-spacing: 0.05em;
}

.load-more-wrap {
  display: flex;
  justify-content: center;
  padding: var(--space-3) 0;
}

.load-more-tip {
  color: var(--color-muted-foreground);
  font-size: 11px;
  letter-spacing: 0.2em;
}

@media (max-width: 1280px) {
  .video-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .summary-row {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }
  .search-input {
    width: 100%;
  }
  .video-grid {
    grid-template-columns: 1fr;
  }
}
</style>
