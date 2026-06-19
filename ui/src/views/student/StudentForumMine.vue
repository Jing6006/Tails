<script setup>
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import {
  ArrowLeft,
  ChatLineRound,
  Delete,
  Plus,
  Promotion,
  Star,
  Top,
  View,
} from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import request from "@/utils/request";
import {
  formatDateTime,
  isSuccess,
  parseLoginUser,
} from "@/utils/studentHelpers";

const router = useRouter();
const loading = ref(false);
const activeTab = ref("posts");
const summary = ref({ postCount: 0, commentCount: 0 });
const posts = ref([]);
const comments = ref([]);

const loginUser = parseLoginUser();

const myPosts = computed(() =>
  posts.value.map((item, index) => ({
    id: `${item.id || index}`,
    title: item.title || "未命名帖子",
    categoryName: item.categoryName || item.category_name || "未分类",
    createTime: formatDateTime(
      item.createTime || item.create_time || item.updateTime || ""
    ),
    commentCount: Number(item.commentCount || 0),
    likeCount: Number(item.likeCount || 0),
    viewCount: Number(item.viewCount || 0),
    isTop: Number(item.isTop || item.is_top || 0),
    isEssence: Number(item.isEssence || item.IS_ESSENCE || 0),
  }))
);

const myComments = computed(() =>
  comments.value.map((item, index) => ({
    id: `${item.id || index}`,
    postId: `${item.postId || item.post_id || ""}`,
    postTitle: item.postTitle || item.post_title || "原帖已删除",
    content: item.content || "",
    createTime: formatDateTime(item.createTime || item.create_time || ""),
  }))
);

const fetchSummary = async () => {
  const res = await request.get("/mobile/forum/mine/summary", {
    params: { studentId: loginUser.id },
  });
  summary.value = isSuccess(res)
    ? res.data || { postCount: 0, commentCount: 0 }
    : { postCount: 0, commentCount: 0 };
};

const fetchPosts = async () => {
  const res = await request.get("/mobile/forum/mine/posts", {
    params: { studentId: loginUser.id, page: 1, pageSize: 100 },
  });
  posts.value = isSuccess(res) ? res.data || [] : [];
};

const fetchComments = async () => {
  const res = await request.get("/mobile/forum/mine/comments", {
    params: { studentId: loginUser.id, page: 1, pageSize: 100 },
  });
  comments.value = isSuccess(res) ? res.data || [] : [];
};

const loadPage = async () => {
  loading.value = true;
  try {
    await Promise.all([fetchSummary(), fetchPosts(), fetchComments()]);
  } catch (error) {
  } finally {
    loading.value = false;
  }
};

const openPost = (postId) => {
  if (!postId) return;
  router.push(`/student/forum/post/${postId}`);
};

const deletePost = async (item) => {
  try {
    await ElMessageBox.confirm(`确认删除帖子「${item.title}」吗？`, "提示", {
      type: "warning",
      confirmButtonText: "删除",
      cancelButtonText: "取消",
    });
  } catch (error) {
    return;
  }
  const res = await request.delete(`/mobile/forum/posts/${item.id}`, {
    params: { studentId: loginUser.id },
  });
  if (!isSuccess(res)) {
    ElMessage.error(res?.msg || "删除失败");
    return;
  }
  ElMessage.success("帖子已删除");
  await loadPage();
};

const deleteComment = async (item) => {
  try {
    await ElMessageBox.confirm("确认删除这条评论吗？", "提示", {
      type: "warning",
      confirmButtonText: "删除",
      cancelButtonText: "取消",
    });
  } catch (error) {
    return;
  }
  const res = await request.delete(`/mobile/forum/comments/${item.id}`, {
    params: { studentId: loginUser.id },
  });
  if (!isSuccess(res)) {
    ElMessage.error(res?.msg || "删除失败");
    return;
  }
  ElMessage.success("评论已删除");
  await loadPage();
};

onMounted(() => {
  loadPage();
});
</script>

<template>
  <div class="forum-mine-page" v-loading="loading">
    <div class="paper-texture" aria-hidden="true"></div>

    <div class="forum-mine-shell">
      <header class="page-bar">
        <el-button :icon="ArrowLeft" plain @click="router.back()"
          >返回论坛</el-button
        >
        <div class="page-bar__crumbs small-caps">
          <span>Forum</span><span class="sep">·</span><span>Mine</span>
        </div>
      </header>

      <section class="hero-card">
        <div class="hero-card__eyebrow small-caps">My Forum</div>
        <h1 class="hero-card__title">我的发帖与评论</h1>
        <p class="hero-card__desc">
          回顾你在论坛中留下的足迹，管理自己的内容与互动。
        </p>
        <div class="hero-card__cta">
          <el-button
            type="primary"
            :icon="Plus"
            @click="router.push('/student/forum/create')"
          >
            发布新帖
          </el-button>
        </div>
      </section>

      <section class="summary-row">
        <div class="summary-card">
          <div class="summary-card__num">{{ summary.postCount || 0 }}</div>
          <div class="summary-card__label small-caps">我的帖子</div>
        </div>
        <div class="summary-card">
          <div class="summary-card__num summary-card__num--gold">
            {{ summary.commentCount || 0 }}
          </div>
          <div class="summary-card__label small-caps">我的评论</div>
        </div>
      </section>

      <div class="tab-row">
        <button
          :class="['tab-btn', { active: activeTab === 'posts' }]"
          @click="activeTab = 'posts'"
        >
          我的帖子
          <span class="tab-btn__count">{{ myPosts.length }}</span>
        </button>
        <button
          :class="['tab-btn', { active: activeTab === 'comments' }]"
          @click="activeTab = 'comments'"
        >
          我的评论
          <span class="tab-btn__count">{{ myComments.length }}</span>
        </button>
      </div>

      <section v-if="activeTab === 'posts'" class="list-column">
        <article v-for="item in myPosts" :key="item.id" class="item-card">
          <div class="item-card__head">
            <h3 class="item-card__title" @click="openPost(item.id)">
              {{ item.title }}
            </h3>
            <div class="item-card__tags">
              <span v-if="item.isTop" class="tag tag--top"
                ><el-icon><Top /></el-icon> 置顶</span
              >
              <span v-if="item.isEssence" class="tag tag--essence"
                ><el-icon><Star /></el-icon> 精选</span
              >
              <span class="tag tag--cat">{{ item.categoryName }}</span>
            </div>
          </div>
          <div class="item-card__meta">
            <span
              ><el-icon><View /></el-icon> {{ item.viewCount }}</span
            >
            <span
              ><el-icon><ChatLineRound /></el-icon>
              {{ item.commentCount }}</span
            >
            <span
              ><el-icon><Promotion /></el-icon> {{ item.likeCount }}</span
            >
            <span class="meta-time small-caps">{{ item.createTime }}</span>
          </div>
          <div class="item-card__actions">
            <el-button plain size="small" @click="openPost(item.id)"
              >查看详情</el-button
            >
            <el-button
              type="danger"
              plain
              size="small"
              :icon="Delete"
              @click="deletePost(item)"
            >
              删除
            </el-button>
          </div>
        </article>
        <el-empty
          v-if="!loading && !myPosts.length"
          description="你还没有发布过帖子"
        />
      </section>

      <section v-else class="list-column">
        <article v-for="item in myComments" :key="item.id" class="item-card">
          <div class="item-card__head">
            <h3 class="item-card__title" @click="openPost(item.postId)">
              <el-icon class="quote-icon"><ChatLineRound /></el-icon>
              {{ item.postTitle }}
            </h3>
          </div>
          <p class="item-card__content">{{ item.content || "(图片评论)" }}</p>
          <div class="item-card__meta">
            <span class="meta-time small-caps">{{ item.createTime }}</span>
          </div>
          <div class="item-card__actions">
            <el-button plain size="small" @click="openPost(item.postId)"
              >查看原帖</el-button
            >
            <el-button
              type="danger"
              plain
              size="small"
              :icon="Delete"
              @click="deleteComment(item)"
            >
              删除评论
            </el-button>
          </div>
        </article>
        <el-empty
          v-if="!loading && !myComments.length"
          description="你还没有发表过评论"
        />
      </section>
    </div>
  </div>
</template>

<style scoped>
.forum-mine-page {
  position: relative;
  min-height: 100vh;
  background: var(--color-background);
  padding: var(--space-8) var(--space-10);
  font-size: 15px;
  color: #111;
  --color-muted-foreground: #4d4d4d;
}

.paper-texture {
  position: fixed;
  inset: 0;
  pointer-events: none;
  opacity: 0.3;
  z-index: 0;
  background-image: url("data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='160' height='160'><filter id='n'><feTurbulence type='fractalNoise' baseFrequency='0.85' numOctaves='2' stitchTiles='stitch'/><feColorMatrix values='0 0 0 0 0.65 0 0 0 0 0.55 0 0 0 0 0.35 0 0 0 0.05 0'/></filter><rect width='100%25' height='100%25' filter='url(%23n)'/></svg>");
  background-size: 160px 160px;
}

.forum-mine-shell {
  position: relative;
  z-index: 1;
  max-width: 1000px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.page-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-bar__crumbs {
  font-size: 11px;
  letter-spacing: 0.18em;
  color: var(--color-muted-foreground);
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.page-bar__crumbs .sep {
  opacity: 0.6;
}

.hero-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  padding: var(--space-6) var(--space-7);
  display: flex;
  flex-direction: column;
  gap: 6px;
  position: relative;
  overflow: hidden;
}

.hero-card::before {
  content: "";
  position: absolute;
  inset: auto -50px -80px auto;
  width: 240px;
  height: 240px;
  border: 1px solid var(--color-accent);
  border-radius: 50%;
  opacity: 0.12;
}

.hero-card__eyebrow {
  font-size: 11px;
  letter-spacing: 0.2em;
  color: var(--color-accent);
}

.hero-card__title {
  font-family: var(--font-serif);
  font-size: 30px;
  color: #111;
  margin: 4px 0 6px;
  letter-spacing: -0.02em;
  line-height: 1.2;
}

.hero-card__desc {
  margin: 0;
  color: var(--color-muted-foreground);
  font-size: 14px;
  line-height: 1.6;
}

.hero-card__cta {
  margin-top: var(--space-3);
  position: relative;
  z-index: 1;
}

.summary-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-4);
}

.summary-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  padding: var(--space-5) var(--space-6);
}

.summary-card__num {
  font-family: var(--font-serif);
  font-size: 36px;
  color: #111;
  line-height: 1;
  letter-spacing: -0.02em;
}

.summary-card__num--gold {
  color: var(--color-accent);
}

.summary-card__label {
  margin-top: 8px;
  font-size: 11px;
  letter-spacing: 0.18em;
  color: var(--color-muted-foreground);
}

.tab-row {
  display: flex;
  gap: 4px;
  border-bottom: 1px solid var(--color-border);
}

.tab-btn {
  background: transparent;
  border: none;
  border-bottom: 2px solid transparent;
  padding: 10px 18px;
  font-family: var(--font-serif);
  font-size: 16px;
  color: var(--color-muted-foreground);
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.tab-btn:hover {
  color: var(--color-accent);
}

.tab-btn.active {
  color: #111;
  border-bottom-color: var(--color-accent);
}

.tab-btn__count {
  font-family: var(--font-mono);
  font-size: 11px;
  padding: 1px 7px;
  border: 1px solid var(--color-border);
  border-radius: 2px;
  color: var(--color-muted-foreground);
}

.tab-btn.active .tab-btn__count {
  border-color: var(--color-accent);
  color: var(--color-accent);
}

.list-column {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.item-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-left: 2px solid var(--color-accent);
  border-radius: var(--radius-sm);
  padding: var(--space-5);
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  transition: box-shadow var(--duration-base) var(--ease-out);
}

.item-card:hover {
  box-shadow: var(--shadow-sm);
}

.item-card__head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: var(--space-3);
  flex-wrap: wrap;
}

.item-card__title {
  font-family: var(--font-serif);
  font-size: 20px;
  color: #111;
  margin: 0;
  line-height: 1.3;
  cursor: pointer;
  transition: color var(--duration-base) var(--ease-out);
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.item-card__title:hover {
  color: var(--color-accent);
}

.quote-icon {
  color: var(--color-accent);
  font-size: 18px;
}

.item-card__tags {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  letter-spacing: 0.08em;
  padding: 3px 9px;
  border-radius: 2px;
  font-family: var(--font-sans);
}

.tag--top {
  background: var(--color-foreground);
  color: var(--color-card);
}

.tag--essence {
  background: var(--color-accent);
  color: var(--color-card);
}

.tag--cat {
  border: 1px solid var(--color-border);
  color: var(--color-accent);
}

.item-card__content {
  margin: 0;
  font-size: 15px;
  color: #1a1a1a;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.item-card__meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-4);
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--color-muted-foreground);
}

.item-card__meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.item-card__meta .el-icon {
  color: var(--color-accent);
}

.meta-time {
  font-family: var(--font-sans);
  font-size: 10px;
  letter-spacing: 0.15em;
  margin-left: auto;
}

.item-card__actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
  padding-top: var(--space-2);
  border-top: 1px dashed var(--color-border);
}

@media (max-width: 900px) {
  .forum-mine-page {
    padding: var(--space-5) var(--space-4);
  }
  .summary-row {
    grid-template-columns: 1fr;
  }
  .item-card__head {
    align-items: flex-start;
    flex-direction: column;
  }
  .meta-time {
    margin-left: 0;
  }
}
</style>
