<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ArrowLeft, RefreshRight } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import AIFab from "./components/AIFab.vue";
import {
  getStudentVideoDetailApi,
  reportStudentVideoProgressApi,
} from "@/api/study";
import {
  buildStudyProgressInfo,
  clampStudyProgress,
  clearStudyProgress,
  formatStudyDuration,
  readStudyProgress,
  readStudyVideoMeta,
  saveStudyProgress,
  saveStudyVideoMeta,
} from "@/utils/studyProgress";

const route = useRoute();
const router = useRouter();
const videoId = computed(() => route.params.videoId);
const loading = ref(false);
const errorMessage = ref("");
const videoInfo = ref(null);
const videoRef = ref(null);
const continueAt = ref(0);
const progressPercent = ref(0);
const progressText = ref("0%");
const lastPositionText = ref("尚未开始学习");
const reachedEnd = ref(false);

const SYNC_INTERVAL = 12000;

let syncTimer = null;
let lastReportedMaxPosition = 0;
let lastReportedLastPosition = 0;
let lastSyncTimestamp = 0;
let pendingSync = false;

const playStatusText = computed(() => {
  if (reachedEnd.value) return "已完成";
  if (progressPercent.value > 0) return "学习中";
  return "未开始";
});

const actionButtonText = computed(() =>
  continueAt.value > 0 && !reachedEnd.value ? "从头开始" : "重新播放"
);

const normalizeVideoRow = (item) => ({
  ...item,
  id: `${item.id || item.videoId || ""}`,
  title:
    item.videoTitle || item.title || item.name || item.fileName || "未命名视频",
  categoryName: item.categoryName || item.category || item.typeName || "--",
  duration: Number(
    item.videoDuration || item.duration || item.durationSeconds || 0
  ),
  url: item.videoOssUrl || item.url || item.videoUrl || item.fileUrl || "",
  coverUrl: item.coverUrl || item.cover || item.thumbnail || "",
  lastStudyAt: item.lastStudyAt || "",
});

const pickRemoteProgress = (item) => ({
  lastPositionSeconds: item?.lastPositionSeconds,
  maxPositionSeconds: item?.maxPositionSeconds,
  progressPercent: item?.progressPercent,
  completed: item?.completed,
  lastStudyAt: item?.lastStudyAt,
  durationSeconds:
    item?.videoDuration || item?.duration || item?.durationSeconds || 0,
});

const formatDateTime = (value) => {
  const text = `${value || ""}`
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .trim();
  return text ? text.slice(0, 16) : "--";
};

const persistVideoMeta = (extra = {}) => {
  if (!videoInfo.value?.id) return;
  saveStudyVideoMeta({
    id: videoInfo.value.id,
    title: videoInfo.value.title,
    categoryName: videoInfo.value.categoryName,
    coverUrl: videoInfo.value.coverUrl || "",
    duration: Number(videoInfo.value.duration || 0),
    url: videoInfo.value.url || "",
    lastOpenedAt: Date.now(),
    lastPositionSeconds: Number(
      extra.lastPositionSeconds ?? continueAt.value ?? 0
    ),
    maxPositionSeconds: Number(
      extra.maxPositionSeconds ?? lastReportedMaxPosition ?? 0
    ),
    lastStudyAt:
      extra.lastStudyAt ||
      videoInfo.value.lastStudyAt ||
      new Date().toISOString(),
    completed:
      typeof extra.completed === "boolean" ? extra.completed : reachedEnd.value,
    resetProgress: !!extra.resetProgress,
  });
};

const applyProgressState = ({
  progress,
  resumeSeconds,
  progressPercent: percent,
  completed,
  lastStudyAt,
}) => {
  continueAt.value = Number(resumeSeconds || 0);
  reachedEnd.value = !!completed;
  progressPercent.value = Number(percent || 0);
  progressText.value = `${progressPercent.value}%`;
  lastPositionText.value = completed
    ? "已学完本视频"
    : continueAt.value > 0
    ? `上次看到 ${formatStudyDuration(continueAt.value)}`
    : progress > 0
    ? `已观看到 ${formatStudyDuration(progress)}`
    : "尚未开始学习";
  if (videoInfo.value && lastStudyAt) {
    videoInfo.value = {
      ...videoInfo.value,
      lastStudyAt,
    };
  }
};

const buildProgressPayload = () => {
  const duration = Number(videoInfo.value?.duration || 0);
  const meta = readStudyVideoMeta(videoId.value) || {};
  const completed = reachedEnd.value || !!meta.completed;
  const lastPositionSeconds = completed
    ? 0
    : clampStudyProgress(
        continueAt.value || meta.lastPositionSeconds || 0,
        duration
      );
  const maxPositionSeconds = completed
    ? duration
    : Math.max(
        lastPositionSeconds,
        clampStudyProgress(
          meta.maxPositionSeconds || lastReportedMaxPosition || 0,
          duration
        )
      );

  return {
    lastPositionSeconds,
    maxPositionSeconds,
    durationSeconds: duration,
    completed,
  };
};

const syncProgress = async ({ force = false } = {}) => {
  if (!videoInfo.value?.id) return;
  const payload = buildProgressPayload();
  if (!payload.durationSeconds) return;
  const advanced = payload.maxPositionSeconds - lastReportedMaxPosition;
  const now = Date.now();
  if (!force && !pendingSync) return;
  if (
    !force &&
    advanced < SYNC_INTERVAL &&
    now - lastSyncTimestamp < SYNC_INTERVAL
  )
    return;

  pendingSync = false;

  try {
    const res = await reportStudentVideoProgressApi(videoInfo.value.id, {
      ...payload,
      resetProgress:
        force &&
        !payload.completed &&
        payload.lastPositionSeconds === 0 &&
        payload.maxPositionSeconds === 0,
    });

    if (!(res && (res.code === 1 || res.code === 200))) {
      throw new Error(res?.msg || "学习进度同步失败");
    }

    lastReportedMaxPosition = payload.maxPositionSeconds;
    lastReportedLastPosition = payload.lastPositionSeconds;
    lastSyncTimestamp = now;
    persistVideoMeta({
      completed: payload.completed,
      lastPositionSeconds: payload.lastPositionSeconds,
      maxPositionSeconds: payload.maxPositionSeconds,
      lastStudyAt: new Date().toISOString(),
    });
  } catch (error) {
    pendingSync = true;
  }
};

const startSyncTimer = () => {
  if (syncTimer) return;
  syncTimer = window.setInterval(() => {
    syncProgress();
  }, SYNC_INTERVAL);
};

const stopSyncTimer = () => {
  if (!syncTimer) return;
  window.clearInterval(syncTimer);
  syncTimer = null;
};

const fetchVideoDetail = async () => {
  loading.value = true;
  errorMessage.value = "";

  try {
    const res = await getStudentVideoDetailApi(videoId.value);
    if (!(res && (res.code === 1 || res.code === 200) && res.data)) {
      throw new Error(res?.msg || "视频详情加载失败");
    }

    const video = normalizeVideoRow(res.data);
    const progressInfo = buildStudyProgressInfo(
      video.id,
      video.duration,
      pickRemoteProgress(res.data)
    );
    const localProgress = readStudyProgress(video.id);
    const localMeta = readStudyVideoMeta(video.id) || {};
    const remoteWatched = Number(progressInfo.maxPositionSeconds || 0);
    const localWatched = Math.max(
      localProgress,
      Number(localMeta.maxPositionSeconds || 0)
    );
    const resumeSeconds =
      remoteWatched >= localWatched
        ? Number(progressInfo.resumeSeconds || 0)
        : localProgress;
    const watchedSeconds = Math.max(remoteWatched, localWatched);
    const completed = !!(progressInfo.completed || localMeta.completed);

    videoInfo.value = {
      ...video,
      durationText: formatStudyDuration(video.duration),
      lastStudyAt:
        progressInfo.lastStudyAt ||
        video.lastStudyAt ||
        localMeta.lastStudyAt ||
        "",
    };

    applyProgressState({
      progress: watchedSeconds,
      resumeSeconds,
      progressPercent: completed
        ? 100
        : video.duration
        ? Math.min(99, Math.round((watchedSeconds * 100) / video.duration))
        : 0,
      completed,
      lastStudyAt: videoInfo.value.lastStudyAt,
    });

    if (resumeSeconds > 0) {
      saveStudyProgress(video.id, resumeSeconds);
    }

    persistVideoMeta({
      completed,
      lastPositionSeconds: resumeSeconds,
      maxPositionSeconds: watchedSeconds,
      lastStudyAt: videoInfo.value.lastStudyAt,
    });

    lastReportedMaxPosition = watchedSeconds;
    lastReportedLastPosition = resumeSeconds;
    lastSyncTimestamp = Date.now();
    pendingSync = localWatched > remoteWatched;

    if (pendingSync) {
      syncProgress({ force: true });
    }
  } catch (error) {
    videoInfo.value = null;
    errorMessage.value = error?.message || "视频详情加载失败";
    ElMessage.error(errorMessage.value);
  } finally {
    loading.value = false;
  }
};

const handleLoadedMetadata = () => {
  const video = videoRef.value;
  if (!video || !videoInfo.value) return;
  const duration = Math.floor(
    Number(video.duration || videoInfo.value.duration || 0)
  );
  if (!duration) return;

  const resumeSeconds = Math.min(continueAt.value || 0, duration);
  videoInfo.value = {
    ...videoInfo.value,
    duration,
    durationText: formatStudyDuration(duration),
  };

  if (resumeSeconds > 0 && !reachedEnd.value) {
    video.currentTime = resumeSeconds;
  }

  persistVideoMeta({
    completed: reachedEnd.value,
    lastPositionSeconds: resumeSeconds,
    maxPositionSeconds: Math.max(lastReportedMaxPosition, resumeSeconds),
  });
};

const handleTimeUpdate = () => {
  const video = videoRef.value;
  if (!video || !videoInfo.value) return;
  const currentTime = Math.floor(Number(video.currentTime || 0));
  const duration = Math.floor(
    Number(video.duration || videoInfo.value.duration || 0)
  );
  if (!duration) return;

  const maxProgress = Math.max(lastReportedMaxPosition, currentTime);
  const percent =
    currentTime >= duration
      ? 100
      : Math.min(99, Math.round((maxProgress * 100) / duration));

  continueAt.value = currentTime;
  reachedEnd.value = false;
  progressPercent.value = percent;
  progressText.value = `${percent}%`;
  lastPositionText.value = currentTime
    ? `已观看到 ${formatStudyDuration(currentTime)}`
    : "尚未开始学习";

  saveStudyProgress(videoInfo.value.id, currentTime);
  persistVideoMeta({
    completed: false,
    lastPositionSeconds: currentTime,
    maxPositionSeconds: maxProgress,
    lastStudyAt: new Date().toISOString(),
  });

  pendingSync = true;
};

const handlePause = async () => {
  if (videoInfo.value?.id && continueAt.value > 0) {
    saveStudyProgress(videoInfo.value.id, continueAt.value);
  }
  await syncProgress({ force: true });
};

const handleResumePlay = () => {
  const video = videoRef.value;
  if (!video || !continueAt.value) return;
  video.currentTime = continueAt.value;
  video.play();
};

const handleRestartPlay = async () => {
  const video = videoRef.value;
  if (!videoInfo.value?.id) return;

  clearStudyProgress(videoInfo.value.id);
  pendingSync = true;
  lastReportedMaxPosition = 0;
  lastReportedLastPosition = 0;
  continueAt.value = 0;
  reachedEnd.value = false;
  progressPercent.value = 0;
  progressText.value = "0%";
  lastPositionText.value = "已从头开始";

  persistVideoMeta({
    completed: false,
    lastPositionSeconds: 0,
    maxPositionSeconds: 0,
    resetProgress: true,
    lastStudyAt: new Date().toISOString(),
  });

  await syncProgress({ force: true });

  if (video) {
    video.currentTime = 0;
    await video.play();
  }
};

const handleEnded = async () => {
  if (!videoInfo.value?.id) return;

  const duration = Number(videoInfo.value.duration || 0);
  pendingSync = true;
  reachedEnd.value = true;
  continueAt.value = 0;
  progressPercent.value = 100;
  progressText.value = "100%";
  lastPositionText.value = "已学完本视频";

  clearStudyProgress(videoInfo.value.id);
  persistVideoMeta({
    completed: true,
    lastPositionSeconds: 0,
    maxPositionSeconds: duration,
    lastStudyAt: new Date().toISOString(),
  });

  await syncProgress({ force: true });
};

const goBack = () => {
  if (window.history.length > 1) {
    router.back();
    return;
  }
  router.push("/student/mobile?tab=study");
};

onMounted(() => {
  fetchVideoDetail();
});

onBeforeUnmount(() => {
  stopSyncTimer();
  syncProgress({ force: true });
});
</script>

<template>
  <div class="study-play-page">
    <el-card class="play-shell" v-loading="loading">
      <div class="play-header">
        <el-button :icon="ArrowLeft" @click="goBack">返回</el-button>
        <div class="play-header__info">
          <div class="play-title">{{ videoInfo?.title || "视频播放" }}</div>
          <div class="play-subtitle">
            所属分类：{{ videoInfo?.categoryName || "--" }} · 时长：{{
              videoInfo?.durationText || "--"
            }}
          </div>
        </div>
        <el-button plain :icon="RefreshRight" @click="fetchVideoDetail"
          >刷新进度</el-button
        >
      </div>

      <div v-if="errorMessage" class="state-card">
        <div class="state-title">加载失败</div>
        <div class="state-desc">{{ errorMessage }}</div>
        <el-button class="retry-btn" type="primary" @click="fetchVideoDetail"
          >重新加载</el-button
        >
      </div>

      <template v-else-if="videoInfo">
        <div class="play-content">
          <video
            v-if="videoInfo.url"
            ref="videoRef"
            :src="videoInfo.url"
            :poster="videoInfo.coverUrl || ''"
            class="player"
            controls
            playsinline
            controlslist="nodownload"
            @loadedmetadata="handleLoadedMetadata"
            @timeupdate="handleTimeUpdate"
            @play="startSyncTimer"
            @pause="handlePause"
            @ended="handleEnded"
          />
          <div v-else class="video-empty">当前视频暂无可播放地址</div>
        </div>

        <div class="info-card">
          <div class="info-title">{{ videoInfo.title }}</div>
          <div class="info-subtitle">{{ videoInfo.categoryName }}</div>

          <div class="play-actions">
            <button
              v-if="continueAt > 0 && !reachedEnd"
              type="button"
              class="play-action primary-action"
              @click="handleResumePlay"
            >
              继续播放
            </button>
            <button
              type="button"
              class="play-action secondary-action"
              @click="handleRestartPlay"
            >
              {{ actionButtonText }}
            </button>
          </div>

          <div class="progress-row">
            <span class="progress-label">学习进度</span>
            <strong class="progress-value">{{ progressText }}</strong>
          </div>
          <el-progress
            :percentage="progressPercent"
            :stroke-width="8"
            :show-text="false"
          />
          <div class="progress-hint">{{ lastPositionText }}</div>

          <div class="meta-list">
            <div class="meta-item">
              <span class="meta-label">视频时长</span>
              <span class="meta-value">{{ videoInfo.durationText }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">播放状态</span>
              <span class="meta-value">{{ playStatusText }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">最近学习</span>
              <span class="meta-value">{{
                formatDateTime(videoInfo.lastStudyAt)
              }}</span>
            </div>
          </div>
        </div>
      </template>
    </el-card>
    <AIFab />
  </div>
</template>

<style scoped>
.study-play-page {
  min-height: 100vh;
  padding: 24px;
  background: #f5f8ff;
}

.play-shell {
  max-width: 1200px;
  margin: 0 auto;
  border-radius: 16px;
}

.play-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.play-header__info {
  flex: 1;
  min-width: 220px;
}

.play-title {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}

.play-subtitle {
  margin-top: 6px;
  color: #909399;
  font-size: 14px;
}

.play-content {
  overflow: hidden;
  border-radius: 20px;
  background: #000;
}

.player,
.video-empty {
  width: 100%;
  min-height: 420px;
  display: block;
  background: #000;
}

.video-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.72);
  font-size: 16px;
}

.info-card {
  margin-top: 20px;
  padding: 28px 24px;
  border-radius: 20px;
  background: #fff;
  box-shadow: inset 0 0 0 1px #eef3ff;
}

.info-title {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  line-height: 1.5;
}

.info-subtitle {
  margin-top: 10px;
  color: #909399;
  font-size: 14px;
}

.play-actions {
  margin-top: 24px;
  display: flex;
  gap: 12px;
}

.play-action {
  flex: 1;
  min-height: 44px;
  border: none;
  border-radius: 999px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 700;
}

.primary-action {
  color: #fff;
  background: linear-gradient(135deg, #409eff 0%, #2f7cf6 100%);
}

.secondary-action {
  color: #2f7cf6;
  background: #f4f8ff;
}

.progress-row {
  margin-top: 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.progress-label {
  color: #606266;
}

.progress-value {
  color: #2f7cf6;
  font-size: 16px;
}

.progress-hint {
  margin-top: 14px;
  color: #909399;
  font-size: 14px;
}

.meta-list {
  margin-top: 28px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.meta-item {
  display: flex;
  justify-content: space-between;
  gap: 24px;
}

.meta-label {
  color: #909399;
}

.meta-value {
  color: #303133;
  text-align: right;
}

.state-card {
  padding: 64px 32px;
  text-align: center;
}

.state-title {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
}

.state-desc {
  margin-top: 14px;
  color: #909399;
  line-height: 1.6;
}

.retry-btn {
  margin-top: 24px;
}

@media (max-width: 768px) {
  .study-play-page {
    padding: 12px;
  }

  .player,
  .video-empty {
    min-height: 240px;
  }

  .play-actions,
  .meta-item {
    flex-direction: column;
  }

  .meta-value {
    text-align: left;
  }
}
</style>
