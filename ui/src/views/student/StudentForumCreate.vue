<script setup>
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { ArrowLeft, Close, Edit, Plus } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import request from "@/utils/request";
import axios from "axios";
import { isSuccess, parseLoginUser } from "@/utils/studentHelpers";

const router = useRouter();
const loading = ref(false);
const submitting = ref(false);
const uploading = ref(false);
const categoryList = ref([]);
const fileInputRef = ref(null);

const MAX_IMAGES = 6;
const loginUser = parseLoginUser();

const form = ref({
  title: "",
  content: "",
  categoryId: "",
  images: [],
});

const getToken = () => {
  const user = parseLoginUser();
  let realToken = user.token;
  if (realToken && /[^ -ÿ]/.test(realToken)) {
    realToken = user.role;
  }
  return realToken && !/[^ -ÿ]/.test(realToken) ? realToken : "";
};

const uploadOne = async (file) => {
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
  if (!isSuccess(body) || !body.data)
    throw new Error(body?.msg || "图片上传失败");
  return body.data;
};

const onPickFiles = () => {
  if (uploading.value) return;
  if (form.value.images.length >= MAX_IMAGES) {
    ElMessage.warning(`最多上传 ${MAX_IMAGES} 张图片`);
    return;
  }
  fileInputRef.value?.click();
};

const handleFiles = async (event) => {
  const fileList = Array.from(event.target.files || []);
  event.target.value = "";
  if (!fileList.length) return;
  const remain = MAX_IMAGES - form.value.images.length;
  const files = fileList.slice(0, remain);
  uploading.value = true;
  try {
    const urls = [];
    for (const file of files) {
      const url = await uploadOne(file);
      urls.push(url);
    }
    form.value.images = [...form.value.images, ...urls];
    ElMessage.success(`已上传 ${urls.length} 张图片`);
  } catch (error) {
    ElMessage.error(error?.message || "图片上传失败");
  } finally {
    uploading.value = false;
  }
};

const removeImage = (index) => {
  form.value.images.splice(index, 1);
};

const fetchCategories = async () => {
  loading.value = true;
  try {
    const res = await request.get("/mobile/forum/categories");
    const raw = isSuccess(res) ? res.data || [] : [];
    categoryList.value = (Array.isArray(raw) ? raw : []).map((item, index) => ({
      id: `${item.id ?? item.ID ?? index + 1}`,
      name: item.name || item.NAME || "未命名",
    }));
  } catch (error) {
    categoryList.value = [];
  } finally {
    loading.value = false;
  }
};

const submitPost = async () => {
  if (
    !form.value.title.trim() ||
    !form.value.content.trim() ||
    !form.value.categoryId
  ) {
    ElMessage.warning("请填写完整帖子信息");
    return;
  }
  if (submitting.value) return;
  submitting.value = true;
  try {
    const res = await request.post("/mobile/forum/posts", {
      title: form.value.title.trim(),
      content: form.value.content.trim(),
      categoryId: Number(form.value.categoryId),
      images: form.value.images.join(","),
      studentId: loginUser.id,
      studentName: loginUser.name,
    });
    if (!isSuccess(res)) {
      ElMessage.error(res?.msg || "发帖失败");
      return;
    }
    ElMessage.success("帖子发布成功");
    router.replace("/student/forum");
  } catch (error) {
  } finally {
    submitting.value = false;
  }
};

onMounted(() => {
  fetchCategories();
});
</script>

<template>
  <div class="forum-create-page" v-loading="loading">
    <div class="paper-texture" aria-hidden="true"></div>

    <div class="forum-create-shell">
      <header class="page-bar">
        <el-button :icon="ArrowLeft" plain @click="router.back()"
          >返回论坛</el-button
        >
        <div class="page-bar__crumbs small-caps">
          <span>Forum</span><span class="sep">·</span><span>New Post</span>
        </div>
      </header>

      <article class="editor-card">
        <div class="editor-card__head">
          <div class="editor-card__eyebrow small-caps">Compose</div>
          <h1 class="editor-card__title">发布新帖子</h1>
          <p class="editor-card__desc">
            写下你的想法、分享学习心得，或者向同学请教问题 — 最多附上
            {{ MAX_IMAGES }} 张图片。
          </p>
        </div>

        <div class="field">
          <label class="field__label small-caps">帖子标题 · Title</label>
          <input
            v-model="form.title"
            type="text"
            maxlength="100"
            placeholder="给你的帖子取一个吸引人的标题"
            class="field__input"
          />
        </div>

        <div class="field">
          <label class="field__label small-caps">帖子分类 · Category</label>
          <div class="category-pills">
            <button
              v-for="item in categoryList"
              :key="item.id"
              type="button"
              :class="[
                'category-pill',
                { active: form.categoryId === item.id },
              ]"
              @click="form.categoryId = item.id"
            >
              {{ item.name }}
            </button>
            <span v-if="!categoryList.length" class="empty-hint"
              >暂无可用分类</span
            >
          </div>
        </div>

        <div class="field">
          <label class="field__label small-caps">帖子内容 · Body</label>
          <textarea
            v-model="form.content"
            rows="12"
            maxlength="5000"
            placeholder="请输入帖子内容，支持换行 …"
            class="field__textarea"
          ></textarea>
          <div class="field__counter">{{ form.content.length }} / 5000</div>
        </div>

        <div class="field">
          <label class="field__label small-caps">
            上传图片 · Images（{{ form.images.length }}/{{ MAX_IMAGES }}）
          </label>
          <div class="image-uploader">
            <div
              v-for="(url, index) in form.images"
              :key="`${url}-${index}`"
              class="image-thumb"
            >
              <el-image
                :src="url"
                :preview-src-list="form.images"
                fit="cover"
                class="thumb-img"
              />
              <button
                type="button"
                class="image-remove"
                @click="removeImage(index)"
              >
                <el-icon><Close /></el-icon>
              </button>
            </div>
            <button
              v-if="form.images.length < MAX_IMAGES"
              type="button"
              class="image-add"
              :disabled="uploading"
              @click="onPickFiles"
            >
              <el-icon><Plus /></el-icon>
              <span>{{ uploading ? "上传中…" : "添加图片" }}</span>
            </button>
            <input
              ref="fileInputRef"
              type="file"
              accept="image/*"
              multiple
              hidden
              @change="handleFiles"
            />
          </div>
        </div>

        <div class="action-row">
          <el-button @click="router.back()">取消</el-button>
          <el-button
            type="primary"
            :icon="Edit"
            :loading="submitting"
            :disabled="uploading"
            @click="submitPost"
          >
            {{ submitting ? "发布中…" : "发布帖子" }}
          </el-button>
        </div>
      </article>
    </div>
  </div>
</template>

<style scoped>
.forum-create-page {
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

.forum-create-shell {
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

.editor-card {
  background: var(--color-card);
  border: 1px solid var(--color-border);
  border-top: 2px solid var(--color-accent);
  border-radius: var(--radius-lg);
  padding: var(--space-7) var(--space-8);
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.editor-card__head {
  border-bottom: 1px solid var(--color-border);
  padding-bottom: var(--space-4);
}

.editor-card__eyebrow {
  font-size: 11px;
  letter-spacing: 0.2em;
  color: var(--color-accent);
}

.editor-card__title {
  margin: var(--space-2) 0 8px;
  font-family: var(--font-serif);
  font-size: 32px;
  font-weight: 500;
  color: #111;
  letter-spacing: -0.02em;
  line-height: 1.2;
}

.editor-card__desc {
  margin: 0;
  color: var(--color-muted-foreground);
  font-size: 14px;
  line-height: 1.6;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  position: relative;
}

.field__label {
  font-size: 11px;
  letter-spacing: 0.15em;
  color: var(--color-muted-foreground);
}

.field__input,
.field__textarea {
  width: 100%;
  padding: 12px 14px;
  border: 1px solid var(--color-border);
  background: var(--color-background);
  border-radius: var(--radius-sm);
  font-family: var(--font-sans);
  font-size: 15px;
  color: #111;
  box-sizing: border-box;
  transition: border-color var(--duration-base) var(--ease-out);
}

.field__input:focus,
.field__textarea:focus {
  outline: none;
  border-color: var(--color-accent);
  background: var(--color-card);
}

.field__textarea {
  resize: vertical;
  font-family: var(--font-serif);
  font-size: 16px;
  line-height: 1.7;
  min-height: 240px;
}

.field__counter {
  position: absolute;
  right: 4px;
  bottom: -20px;
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--color-muted-foreground);
}

.category-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.category-pill {
  border: 1px solid var(--color-border);
  background: transparent;
  color: var(--color-muted-foreground);
  padding: 7px 16px;
  font-family: var(--font-sans);
  font-size: 14px;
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

.empty-hint {
  color: var(--color-muted-foreground);
  font-size: 13px;
}

.image-uploader {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-3);
}

.image-thumb,
.image-add {
  width: 120px;
  height: 120px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  position: relative;
  border: 1px solid var(--color-border);
}

.image-thumb {
  background: var(--color-muted);
}

.image-thumb .thumb-img,
.image-thumb :deep(.el-image),
.image-thumb :deep(.el-image__inner) {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: cover;
}

.image-remove {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: none;
  background: rgba(17, 17, 17, 0.75);
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.image-add {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  border-style: dashed;
  background: var(--color-background);
  color: var(--color-muted-foreground);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--duration-base) var(--ease-out);
}

.image-add:hover:not(:disabled) {
  color: var(--color-accent);
  border-color: var(--color-accent);
  background: var(--color-accent-soft);
}

.image-add:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.action-row {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
  padding-top: var(--space-3);
  border-top: 1px solid var(--color-border);
}

@media (max-width: 900px) {
  .forum-create-page {
    padding: var(--space-5) var(--space-4);
  }
  .editor-card {
    padding: var(--space-5);
  }
  .action-row {
    flex-direction: column-reverse;
  }
}
</style>
