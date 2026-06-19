<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  Refresh,
  Search,
  Reading,
  Clock,
  ChatLineRound,
  EditPen,
  User,
  Location,
} from "@element-plus/icons-vue";
import { getStudentCategoryListApi, getStudentVideoPageApi } from "@/api/study";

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
    'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="240" height="136" viewBox="0 0 240 136"><rect width="240" height="136" rx="16" fill="%23eef4ff"/><circle cx="92" cy="68" r="28" fill="%239ec5ff" opacity="0.45"/><polygon points="110,49 110,87 146,68" fill="%232f7cf6"/><rect x="18" y="96" width="88" height="10" rx="5" fill="%23d9e7ff"/><rect x="18" y="112" width="56" height="8" rx="4" fill="%23e5edfb"/></svg>'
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

const normalizeVideoRow = (item, index) => ({
  id: item.id || item.videoId || item.ID || `${page.value}-${index}`,
  title:
    item.videoTitle || item.title || item.name || item.fileName || "未命名视频",
  coverUrl: item.coverUrl || item.cover || item.thumbnail || item.poster || "",
  categoryName: item.categoryName || item.category || item.typeName || "未分类",
  duration: item.videoDuration || item.duration || item.durationSeconds || 0,
  url: item.videoOssUrl || item.url || item.videoUrl || item.fileUrl || "",
});

const formatDuration = (duration) => {
  const totalSeconds = Number(duration || 0);
  if (!totalSeconds) return "--";
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = Math.floor(totalSeconds % 60);
  return `${`${minutes}`.padStart(2, "0")}:${`${seconds}`.padStart(2, "0")}`;
};

const searchKeyword = async () => {
  page.value = 1;
  videoList.value = [];
  finished.value = false;
  await loadVideoList();
};

const fetchCategoryList = async () => {
  categoryLoading.value = true;
  try {
    const res = await getStudentCategoryListApi();
    if (res && (res.code === 1 || res.code === 200)) {
      categoryList.value = normalizeCategoryList(res.data);
      if (!activeCategoryId.value && categoryList.value.length > 0) {
        activeCategoryId.value = categoryList.value[0].id;
      }
    } else {
      categoryList.value = [];
    }
  } catch (error) {
    categoryList.value = [];
    ElMessage.error("分类加载失败");
  } finally {
    categoryLoading.value = false;
  }
};

const loadVideoList = async ({ append = false, silent = false } = {}) => {
  // 学员端接口 categoryId 必传
  if (!activeCategoryId.value) {
    console.log("categoryId 为空，跳过视频列表加载");
    return;
  }

  if (!silent) {
    loading.value = !append;
    loadingMore.value = append;
  }

  try {
    const res = await getStudentVideoPageApi({
      page: page.value,
      pageSize: pageSize.value,
      categoryId: activeCategoryId.value,
    });

    if (res && (res.code === 1 || res.code === 200)) {
      const pageData = normalizePageData(res.data);
      const rows = pageData.rows.map(normalizeVideoRow);
      videoList.value = append ? [...videoList.value, ...rows] : rows;
      total.value = Number(pageData.total || 0);
      finished.value =
        videoList.value.length >= total.value || rows.length < pageSize.value;
    } else {
      if (!append) {
        videoList.value = [];
        total.value = 0;
      }
      finished.value = true;
    }
  } catch (error) {
    if (!append) {
      videoList.value = [];
      total.value = 0;
    }
    finished.value = true;
    ElMessage.error("视频列表加载失败");
  } finally {
    loading.value = false;
    loadingMore.value = false;
    refreshing.value = false;
  }
};

const handleCategoryChange = async (id) => {
  if (`${id}` === activeCategoryId.value) return;
  activeCategoryId.value = `${id}`;
  page.value = 1;
  videoList.value = [];
  finished.value = false;
  if (listWrapRef.value) {
    listWrapRef.value.scrollTop = 0;
  }
  await loadVideoList();
};

const handleRefresh = async () => {
  refreshing.value = true;
  page.value = 1;
  videoList.value = [];
  finished.value = false;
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

const switchTab = (tab) => {
  const routeMap = {
    checkin: "/student/mobile?tab=checkin",
    learn: "/student/study",
    forum: "/student/mobile?tab=forum",
    apply: "/student/mobile?tab=apply",
    me: "/student/mobile?tab=me",
  };
  router.push(routeMap[tab]);
};

watch(activeCategoryId, async (value, oldValue) => {
  if (!value || value === oldValue) return;
  page.value = 1;
  videoList.value = [];
  finished.value = false;
  await loadVideoList();
});

onMounted(async () => {
  await fetchCategoryList();
  if (activeCategoryId.value) {
    await loadVideoList();
  }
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
  <div class="study-mobile-page">
    <div class="study-main" ref="listWrapRef">
      <div class="search-section">
        <el-input
          v-model="keyword"
          class="search-input"
          placeholder="搜索视频名称"
          :prefix-icon="Search"
          clearable
          @keyup.enter="searchKeyword"
          @clear="searchKeyword"
        >
          <template #append>
            <el-button @click="searchKeyword">搜索</el-button>
          </template>
        </el-input>
      </div>

      <div class="category-section" v-loading="categoryLoading">
        <div
          v-for="item in categoryList"
          :key="item.id"
          class="category-chip"
          :class="{ active: activeCategoryId === item.id }"
          @click="handleCategoryChange(item.id)"
        >
          {{ item.name }}
        </div>
      </div>

      <div class="refresh-bar">
        <el-button
          class="refresh-btn"
          plain
          :icon="Refresh"
          :loading="refreshing"
          @click="handleRefresh"
        >
          下拉刷新
        </el-button>
      </div>

      <div class="video-section" v-loading="loading">
        <div
          v-for="item in videoList"
          :key="item.id"
          class="video-row"
          @click="openPlayer(item)"
        >
          <div class="cover-box">
            <img :src="item.coverUrl || fallbackCover" :alt="item.title" />
          </div>
          <div class="video-info">
            <div class="video-name">{{ item.title }}</div>
            <div class="video-extra">
              <span>{{ item.categoryName }}</span>
              <span>{{ formatDuration(item.duration) }}</span>
            </div>
          </div>
        </div>

        <el-empty
          v-if="!loading && videoList.length === 0"
          description="当前没有可学习的视频"
        />

        <div v-if="videoList.length > 0" class="load-more-wrap">
          <el-button
            v-if="!finished"
            class="load-more-btn"
            plain
            :loading="loadingMore"
            @click="handleLoadMore"
          >
            上拉加载更多
          </el-button>
          <div v-else class="load-more-tip">已经到底了</div>
        </div>
      </div>
    </div>

    <div class="study-footer">
      <div class="nav-item" @click="switchTab('checkin')">
        <el-icon><Location /></el-icon>
        <span>打卡</span>
      </div>
      <div class="nav-item active" @click="switchTab('learn')">
        <el-icon><Reading /></el-icon>
        <span>学习站</span>
      </div>
      <div class="nav-item" @click="switchTab('forum')">
        <el-icon><ChatLineRound /></el-icon>
        <span>论坛</span>
      </div>
      <div class="nav-item" @click="switchTab('apply')">
        <el-icon><EditPen /></el-icon>
        <span>申请</span>
      </div>
      <div class="nav-item" @click="switchTab('me')">
        <el-icon><User /></el-icon>
        <span>我的</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.study-mobile-page {
  position: fixed;
  inset: 0;
  background: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.study-main {
  flex: 1;
  overflow-y: auto;
  padding: 14px 14px 90px;
  -webkit-overflow-scrolling: touch;
}

.search-section {
  margin-bottom: 14px;
}

.search-input :deep(.el-input__wrapper) {
  min-height: 42px;
  border-radius: 21px;
}

.category-section {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  white-space: nowrap;
  margin-bottom: 14px;
  padding-bottom: 4px;
}

.category-section::-webkit-scrollbar {
  display: none;
}

.category-chip {
  flex: 0 0 auto;
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 12px;
  background: #ffffff;
  color: #606266;
  font-size: 14px;
  line-height: 20px;
}

.category-chip.active {
  background: #409eff;
  border-color: #409eff;
  color: #ffffff;
}

.refresh-bar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 12px;
}

.refresh-btn,
.load-more-btn {
  border-radius: 18px;
}

.video-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.video-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 16px;
}

.cover-box {
  flex: 0 0 132px;
  width: 132px;
  height: 76px;
  overflow: hidden;
  border-radius: 12px;
  background: #eef4ff;
}

.cover-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.video-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 10px;
}

.video-name {
  color: #303133;
  font-size: 15px;
  font-weight: 600;
  line-height: 22px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.video-extra {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  color: #909399;
  font-size: 12px;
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

.study-footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 64px;
  background: #ffffff;
  border-top: 1px solid #e4e7ed;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  z-index: 20;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #909399;
  font-size: 12px;
}

.nav-item.active {
  color: #409eff;
  font-weight: 600;
  position: relative;
}

.nav-item.active::after {
  content: "";
  position: absolute;
  bottom: 4px;
  width: 24px;
  height: 3px;
  border-radius: 999px;
  background: #409eff;
}

@media (min-width: 768px) {
  .study-mobile-page {
    max-width: 480px;
    left: 50%;
    transform: translateX(-50%);
    border-left: 1px solid #e4e7ed;
    border-right: 1px solid #e4e7ed;
  }
}
</style>
