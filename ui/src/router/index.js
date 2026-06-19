import { createRouter, createWebHistory } from "vue-router";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/login",
      name: "login",
      component: () => import("../views/login/index.vue"),
    },
    {
      path: "/",
      component: () => import("../views/layout/index.vue"),
      redirect: "/index",
      children: [
        {
          path: "/index",
          name: "index",
          component: () => import("../views/index/index.vue"),
        },
        {
          path: "/dept",
          name: "dept",
          component: () => import("../views/dept/index.vue"),
          meta: { requiresPermission: "dept_manage" },
        },
        {
          path: "/clazz",
          name: "clazz",
          component: () => import("../views/clazz/index.vue"),
          meta: { requiresPermission: "clazz_manage" },
        },
        {
          path: "/emp",
          name: "emp",
          component: () => import("../views/emp/index.vue"),
          meta: { requiresPermission: "emp_manage" },
        },
        {
          path: "/stu",
          name: "stu",
          component: () => import("../views/stu/index.vue"),
          meta: { requiresPermission: "stu_manage" },
        },
        {
          path: "/attendance",
          name: "attendance",
          component: () => import("../views/attendance/index.vue"),
          meta: { requiresPermission: "attendance_manage" },
        },
        {
          path: "/log",
          name: "log",
          component: () => import("../views/log/index.vue"),
          meta: { requiresPermission: "log_view" },
        },
        {
          path: "/report/emp",
          name: "reportEmp",
          component: () => import("../views/report/emp/index.vue"),
          meta: { requiresPermission: "report_view" },
        },
        {
          path: "/report/stu",
          name: "reportStu",
          component: () => import("../views/report/stu/index.vue"),
          meta: { requiresPermission: "report_view" },
        },
        {
          path: "/portrait",
          name: "portrait",
          component: () => import("../views/portrait/index.vue"),
          meta: { requiresPermission: "report_view" },
        },
        {
          path: "/admin/study",
          name: "adminStudy",
          component: () => import("../views/study/AdminStudy.vue"),
          meta: { requiresPermission: "study_manage" },
        },
        {
          path: "/forum",
          name: "forum",
          component: () => import("../views/forum/index.vue"),
          meta: { requiresPermission: "forum_manage" },
        },
        {
          path: "/notice",
          name: "notice",
          component: () => import("../views/notice/index.vue"),
          meta: { requiresPermission: "forum_manage" },
        },
        {
          path: "/monitor",
          name: "monitor",
          component: () => import("../views/monitor/index.vue"),
          meta: { requiresSuperAdmin: true },
        },
        {
          path: "/core-admin",
          name: "coreAdmin",
          component: () => import("../views/coreAdmin/index.vue"),
          meta: { requiresSuperAdmin: true },
        },
      ],
    },
    {
      path: "/student",
      component: () => import("../views/student/StudentLayout.vue"),
      redirect: "/student/home",
      meta: { requiresStudent: true },
      children: [
        {
          path: "home",
          name: "studentHome",
          component: () => import("../views/student/StudentHomePage.vue"),
          meta: { requiresStudent: true },
        },
        {
          path: "study",
          name: "studentStudy",
          component: () => import("../views/student/StudentStudyPage.vue"),
          meta: { requiresStudent: true },
        },
        {
          path: "forum",
          name: "studentForum",
          component: () => import("../views/student/StudentForumPage.vue"),
          meta: { requiresStudent: true },
        },
        {
          path: "leave",
          name: "studentLeave",
          component: () => import("../views/student/StudentLeavePage.vue"),
          meta: { requiresStudent: true },
        },
        {
          path: "profile",
          name: "studentProfile",
          component: () => import("../views/student/StudentProfilePage.vue"),
          meta: { requiresStudent: true },
        },
      ],
    },
    {
      path: "/student/mobile",
      redirect: "/student/home",
    },
    {
      path: "/student/study/play/:videoId",
      name: "studentStudyPlay",
      component: () => import("../views/student/StudentStudyPlay.vue"),
      meta: { requiresStudent: true },
    },
    {
      path: "/student/forum/post/:postId",
      name: "studentForumPost",
      component: () => import("../views/student/StudentForumPost.vue"),
      meta: { requiresStudent: true },
    },
    {
      path: "/student/forum/create",
      name: "studentForumCreate",
      component: () => import("../views/student/StudentForumCreate.vue"),
      meta: { requiresStudent: true },
    },
    {
      path: "/student/forum/mine",
      name: "studentForumMine",
      component: () => import("../views/student/StudentForumMine.vue"),
      meta: { requiresStudent: true },
    },
    {
      path: "/student/ai-chat",
      name: "studentAIChat",
      component: () => import("../views/student/StudentAIChat.vue"),
      meta: { requiresStudent: true },
    },
    {
      path: "/auth-test",
      name: "authTest",
      component: () => import("../views/AuthTest.vue"),
    },
  ],
});

const studentAllowedPaths = new Set([
  "/student",
  "/student/home",
  "/student/study",
  "/student/forum",
  "/student/leave",
  "/student/profile",
  "/student/ai-chat",
  "/student/mobile",
]);

const studentAllowedPrefixes = [
  "/student/study/play/",
  "/student/forum/post/",
  "/student/forum/create",
  "/student/forum/mine",
];

router.beforeEach((to, from, next) => {
  const loginUser = JSON.parse(localStorage.getItem("loginUser") || "{}");
  const token = loginUser.token;
  const role = loginUser.role || "";
  const roleType = loginUser.roleType || "";
  const permissions = loginUser.permissions || [];
  const isStudent = role === "学员";
  const isSuperAdmin = roleType === "超级管理员";

  if (to.path === "/login") {
    next();
    return;
  }

  if (!token) {
    next("/login");
    return;
  }

  if (to.meta?.requiresSuperAdmin && !isSuperAdmin) {
    next(isStudent ? "/student/home" : "/index");
    return;
  }

  if (to.meta?.requiresPermission) {
    if (!permissions.includes(to.meta.requiresPermission)) {
      next(isStudent ? "/student/home" : "/index");
      return;
    }
  }

  if (to.meta?.requiresStudent && !isStudent) {
    next("/index");
    return;
  }

  if (isStudent && to.path.startsWith("/admin")) {
    next("/student/home");
    return;
  }

  if (!isStudent && to.path.startsWith("/student")) {
    next("/index");
    return;
  }

  if (isStudent) {
    const allowed =
      studentAllowedPaths.has(to.path) ||
      studentAllowedPrefixes.some((prefix) => to.path.startsWith(prefix));
    if (!allowed) {
      next("/student/home");
      return;
    }
  }

  next();
});

export default router;
