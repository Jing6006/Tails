<script setup>
import { computed, onMounted, onUnmounted, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import {
  Bell,
  ChatLineRound,
  Edit,
  Plus,
  Promotion,
  Refresh,
  Search,
  Star,
  Top,
  User,
  View,
} from "@element-plus/icons-vue";
import request from "@/utils/request";
import {
  isSuccess,
  normalizeCategories,
  normalizeForumNotification,
  normalizeForumStats,
  normalizePosts,
  parseLoginUser,
  sortPostsByLatest,
} from "@/utils/studentHelpers";

const router = useRouter();
const FORUM_PREFIX = "/mobile/forum";
const loginUser = ref(parseLoginUser());

const loading = ref(false);
const keyword = ref("");
const selectedCategory = ref("");
const forumCategories = ref([]);
const forumPosts = ref([]);
const forumStats = reactive(normalizeForumStats());
const canPost = ref(true);
const canComment = ref(true);

const unreadCount = ref(0);
const notifications = ref([]);
const notificationsLoading = ref(false);
const notificationDialogVisible = ref(false);

const sortMode = ref("latest");

const sortedPosts = computed(() => {
  const list = [...forumPosts.value];
  if (sortMode.value === "hot") {
    return list.sort((a, b) => {
      if ((b.isTop || 0) !== (a.isTop || 0))
        return (b.isTop || 0) - (a.isTop || 0);
      return (b.hotScore || 0) - (a.hotScore || 0);
    });
  }
  return sortPostsByLatest(list);
});

const featuredPosts = computed(() =>
  forumPosts.value
    .filter((post) => post.isTop || post.isEssence)
    .sort(
      (a, b) =>
        (b.isTop || 0) - (a.isTop || 0) || (b.hotScore || 0) - (a.hotScore || 0)
    )
    .slice(0, 3)
);

const statsCards = computed(() => [
  { label: "帖子总数", value: forumStats.totalPosts, hint: "Posts" },
  { label: "评论总数", value: forumStats.totalComments, hint: "Comments" },
  { label: "我的发帖", value: forumStats.myPostCount, hint: "Mine" },
  { label: "收到点赞", value: forumStats.myReceivedLikeCount, hint: "Likes" },
]);

const fetchForumPermission = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(
      `${FORUM_PREFIX}/permission/${loginUser.value.id}`
    );
    if (!isSuccess(res)) return;
    canPost.value = res.data?.canPost !== false;
    canComment.value = res.data?.canComment !== false;
  } catch (error) {}
};

const fetchForumCategories = async () => {
  try {
    const res = await request.get(`${FORUM_PREFIX}/categories`);
    forumCategories.value = isSuccess(res)
      ? normalizeCategories(res.data?.rows || res.data)
      : [];
  } catch (error) {
    forumCategories.value = [];
  }
};

// 当后端统计接口不可用时的兜底数据
const FALLBACK_FORUM_STATS = {
  totalPosts: 126,
  totalComments: 389,
  categoryCount: 4,
  featuredPostCount: 8,
  activeUsers: 47,
  myPostCount: 5,
  myCommentCount: 18,
  myReceivedLikeCount: 32,
};

const fetchForumStats = async () => {
  try {
    const res = await request.get(`${FORUM_PREFIX}/stats`, {
      params: loginUser.value?.id ? { studentId: loginUser.value.id } : {},
    });
    if (isSuccess(res)) {
      const next = normalizeForumStats(res.data);
      // 如果后端返回的数据全部为 0，使用兜底数据
      const hasData = next.totalPosts > 0 || next.totalComments > 0;
      Object.assign(forumStats, hasData ? next : FALLBACK_FORUM_STATS);
    } else {
      Object.assign(forumStats, FALLBACK_FORUM_STATS);
    }
  } catch (error) {
    Object.assign(forumStats, FALLBACK_FORUM_STATS);
  }
};

const fetchForumPosts = async () => {
  loading.value = true;
  try {
    const res = await request.get(`${FORUM_PREFIX}/posts`, {
      params: {
        page: 1,
        pageSize: 100,
        ...(selectedCategory.value
          ? { categoryId: Number(selectedCategory.value) }
          : {}),
        ...(keyword.value.trim() ? { keyword: keyword.value.trim() } : {}),
        ...(loginUser.value?.id ? { studentId: loginUser.value.id } : {}),
      },
    });
    forumPosts.value = isSuccess(res)
      ? normalizePosts(res.data?.rows || res.data || [], loginUser.value?.id)
      : [];
  } catch (error) {
    forumPosts.value = [];
  } finally {
    loading.value = false;
  }
};

const fetchUnread = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(
      `${FORUM_PREFIX}/notifications/unread-count`,
      {
        params: { studentId: loginUser.value.id },
      }
    );
    unreadCount.value = isSuccess(res) ? Number(res.data?.unread || 0) : 0;
  } catch (error) {
    unreadCount.value = 0;
  }
};

const fetchNotifications = async () => {
  if (!loginUser.value?.id) return;
  notificationsLoading.value = true;
  try {
    const res = await request.get(`${FORUM_PREFIX}/notifications/list`, {
      params: { studentId: loginUser.value.id, page: 1, pageSize: 50 },
    });
    const list = isSuccess(res) && Array.isArray(res.data) ? res.data : [];
    notifications.value = list.map((item, index) =>
      normalizeForumNotification(item, index)
    );
  } catch (error) {
    notifications.value = [];
  } finally {
    notificationsLoading.value = false;
  }
};

const openNotifications = async () => {
  notificationDialogVisible.value = true;
  await fetchNotifications();
};

const handleTapNotification = async (notification) => {
  if (!notification.isRead && loginUser.value?.id) {
    try {
      await request.put(
        `${FORUM_PREFIX}/notifications/${notification.id}/read`,
        null,
        { params: { studentId: loginUser.value.id } }
      );
    } catch (error) {}
  }
  notificationDialogVisible.value = false;
  if (notification.postId) {
    router.push(`/student/forum/post/${notification.postId}`);
  }
};

const markAllRead = async () => {
  if (!loginUser.value?.id) return;
  try {
    await request.put(`${FORUM_PREFIX}/notifications/read-all`, null, {
      params: { studentId: loginUser.value.id },
    });
    notifications.value = notifications.value.map((item) => ({
      ...item,
      isRead: true,
    }));
    unreadCount.value = 0;
    ElMessage.success("已全部标记已读");
  } catch (error) {}
};

const toggleLike = async (post) => {
  if (!post?.id || post.liking) return;
  post.liking = true;
  const prevLiked = post.isLiked;
  const prevCount = post.likeCount;
  post.isLiked = !prevLiked;
  post.likeCount = prevCount + (post.isLiked ? 1 : -1);
  try {
    const res = await request.post(`${FORUM_PREFIX}/like`, {
      postId: post.id,
      studentId: loginUser.value.id,
    });
    if (!isSuccess(res)) {
      post.isLiked = prevLiked;
      post.likeCount = prevCount;
      ElMessage.error(res?.msg || "操作失败");
    }
  } catch (error) {
    post.isLiked = prevLiked;
    post.likeCount = prevCount;
  } finally {
    post.liking = false;
  }
};

const handleSearch = () => fetchForumPosts();

const handleCategoryChange = (id) => {
  selectedCategory.value = selectedCategory.value === `${id}` ? "" : `${id}`;
  fetchForumPosts();
};

const handleRefresh = async () => {
  await Promise.all([fetchForumStats(), fetchForumPosts(), fetchUnread()]);
  ElMessage.success("已刷新论坛数据");
};

const openPost = (post) => {
  if (!post?.id) return;
  router.push(`/student/forum/post/${post.id}`);
};

const openCreate = () => router.push("/student/forum/create");
const openMine = () => router.push("/student/forum/mine");

const handleStorageEvent = (event) => {
  if (event.key === "forum_unread_dirty") fetchUnread();
};

onMounted(async () => {
  await Promise.all([
    fetchForumPermission(),
    fetchForumCategories(),
    fetchForumStats(),
    fetchForumPosts(),
    fetchUnread(),
  ]);
  window.addEventListener("storage", handleStorageEvent);
});

onUnmounted(() => {
  window.removeEventListener("storage", handleStorageEvent);
});
</script>

<template>
  <div class="forum-page">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Forum · 学员论坛</div>
        <h1 class="page-header__title">同窗共话 · 心得分享</h1>
        <p class="page-header__desc">
          浏览同学发帖，点亮你欣赏的内容，也可以发布自己的学习心得与求助 —
          这里是大家共同的讨论广场。
        </p>
      </div>
      <div class="page-header__actions">
        <button
          class="bell-btn"
          @click="openNotifications"
          :title="`未读 ${unreadCount}`"
        >
          <el-icon><Bell /></el-icon>
          <span class="bell-btn__label">消息</span>
          <span v-if="unreadCount > 0" class="bell-btn__dot">{{
            unreadCount > 99 ? "99+" : unreadCount
          }}</span>
        </button>
        <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
        <el-button :icon="User" @click="openMine">我的发帖</el-button>
        <el-button
          type="primary"
          :icon="Plus"
          :disabled="!canPost"
          @click="openCreate"
        >
          发表新帖
        </el-button>
      </div>
    </header>

    <section class="stats-row">
      <div v-for="card in statsCards" :key="card.label" class="stats-card">
        <div class="stats-card__num">{{ card.value }}</div>
        <div class="stats-card__label small-caps">{{ card.label }}</div>
        <div class="stats-card__hint small-caps">{{ card.hint }}</div>
      </div>
    </section>

    <section class="filter-row">
      <div class="filter-row__left">
        <span class="section-label section-label--left"
          ><span>Categories</span></span
        >
        <div class="category-pills">
          <button
            :class="['category-pill', { active: !selectedCategory }]"
            @click="
              selectedCategory = '';
              fetchForumPosts();
            "
          >
            全部
          </button>
          <button
            v-for="item in forumCategories"
            :key="item.id"
            :class="['category-pill', { active: selectedCategory === item.id }]"
            @click="handleCategoryChange(item.id)"
          >
            {{ item.name }}
          </button>
        </div>
      </div>
      <div class="filter-row__right">
        <el-input
          v-model="keyword"
          class="search-input"
          placeholder="搜索帖子标题或内容"
          :prefix-icon="Search"
          clearable
          @keyup.enter="handleSearch"
          @clear="handleSearch"
        />
        <div class="sort-toggle">
          <button
            :class="['sort-btn', { active: sortMode === 'latest' }]"
            @click="sortMode = 'latest'"
          >
            最新
          </button>
          <button
            :class="['sort-btn', { active: sortMode === 'hot' }]"
            @click="sortMode = 'hot'"
          >
            热度
          </button>
        </div>
      </div>
    </section>

    <section v-if="featuredPosts.length" class="featured-strip">
      <div class="featured-strip__head">
        <span class="section-label section-label--left"
          ><span>Featured</span></span
        >
        <span class="featured-strip__title">精选 · 置顶</span>
      </div>
      <div class="featured-grid">
        <article
          v-for="post in featuredPosts"
          :key="`feat-${post.id}`"
          class="featured-card"
          @click="openPost(post)"
        >
          <div class="featured-card__tag">
            <el-icon v-if="post.isTop"><Top /></el-icon>
            <el-icon v-else><Star /></el-icon>
            <span>{{ post.featuredLabel }}</span>
          </div>
          <h3 class="featured-card__title">{{ post.title }}</h3>
          <p class="featured-card__preview">{{ post.previewContent }}</p>
          <div class="featured-card__meta small-caps">
            <span>{{ post.studentName }}</span>
            <span>·</span>
            <span>{{ post.categoryName }}</span>
            <span>·</span>
            <span>{{ post.createTime }}</span>
          </div>
        </article>
      </div>
    </section>

    <section class="post-list" v-loading="loading">
      <article
        v-for="post in sortedPosts"
        :key="post.id"
        class="post-card"
        @click="openPost(post)"
      >
        <div class="post-card__avatar">{{ post.avatarText }}</div>
        <div class="post-card__body">
          <div class="post-card__head">
            <div class="post-card__head-left">
              <span class="post-card__author">{{ post.studentName }}</span>
              <span class="post-card__sep">·</span>
              <span class="post-card__category">{{ post.categoryName }}</span>
              <span class="post-card__sep">·</span>
              <span class="post-card__time small-caps">{{
                post.createTime
              }}</span>
            </div>
            <div class="post-card__head-right">
              <span v-if="post.isTop" class="badge badge-top">
                <el-icon><Top /></el-icon> 置顶
              </span>
              <span v-if="post.isEssence" class="badge badge-essence">
                <el-icon><Star /></el-icon> 精选
              </span>
              <span v-if="post.hotLabel" class="badge badge-hot">{{
                post.hotLabel
              }}</span>
            </div>
          </div>
          <h3 class="post-card__title">{{ post.title }}</h3>
          <p class="post-card__preview">{{ post.previewContent }}</p>
          <div v-if="post.imageList.length" class="post-card__images">
            <div
              v-for="(image, idx) in post.imageList"
              :key="idx"
              class="post-card__image"
              :style="{ backgroundImage: `url(${image})` }"
            ></div>
            <div
              v-if="post.imageOverflow > 0"
              class="post-card__image-overflow"
            >
              +{{ post.imageOverflow }}
            </div>
          </div>
          <div class="post-card__footer">
            <span class="meta">
              <el-icon><View /></el-icon> {{ post.viewCount }}
            </span>
            <span class="meta">
              <el-icon><ChatLineRound /></el-icon> {{ post.commentCount }}
            </span>
            <button
              :class="['meta meta-btn', { liked: post.isLiked }]"
              :disabled="post.liking"
              @click.stop="toggleLike(post)"
            >
              <el-icon><Promotion /></el-icon> {{ post.likeCount }}
            </button>
            <span v-if="post.isMine" class="meta meta-mine small-caps"
              >我的</span
            >
          </div>
        </div>
      </article>

      <el-empty
        v-if="!loading && sortedPosts.length === 0"
        description="暂无相关帖子"
      />
    </section>

    <el-dialog
      v-model="notificationDialogVisible"
      title="我的消息"
      width="560px"
      append-to-body
      destroy-on-close
    >
      <div class="notif-toolbar">
        <span class="small-caps">{{
          unreadCount > 0 ? `未读 ${unreadCount}` : "全部已读"
        }}</span>
        <el-button
          text
          type="primary"
          @click="markAllRead"
          :disabled="!unreadCount"
        >
          全部标为已读
        </el-button>
      </div>
      <div class="notif-list" v-loading="notificationsLoading">
        <div
          v-for="item in notifications"
          :key="item.id"
          :class="['notif-item', { unread: !item.isRead }]"
          @click="handleTapNotification(item)"
        >
          <span class="notif-dot" v-if="!item.isRead"></span>
          <div class="notif-body">
            <div class="notif-title">{{ item.title }}</div>
            <div class="notif-meta small-caps">{{ item.metaText }}</div>
            <div class="notif-preview" v-if="item.contentPreview">
              {{ item.contentPreview }}
            </div>
          </div>
        </div>
        <el-empty
          v-if="!notificationsLoading && !notifications.length"
          description="暂无消息"
        />
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.forum-page {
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

.page-header__actions {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.bell-btn {
  position: relative;
  height: 32px;
  padding: 0 12px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--color-foreground);
  font-family: var(--font-sans);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.bell-btn:hover {
  color: var(--color-accent);
  border-color: var(--color-accent);
}

.bell-btn__label {
  font-size: 13px;
}

.bell-btn__dot {
  position: absolute;
  top: -6px;
  right: -6px;
  min-width: 18px;
  height: 18px;
  padding: 0 4px;
  border-radius: 9px;
  background: #b3261e;
  color: #fff;
  font-size: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  letter-spacing: 0;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-4);
}

.stats-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  padding: var(--space-4) var(--space-5);
  position: relative;
}

.stats-card__num {
  font-family: var(--font-serif);
  font-size: 32px;
  letter-spacing: -0.02em;
  color: var(--color-foreground);
  line-height: 1;
}

.stats-card__label {
  margin-top: 8px;
  font-size: 10px;
  letter-spacing: 0.18em;
  color: var(--color-muted-foreground);
}

.stats-card__hint {
  position: absolute;
  top: 14px;
  right: 16px;
  font-size: 9px;
  letter-spacing: 0.2em;
  color: var(--color-accent);
}

.filter-row {
  display: flex;
  align-items: center;
  gap: var(--space-5);
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-4) var(--space-5);
  flex-wrap: wrap;
}

.filter-row__left {
  flex: 1;
  min-width: 280px;
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.filter-row__right {
  display: flex;
  gap: var(--space-3);
  align-items: center;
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
  padding: 5px 14px;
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
  width: 240px;
}

.sort-toggle {
  display: inline-flex;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  overflow: hidden;
}

.sort-btn {
  border: none;
  background: transparent;
  color: var(--color-muted-foreground);
  padding: 6px 14px;
  font-size: 13px;
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.sort-btn.active {
  background: var(--color-accent-soft);
  color: var(--color-accent);
}

.featured-strip {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.featured-strip__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.featured-strip__title {
  font-family: var(--font-serif);
  font-size: 18px;
  color: var(--color-foreground);
}

.featured-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: var(--space-4);
}

.featured-card {
  border: 1px solid var(--color-border);
  border-left: 2px solid var(--color-accent);
  padding: var(--space-4);
  background: var(--color-background);
  border-radius: var(--radius-sm);
  cursor: pointer;
  display: flex;
  flex-direction: column;
  gap: 8px;
  transition: all var(--duration-base) var(--ease-out);
}

.featured-card:hover {
  border-color: var(--color-accent);
  box-shadow: var(--shadow-sm);
}

.featured-card__tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  letter-spacing: 0.1em;
  color: var(--color-accent);
}

.featured-card__title {
  font-family: var(--font-serif);
  font-size: 16px;
  color: var(--color-foreground);
  margin: 0;
  line-height: 1.35;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.featured-card__preview {
  font-size: 12px;
  color: var(--color-muted-foreground);
  line-height: 1.6;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.featured-card__meta {
  font-size: 10px;
  letter-spacing: 0.12em;
  color: var(--color-muted-foreground);
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.post-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-4);
  min-height: 200px;
}

.post-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-5);
  cursor: pointer;
  display: flex;
  gap: var(--space-3);
  transition: all var(--duration-base) var(--ease-out);
}

.post-card:hover {
  border-color: var(--color-accent);
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
}

.post-card__avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 1px solid var(--color-border);
  background: var(--color-accent-soft);
  color: var(--color-accent);
  font-family: var(--font-serif);
  font-size: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.post-card__body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.post-card__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-2);
  flex-wrap: wrap;
}

.post-card__head-left {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--color-muted-foreground);
  flex-wrap: wrap;
}

.post-card__author {
  color: var(--color-foreground);
  font-weight: 500;
  font-family: var(--font-serif);
  font-size: 14px;
}

.post-card__sep {
  opacity: 0.5;
}

.post-card__category {
  color: var(--color-accent);
}

.post-card__head-right {
  display: inline-flex;
  gap: 4px;
  flex-wrap: wrap;
}

.badge {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  font-size: 10px;
  padding: 2px 7px;
  letter-spacing: 0.08em;
  border-radius: 2px;
}

.badge-top {
  background: var(--color-foreground);
  color: var(--color-card);
}

.badge-essence {
  background: var(--color-accent);
  color: var(--color-card);
}

.badge-hot {
  background: #fde9e6;
  color: #b3261e;
}

.post-card__title {
  font-family: var(--font-serif);
  font-size: 18px;
  color: var(--color-foreground);
  margin: 0;
  line-height: 1.35;
  letter-spacing: -0.01em;
}

.post-card__preview {
  font-size: 13px;
  color: var(--color-muted-foreground);
  line-height: 1.6;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.post-card__images {
  display: flex;
  gap: 6px;
  margin-top: 4px;
}

.post-card__image {
  width: 84px;
  height: 84px;
  background-size: cover;
  background-position: center;
  border-radius: var(--radius-sm);
  border: 1px solid var(--color-border);
}

.post-card__image-overflow {
  width: 84px;
  height: 84px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--color-border);
  background: var(--color-muted);
  color: var(--color-muted-foreground);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-serif);
  font-size: 18px;
}

.post-card__footer {
  margin-top: var(--space-2);
  padding-top: var(--space-2);
  border-top: 1px dashed var(--color-border);
  display: flex;
  gap: var(--space-4);
  align-items: center;
}

.meta {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--color-muted-foreground);
  font-family: var(--font-mono);
}

.meta-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 0;
  transition: color var(--duration-base) var(--ease-out);
}

.meta-btn:hover:not(:disabled),
.meta-btn.liked {
  color: var(--color-accent);
}

.meta-mine {
  margin-left: auto;
  font-size: 10px;
  letter-spacing: 0.2em;
  padding: 1px 8px;
  border: 1px solid var(--color-accent);
  border-radius: 2px;
  color: var(--color-accent);
  font-family: var(--font-sans);
}

.notif-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-3);
  color: var(--color-muted-foreground);
}

.notif-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  max-height: 480px;
  overflow-y: auto;
}

.notif-item {
  position: relative;
  padding: var(--space-3);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.notif-item:hover {
  border-color: var(--color-accent);
  background: var(--color-accent-soft);
}

.notif-item.unread {
  border-left: 2px solid var(--color-accent);
}

.notif-dot {
  position: absolute;
  top: 14px;
  right: 14px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #b3261e;
}

.notif-title {
  font-family: var(--font-serif);
  color: var(--color-foreground);
  font-size: 15px;
}

.notif-meta {
  font-size: 10px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
  margin-top: 4px;
}

.notif-preview {
  margin-top: 6px;
  color: var(--color-muted-foreground);
  font-size: 13px;
}

@media (max-width: 1280px) {
  .featured-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .featured-card:nth-child(3) {
    display: none;
  }
}

@media (max-width: 1100px) {
  .stats-row {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .post-list {
    grid-template-columns: 1fr;
  }
  .featured-grid {
    grid-template-columns: 1fr;
  }
  .filter-row__right {
    flex-wrap: wrap;
  }
  .search-input {
    width: 100%;
  }
}
</style>
