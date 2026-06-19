<script setup>
import { computed, onMounted, onUnmounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  Bell,
  Calendar,
  ChatDotRound,
  House,
  Plus,
  Promotion,
  Reading,
  RefreshRight,
  Search,
  SwitchButton,
  User,
} from "@element-plus/icons-vue";
import request from "@/utils/request";
import authManager from "@/utils/auth";
import {
  calculateDistanceMeters,
  getAmapCurrentLocation,
  reverseGeocodeByAmap,
} from "@/utils/amap";
import {
  closeLeaveWebSocket,
  initLeaveWebSocket,
} from "@/utils/leaveWebSocket";
import StudentStudyPanel from "./components/StudentStudyPanel.vue";
import AIFab from "./components/AIFab.vue";

const router = useRouter();
const route = useRoute();

const NOTICE_SESSION_KEY = "tails_student_notice_shown";
const FORUM_PREFIX = "/mobile/forum";
const VALID_TABS = ["home", "study", "leave", "forum", "profile"];

const isSuccess = (res) => res && (res.code === 1 || res.code === 200);
const normalizeTab = (value) =>
  VALID_TABS.includes(String(value || "")) ? String(value) : "home";

const parseLoginUser = () => {
  try {
    return JSON.parse(localStorage.getItem("loginUser") || "{}");
  } catch (error) {
    return {};
  }
};

const padNumber = (value) => `${value}`.padStart(2, "0");
const weekDays = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];

const formatMonth = (date = new Date()) =>
  `${date.getFullYear()}-${padNumber(date.getMonth() + 1)}`;

const formatCurrentDate = (date = new Date()) =>
  `${date.getFullYear()}年${padNumber(date.getMonth() + 1)}月${padNumber(
    date.getDate()
  )}日 ${weekDays[date.getDay()]}`;

const formatCurrentTime = (date = new Date()) =>
  `${padNumber(date.getHours())}:${padNumber(date.getMinutes())}`;

const formatDateTime = (value) => {
  const text = `${value || ""}`.trim();
  if (!text) return "--";
  return text
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .slice(0, 16);
};

const extractTimeText = (value) => {
  const text = `${value || ""}`.trim();
  if (!text) return "--:--";
  if (text.includes("T")) return text.split("T")[1].slice(0, 5);
  if (text.length >= 16) return text.slice(11, 16);
  if (text.length >= 5) return text.slice(0, 5);
  return text;
};

const formatNoticeTime = (value) => {
  const text = `${value || ""}`.trim();
  if (!text) return "刚刚发布";
  return text
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .slice(0, 16);
};

const buildNoticePreview = (content) => {
  const text = `${content || ""}`.replace(/\s+/g, " ").trim();
  if (!text) return "点击查看公告详情";
  return text.length > 66 ? `${text.slice(0, 66)}...` : text;
};

const normalizeNoticeList = (data) => {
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

const formatLeavePeriod = (start, end) => {
  const startText = formatDateTime(start);
  const endText = formatDateTime(end);
  if (startText === "--" || endText === "--") return "时间不详";
  return `${startText.slice(5)} 至 ${endText.slice(5)}`;
};

const normalizeLeaveRecords = (list) =>
  (Array.isArray(list) ? list : []).map((item, index) => {
    const status = Number(item.status ?? 0);
    return {
      id: `${item.id || index}`,
      status,
      statusText: status === 1 ? "已批准" : status === 2 ? "已驳回" : "待审批",
      reason: item.reason || "未填写原因",
      periodText: formatLeavePeriod(item.startTime, item.endTime),
      startText: formatDateTime(item.startTime),
      endText: formatDateTime(item.endTime),
    };
  });

const normalizeMonthlyStats = (list) =>
  (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.date || index}`,
    date: item.date || "--",
    checkIn: item.checkIn || "--:--",
    checkOut: item.checkOut || "--:--",
    status: item.status || "--",
  }));

const normalizePerformanceLogs = (list) =>
  (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.id || index}`,
    score: Number(item.score || 0),
    reason: item.reason || "无原因",
    createTime: formatDateTime(item.createTime || item.updateTime || ""),
  }));

const normalizeNumber = (value) => {
  const number = Number(value || 0);
  return Number.isNaN(number) ? 0 : number;
};

const normalizeImageList = (value) =>
  `${value || ""}`
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean);

const buildAvatarText = (name) => {
  const text = `${name || "同学"}`.trim();
  return text ? text.slice(0, 1) : "同";
};

const buildPreview = (value, limit = 84) => {
  const text = `${value || ""}`.replace(/\s+/g, " ").trim();
  if (!text) return "暂无正文内容";
  return text.length > limit ? `${text.slice(0, limit)}...` : text;
};

const extractSortTime = (value) => {
  const text = `${value || ""}`.replace("T", " ").trim();
  if (!text) return 0;
  const timestamp = new Date(text.replace(/-/g, "/")).getTime();
  return Number.isNaN(timestamp) ? 0 : timestamp;
};

const formatForumTime = (value) => {
  const text = `${value || ""}`
    .replace("T", " ")
    .replace(/\.\d+$/, "")
    .trim();
  return text ? text.slice(5, 16) : "刚刚发布";
};

const calculateHotScore = (item) => {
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

const normalizeCategories = (list) =>
  (Array.isArray(list) ? list : []).map((item, index) => ({
    id: `${item.id ?? item.ID ?? index + 1}`,
    name: item.name || item.NAME || "未命名",
  }));

const normalizeForumStats = (data = {}) => ({
  totalPosts: normalizeNumber(data.totalPosts),
  totalComments: normalizeNumber(data.totalComments),
  categoryCount: normalizeNumber(data.categoryCount),
  featuredPostCount: normalizeNumber(data.featuredPostCount),
  activeUsers: normalizeNumber(data.activeUsers),
  myPostCount: normalizeNumber(data.myPostCount),
  myCommentCount: normalizeNumber(data.myCommentCount),
  myReceivedLikeCount: normalizeNumber(data.myReceivedLikeCount),
});

const normalizePost = (item, index, currentUserId) => {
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

const normalizePosts = (list, currentUserId) =>
  (Array.isArray(list) ? list : []).map((item, index) =>
    normalizePost(item, index, currentUserId)
  );

const sortPostsByLatest = (list) =>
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

const composeDateTime = (dateValue, timeValue) => {
  if (!dateValue || !timeValue) return "";
  return `${dateValue} ${timeValue}:00`;
};

const loginUser = ref(parseLoginUser());
const activeTab = ref(normalizeTab(route.query.tab));
const currentDateText = ref("");
const currentTimeText = ref("");
let clockTimer = null;

const workStartTime = ref("09:00");
const workEndTime = ref("18:00");
const checkInTime = ref("--:--");
const checkOutTime = ref("--:--");
const isLate = ref(false);
const isEarlyLeave = ref(false);
const submittingAttendance = ref(false);

const attendanceStats = reactive({
  checkCount: 0,
  absentCount: 0,
  className: "--",
  monthlyStats: [],
});

const attendanceTarget = reactive({
  signMode: "TIME",
  locationAddress: "",
  longitude: null,
  latitude: null,
  allowedRadius: 100,
});

const currentLocation = reactive({
  loading: false,
  longitude: null,
  latitude: null,
  address: "",
  accuracy: null,
  distance: null,
});

const notices = ref([]);
const noticeLoading = ref(false);
const noticeCollapsed = ref(true);
const noticeDetailVisible = ref(false);
const selectedNotice = ref(null);

const leaveForm = reactive({
  startDate: "",
  startTime: "09:00",
  endDate: "",
  endTime: "18:00",
  reason: "",
});
const leaveSubmitting = ref(false);
const leaveRecordsLoading = ref(false);
const leaveRecords = ref([]);

const studentProfile = ref({});
const performanceLogs = ref([]);
const performanceScore = ref(100);

const forumInitialized = ref(false);
const forumLoading = ref(false);
const forumKeyword = ref("");
const selectedCategory = ref("");
const forumCategories = ref([]);
const forumPosts = ref([]);
const forumStats = reactive(normalizeForumStats());
const canPost = ref(true);
const canComment = ref(true);
const postDialogVisible = ref(false);
const postSubmitting = ref(false);
const postForm = reactive({
  title: "",
  content: "",
  categoryId: "",
  images: [],
});

const forumUnreadCount = ref(0);
const notificationDialogVisible = ref(false);
const notificationsLoading = ref(false);
const notifications = ref([]);

const displayName = computed(
  () =>
    studentProfile.value.name ||
    loginUser.value.name ||
    loginUser.value.username ||
    "同学"
);
const avatarText = computed(() => buildAvatarText(displayName.value));
const roleName = computed(
  () =>
    studentProfile.value.roleType ||
    loginUser.value.roleType ||
    loginUser.value.role ||
    "学生"
);
const classNameText = computed(
  () =>
    studentProfile.value.clazzName ||
    loginUser.value.clazzName ||
    attendanceStats.className ||
    "未分班"
);

const attendanceActionType = computed(() => {
  if (checkInTime.value === "--:--") return "IN";
  if (checkOutTime.value === "--:--") return "OUT";
  return "";
});

const attendanceActionText = computed(() => {
  if (submittingAttendance.value) return "处理中";
  if (attendanceActionType.value === "IN") return "签到";
  if (attendanceActionType.value === "OUT") return "签退";
  return "已完成";
});

const attendanceCaption = computed(() => {
  if (checkInTime.value === "--:--") return "上班打卡";
  if (checkOutTime.value === "--:--") return "下班打卡";
  return "查看今日结果";
});

const attendanceHint = computed(() => {
  if (checkInTime.value !== "--:--" && checkOutTime.value !== "--:--") {
    return `今日已签到 ${checkInTime.value}，已签退 ${checkOutTime.value}`;
  }
  if (checkInTime.value !== "--:--") {
    return `今日已签到 ${checkInTime.value}，点击完成签退`;
  }
  if (attendanceTarget.signMode === "LOCATION") {
    if (currentLocation.loading) return "正在获取当前位置";
    if (currentLocation.distance == null) return "请先允许定位后完成打卡";
    return `距打卡点 ${currentLocation.distance} 米`;
  }
  return "点击完成今日签到";
});

const attendanceStatusCards = computed(() => [
  {
    label: "规定签到时间",
    value: workStartTime.value,
    tag: "",
    tagClass: "",
  },
  {
    label: "规定签退时间",
    value: workEndTime.value,
    tag: "",
    tagClass: "",
  },
  {
    label: "签到时间",
    value: checkInTime.value,
    tag: isLate.value ? "迟到" : "",
    tagClass: "late-tag",
  },
  {
    label: "签退时间",
    value: checkOutTime.value,
    tag: isEarlyLeave.value ? "早退" : "",
    tagClass: "early-tag",
  },
  {
    label: "打卡模式",
    value: attendanceTarget.signMode === "LOCATION" ? "位置签到" : "普通签到",
    tag: "",
    tagClass: "",
  },
  {
    label: "当前位置",
    value:
      attendanceTarget.signMode === "LOCATION"
        ? currentLocation.distance == null
          ? "未定位"
          : `${currentLocation.distance} 米`
        : "无需定位",
    tag:
      attendanceTarget.signMode === "LOCATION" &&
      currentLocation.distance != null
        ? currentLocation.distance <= attendanceTarget.allowedRadius
          ? "范围内"
          : "范围外"
        : "",
    tagClass:
      currentLocation.distance != null &&
      currentLocation.distance <= attendanceTarget.allowedRadius
        ? "success-tag"
        : "late-tag",
  },
]);

const summaryCards = computed(() => [
  {
    label: "本月打卡",
    value: attendanceStats.checkCount,
    hint: "已记录天数",
  },
  {
    label: "本月缺勤",
    value: attendanceStats.absentCount,
    hint: "请及时补齐",
  },
  {
    label: "当前班级",
    value: classNameText.value,
    hint: "当前归属",
  },
]);

const latestNotice = computed(() => notices.value[0] || null);
const moreNotices = computed(() => notices.value.slice(1));
const buildForumNotificationTitle = (item = {}) => {
  if (item.type === "ban" || item.type === "unban") return "系统通知";
  return `${item.fromUserName || "同学"} ${
    item.type === "reply" ? "回复了你" : "评论了你的帖子"
  }`;
};

const buildForumNotificationMeta = (item = {}) => {
  if (item.type === "ban" || item.type === "unban") {
    return `论坛权限 · ${formatDateTime(item.createTime || "")}`;
  }
  return `${item.postTitle || "帖子"} · ${formatDateTime(
    item.createTime || ""
  )}`;
};

const normalizeForumNotification = (item = {}, index = 0) => ({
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

const forumPermissionHint = computed(() => {
  if (canPost.value && canComment.value) return "";
  if (!canPost.value && !canComment.value)
    return "当前账号仅可浏览和点赞，暂不能发帖与评论。";
  if (!canPost.value) return "当前账号可评论和点赞，暂不能发帖。";
  return "当前账号可发帖和点赞，暂不能评论。";
});

const profileInfoItems = computed(() => {
  const user = { ...loginUser.value, ...studentProfile.value };
  const items = [
    { label: "账号", value: user.username || "--" },
    { label: "姓名", value: user.name || "--" },
    { label: "角色", value: roleName.value },
    { label: "班级", value: classNameText.value },
  ];
  if (user.phone) items.push({ label: "手机号", value: user.phone });
  return items;
});

const syncRouteTab = () => {
  if (
    route.path === "/student/mobile" &&
    normalizeTab(route.query.tab) === activeTab.value
  ) {
    return;
  }
  router.replace({
    path: "/student/mobile",
    query: { ...route.query, tab: activeTab.value },
  });
};

const updateClock = () => {
  const now = new Date();
  currentDateText.value = formatCurrentDate(now);
  currentTimeText.value = formatCurrentTime(now);
};

const startClock = () => {
  stopClock();
  updateClock();
  clockTimer = setInterval(updateClock, 30000);
};

const stopClock = () => {
  if (clockTimer) {
    clearInterval(clockTimer);
    clockTimer = null;
  }
};

const ensureStudent = () => {
  loginUser.value = parseLoginUser();
  if (!loginUser.value?.token) {
    router.replace("/login");
    return false;
  }
  return true;
};

const resetLeaveForm = () => {
  leaveForm.startDate = "";
  leaveForm.startTime = "09:00";
  leaveForm.endDate = "";
  leaveForm.endTime = "18:00";
  leaveForm.reason = "";
};

const resetPostForm = () => {
  postForm.title = "";
  postForm.content = "";
  postForm.categoryId = "";
  postForm.images = [];
};

const openNoticeDetail = (notice) => {
  if (!notice) return;
  selectedNotice.value = notice;
  noticeDetailVisible.value = true;
};

const maybeShowNoticeDialog = (notice) => {
  if (!notice || sessionStorage.getItem(NOTICE_SESSION_KEY)) return;
  sessionStorage.setItem(NOTICE_SESSION_KEY, "1");
  selectedNotice.value = notice;
  noticeDetailVisible.value = true;
};

const fetchAttendanceConfig = async () => {
  try {
    const res = await request.get("/mobile/attendance/config");
    if (!isSuccess(res)) return;
    workStartTime.value = res.data?.workStartTime || "09:00";
    workEndTime.value = res.data?.workEndTime || "18:00";
    attendanceTarget.signMode = res.data?.signMode || "TIME";
    attendanceTarget.locationAddress = res.data?.locationAddress || "";
    attendanceTarget.longitude = res.data?.longitude ?? null;
    attendanceTarget.latitude = res.data?.latitude ?? null;
    attendanceTarget.allowedRadius = Number(res.data?.allowedRadius || 100);
  } catch (error) {}
};

const refreshAttendanceDistance = () => {
  currentLocation.distance = calculateDistanceMeters(
    currentLocation.latitude,
    currentLocation.longitude,
    attendanceTarget.latitude,
    attendanceTarget.longitude
  );
};

const updateAttendanceLocation = async () => {
  if (attendanceTarget.signMode !== "LOCATION") return;

  currentLocation.loading = true;
  try {
    const location = await getAmapCurrentLocation();
    currentLocation.longitude = Number(location.longitude.toFixed(6));
    currentLocation.latitude = Number(location.latitude.toFixed(6));
    currentLocation.accuracy = location.accuracy;
    currentLocation.address = location.address || "";
    if (!currentLocation.address) {
      currentLocation.address = await reverseGeocodeByAmap(
        currentLocation.longitude,
        currentLocation.latitude
      );
    }
    refreshAttendanceDistance();
  } finally {
    currentLocation.loading = false;
  }
};

const fetchTodayStatus = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(
      `/mobile/attendance/today?studentId=${loginUser.value.id}`
    );
    const data = isSuccess(res) ? res.data || {} : {};
    checkInTime.value = extractTimeText(data.checkInTime);
    checkOutTime.value = extractTimeText(data.checkOutTime);
    isLate.value =
      checkInTime.value !== "--:--" && checkInTime.value > workStartTime.value;
    isEarlyLeave.value =
      checkOutTime.value !== "--:--" && checkOutTime.value < workEndTime.value;
  } catch (error) {
    checkInTime.value = "--:--";
    checkOutTime.value = "--:--";
    isLate.value = false;
    isEarlyLeave.value = false;
  }
};

const fetchAttendanceStats = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get("/mobile/attendance/stats", {
      params: {
        studentId: loginUser.value.id,
        month: formatMonth(),
      },
    });
    if (!isSuccess(res)) return;
    attendanceStats.checkCount = normalizeNumber(res.data?.checkCount);
    attendanceStats.absentCount = normalizeNumber(res.data?.absentCount);
    attendanceStats.className =
      res.data?.className || attendanceStats.className;
    attendanceStats.monthlyStats = normalizeMonthlyStats(
      res.data?.monthlyStats
    );
  } catch (error) {}
};

const handleAttendanceAction = async () => {
  if (
    !loginUser.value?.id ||
    !attendanceActionType.value ||
    submittingAttendance.value
  )
    return;

  submittingAttendance.value = true;
  try {
    if (attendanceTarget.signMode === "LOCATION") {
      await updateAttendanceLocation();
      if (
        currentLocation.distance == null ||
        currentLocation.distance > attendanceTarget.allowedRadius
      ) {
        ElMessage.warning("当前位置不在签到范围内");
        return;
      }
    }

    const res = await request.post("/mobile/attendance/check", {
      studentId: loginUser.value.id,
      studentName: loginUser.value.name,
      type: attendanceActionType.value,
      longitude: currentLocation.longitude,
      latitude: currentLocation.latitude,
      address: currentLocation.address,
    });
    if (!isSuccess(res)) {
      ElMessage.error(res?.msg || "操作失败");
      return;
    }
    ElMessage.success(
      attendanceActionType.value === "IN" ? "签到成功" : "签退成功"
    );
    await Promise.all([fetchTodayStatus(), fetchAttendanceStats()]);
  } catch (error) {
    ElMessage.warning(error?.message || "定位失败，请稍后重试");
  } finally {
    submittingAttendance.value = false;
  }
};

const fetchNotices = async () => {
  noticeLoading.value = true;
  try {
    let res = await request.get("/notices/latest");
    let list = isSuccess(res) ? normalizeNoticeList(res.data) : [];
    if (!list.length) {
      res = await request.get("/notices", { params: { page: 1, pageSize: 6 } });
      list = isSuccess(res) ? normalizeNoticeList(res.data) : [];
    }
    notices.value = list;
    maybeShowNoticeDialog(list[0] || null);
  } catch (error) {
    notices.value = [];
  } finally {
    noticeLoading.value = false;
  }
};

const fetchLeaveRecords = async () => {
  if (!loginUser.value?.id) return;
  leaveRecordsLoading.value = true;
  try {
    const res = await request.get(
      `/mobile/leave/my?studentId=${loginUser.value.id}`
    );
    leaveRecords.value = isSuccess(res) ? normalizeLeaveRecords(res.data) : [];
  } catch (error) {
    leaveRecords.value = [];
  } finally {
    leaveRecordsLoading.value = false;
  }
};

const submitLeave = async () => {
  const startTime = composeDateTime(leaveForm.startDate, leaveForm.startTime);
  const endTime = composeDateTime(leaveForm.endDate, leaveForm.endTime);
  if (!startTime || !endTime || !leaveForm.reason.trim()) {
    ElMessage.warning("请填写完整请假信息");
    return;
  }
  if (leaveSubmitting.value) return;
  leaveSubmitting.value = true;
  try {
    const res = await request.post("/mobile/leave/apply", {
      studentId: loginUser.value.id,
      studentName: loginUser.value.name,
      startTime,
      endTime,
      reason: leaveForm.reason.trim(),
    });
    if (!isSuccess(res)) {
      ElMessage.error(res?.msg || "提交失败");
      return;
    }
    ElMessage.success("请假申请已提交");
    resetLeaveForm();
    fetchLeaveRecords();
  } catch (error) {
  } finally {
    leaveSubmitting.value = false;
  }
};

const fetchStudentProfile = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(`/students/${loginUser.value.id}`);
    if (!isSuccess(res)) return;
    studentProfile.value = res.data || {};
    performanceScore.value = Math.max(
      0,
      100 - normalizeNumber(res.data?.violationScore)
    );
  } catch (error) {}
};

const fetchPerformanceLogs = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(
      `/students/performance/my?studentId=${loginUser.value.id}`
    );
    performanceLogs.value = isSuccess(res)
      ? normalizePerformanceLogs(res.data)
      : [];
  } catch (error) {
    performanceLogs.value = [];
  }
};

const fetchForumPermission = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(
      `/mobile/forum/permission/${loginUser.value.id}`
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

const fetchForumStats = async () => {
  try {
    const res = await request.get(`${FORUM_PREFIX}/stats`, {
      params: loginUser.value?.id ? { studentId: loginUser.value.id } : {},
    });
    const nextStats = isSuccess(res)
      ? normalizeForumStats(res.data)
      : normalizeForumStats();
    Object.assign(forumStats, nextStats);
  } catch (error) {
    Object.assign(forumStats, normalizeForumStats());
  }
};

const fetchForumPosts = async () => {
  forumLoading.value = true;
  try {
    const res = await request.get(`${FORUM_PREFIX}/posts`, {
      params: {
        page: 1,
        pageSize: 100,
        ...(selectedCategory.value
          ? { categoryId: Number(selectedCategory.value) }
          : {}),
        ...(forumKeyword.value.trim()
          ? { keyword: forumKeyword.value.trim() }
          : {}),
        ...(loginUser.value?.id ? { studentId: loginUser.value.id } : {}),
      },
    });
    forumPosts.value = isSuccess(res)
      ? normalizePosts(res.data?.rows || res.data || [], loginUser.value?.id)
      : [];
  } catch (error) {
    forumPosts.value = [];
  } finally {
    forumLoading.value = false;
  }
};

const visibleForumPosts = computed(() => sortPostsByLatest(forumPosts.value));

const initForum = async () => {
  if (forumInitialized.value) return;
  forumInitialized.value = true;
  await Promise.all([
    fetchForumPermission(),
    fetchForumCategories(),
    fetchForumStats(),
    fetchForumUnread(),
  ]);
  await fetchForumPosts();
};

const fetchForumUnread = async () => {
  if (!loginUser.value?.id) return;
  try {
    const res = await request.get(
      `${FORUM_PREFIX}/notifications/unread-count`,
      {
        params: { studentId: loginUser.value.id },
      }
    );
    forumUnreadCount.value = isSuccess(res) ? Number(res.data?.unread || 0) : 0;
  } catch (error) {
    forumUnreadCount.value = 0;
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

const handleForumNotificationEvent = async (data) => {
  forumUnreadCount.value = Number(data?.unread || 0);
  if (!notificationDialogVisible.value) return;
  await fetchNotifications();
};

const handleForumUnreadSync = (data) => {
  forumUnreadCount.value = Number(data?.unread || 0);
};

const handleTapNotification = async (notification) => {
  if (!notification.isRead && loginUser.value?.id) {
    try {
      await request.put(
        `${FORUM_PREFIX}/notifications/${notification.id}/read`,
        null,
        {
          params: { studentId: loginUser.value.id },
        }
      );
    } catch (error) {}
  }
  notificationDialogVisible.value = false;
  if (notification.postId) {
    router.push(`/student/forum/post/${notification.postId}`);
  }
};

const markAllNotificationsRead = async () => {
  if (!loginUser.value?.id) return;
  try {
    await request.put(`${FORUM_PREFIX}/notifications/read-all`, null, {
      params: { studentId: loginUser.value.id },
    });
    notifications.value = notifications.value.map((item) => ({
      ...item,
      isRead: true,
    }));
    forumUnreadCount.value = 0;
    ElMessage.success("已全部标记已读");
  } catch (error) {}
};

const openPostDetail = (post) => {
  if (!post?.id) return;
  router.push(`/student/forum/post/${post.id}`);
};

const openCreatePostPage = () => {
  router.push("/student/forum/create");
};

const openMyForumPage = () => {
  router.push("/student/forum/mine");
};

const submitPost = async () => {
  if (!canPost.value) {
    ElMessage.warning("当前账号暂无发帖权限");
    return;
  }
  if (
    !postForm.title.trim() ||
    !postForm.content.trim() ||
    !postForm.categoryId
  ) {
    ElMessage.warning("请填写完整帖子信息");
    return;
  }
  if (postSubmitting.value) return;
  postSubmitting.value = true;
  try {
    const res = await request.post(`${FORUM_PREFIX}/posts`, {
      title: postForm.title.trim(),
      content: postForm.content.trim(),
      categoryId: Number(postForm.categoryId),
      images: postForm.images.join(","),
      studentId: loginUser.value.id,
      studentName: loginUser.value.name,
    });
    if (!isSuccess(res)) {
      ElMessage.error(res?.msg || "发帖失败");
      return;
    }
    ElMessage.success("帖子发布成功");
    postDialogVisible.value = false;
    resetPostForm();
    await Promise.all([fetchForumPosts(), fetchForumStats()]);
  } catch (error) {
  } finally {
    postSubmitting.value = false;
  }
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
      return;
    }
  } catch (error) {
    post.isLiked = prevLiked;
    post.likeCount = prevCount;
  } finally {
    post.liking = false;
  }
};

const handleRefresh = async () => {
  await Promise.all([
    fetchAttendanceConfig(),
    fetchTodayStatus(),
    fetchAttendanceStats(),
    fetchNotices(),
    fetchStudentProfile(),
    fetchLeaveRecords(),
    fetchPerformanceLogs(),
  ]);
  if (activeTab.value === "forum" || forumInitialized.value) {
    await Promise.all([
      fetchForumPermission(),
      fetchForumStats(),
      fetchForumPosts(),
      fetchForumUnread(),
    ]);
  }
  ElMessage.success("已刷新最新数据");
};

const handleStorageEvent = (event) => {
  if (event.key === "forum_unread_dirty") {
    fetchForumUnread();
  }
};

watch(
  () => route.query.tab,
  async (value) => {
    const nextTab = normalizeTab(value);
    activeTab.value = nextTab;
    if (nextTab === "forum" && loginUser.value?.token && loginUser.value?.id) {
      await initForum();
    }
  },
  { immediate: true }
);

const switchTab = async (tab) => {
  if (tab === activeTab.value) {
    if (tab === "forum") {
      await initForum();
      await fetchForumUnread();
    }
    return;
  }
  activeTab.value = tab;
  syncRouteTab();
  if (tab === "forum") {
    await initForum();
    await fetchForumUnread();
  }
};

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm("确认退出登录吗？", "提示", {
      type: "warning",
      confirmButtonText: "退出",
      cancelButtonText: "取消",
    });
  } catch (error) {
    return;
  }
  await authManager.logout(false);
  if (router.currentRoute.value.path !== "/login") {
    await router.replace("/login");
  }
};

const navItems = [
  { key: "home", label: "首页", icon: House },
  { key: "study", label: "学习", icon: Reading },
  { key: "leave", label: "请假", icon: Calendar },
  { key: "forum", label: "论坛", icon: ChatDotRound },
  { key: "profile", label: "我的", icon: User },
];

const handleAuditResult = (data) => {
  fetchLeaveRecords();
  const statusText = Number(data?.status) === 1 ? "已批准" : "已驳回";
  ElMessage.success(`您的请假申请${statusText}`);
};

onMounted(async () => {
  if (!ensureStudent()) return;
  startClock();
  syncRouteTab();
  await Promise.all([
    fetchAttendanceConfig(),
    fetchTodayStatus(),
    fetchAttendanceStats(),
    fetchNotices(),
    fetchStudentProfile(),
    fetchLeaveRecords(),
    fetchPerformanceLogs(),
  ]);
  initLeaveWebSocket(
    "student",
    loginUser.value.id,
    null,
    handleAuditResult,
    handleForumNotificationEvent,
    handleForumUnreadSync
  );
  if (activeTab.value === "forum") {
    initForum();
  }
  window.addEventListener("storage", handleStorageEvent);
});

onUnmounted(() => {
  stopClock();
  closeLeaveWebSocket();
  window.removeEventListener("storage", handleStorageEvent);
});
</script>

<template>
  <div class="student-mobile-page">
    <div class="phone-shell" :class="{ 'study-shell': activeTab === 'study' }">
      <header
        class="top-bar card"
        :class="{ 'study-top-bar': activeTab === 'study' }"
      >
        <template v-if="activeTab === 'study'">
          <div class="top-bar-side"></div>
          <div class="study-top-title">学习站</div>
          <button class="icon-btn study-icon-btn" @click="handleRefresh">
            <el-icon><RefreshRight /></el-icon>
          </button>
        </template>
        <template v-else>
          <div>
            <div class="app-title">学生端</div>
            <div class="app-subtitle">查看考勤、学习、请假、论坛和个人信息</div>
          </div>
          <button class="icon-btn" @click="handleRefresh">
            <el-icon><RefreshRight /></el-icon>
          </button>
        </template>
      </header>

      <main
        class="page-content"
        :class="{ 'study-page-content': activeTab === 'study' }"
      >
        <section
          v-if="activeTab === 'home'"
          class="page-section home-page-section"
        >
          <div class="hero-card home-hero-card">
            <div class="hero-label">学生端首页</div>
            <h1>你好，{{ displayName }}</h1>
            <p>{{ currentDateText }}</p>
            <div class="hero-time-pill">当前时间 {{ currentTimeText }}</div>
          </div>

          <section class="block-section">
            <div class="section-header">
              <div class="section-title">考勤打卡</div>
              <div class="section-extra">同步小程序签到区</div>
            </div>
            <div class="card attendance-card miniapp-attendance-card">
              <div class="check-main">
                <button
                  class="check-btn check-btn-circle"
                  :class="{
                    disabled: submittingAttendance || !attendanceActionType,
                  }"
                  :disabled="submittingAttendance || !attendanceActionType"
                  @click="handleAttendanceAction"
                >
                  {{ attendanceActionText }}
                </button>
                <div class="check-caption">
                  {{ attendanceCaption }}
                </div>
              </div>
              <div class="attendance-hint centered">{{ attendanceHint }}</div>
              <div class="status-grid">
                <div
                  v-for="item in attendanceStatusCards"
                  :key="item.label"
                  class="status-card-item"
                >
                  <span class="status-label">{{ item.label }}</span>
                  <strong class="status-value">
                    {{ item.value }}
                    <span
                      v-if="item.tag"
                      class="status-tag"
                      :class="item.tagClass"
                      >{{ item.tag }}</span
                    >
                  </strong>
                </div>
              </div>
            </div>
          </section>

          <section class="block-section">
            <div class="section-header">
              <div class="section-title">本月概览</div>
              <div class="section-extra">继续下滑可看签到记录</div>
            </div>
            <div class="summary-grid home-summary-grid">
              <div
                v-for="item in summaryCards"
                :key="item.label"
                class="card summary-card miniapp-summary-card"
              >
                <div class="summary-value">{{ item.value }}</div>
                <div class="summary-label">{{ item.label }}</div>
                <div class="summary-hint">{{ item.hint }}</div>
              </div>
            </div>
          </section>

          <section class="block-section">
            <div class="section-title">系统公告</div>
            <div
              v-if="latestNotice"
              class="card notice-card clickable"
              @click="openNoticeDetail(latestNotice)"
            >
              <div class="notice-header">
                <span class="notice-badge">最新公告</span>
                <span class="notice-time">{{ latestNotice.timeText }}</span>
              </div>
              <h3>{{ latestNotice.title }}</h3>
              <p>{{ latestNotice.preview }}</p>
            </div>
            <div v-else-if="noticeLoading" class="card empty-card">
              正在加载公告...
            </div>
            <div v-else class="card empty-card">暂无系统公告</div>

            <div
              v-if="moreNotices.length"
              class="toggle-row"
              @click="noticeCollapsed = !noticeCollapsed"
            >
              <span>其他公告</span>
              <span>{{ noticeCollapsed ? "展开" : "收起" }}</span>
            </div>
            <div
              v-if="moreNotices.length && !noticeCollapsed"
              class="list-column"
            >
              <div
                v-for="item in moreNotices"
                :key="item.id"
                class="card notice-item clickable"
                @click="openNoticeDetail(item)"
              >
                <div class="notice-item-title">{{ item.title }}</div>
                <div class="notice-item-preview">{{ item.preview }}</div>
                <div class="notice-item-time">{{ item.timeText }}</div>
              </div>
            </div>
          </section>
        </section>

        <section
          v-else-if="activeTab === 'study'"
          class="page-section study-section"
        >
          <StudentStudyPanel />
        </section>

        <section v-else-if="activeTab === 'leave'" class="page-section">
          <div class="hero-card small">
            <div class="hero-badge">请假申请</div>
            <h2>提交请假</h2>
            <p>选择时间并填写原因后即可提交申请。</p>
          </div>

          <section class="block-section">
            <div class="section-title">申请信息</div>
            <div class="card form-card">
              <div class="form-row two">
                <div class="field">
                  <label>开始日期</label>
                  <input v-model="leaveForm.startDate" type="date" />
                </div>
                <div class="field">
                  <label>开始时间</label>
                  <input v-model="leaveForm.startTime" type="time" />
                </div>
              </div>
              <div class="form-row two">
                <div class="field">
                  <label>结束日期</label>
                  <input v-model="leaveForm.endDate" type="date" />
                </div>
                <div class="field">
                  <label>结束时间</label>
                  <input v-model="leaveForm.endTime" type="time" />
                </div>
              </div>
              <div class="field">
                <label>请假原因</label>
                <textarea
                  v-model="leaveForm.reason"
                  rows="4"
                  placeholder="请输入请假原因"
                ></textarea>
              </div>
              <button
                class="primary-btn"
                :disabled="leaveSubmitting"
                @click="submitLeave"
              >
                {{ leaveSubmitting ? "提交中..." : "提交申请" }}
              </button>
            </div>
          </section>

          <section class="block-section">
            <div class="section-title">我的请假记录</div>
            <div v-if="leaveRecordsLoading" class="card empty-card">
              正在加载请假记录...
            </div>
            <div v-else-if="leaveRecords.length" class="list-column">
              <div
                v-for="item in leaveRecords"
                :key="item.id"
                class="card record-card"
              >
                <div class="record-header">
                  <strong>{{ item.periodText }}</strong>
                  <span
                    class="tag"
                    :class="
                      item.status === 1
                        ? 'success'
                        : item.status === 2
                        ? 'danger'
                        : 'warn'
                    "
                  >
                    {{ item.statusText }}
                  </span>
                </div>
                <div class="record-reason">{{ item.reason }}</div>
              </div>
            </div>
            <div v-else class="card empty-card">暂无请假记录</div>
          </section>
        </section>

        <section v-else-if="activeTab === 'forum'" class="page-section">
          <div class="hero-card small">
            <div class="hero-badge">论坛交流</div>
            <h2>学习讨论区</h2>
            <p>浏览帖子、点赞互动、分享经验。</p>
          </div>

          <div v-if="forumPermissionHint" class="card permission-card">
            {{ forumPermissionHint }}
          </div>

          <section class="block-section">
            <div class="section-title">搜索帖子</div>
            <div class="card search-card">
              <el-icon><Search /></el-icon>
              <input
                v-model="forumKeyword"
                type="text"
                placeholder="输入关键词搜索帖子"
                @keyup.enter="fetchForumPosts"
              />
              <button class="text-btn" @click="fetchForumPosts">搜索</button>
            </div>
          </section>

          <section class="block-section">
            <div class="section-title">帖子分类</div>
            <div class="chip-row">
              <button
                class="chip"
                :class="{ active: !selectedCategory }"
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
                class="chip"
                :class="{ active: selectedCategory === item.id }"
                @click="
                  selectedCategory = item.id;
                  fetchForumPosts();
                "
              >
                {{ item.name }}
              </button>
            </div>
          </section>

          <section class="block-section">
            <div class="section-title">帖子列表</div>
            <div v-if="forumLoading" class="card empty-card">
              正在加载帖子...
            </div>
            <div v-else-if="visibleForumPosts.length" class="post-list">
              <div
                v-for="item in visibleForumPosts"
                :key="item.id"
                class="card post-card clickable-card"
                :class="item.imageList.length ? 'has-image' : 'no-image'"
                @click="openPostDetail(item)"
              >
                <div v-if="item.imageList.length" class="post-cover">
                  <el-image
                    :src="item.imageList[0]"
                    fit="cover"
                    class="post-cover-image"
                  />
                  <div
                    v-if="item.imageList.length + (item.imageOverflow || 0) > 1"
                    class="post-image-count"
                  >
                    共
                    {{ item.imageList.length + (item.imageOverflow || 0) }} 张
                  </div>
                  <div v-if="item.featuredLabel" class="post-cover-tag">
                    {{ item.featuredLabel }}
                  </div>
                </div>
                <div class="post-card-body">
                  <div class="post-card-head">
                    <div class="post-title">{{ item.title }}</div>
                    <div
                      v-if="!item.imageList.length && item.featuredLabel"
                      class="tag success small-tag"
                    >
                      {{ item.featuredLabel }}
                    </div>
                  </div>
                  <div
                    v-if="!item.imageList.length"
                    class="post-body post-body-clamp"
                  >
                    {{ item.previewContent }}
                  </div>
                  <div class="post-card-foot">
                    <span class="meta-author">{{ item.studentName }}</span>
                    <span class="meta-dot">·</span>
                    <span class="meta-cat">{{ item.categoryName }}</span>
                    <span class="meta-spacer"></span>
                    <span class="meta-stat">评 {{ item.commentCount }}</span>
                    <span class="meta-stat">赞 {{ item.likeCount }}</span>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="card empty-card">
              暂无帖子，快来发布第一条内容。
            </div>
          </section>
        </section>

        <section v-else class="page-section">
          <div class="hero-card small">
            <div class="hero-badge">个人中心</div>
            <h2>{{ displayName }}</h2>
            <p>{{ roleName }} · {{ classNameText }}</p>
          </div>

          <section class="block-section">
            <div class="section-title">账号信息</div>
            <div class="card profile-card">
              <div class="profile-top">
                <div class="avatar">{{ avatarText }}</div>
                <div>
                  <div class="profile-name">{{ displayName }}</div>
                  <div class="profile-subtitle">
                    {{ roleName }} / {{ classNameText }}
                  </div>
                </div>
              </div>
              <div class="info-list">
                <div
                  v-for="item in profileInfoItems"
                  :key="item.label"
                  class="info-row"
                >
                  <span>{{ item.label }}</span>
                  <strong>{{ item.value }}</strong>
                </div>
              </div>
            </div>
          </section>

          <section class="block-section">
            <div class="section-title">月度签到与请假缩略</div>
            <div class="card profile-stats-card">
              <div class="stat-row summary-row">
                <div class="stat-item">
                  <div class="stat-value">{{ attendanceStats.checkCount }}</div>
                  <div class="stat-label">本月打卡</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value danger">
                    {{ attendanceStats.absentCount }}
                  </div>
                  <div class="stat-label">本月缺勤</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ leaveRecords.length }}</div>
                  <div class="stat-label">请假次数</div>
                </div>
              </div>
              <div class="summary-hint">
                可在下方继续查看月度签到明细、请假记录和绩效记录。
              </div>
            </div>
          </section>

          <section class="block-section">
            <div class="section-title">绩效概览</div>
            <div class="summary-grid">
              <div class="card summary-card miniapp-summary-card">
                <div class="summary-value">{{ performanceScore }}</div>
                <div class="summary-label">当前绩效分</div>
                <div class="summary-hint">基于当前学生档案</div>
              </div>
            </div>
          </section>

          <section
            v-if="attendanceStats.monthlyStats.length"
            class="block-section"
          >
            <div class="section-title">月度签到明细</div>
            <div class="list-column">
              <div
                v-for="item in attendanceStats.monthlyStats"
                :key="item.id"
                class="card record-card"
              >
                <div class="record-header">
                  <strong>{{ item.date }}</strong>
                  <span>{{ item.status }}</span>
                </div>
                <div class="record-reason">
                  签到 {{ item.checkIn }} · 签退 {{ item.checkOut }}
                </div>
              </div>
            </div>
          </section>

          <section v-if="performanceLogs.length" class="block-section">
            <div class="section-title">绩效记录</div>
            <div class="list-column">
              <div
                v-for="item in performanceLogs"
                :key="item.id"
                class="card record-card"
              >
                <div class="record-header">
                  <strong>{{ item.createTime }}</strong>
                  <span class="tag danger">扣分 {{ item.score }}</span>
                </div>
                <div class="record-reason">{{ item.reason }}</div>
              </div>
            </div>
          </section>

          <button class="danger-btn" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            退出登录
          </button>
        </section>
      </main>

      <nav class="bottom-nav card">
        <button
          v-for="item in navItems"
          :key="item.key"
          class="nav-item"
          :class="{ active: activeTab === item.key }"
          @click="switchTab(item.key)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </button>
      </nav>
    </div>

    <el-dialog v-model="noticeDetailVisible" title="系统公告" width="92%">
      <template v-if="selectedNotice">
        <h3>{{ selectedNotice.title }}</h3>
        <div class="dialog-time">{{ selectedNotice.timeText }}</div>
        <div class="dialog-content">{{ selectedNotice.content }}</div>
      </template>
    </el-dialog>

    <el-dialog v-model="notificationDialogVisible" title="论坛消息" width="92%">
      <div class="notification-header">
        <span>{{ notifications.length }} 条通知</span>
        <el-button
          v-if="forumUnreadCount > 0"
          size="small"
          link
          type="primary"
          @click="markAllNotificationsRead"
        >
          全部已读
        </el-button>
      </div>
      <div v-if="notificationsLoading" class="card empty-card">加载中...</div>
      <div v-else-if="notifications.length" class="notification-list">
        <div
          v-for="item in notifications"
          :key="item.id"
          class="notification-item"
          :class="{ unread: !item.isRead }"
          @click="handleTapNotification(item)"
        >
          <div class="notification-title-row">
            <div
              class="notification-badge"
              :class="
                item.isSystem
                  ? 'system'
                  : item.type === 'reply'
                  ? 'reply'
                  : 'comment'
              "
            >
              {{
                item.isSystem ? "系统" : item.type === "reply" ? "回复" : "评论"
              }}
            </div>
            <div class="notification-title">
              {{ item.title }}
              <span v-if="!item.isRead" class="msg-dot"></span>
            </div>
          </div>
          <div class="notification-meta">{{ item.metaText }}</div>
          <div v-if="item.contentPreview" class="notification-preview">
            {{ item.contentPreview }}
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无通知" />
    </el-dialog>

    <el-dialog v-model="postDialogVisible" title="发布帖子" width="92%">
      <div class="dialog-form">
        <div class="field">
          <label>标题</label>
          <input
            v-model="postForm.title"
            type="text"
            placeholder="请输入帖子标题"
          />
        </div>
        <div class="field">
          <label>分类</label>
          <select v-model="postForm.categoryId">
            <option value="">请选择分类</option>
            <option
              v-for="item in forumCategories"
              :key="item.id"
              :value="item.id"
            >
              {{ item.name }}
            </option>
          </select>
        </div>
        <div class="field">
          <label>内容</label>
          <textarea
            v-model="postForm.content"
            rows="6"
            placeholder="分享你的经验、问题或学习感受"
          ></textarea>
        </div>
      </div>
      <template #footer>
        <button
          class="primary-btn"
          :disabled="postSubmitting"
          @click="submitPost"
        >
          {{ postSubmitting ? "发布中..." : "发布帖子" }}
        </button>
      </template>
    </el-dialog>

    <div v-if="activeTab === 'forum'" class="forum-fab-stack global-forum-fabs">
      <button
        class="forum-mini-fab forum-msg-fab"
        :class="{ 'has-dot': forumUnreadCount > 0 }"
        @click="openNotifications"
      >
        <span class="forum-mini-fab-icon">消息</span>
        <span class="forum-mini-fab-text">{{
          forumUnreadCount > 99 ? "99+" : forumUnreadCount || "通知"
        }}</span>
      </button>
      <button class="forum-mini-fab forum-my-fab" @click="openMyForumPage">
        <span class="forum-mini-fab-icon">我的</span>
        <span class="forum-mini-fab-text">帖子</span>
      </button>
      <button
        class="forum-mini-fab forum-post-fab"
        :disabled="!canPost"
        @click="openCreatePostPage"
      >
        <span class="forum-mini-fab-icon">发帖</span>
        <span class="forum-mini-fab-text">{{ canPost ? "发布" : "禁用" }}</span>
      </button>
    </div>

    <AIFab />
  </div>
</template>

<style scoped>
.student-mobile-page {
  min-height: 100vh;
  padding: 24px 0;
  background: linear-gradient(180deg, #edf3ff 0%, #f8fbff 100%);
}

.phone-shell {
  width: min(100%, 690px);
  margin: 0 auto;
  padding: 0 16px 24px;
}

.study-shell {
  width: min(100%, 690px);
  padding-top: 4px;
}

.card,
.hero-card,
.notice-card,
.post-card,
.record-card,
.profile-card,
.comment-card {
  background: #fff;
  border-radius: 24px;
  box-shadow: 0 16px 40px rgba(47, 124, 246, 0.08);
}

.top-bar,
.bottom-nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
}

.study-top-bar {
  justify-content: space-between;
  padding: 8px 4px 16px;
  background: transparent;
  box-shadow: none;
}

.top-bar-side {
  width: 44px;
  height: 44px;
}

.study-top-title {
  font-size: 22px;
  font-weight: 700;
  color: #20345c;
  letter-spacing: 1px;
}

.app-title {
  font-size: 28px;
  font-weight: 700;
  color: #1d3563;
}

.app-subtitle {
  margin-top: 6px;
  color: #6c7da0;
  font-size: 15px;
}

.icon-btn,
.nav-item,
.text-btn,
.primary-btn,
.danger-btn,
.check-btn,
.chip {
  border: none;
  cursor: pointer;
}

.icon-btn {
  width: 64px;
  height: 64px;
  border-radius: 20px;
  color: #fff;
  font-size: 20px;
  background: linear-gradient(135deg, #4b75ff, #6f57ff);
}

.study-icon-btn {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  font-size: 16px;
  background: linear-gradient(135deg, #5f6bff, #6f57ff);
}

.page-content {
  margin: 18px 0 20px;
}

.study-page-content {
  margin-top: 8px;
}

.page-section,
.block-section,
.list-column {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.study-section {
  gap: 0;
}

.home-page-section {
  gap: 24px;
}

.hero-card {
  padding: 28px;
  color: #fff;
  background: linear-gradient(135deg, #5a7cff, #7b56ff);
}

.home-hero-card {
  padding: 36px 32px;
  background: linear-gradient(135deg, #2f7cf6 0%, #5da5ff 100%);
}

.hero-card.small {
  padding: 24px;
}

.hero-label {
  font-size: 13px;
  opacity: 0.85;
}

.hero-card h1,
.hero-card h2 {
  margin: 14px 0 10px;
  font-size: 28px;
}

.hero-card p {
  margin: 6px 0;
  opacity: 0.94;
}

.hero-time-pill {
  display: inline-flex;
  align-items: center;
  margin-top: 16px;
  padding: 10px 18px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.18);
  font-size: 14px;
  font-weight: 600;
}

.hero-badge,
.notice-badge,
.tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.hero-badge {
  background: rgba(255, 255, 255, 0.2);
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  color: #20345c;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.section-extra {
  color: #8a95ab;
  font-size: 13px;
}

.section-title.with-action,
.record-header,
.notice-header,
.post-top,
.post-actions,
.toggle-row,
.info-row,
.post-footer,
.profile-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.small-title {
  font-size: 18px;
}

.attendance-card,
.form-card,
.search-card,
.permission-card,
.post-card,
.profile-card,
.record-card,
.comment-card,
.empty-card,
.notice-card,
.notice-item {
  padding: 20px;
}

.miniapp-attendance-card {
  padding: 32px 28px;
  background: linear-gradient(180deg, #ffffff 0%, #fdfefe 100%);
}

.check-btn,
.primary-btn,
.danger-btn {
  width: 100%;
  min-height: 48px;
  border-radius: 16px;
  font-size: 16px;
  font-weight: 700;
}

.check-btn {
  color: #fff;
  background: linear-gradient(135deg, #409eff 0%, #2f7cf6 100%);
}

.primary-btn {
  color: #fff;
  background: linear-gradient(135deg, #4c79ff, #5a8bff);
}

.check-btn-circle {
  width: 220px;
  height: 220px;
  min-height: 220px;
  margin: 0 auto;
  border-radius: 999px;
  font-size: 42px;
  text-align: center;
  box-shadow: 0 20px 40px rgba(47, 124, 246, 0.22);
}

.check-btn.disabled {
  opacity: 0.72;
  box-shadow: none;
}

.check-main {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.check-caption {
  margin-top: 20px;
  color: #2f7cf6;
  font-size: 15px;
  font-weight: 600;
}

.danger-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  background: linear-gradient(135deg, #ff6c7d, #ff4f67);
}

.attendance-hint,
.notice-item-preview,
.record-reason,
.dialog-time,
.post-meta,
.summary-hint {
  color: #6d7c9b;
}

.attendance-hint.centered {
  margin-top: 24px;
  text-align: center;
  line-height: 1.6;
}

.attendance-grid,
.summary-grid {
  display: grid;
  gap: 12px;
  margin-top: 16px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.status-grid {
  display: grid;
  gap: 16px;
  margin-top: 28px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.mini-stat,
.summary-card {
  padding: 16px;
  border-radius: 18px;
  background: #f5f8ff;
}

.status-card-item {
  padding: 24px 18px;
  border-radius: 20px;
  background: #f7fbff;
}

.mini-stat span,
.summary-label {
  display: block;
  color: #7080a1;
  font-size: 13px;
}

.status-label {
  display: block;
  color: #909399;
  font-size: 13px;
}

.mini-stat strong,
.summary-value,
.profile-name,
.post-title,
.notice-item-title,
.detail-post-title {
  color: #1d3563;
  font-weight: 700;
}

.summary-value {
  font-size: 28px;
}

.status-value {
  margin-top: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  color: #303133;
  font-size: 28px;
  font-weight: 600;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
}

.late-tag {
  color: #f56c6c;
  background: #fdf1f1;
}

.early-tag {
  color: #e6a23c;
  background: #fdf6ec;
}

.home-summary-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.miniapp-summary-card {
  padding: 22px 18px;
  text-align: center;
}

.miniapp-summary-card .summary-value {
  color: #2f7cf6;
  font-size: 30px;
  line-height: 1.4;
  word-break: break-all;
}

.miniapp-summary-card .summary-label {
  margin-top: 10px;
  color: #303133;
  font-size: 15px;
  font-weight: 600;
}

.miniapp-summary-card .summary-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.profile-stats-card {
  padding: 20px;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.summary-row {
  margin-top: 0;
}

.stat-item {
  padding: 18px 14px;
  border-radius: 18px;
  background: #f7fbff;
  text-align: center;
}

.stat-value {
  color: #303133;
  font-size: 30px;
  font-weight: 700;
}

.stat-value.danger {
  color: #f56c6c;
}

.stat-label {
  margin-top: 8px;
  color: #909399;
  font-size: 13px;
}

.notice-badge,
.tag.success {
  color: #2c6a2b;
  background: #e7f8ea;
}

.tag.warn {
  color: #9a6300;
  background: #fff4d5;
}

.tag.danger {
  color: #b92b39;
  background: #ffe5e8;
}

.toggle-row,
.clickable,
.nav-item,
.chip,
.text-btn {
  cursor: pointer;
}

.search-card {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-card input,
.field input,
.field select,
.field textarea {
  width: 100%;
  border: 1px solid #d9e3f4;
  border-radius: 14px;
  padding: 12px 14px;
  font: inherit;
  color: #20345c;
  background: #fff;
  box-sizing: border-box;
}

.search-card input {
  border: none;
  padding: 0;
  background: transparent;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field label {
  color: #44577f;
  font-weight: 600;
}

.form-row.two {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.chip-row {
  display: flex;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.chip {
  flex-shrink: 0;
  padding: 10px 16px;
  border-radius: 999px;
  color: #5f6f92;
  background: #edf3ff;
}

.chip.active,
.nav-item.active {
  color: #fff;
  background: linear-gradient(135deg, #4c79ff, #6f57ff);
}

.post-body,
.dialog-content {
  color: #31456f;
  white-space: pre-wrap;
  line-height: 1.7;
}

.post-image-row {
  display: flex;
  gap: 8px;
  margin-top: 14px;
}

.post-image-item {
  position: relative;
  flex: 1;
  min-width: 0;
}

.post-image-thumb {
  width: 100%;
  height: 96px;
  border-radius: 14px;
  overflow: hidden;
}

.post-image-more {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 14px;
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  background: rgba(17, 31, 68, 0.46);
}

.clickable-card {
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.clickable-card:active {
  transform: scale(0.99);
}

/* Default (mobile) post list: single column stack */
.post-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.post-list .post-card {
  padding: 16px;
}

.post-list .post-cover {
  position: relative;
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 14px;
  overflow: hidden;
  margin-bottom: 12px;
  background: #eef3ff;
}

.post-list .post-cover .post-cover-image,
.post-list .post-cover :deep(.el-image),
.post-list .post-cover :deep(.el-image__inner) {
  width: 100%;
  height: 100%;
  display: block;
}

.post-list .post-image-count {
  position: absolute;
  right: 10px;
  bottom: 10px;
  padding: 3px 8px;
  border-radius: 999px;
  background: rgba(17, 31, 68, 0.6);
  color: #fff;
  font-size: 12px;
}

.post-list .post-cover-tag {
  position: absolute;
  left: 10px;
  top: 10px;
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  color: #2f7cf6;
  font-size: 12px;
  font-weight: 600;
}

.post-list .post-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.post-list .post-card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 8px;
}

.post-list .post-title {
  font-size: 16px;
  font-weight: 700;
  color: #1d3563;
  line-height: 1.45;
}

.post-list .post-body-clamp {
  margin: 0;
  color: #6c7da0;
  font-size: 14px;
  line-height: 1.55;
}

.post-list .post-card-foot {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  color: #909399;
  font-size: 12px;
}

.post-list .meta-spacer {
  flex: 1;
}

.post-list .meta-cat {
  color: #2f7cf6;
}

.post-list .small-tag {
  flex: 0 0 auto;
  padding: 2px 8px;
  font-size: 11px;
}

.post-actions {
  margin-top: 12px;
}

.post-enter-hint {
  color: #6d7c9b;
  font-size: 13px;
}

.forum-fab-group {
  position: fixed;
  right: max(16px, calc((100vw - min(100%, 690px)) / 2 + 16px));
  bottom: 94px;
  z-index: 30;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.forum-fab {
  min-width: 72px;
  min-height: 44px;
  padding: 0 18px;
  border: none;
  border-radius: 999px;
  color: #fff;
  font-weight: 700;
  box-shadow: 0 14px 30px rgba(47, 124, 246, 0.24);
}

.forum-fab.primary {
  background: linear-gradient(135deg, #4c79ff, #6f57ff);
}

.forum-fab.secondary {
  background: linear-gradient(135deg, #1f8f6a, #33b27f);
}

.forum-fab.tertiary {
  position: relative;
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
}

.forum-fab.tertiary.has-dot::after {
  content: "";
  position: absolute;
  top: 6px;
  right: 8px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #f56c6c;
  box-shadow: 0 0 0 2px #fff;
}

.forum-action-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 22px 24px;
  background: linear-gradient(
    135deg,
    rgba(47, 124, 246, 0.08),
    rgba(111, 87, 255, 0.12)
  );
  border: 1px solid rgba(94, 114, 228, 0.12);
}

.forum-action-copy {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.forum-action-title {
  font-size: 18px;
  font-weight: 700;
  color: #20345c;
}

.forum-action-desc {
  color: #6c7da0;
  font-size: 13px;
  line-height: 1.6;
}

.forum-action-buttons {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.forum-action-btn {
  position: relative;
  min-width: 124px;
  padding: 16px 18px;
  border-radius: 20px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 6px;
  border: none;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, opacity 0.2s ease;
  box-shadow: 0 12px 24px rgba(47, 124, 246, 0.12);
}

.forum-action-btn:hover {
  transform: translateY(-1px);
}

.forum-action-btn:disabled {
  cursor: not-allowed;
  opacity: 0.72;
}

.forum-action-btn.primary {
  color: #fff;
  background: linear-gradient(135deg, #2f7cf6 0%, #6f57ff 100%);
}

.forum-action-btn.light {
  color: #24406f;
  background: #fff;
}

.forum-action-btn.ghost {
  color: #24406f;
  background: rgba(255, 255, 255, 0.9);
}

.forum-action-btn.has-dot::after {
  content: "";
  position: absolute;
  top: 12px;
  right: 12px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #ff5b79;
  box-shadow: 0 0 0 4px rgba(255, 91, 121, 0.16);
}

.forum-action-label {
  font-size: 16px;
  font-weight: 700;
}

.forum-action-value {
  font-size: 12px;
  opacity: 0.82;
}

.forum-fab-stack {
  position: fixed;
  right: 24px;
  bottom: 172px;
  z-index: 998;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.forum-mini-fab {
  position: relative;
  width: 56px;
  height: 56px;
  border: none;
  border-radius: 50%;
  color: #fff;
  box-shadow: 0 8px 20px rgba(47, 124, 246, 0.22);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease, opacity 0.15s ease;
}

.forum-mini-fab:hover {
  transform: scale(1.05);
}

.forum-mini-fab:active {
  transform: scale(0.95);
}

.forum-mini-fab:disabled {
  cursor: not-allowed;
  opacity: 0.68;
}

.forum-msg-fab {
  background: linear-gradient(135deg, #f5a524, #f59e0b);
}

.forum-my-fab {
  background: linear-gradient(135deg, #34c759, #16a34a);
}

.forum-post-fab {
  background: linear-gradient(135deg, #2f7cf6, #5b8ff9);
}

.forum-mini-fab-icon {
  font-size: 12px;
  font-weight: 700;
  line-height: 1.1;
}

.forum-mini-fab-text {
  margin-top: 1px;
  font-size: 10px;
  line-height: 1.1;
}

.forum-msg-fab.has-dot::after {
  content: "";
  position: absolute;
  top: 10px;
  right: 10px;
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #f56c6c;
  box-shadow: 0 0 0 2px #fff;
}

.global-forum-fabs {
  pointer-events: auto;
}
.notification-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  color: #6d7c9b;
  font-size: 14px;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.notification-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notification-badge {
  flex-shrink: 0;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.notification-badge.system {
  color: #5b48d6;
  background: rgba(111, 87, 255, 0.12);
}

.notification-badge.reply {
  color: #1f6fe5;
  background: rgba(47, 124, 246, 0.12);
}

.notification-badge.comment {
  color: #0f9b8e;
  background: rgba(15, 155, 142, 0.12);
}

.notification-item {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 18px 20px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 12px 28px rgba(47, 124, 246, 0.08);
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.notification-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 16px 32px rgba(47, 124, 246, 0.12);
}

.notification-item.unread {
  background: linear-gradient(
    135deg,
    rgba(47, 124, 246, 0.08),
    rgba(111, 87, 255, 0.1)
  );
}

.notification-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 700;
  color: #1f365f;
}

.notification-meta {
  color: #7b8aa6;
  font-size: 12px;
}

.notification-preview {
  color: #48607f;
  line-height: 1.7;
}

.msg-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  margin-left: 6px;
  border-radius: 50%;
  background: #f56c6c;
  vertical-align: middle;
}

.text-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 0;
  color: #4b75ff;
  font-weight: 600;
  background: transparent;
}

.avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(135deg, #4c79ff, #6f57ff);
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 18px;
}

.bottom-nav {
  position: sticky;
  bottom: 12px;
  gap: 8px;
  padding: 12px;
}

.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 12px 8px;
  border-radius: 18px;
  color: #64759a;
  background: transparent;
}

.dialog-form,
.comment-panel {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

@media (max-width: 640px) {
  .phone-shell {
    padding: 0 10px 20px;
  }

  .study-shell {
    padding: 2px 12px 20px;
  }

  .top-bar,
  .bottom-nav {
    border-radius: 20px;
  }

  .study-top-bar {
    padding: 8px 0 14px;
    border-radius: 0;
  }

  .attendance-grid,
  .status-grid,
  .summary-grid,
  .form-row.two,
  .stat-row {
    grid-template-columns: 1fr;
  }

  .check-btn-circle {
    width: 184px;
    height: 184px;
    min-height: 184px;
    font-size: 34px;
  }

  .section-title {
    font-size: 20px;
  }

  .hero-card h1,
  .hero-card h2 {
    font-size: 24px;
  }
}

/* ============ Web-style overrides (>= 980px) ============ */
@media (min-width: 980px) {
  .student-mobile-page {
    padding: 0;
    background: linear-gradient(
      180deg,
      #eef4ff 0%,
      #f8fbff 320px,
      #f5f7fa 600px
    );
  }

  .phone-shell {
    width: min(100%, 1280px);
    padding: 0 32px 40px;
    margin: 0 auto;
    display: flex;
    flex-direction: column;
  }

  .study-shell {
    width: min(100%, 1280px);
    padding: 0 32px 40px;
  }

  /* --- Top header bar --- */
  .top-bar {
    order: 0;
    position: sticky;
    top: 0;
    z-index: 20;
    margin: 0;
    padding: 18px 28px;
    background: rgba(255, 255, 255, 0.92);
    backdrop-filter: saturate(160%) blur(12px);
    box-shadow: 0 2px 12px rgba(36, 64, 120, 0.06);
  }

  .study-top-bar {
    margin: 0;
    padding: 24px 0 12px;
    background: transparent;
    backdrop-filter: none;
    box-shadow: none;
  }

  .app-title {
    font-size: 24px;
  }

  .app-subtitle {
    font-size: 14px;
    margin-top: 4px;
  }

  .icon-btn {
    width: 48px;
    height: 48px;
    border-radius: 14px;
    font-size: 18px;
  }

  /* --- Top horizontal nav (was bottom-nav) --- */
  .bottom-nav {
    order: 1;
    position: sticky;
    top: 88px;
    bottom: auto;
    margin: 18px 0 24px;
    padding: 10px 14px;
    gap: 6px;
    border-radius: 16px;
    background: #fff;
    box-shadow: 0 6px 18px rgba(36, 64, 120, 0.06);
    z-index: 19;
  }

  .nav-item {
    flex: 1;
    flex-direction: row;
    justify-content: center;
    gap: 8px;
    padding: 12px 16px;
    border-radius: 12px;
    font-size: 15px;
    font-weight: 600;
    color: #6c7da0;
  }

  .nav-item .el-icon {
    font-size: 18px;
  }

  .nav-item.active {
    color: #fff;
    background: linear-gradient(135deg, #2f7cf6, #5b8ff9);
    box-shadow: 0 8px 16px rgba(47, 124, 246, 0.28);
  }

  .nav-item:hover:not(.active) {
    background: #f0f5ff;
    color: #2f7cf6;
  }

  /* --- Main content area --- */
  .page-content {
    order: 2;
    margin: 0;
  }

  .study-page-content {
    margin-top: 16px;
  }

  .home-page-section {
    gap: 28px;
  }

  .home-summary-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .summary-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .stat-row {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  /* Hero card scales up on web */
  .home-hero-card {
    padding: 44px 48px;
  }

  .hero-card h1,
  .hero-card h2 {
    font-size: 32px;
  }

  /* Cards typography */
  .card,
  .hero-card,
  .notice-card,
  .post-card,
  .record-card,
  .profile-card,
  .comment-card {
    border-radius: 16px;
    box-shadow: 0 6px 18px rgba(36, 64, 120, 0.06);
  }

  .attendance-card,
  .form-card,
  .search-card,
  .permission-card,
  .post-card,
  .profile-card,
  .record-card,
  .comment-card,
  .empty-card,
  .notice-card,
  .notice-item {
    padding: 24px;
  }

  .miniapp-attendance-card {
    padding: 36px 32px;
  }

  .check-btn-circle {
    width: 200px;
    height: 200px;
    min-height: 200px;
    font-size: 36px;
  }

  /* All page sections fill shell width to align with header & nav */
  .page-section {
    width: 100%;
  }

  /* Forum post list: grid like study videos */
  .post-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
    grid-auto-rows: 110px;
    gap: 16px;
    align-items: stretch;
  }

  .post-list .post-card {
    padding: 0;
    overflow: hidden;
    display: flex;
    flex-direction: column;
  }

  .post-list .post-card.has-image {
    grid-row: span 4;
  }

  .post-list .post-card.no-image {
    grid-row: span 2;
  }

  .post-list .post-cover {
    margin-bottom: 0;
    border-radius: 0;
    aspect-ratio: 1 / 1;
    flex: 0 0 auto;
  }

  .post-list .post-card-body {
    flex: 1 1 auto;
    padding: 14px 16px;
    min-height: 0;
  }

  .post-list .post-card.no-image .post-card-body {
    padding: 18px 20px;
    gap: 10px;
  }

  .post-list .post-title {
    font-size: 15px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .post-list .post-card.has-image .post-title {
    -webkit-line-clamp: 1;
  }

  .post-list .post-body-clamp {
    font-size: 13px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .post-list .post-card-foot {
    margin-top: auto;
  }

  .post-list .meta-stat {
    color: #6c7da0;
  }

  /* Section titles a touch smaller on web */
  .section-title {
    font-size: 20px;
  }

  /* Dialog widths */
  :deep(.el-dialog) {
    max-width: 720px;
  }
}

@media (min-width: 1280px) {
  .phone-shell,
  .study-shell {
    padding: 0 48px 48px;
  }
}
</style>
