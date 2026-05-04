import { createRouter, createWebHistory } from "vue-router";
import { getToken } from "@/utils/auth";
import { ElMessage } from "element-plus";

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/login/index.vue"),
    meta: { title: "登录" },
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("@/views/register/index.vue"),
    meta: { title: "注册" },
  },
  {
    path: "/",
    component: () => import("@/layout/index.vue"),
    redirect: "/home",
    children: [
      {
        path: "home",
        name: "Home",
        component: () => import("@/views/home/index.vue"),
        meta: { title: "首页" },
      },
      {
        path: "notice",
        name: "Notice",
        component: () => import("@/views/notice/index.vue"),
        meta: { title: "社区公告" },
      },
      {
        path: "notice/:id",
        name: "NoticeDetail",
        component: () => import("@/views/notice/detail.vue"),
        meta: { title: "公告详情" },
      },
      {
        path: "convenience",
        name: "Convenience",
        component: () => import("@/views/convenience/index.vue"),
        meta: { title: "便民资讯" },
      },
      {
        path: "convenience/:id",
        name: "ConvenienceDetail",
        component: () => import("@/views/convenience/detail.vue"),
        meta: { title: "资讯详情" },
      },
      {
        path: "activity",
        name: "Activity",
        component: () => import("@/views/activity/index.vue"),
        meta: { title: "社区活动" },
      },
      {
        path: "activity/:id",
        name: "ActivityDetail",
        component: () => import("@/views/activity/detail.vue"),
        meta: { title: "活动详情" },
      },
      {
        path: "help",
        name: "Help",
        component: () => import("@/views/help/index.vue"),
        meta: { title: "邻里求助" },
      },
      {
        path: "help/:id",
        name: "HelpDetail",
        component: () => import("@/views/help/detail.vue"),
        meta: { title: "求助详情" },
      },
      {
        path: "help/publish",
        name: "HelpPublish",
        component: () => import("@/views/help/publish.vue"),
        meta: { title: "发布求助", requiresAuth: true },
      },
      {
        path: "repair",
        name: "Repair",
        component: () => import("@/views/repair/index.vue"),
        meta: { title: "便民报修" },
      },
      {
        path: "repair/:id",
        name: "RepairDetail",
        component: () => import("@/views/repair/detail.vue"),
        meta: { title: "报修详情" },
      },
      {
        path: "complaint",
        name: "Complaint",
        component: () => import("@/views/complaint/index.vue"),
        meta: { title: "投诉建议" },
      },
      {
        path: "complaint/submit",
        name: "ComplaintSubmit",
        component: () => import("@/views/complaint/submit.vue"),
        meta: { title: "提交投诉建议", requiresAuth: true },
      },
      {
        path: "volunteer",
        name: "Volunteer",
        component: () => import("@/views/volunteer/index.vue"),
        meta: { title: "志愿者服务" },
      },
      {
        path: "volunteer/apply",
        name: "VolunteerApply",
        component: () => import("@/views/volunteer/apply.vue"),
        meta: { title: "志愿者申请", requiresAuth: true },
      },
      {
        path: "profile",
        name: "Profile",
        component: () => import("@/views/profile/index.vue"),
        meta: { title: "个人中心", requiresAuth: true },
      },
      {
        path: "admin",
        redirect: "/admin/notice",
        meta: { title: "管理后台", requiresAuth: true, requiresAdmin: true },
        children: [
          {
            path: "notice",
            name: "AdminNotice",
            component: () => import("@/views/admin/notice/index.vue"),
            meta: {
              title: "公告管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "convenience",
            name: "AdminConvenience",
            component: () => import("@/views/admin/convenience/index.vue"),
            meta: {
              title: "资讯管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "activity",
            name: "AdminActivity",
            component: () => import("@/views/admin/activity/index.vue"),
            meta: {
              title: "活动管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "help",
            name: "AdminHelp",
            component: () => import("@/views/admin/help/index.vue"),
            meta: {
              title: "求助管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "repair",
            name: "AdminRepair",
            component: () => import("@/views/admin/repair/index.vue"),
            meta: {
              title: "报修管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "complaint",
            name: "AdminComplaint",
            component: () => import("@/views/admin/complaint/index.vue"),
            meta: {
              title: "投诉管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "volunteer",
            name: "AdminVolunteer",
            component: () => import("@/views/admin/volunteer/index.vue"),
            meta: {
              title: "志愿者管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "building",
            name: "AdminBuilding",
            component: () => import("@/views/admin/building/index.vue"),
            meta: {
              title: "楼栋管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "resident",
            name: "AdminResident",
            component: () => import("@/views/admin/resident/index.vue"),
            meta: {
              title: "住户管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
          {
            path: "user",
            name: "AdminUser",
            component: () => import("@/views/admin/user/index.vue"),
            meta: {
              title: "用户管理",
              requiresAuth: true,
              requiresAdmin: true,
            },
          },
        ],
      },
    ],
  },
  {
    path: "/:pathMatch(.*)*",
    name: "NotFound",
    component: () => import("@/views/error/404.vue"),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  document.title = to.meta.title
    ? `${to.meta.title} - 社区便民服务管理系统`
    : "社区便民服务管理系统";

  const token = getToken();

  if (to.meta.requiresAuth && !token) {
    ElMessage.warning("请先登录");
    next({ path: "/login", query: { redirect: to.fullPath } });
    return;
  }

  if (to.meta.requiresAdmin) {
    const user = JSON.parse(localStorage.getItem("community_user") || "{}");
    if (user.role !== "admin") {
      ElMessage.error("无权限访问");
      next({ path: "/home" });
      return;
    }
  }

  if ((to.path === "/login" || to.path === "/register") && token) {
    next({ path: "/home" });
    return;
  }

  next();
});

export default router;
