/**
 * 学生端共用工具：数据归一化、日期格式化、显示文本生成
 *
 * 这些函数从原 StudentMobile.vue 中抽离，供 StudentLayout 及各子页面共享。
 */

export const isSuccess = (res) => res && (res.code === 1 || res.code === 200);

export const padNumber = (value) => `${value}`.padStart(2, "0");

export const weekDays = [
  "周日",
  "周一",
  "周二",
  "周三",
  "周四",
  "周五",
  "周六",
];

export const formatMonth = (date = new Date()) =>
  `${date.getFullYear()}-${padNumber(date.getMonth() + 1)}`;

export const formatCurrentDate = (date = new Date()) =>
  `${date.getFullYear()}年${padNumber(date.getMonth() + 1)}月${padNumber(
    date.getDate()
  )}日 ${weekDays[date.getDay()]}`;

export const formatCurrentTime = (date = new Date()) =>
  `${padNumber(date.getHours())}:${padNumber(date.getMinutes())}`;

export const formatDateTime = (value) => {
  const text = `${value || ""}`.trim();
  if (!text) return "--";
  return text
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .slice(0, 16);
};

export const extractTimeText = (value) => {
  const text = `${value || ""}`.trim();
  if (!text) return "--:--";
  if (text.includes("T")) return text.split("T")[1].slice(0, 5);
  if (text.length >= 16) return text.slice(11, 16);
  if (text.length >= 5) return text.slice(0, 5);
  return text;
};

export const formatNoticeTime = (value) => {
  const text = `${value || ""}`.trim();
  if (!text) return "刚刚发布";
  return text
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .slice(0, 16);
};

export const buildPreview = (value, limit = 84) => {
  const text = `${value || ""}`.replace(/\s+/g, " ").trim();
  if (!text) return "暂无正文内容";
  return text.length > limit ? `${text.slice(0, limit)}...` : text;
};

export const buildNoticePreview = (content) => {
  const text = `${content || ""}`.replace(/\s+/g, " ").trim();
  if (!text) return "点击查看公告详情";
  return text.length > 66 ? `${text.slice(0, 66)}...` : text;
};

export const buildAvatarText = (name) => {
  const text = `${name || "同学"}`.trim();
  return text ? text.slice(0, 1) : "同";
};

export const normalizeNumber = (value) => {
  const number = Number(value || 0);
  return Number.isNaN(number) ? 0 : number;
};

export const normalizeImageList = (value) =>
  `${value || ""}`
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean);

export const extractSortTime = (value) => {
  const text = `${value || ""}`.replace("T", " ").trim();
  if (!text) return 0;
  const timestamp = new Date(text.replace(/-/g, "/")).getTime();
  return Number.isNaN(timestamp) ? 0 : timestamp;
};

export const formatForumTime = (value) => {
  const text = `${value || ""}`
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .trim();
  return text ? text.slice(5, 16) : "刚刚发布";
};

export const composeDateTime = (dateValue, timeValue) => {
  if (!dateValue || !timeValue) return "";
  return `${dateValue} ${timeValue}:00`;
};

export const parseLoginUser = () => {
  try {
    return JSON.parse(localStorage.getItem("loginUser") || "{}");
  } catch (error) {
    return {};
  }
};

export const calculateHotScore = (item) => {
  const likeCount = normalizeNumber(item.likeCount);
  const commentCount = normalizeNumber(item.commentCount);
  const viewCount = normalizeNumber(item.viewCount);
  const isTop = normalizeNumber(item.isTop || item.IS_TOP);
  const isEssence = normalizeNumber(item.isEssence || item.IS_ESSENCE);
  const sortTime = extractSortTime(item.createTime || item.create_time || "");
  const freshnessHours = sortTime
    ? Math.max(0, (Date.now() - sortTime) / 36e5)
    : 0;
  const freshnessBonus = Math.max(0, 18 - Math.min(freshnessHours, 18));

  return Math.round(
    likeCount * 4 +
      commentCount * 6 +
      viewCount * 0.15 +
      isTop * 12 +
      isEssence * 10 +
      freshnessBonus
  );
};

export const normalizePost = (item, index, currentUserId) => {
  const imageList = normalizeImageList(item.images);
  const createRaw =
    item.createTime || item.create_time || item.updateTime || "";
  const studentName = item.studentName || item.student_name || "同学";
  const studentId = `${item.studentId || item.student_id || ""}`;
  const isTop = normalizeNumber(item.isTop || item.IS_TOP);
  const isEssence = normalizeNumber(item.isEssence || item.IS_ESSENCE);
  const hotScore = calculateHotScore(item);

  return {
    id: `${item.id || item.ID || index}`,
    title: item.title || "未命名帖子",
    content: item.content || "",
    previewContent: buildPreview(item.content),
    images: item.images || "",
    imageList: imageList.slice(0, 3),
    fullImageList: imageList,
    imageOverflow: Math.max(0, imageList.length - 3),
    categoryId: `${item.categoryId || item.category_id || ""}`,
    categoryName:
      item.categoryName ||
      item.category_name ||
      item.name ||
      item.NAME ||
      "未分类",
    studentId,
    studentName,
    avatarText: buildAvatarText(studentName),
    createTime: formatForumTime(createRaw),
    sortTime: extractSortTime(createRaw),
    viewCount: normalizeNumber(item.viewCount),
    commentCount: normalizeNumber(item.commentCount),
    likeCount: normalizeNumber(item.likeCount),
    hotScore,
    isTop,
    isEssence,
    isLiked: !!item.isLiked,
    liking: false,
    isMine: !!currentUserId && studentId === `${currentUserId}`,
    featuredLabel: isTop ? "置顶推荐" : isEssence ? "精选内容" : "",
    hotLabel: hotScore >= 60 ? "热议中" : hotScore >= 35 ? "讨论中" : "",
  };
};

export const normalizePosts = (list, currentUserId) =>
  (Array.isArray(list) ? list : []).map((item, index) =>
    normalizePost(item, index, currentUserId)
  );

export const sortPostsByLatest = (list) =>
  [...list].sort((left, right) => {
    if ((right.isTop || 0) !== (left.isTop || 0)) {
      return (right.isTop || 0) - (left.isTop || 0);
    }
    if ((right.isEssence || 0) !== (left.isEssence || 0)) {
      return (right.isEssence || 0) - (left.isEssence || 0);
    }
    if ((right.sortTime || 0) !== (left.sortTime || 0)) {
      return (right.sortTime || 0) - (left.sortTime || 0);
    }
    return `${right.id}`.localeCompare(`${left.id}`);
  });

export const normalizeCategories = (list) =>
  (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.id ?? item.ID ?? index + 1}`,
    name: item.name || item.NAME || "未命名",
  }));

export const normalizeForumStats = (data = {}) => ({
  totalPosts: normalizeNumber(data.totalPosts),
  totalComments: normalizeNumber(data.totalComments),
  categoryCount: normalizeNumber(data.categoryCount),
  featuredPostCount: normalizeNumber(data.featuredPostCount),
  activeUsers: normalizeNumber(data.activeUsers),
  myPostCount: normalizeNumber(data.myPostCount),
  myCommentCount: normalizeNumber(data.myCommentCount),
  myReceivedLikeCount: normalizeNumber(data.myReceivedLikeCount),
});

export const normalizeLeaveRecords = (list) =>
  (Array.isArray(list) ? list : []).map((item, index) => {
    const status = Number(item.status ?? 0);
    return {
      id: `${item.id || index}`,
      status,
      statusText: status === 1 ? "已批准" : status === 2 ? "已驳回" : "待审批",
      reason: item.reason || "未填写原因",
      startText: formatDateTime(item.startTime),
      endText: formatDateTime(item.endTime),
      periodText: (() => {
        const s = formatDateTime(item.startTime);
        const e = formatDateTime(item.endTime);
        if (s === "--" || e === "--") return "时间不详";
        return `${s.slice(5)} 至 ${e.slice(5)}`;
      })(),
    };
  });

export const normalizeMonthlyStats = (list) =>
  (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.date || index}`,
    date: item.date || "--",
    checkIn: item.checkIn || "--:--",
    checkOut: item.checkOut || "--:--",
    status: item.status || "--",
  }));

export const normalizePerformanceLogs = (list) =>
  (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.id || index}`,
    score: Number(item.score || 0),
    reason: item.reason || "无原因",
    createTime: formatDateTime(item.createTime || item.updateTime || ""),
  }));

export const normalizeNoticeList = (data) => {
  const list = Array.isArray(data)
    ? data
    : Array.isArray(data?.rows)
    ? data.rows
    : [];
  return list
    .filter((item) => item && (item.id || item.title || item.content))
    .slice(0, 6)
    .map((item, index) => ({
      id: `${item.id || `notice-${index}`}`,
      title: item.title || "系统公告",
      content: item.content || "暂无公告内容",
      timeText: formatNoticeTime(item.createTime || item.updateTime || ""),
      preview: buildNoticePreview(item.content),
    }));
};

export const buildForumNotificationTitle = (item = {}) => {
  if (item.type === "ban" || item.type === "unban") return "系统通知";
  return `${item.fromUserName || "同学"} ${
    item.type === "reply" ? "回复了你" : "评论了你的帖子"
  }`;
};

export const buildForumNotificationMeta = (item = {}) => {
  if (item.type === "ban" || item.type === "unban") {
    return `论坛权限 · ${formatDateTime(item.createTime || "")}`;
  }
  return `${item.postTitle || "帖子"} · ${formatDateTime(
    item.createTime || ""
  )}`;
};

export const normalizeForumNotification = (item = {}, index = 0) => ({
  id: `${item.id || index}`,
  type: item.type || "comment",
  postId: `${item.postId || ""}`,
  fromUserName: item.fromUserName || "同学",
  contentPreview: item.contentPreview || "",
  postTitle: item.postTitle || "帖子",
  isRead: Number(item.isRead || 0) === 1,
  createTime: item.createTime || "",
  timeText: formatDateTime(item.createTime || ""),
  title: buildForumNotificationTitle(item),
  metaText: buildForumNotificationMeta(item),
  isSystem: item.type === "ban" || item.type === "unban",
});
