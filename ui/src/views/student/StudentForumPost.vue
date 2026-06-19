<script setup>
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  ArrowLeft,
  ChatLineRound,
  Close,
  Picture,
  Promotion,
  Star,
  Top,
  View,
} from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import request from "@/utils/request";
import axios from "axios";
import {
  buildAvatarText,
  formatDateTime,
  isSuccess,
  normalizeImageList,
  normalizeNumber,
  parseLoginUser,
} from "@/utils/studentHelpers";

const route = useRoute();
const router = useRouter();

const FORUM_PREFIX = "/mobile/forum";
const postId = computed(() => `${route.params.postId || ""}`);

const loading = ref(false);
const commentSubmitting = ref(false);
const commentImageUploading = ref(false);
const commentImage = ref("");
const canComment = ref(true);
const post = ref(null);
const comments = ref([]);
const newComment = ref("");
const commentFileInput = ref(null);
const replyTarget = ref(null);
const loginUser = ref(parseLoginUser());

const countTotalComments = (list) =>
  (list || []).reduce((sum, item) => sum + 1 + (item.replies?.length || 0), 0);

const totalCommentCount = computed(() => countTotalComments(comments.value));

const getToken = () => {
  const user = parseLoginUser();
  let realToken = user.token;
  if (realToken && /[^ -ÿ]/.test(realToken)) {
    realToken = user.role;
  }
  return realToken && !/[^ -ÿ]/.test(realToken) ? realToken : "";
};

const uploadCommentImage = async (file) => {
  const formData = new FormData();
  formData.append("file", file);
  const token = getToken();
  const res = await axios.post("/api/upload", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
      ...(token ? { token } : {}),
    },
    timeout: 30000,
  });
  const body = res.data;
  if (!isSuccess(body) || !body.data) {
    throw new Error(body?.msg || "图片上传失败");
  }
  return body.data;
};

const handlePickCommentImage = () => {
  if (commentImageUploading.value) return;
  commentFileInput.value?.click();
};

const handleCommentImageChange = async (event) => {
  const file = event.target.files?.[0];
  event.target.value = "";
  if (!file) return;
  commentImageUploading.value = true;
  try {
    commentImage.value = await uploadCommentImage(file);
    ElMessage.success("图片已上传");
  } catch (error) {
    ElMessage.error(error?.message || "图片上传失败");
  } finally {
    commentImageUploading.value = false;
  }
};

const removeCommentImage = () => {
  commentImage.value = "";
};

const formatForumTime = (value) => {
  const text = formatDateTime(value);
  return text === "--" ? text : text.slice(0, 16);
};

const normalizePost = (item) => {
  const studentName = item.studentName || item.student_name || "同学";
  const isTop = normalizeNumber(item.isTop || item.IS_TOP);
  const isEssence = normalizeNumber(item.isEssence || item.IS_ESSENCE);
  return {
    id: `${item.id || item.ID || ""}`,
    title: item.title || "未命名帖子",
    content: item.content || "",
    studentName,
    avatarText: buildAvatarText(studentName),
    createTime: formatForumTime(
      item.createTime || item.create_time || item.updateTime || ""
    ),
    categoryName:
      item.categoryName ||
      item.category_name ||
      item.name ||
      item.NAME ||
      "未分类",
    images: normalizeImageList(item.images),
    viewCount: normalizeNumber(item.viewCount),
    commentCount: normalizeNumber(item.commentCount),
    likeCount: normalizeNumber(item.likeCount),
    isLiked: !!item.isLiked,
    liking: false,
    isTop,
    isEssence,
    featuredLabel: isTop ? "置顶推荐" : isEssence ? "精选内容" : "",
  };
};

const normalizeComments = (list) => {
  const rows = (Array.isArray(list) ? list : []).map((item, index) => {
    const studentName =
      item.studentName || item.userName || item.student_name || "同学";
    const studentId = `${item.studentId || item.student_id || ""}`;
    const parentRaw = item.parentId ?? item.parent_id;
    const parentId =
      parentRaw === null || parentRaw === undefined || parentRaw === ""
        ? ""
        : `${parentRaw}`;
    return {
      id: `${item.id || index}`,
      parentId,
      replyToUserName: item.replyToUserName || item.reply_to_user_name || "",
      replyToUserId: `${item.replyToUserId || item.reply_to_user_id || ""}`,
      studentName,
      studentId,
      avatarText: buildAvatarText(studentName),
      content: item.content || "",
      image: item.image || item.images || "",
      createTime: formatDateTime(
        item.createTime || item.create_time || item.updateTime || ""
      ),
      replies: [],
    };
  });

  const byId = new Map();
  rows.forEach((row) => byId.set(row.id, row));
  const tops = [];
  rows.forEach((row) => {
    if (row.parentId && byId.has(row.parentId)) {
      byId.get(row.parentId).replies.push(row);
    } else {
      tops.push(row);
    }
  });
  return tops;
};

const fetchPermission = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(
      `${FORUM_PREFIX}/permission/${loginUser.value.id}`
    );
    if (isSuccess(res)) canComment.value = res.data?.canComment !== false;
  } catch (error) {}
};

const fetchPostDetail = async () => {
  const res = await request.get(`${FORUM_PREFIX}/posts/${postId.value}`, {
    params: loginUser.value?.id ? { studentId: loginUser.value.id } : {},
  });
  if (!isSuccess(res)) throw new Error(res?.msg || "帖子详情加载失败");
  post.value = normalizePost(res.data || {});
};

const fetchComments = async () => {
  const res = await request.get(`${FORUM_PREFIX}/comments/${postId.value}`);
  comments.value = isSuccess(res) ? normalizeComments(res.data) : [];
};

const loadPage = async () => {
  if (!postId.value) return;
  loading.value = true;
  try {
    await Promise.all([fetchPermission(), fetchPostDetail(), fetchComments()]);
  } catch (error) {
    post.value = null;
    comments.value = [];
    ElMessage.error(error.message || "帖子详情加载失败");
  } finally {
    loading.value = false;
  }
};

const goBack = () => {
  if (window.history.length > 1) {
    router.back();
    return;
  }
  router.push("/student/forum");
};

const toggleLike = async () => {
  if (!post.value?.id || post.value.liking) return;
  post.value.liking = true;
  const prevLiked = post.value.isLiked;
  const prevCount = post.value.likeCount;
  post.value.isLiked = !prevLiked;
  post.value.likeCount = prevCount + (post.value.isLiked ? 1 : -1);
  try {
    const res = await request.post(`${FORUM_PREFIX}/like`, {
      postId: post.value.id,
      studentId: loginUser.value.id,
    });
    if (!isSuccess(res)) {
      post.value.isLiked = prevLiked;
      post.value.likeCount = prevCount;
      ElMessage.error(res?.msg || "操作失败");
    }
  } catch (error) {
    post.value.isLiked = prevLiked;
    post.value.likeCount = prevCount;
  } finally {
    post.value.liking = false;
  }
};

const submitComment = async () => {
  if (!canComment.value) {
    ElMessage.warning("当前账号暂无评论权限");
    return;
  }
  if (!post.value?.id) return;
  const text = newComment.value.trim();
  if (!text && !commentImage.value) {
    ElMessage.warning("请输入评论内容或上传图片");
    return;
  }
  if (commentSubmitting.value) return;
  commentSubmitting.value = true;
  try {
    const res = await request.post(`${FORUM_PREFIX}/comments`, {
      postId: post.value.id,
      content: text,
      image: commentImage.value || "",
      studentId: loginUser.value.id,
      studentName: loginUser.value.name,
      parentId: replyTarget.value?.parentId
        ? Number(replyTarget.value.parentId)
        : undefined,
      replyToUserId: replyTarget.value?.userId
        ? Number(replyTarget.value.userId)
        : undefined,
      replyToUserName: replyTarget.value?.name || undefined,
    });
    if (!isSuccess(res)) {
      ElMessage.error(res?.msg || "评论失败");
      return;
    }
    ElMessage.success(replyTarget.value ? "回复成功" : "评论成功");
    newComment.value = "";
    commentImage.value = "";
    replyTarget.value = null;
    await Promise.all([fetchPostDetail(), fetchComments()]);
  } catch (error) {
  } finally {
    commentSubmitting.value = false;
  }
};

const startReply = (target) => {
  replyTarget.value = {
    commentId: `${target.id}`,
    parentId: `${target.parentId || target.id}`,
    name: target.studentName,
    userId: `${target.studentId || ""}`,
  };
};

const cancelReply = () => {
  replyTarget.value = null;
};

const markPostNotificationsRead = async () => {
  if (!loginUser.value?.id || !postId.value) return;
  try {
    await request.put(
      `${FORUM_PREFIX}/notifications/read-by-post/${postId.value}`,
      null,
      {
        params: { studentId: loginUser.value.id },
      }
    );
    localStorage.setItem("forum_unread_dirty", `${Date.now()}`);
  } catch (error) {}
};

onMounted(() => {
  loadPage();
  markPostNotificationsRead();
});
</script>

<template>
  <div class="post-detail-page" v-loading="loading">
    <div class="paper-texture" aria-hidden="true"></div>

    <div class="post-detail-shell">
      <header class="page-bar">
        <el-button :icon="ArrowLeft" plain @click="goBack">返回论坛</el-button>
        <div class="page-bar__crumbs small-caps">
          <span>Forum</span><span class="sep">·</span
          ><span>Post #{{ postId }}</span>
        </div>
      </header>

      <article v-if="post" class="post-article">
        <div class="post-article__top">
          <div class="post-author">
            <div class="post-author__avatar">{{ post.avatarText }}</div>
            <div class="post-author__copy">
              <div class="post-author__name">{{ post.studentName }}</div>
              <div class="post-author__time small-caps">
                {{ post.createTime }}
              </div>
            </div>
          </div>
          <div class="post-tags">
            <span v-if="post.isTop" class="post-tag post-tag--top">
              <el-icon><Top /></el-icon> 置顶
            </span>
            <span v-if="post.isEssence" class="post-tag post-tag--essence">
              <el-icon><Star /></el-icon> 精选
            </span>
            <span class="post-tag post-tag--cat">{{ post.categoryName }}</span>
          </div>
        </div>

        <h1 class="post-title">{{ post.title }}</h1>

        <div class="post-meta">
          <span
            ><el-icon><View /></el-icon> 浏览 {{ post.viewCount }}</span
          >
          <span
            ><el-icon><ChatLineRound /></el-icon> 评论
            {{ totalCommentCount }}</span
          >
          <span
            ><el-icon><Promotion /></el-icon> 点赞 {{ post.likeCount }}</span
          >
        </div>

        <div class="rule-line"></div>

        <div class="post-content">{{ post.content }}</div>

        <div v-if="post.images.length" class="post-images">
          <el-image
            v-for="(item, index) in post.images"
            :key="`${item}-${index}`"
            :src="item"
            :preview-src-list="post.images"
            fit="cover"
            class="post-image"
          />
        </div>

        <div class="post-actions">
          <el-button plain @click="goBack">返回列表</el-button>
          <button
            :class="['like-btn', { liked: post.isLiked }]"
            :disabled="post.liking"
            @click="toggleLike"
          >
            <el-icon><Promotion /></el-icon>
            <span>{{ post.isLiked ? "已点赞" : "点赞支持" }}</span>
            <span class="like-btn__count">{{ post.likeCount }}</span>
          </button>
        </div>
      </article>

      <section v-if="post" class="comment-section">
        <div class="comment-section__head">
          <span class="section-label section-label--left"
            ><span>Comments</span></span
          >
          <span class="comment-section__title"
            >评论区 · {{ totalCommentCount }}</span
          >
        </div>

        <div class="comment-editor">
          <div v-if="replyTarget" class="reply-hint">
            <span>正在回复 @{{ replyTarget.name }}</span>
            <el-button size="small" link @click="cancelReply">取消</el-button>
          </div>
          <textarea
            v-model="newComment"
            rows="4"
            :disabled="!canComment"
            :placeholder="
              replyTarget
                ? `回复 @${replyTarget.name}…`
                : '写下你的想法 — 让讨论延续下去。'
            "
          ></textarea>
          <div v-if="commentImage" class="editor-image">
            <img :src="commentImage" alt="待发送图片" />
            <button class="editor-image__remove" @click="removeCommentImage">
              <el-icon><Close /></el-icon>
            </button>
          </div>
          <div class="editor-actions">
            <el-button
              :icon="Picture"
              :disabled="!canComment || commentImageUploading"
              :loading="commentImageUploading"
              @click="handlePickCommentImage"
            >
              {{ commentImage ? "更换图片" : "添加图片" }}
            </el-button>
            <input
              ref="commentFileInput"
              type="file"
              accept="image/*"
              hidden
              @change="handleCommentImageChange"
            />
            <el-button
              type="primary"
              :disabled="
                commentSubmitting || !canComment || commentImageUploading
              "
              :loading="commentSubmitting"
              @click="submitComment"
            >
              {{
                commentSubmitting
                  ? "发送中…"
                  : replyTarget
                  ? "发送回复"
                  : "发送评论"
              }}
            </el-button>
          </div>
        </div>

        <div v-if="comments.length" class="comment-list">
          <div v-for="item in comments" :key="item.id" class="comment-card">
            <div class="comment-card__head">
              <div class="post-author">
                <div class="post-author__avatar post-author__avatar--sm">
                  {{ item.avatarText }}
                </div>
                <div class="post-author__copy">
                  <div class="post-author__name">{{ item.studentName }}</div>
                  <div class="post-author__time small-caps">
                    {{ item.createTime }}
                  </div>
                </div>
              </div>
              <el-button
                size="small"
                link
                type="primary"
                @click="startReply(item)"
                >回复</el-button
              >
            </div>
            <div class="comment-card__content">
              {{ item.content || "(仅图片)" }}
            </div>
            <el-image
              v-if="item.image"
              :src="item.image"
              :preview-src-list="[item.image]"
              fit="cover"
              class="comment-image"
            />

            <div v-if="item.replies.length" class="reply-list">
              <div
                v-for="reply in item.replies"
                :key="reply.id"
                class="reply-card"
              >
                <div class="comment-card__head">
                  <div class="post-author">
                    <div class="post-author__avatar post-author__avatar--xs">
                      {{ reply.avatarText }}
                    </div>
                    <div class="post-author__copy">
                      <div class="post-author__name">
                        {{ reply.studentName }}
                        <span v-if="reply.replyToUserName" class="reply-quote">
                          回复 @{{ reply.replyToUserName }}
                        </span>
                      </div>
                      <div class="post-author__time small-caps">
                        {{ reply.createTime }}
                      </div>
                    </div>
                  </div>
                  <el-button
                    size="small"
                    link
                    type="primary"
                    @click="startReply({ ...reply, parentId: item.id })"
                  >
                    回复
                  </el-button>
                </div>
                <div class="comment-card__content">
                  {{ reply.content || "(仅图片)" }}
                </div>
                <el-image
                  v-if="reply.image"
                  :src="reply.image"
                  :preview-src-list="[reply.image]"
                  fit="cover"
                  class="comment-image"
                />
              </div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无评论 — 来发表第一条吧" />
      </section>

      <el-empty v-if="!loading && !post" description="帖子不存在或已被删除" />
    </div>
  </div>
</template>

<style scoped>
.post-detail-page {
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

.post-detail-shell {
  position: relative;
  z-index: 1;
  max-width: 920px;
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

.post-article {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  padding: var(--space-7) var(--space-8);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.post-article__top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--space-3);
  flex-wrap: wrap;
}

.post-author {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.post-author__avatar {
  width: 48px;
  height: 48px;
  border: 1px solid var(--color-foreground);
  border-radius: 50%;
  background: var(--color-accent-soft);
  color: var(--color-foreground);
  font-family: var(--font-serif);
  font-size: 20px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  position: relative;
  flex-shrink: 0;
}

.post-author__avatar::after {
  content: "";
  position: absolute;
  inset: 3px;
  border: 1px solid var(--color-accent);
  border-radius: 50%;
}

.post-author__avatar--sm {
  width: 40px;
  height: 40px;
  font-size: 16px;
}

.post-author__avatar--sm::after {
  inset: 2px;
}

.post-author__avatar--xs {
  width: 32px;
  height: 32px;
  font-size: 13px;
}

.post-author__avatar--xs::after {
  inset: 2px;
}

.post-author__copy {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.post-author__name {
  font-family: var(--font-serif);
  font-size: 16px;
  color: #111;
  letter-spacing: -0.01em;
}

.post-author__time {
  font-size: 11px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
}

.post-tags {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.post-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  letter-spacing: 0.1em;
  padding: 4px 10px;
  border-radius: 2px;
  font-family: var(--font-sans);
}

.post-tag--top {
  background: var(--color-foreground);
  color: var(--color-card);
}

.post-tag--essence {
  background: var(--color-accent);
  color: var(--color-card);
}

.post-tag--cat {
  border: 1px solid var(--color-border);
  color: var(--color-accent);
}

.post-title {
  font-family: var(--font-serif);
  font-size: 36px;
  font-weight: 500;
  color: #111;
  line-height: 1.25;
  letter-spacing: -0.02em;
  margin: var(--space-2) 0 var(--space-1);
}

.post-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-4);
  font-size: 13px;
  color: var(--color-muted-foreground);
  font-family: var(--font-mono);
}

.post-meta span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.post-meta .el-icon {
  color: var(--color-accent);
}

.rule-line {
  height: 1px;
  background: var(--color-border);
  position: relative;
  margin: var(--space-3) 0;
}

.rule-line::before {
  content: "";
  position: absolute;
  left: 50%;
  top: 50%;
  width: 8px;
  height: 8px;
  background: var(--color-accent);
  transform: translate(-50%, -50%) rotate(45deg);
}

.post-content {
  font-family: var(--font-serif);
  font-size: 17px;
  line-height: 1.85;
  color: #1a1a1a;
  white-space: pre-wrap;
  word-break: break-word;
  letter-spacing: 0.01em;
}

.post-images {
  display: grid;
  gap: var(--space-3);
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  margin-top: var(--space-3);
}

.post-image {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: var(--radius-sm);
  overflow: hidden;
  border: 1px solid var(--color-border);
}

.post-image :deep(.el-image__inner) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-actions {
  margin-top: var(--space-4);
  padding-top: var(--space-4);
  border-top: 1px solid var(--color-border);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: var(--space-3);
}

.like-btn {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  padding: 8px 18px;
  background: transparent;
  color: var(--color-foreground);
  border: 1px solid var(--color-foreground);
  border-radius: var(--radius-sm);
  font-family: var(--font-sans);
  font-size: 14px;
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.like-btn:hover:not(:disabled) {
  color: var(--color-accent);
  border-color: var(--color-accent);
  background: var(--color-accent-soft);
}

.like-btn.liked {
  background: var(--color-accent);
  color: var(--color-card);
  border-color: var(--color-accent);
}

.like-btn__count {
  font-family: var(--font-mono);
  font-size: 13px;
  padding: 1px 8px;
  border-radius: 2px;
  background: rgba(0, 0, 0, 0.08);
}

.like-btn.liked .like-btn__count {
  background: rgba(255, 255, 255, 0.25);
}

.comment-section {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-6) var(--space-7);
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.comment-section__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: var(--space-3);
  border-bottom: 1px solid var(--color-border);
}

.comment-section__title {
  font-family: var(--font-serif);
  font-size: 20px;
  color: #111;
}

.comment-editor {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  padding: var(--space-4);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  background: var(--color-background);
}

.reply-hint {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: var(--color-accent-soft);
  border-left: 2px solid var(--color-accent);
  color: var(--color-accent);
  font-size: 13px;
  font-family: var(--font-serif);
}

.comment-editor textarea {
  width: 100%;
  min-height: 100px;
  padding: 12px 14px;
  border: 1px solid var(--color-border);
  background: var(--color-card);
  border-radius: var(--radius-sm);
  resize: vertical;
  font-family: var(--font-sans);
  font-size: 15px;
  color: #111;
  box-sizing: border-box;
  transition: border-color var(--duration-base) var(--ease-out);
}

.comment-editor textarea:focus {
  outline: none;
  border-color: var(--color-accent);
}

.editor-image {
  position: relative;
  width: 140px;
  height: 140px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  border: 1px solid var(--color-border);
}

.editor-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.editor-image__remove {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(17, 17, 17, 0.75);
  color: #fff;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.editor-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.comment-card {
  padding: var(--space-4);
  border: 1px solid var(--color-border);
  border-left: 2px solid var(--color-accent);
  border-radius: var(--radius-sm);
  background: var(--color-background);
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.comment-card__head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.comment-card__content {
  font-size: 15px;
  color: #1a1a1a;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.comment-image {
  display: block;
  width: 160px;
  height: 160px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  border: 1px solid var(--color-border);
}

.comment-image :deep(.el-image__inner) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.reply-list {
  margin-top: var(--space-2);
  padding: var(--space-3);
  background: var(--color-card);
  border-left: 2px solid var(--color-border);
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.reply-card {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-bottom: var(--space-2);
  border-bottom: 1px dashed var(--color-border);
}

.reply-card:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.reply-quote {
  margin-left: 6px;
  color: var(--color-accent);
  font-size: 12px;
  font-family: var(--font-sans);
}

@media (max-width: 900px) {
  .post-detail-page {
    padding: var(--space-5) var(--space-4);
  }
  .post-article,
  .comment-section {
    padding: var(--space-5);
  }
  .post-title {
    font-size: 28px;
  }
  .post-article__top {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
