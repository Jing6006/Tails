const STUDY_PROGRESS_PREFIX = "study-video-progress-";
const STUDY_META_PREFIX = "study-video-meta-";

const parseLoginUser = () => {
  try {
    return JSON.parse(localStorage.getItem("loginUser") || "{}");
  } catch (error) {
    return {};
  }
};

const getCurrentStudyUserId = () => {
  const userId = parseLoginUser()?.id;
  return userId === undefined || userId === null || userId === ""
    ? "anonymous"
    : `${userId}`;
};

const buildStorageKey = (prefix, videoId) =>
  `${prefix}${getCurrentStudyUserId()}-${videoId}`;

export const buildStudyProgressKey = (videoId) =>
  buildStorageKey(STUDY_PROGRESS_PREFIX, videoId);

export const buildStudyVideoMetaKey = (videoId) =>
  buildStorageKey(STUDY_META_PREFIX, videoId);

export const formatStudyDuration = (duration) => {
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

export const readStudyProgress = (videoId) => {
  if (!videoId) return 0;
  return Number(localStorage.getItem(buildStudyProgressKey(videoId)) || 0);
};

export const saveStudyProgress = (videoId, currentTime) => {
  if (!videoId) return;
  localStorage.setItem(
    buildStudyProgressKey(videoId),
    `${Math.floor(currentTime || 0)}`
  );
};

export const clearStudyProgress = (videoId) => {
  if (!videoId) return;
  localStorage.removeItem(buildStudyProgressKey(videoId));
};

export const readStudyVideoMeta = (videoId) => {
  if (!videoId) return null;
  try {
    const raw = localStorage.getItem(buildStudyVideoMetaKey(videoId));
    return raw ? JSON.parse(raw) : null;
  } catch (error) {
    return null;
  }
};

export const saveStudyVideoMeta = (video) => {
  if (!video?.id) return null;
  const existing = readStudyVideoMeta(video.id) || {};
  const duration = Number(video.duration ?? existing.duration ?? 0);
  const resetProgress = !!video.resetProgress;
  const maxPositionSeconds = resetProgress
    ? Number(video.maxPositionSeconds || 0)
    : Math.max(
        Number(existing.maxPositionSeconds || 0),
        Number(video.maxPositionSeconds || 0)
      );

  const nextVideo = {
    ...existing,
    ...video,
    id: `${video.id}`,
    duration,
    maxPositionSeconds,
    lastPositionSeconds: Number(
      video.lastPositionSeconds ?? existing.lastPositionSeconds ?? 0
    ),
    updatedAt: Date.now(),
  };

  delete nextVideo.resetProgress;
  localStorage.setItem(
    buildStudyVideoMetaKey(video.id),
    JSON.stringify(nextVideo)
  );
  return nextVideo;
};

const isCompletedProgress = (value) =>
  value === true || Number(value || 0) === 1;

export const clampStudyProgress = (value, duration) => {
  const progress = Math.max(0, Number(value || 0));
  if (!duration) return progress;
  return Math.min(progress, duration);
};

const computeProgressPercent = (progress, duration, completed) => {
  if (completed) return 100;
  if (!progress || !duration) return 0;
  return Math.min(99, Math.round((progress / duration) * 100));
};

const buildDisplayProgress = ({
  resumeSeconds = 0,
  maxPositionSeconds = 0,
  duration = 0,
  completed = false,
  progressPercent = 0,
  lastStudyAt = "",
}) => {
  const watchedSeconds = completed
    ? duration || maxPositionSeconds || resumeSeconds
    : Math.max(maxPositionSeconds, resumeSeconds);
  const nextProgressPercent = completed
    ? 100
    : Math.min(99, Number(progressPercent || 0));

  return {
    progress: watchedSeconds,
    resumeSeconds,
    maxPositionSeconds: watchedSeconds,
    progressPercent: nextProgressPercent,
    completed,
    lastStudyAt,
    progressStatus: completed
      ? "已学完"
      : watchedSeconds > 0
      ? `继续学习 ${nextProgressPercent}%`
      : "未开始",
    progressHint: completed
      ? "本视频已完成"
      : resumeSeconds > 0
      ? `上次看到 ${formatStudyDuration(resumeSeconds)}`
      : watchedSeconds > 0
      ? `已观看到 ${formatStudyDuration(watchedSeconds)}`
      : "点击开始学习",
    progressAction: completed
      ? "再次观看"
      : watchedSeconds > 0
      ? "继续学习"
      : "点击播放",
  };
};

const buildLocalStudyProgressInfo = (videoId, duration) => {
  const resumeSeconds = readStudyProgress(videoId);
  const meta = readStudyVideoMeta(videoId) || {};
  const completed = !!meta.completed;
  const total = Number(duration || meta.duration || 0);
  const watchedSeconds = completed
    ? total || Number(meta.maxPositionSeconds || resumeSeconds || 0)
    : Math.max(resumeSeconds, Number(meta.maxPositionSeconds || 0));

  return buildDisplayProgress({
    resumeSeconds: completed ? 0 : resumeSeconds,
    maxPositionSeconds: watchedSeconds,
    duration: total,
    completed,
    progressPercent: computeProgressPercent(watchedSeconds, total, completed),
    lastStudyAt: meta.lastStudyAt || "",
  });
};

export const hasRemoteStudyProgress = (progress) => {
  if (!progress || typeof progress !== "object") return false;
  return Boolean(
    progress.lastStudyAt ||
      isCompletedProgress(progress.completed) ||
      Number(progress.lastPositionSeconds || 0) > 0 ||
      Number(progress.maxPositionSeconds || 0) > 0 ||
      Number(progress.progressPercent || 0) > 0
  );
};

export const normalizeRemoteStudyProgress = (progress, duration) => {
  const total = Number(progress?.durationSeconds || duration || 0);
  const completed = isCompletedProgress(progress?.completed);
  const resumeSeconds = completed
    ? 0
    : clampStudyProgress(progress?.lastPositionSeconds, total);
  const watchedSeconds = completed
    ? total ||
      clampStudyProgress(progress?.maxPositionSeconds, total) ||
      resumeSeconds
    : Math.max(
        resumeSeconds,
        clampStudyProgress(progress?.maxPositionSeconds, total)
      );
  const progressPercent = computeProgressPercent(
    watchedSeconds,
    total,
    completed
  );

  return buildDisplayProgress({
    resumeSeconds,
    maxPositionSeconds: watchedSeconds,
    duration: total,
    completed,
    progressPercent: Number(progress?.progressPercent || progressPercent),
    lastStudyAt: progress?.lastStudyAt || "",
  });
};

export const buildStudyProgressInfo = (videoId, duration, remoteProgress) => {
  if (hasRemoteStudyProgress(remoteProgress)) {
    return normalizeRemoteStudyProgress(remoteProgress, duration);
  }
  return buildLocalStudyProgressInfo(videoId, duration);
};
