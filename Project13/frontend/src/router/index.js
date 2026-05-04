import { createRouter, createWebHistory } from "vue-router";
import { ElMessage } from "element-plus";

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/Login.vue"),
    meta: { title: "登录", requiresAuth: false },
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("@/views/Register.vue"),
    meta: { title: "注册", requiresAuth: false },
  },
  {
    path: "/",
    component: () => import("@/views/Layout.vue"),
    redirect: "/attraction",
    children: [
      {
        path: "attraction",
        name: "AttractionList",
        component: () => import("@/views/attraction/List.vue"),
        meta: { title: "景点列表" },
      },
      {
        path: "attraction/:id",
        name: "AttractionDetail",
        component: () => import("@/views/attraction/Detail.vue"),
        meta: { title: "景点详情" },
      },
      {
        path: "order",
        name: "OrderList",
        component: () => import("@/views/order/List.vue"),
        meta: { title: "我的订单", requiresAuth: true },
      },
      {
        path: "order/:id",
        name: "OrderDetail",
        component: () => import("@/views/order/Detail.vue"),
        meta: { title: "订单详情", requiresAuth: true },
      },
      {
        path: "admin",
        name: "AdminLayout",
        component: () => import("@/views/admin/Layout.vue"),
        redirect: "/admin/dashboard",
        meta: { requiresAuth: true, requiresAdmin: true },
        children: [
          {
            path: "dashboard",
            name: "Dashboard",
            component: () => import("@/views/admin/Dashboard.vue"),
            meta: { title: "数据统计" },
          },
          {
            path: "attraction",
            name: "AdminAttraction",
            component: () => import("@/views/admin/Attraction.vue"),
            meta: { title: "景点管理" },
          },
          {
            path: "ticket",
            name: "AdminTicket",
            component: () => import("@/views/admin/Ticket.vue"),
            meta: { title: "门票管理" },
          },
          {
            path: "order",
            name: "AdminOrder",
            component: () => import("@/views/admin/Order.vue"),
            meta: { title: "订单管理" },
          },
          {
            path: "limit",
            name: "AdminLimit",
            component: () => import("@/views/admin/Limit.vue"),
            meta: { title: "限流设置" },
          },
          {
            path: "user",
            name: "AdminUser",
            component: () => import("@/views/admin/User.vue"),
            meta: { title: "用户管理" },
          },
        ],
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  document.title = to.meta.title
    ? `${to.meta.title} - 旅游门票系统`
    : "旅游门票系统";

  const token = localStorage.getItem("token");
  const user = JSON.parse(localStorage.getItem("user") || "{}");

  if (to.meta.requiresAuth !== false && !token) {
    next("/login");
  } else if (
    to.meta.requiresAdmin &&
    (!user.roles || !user.roles.includes("ADMIN"))
  ) {
    ElMessage.error("权限不足");
    next("/attraction");
  } else if ((to.path === "/login" || to.path === "/register") && token) {
    next("/attraction");
  } else {
    next();
  }
});

export default router;
