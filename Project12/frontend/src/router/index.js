import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "../stores/auth";

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("../views/Login.vue"),
    meta: { requiresGuest: true },
  },
  {
    path: "/",
    component: () => import("../views/Layout.vue"),
    redirect: "/dashboard",
    meta: { requiresAuth: true },
    children: [
      {
        path: "dashboard",
        name: "Dashboard",
        component: () => import("../views/Dashboard.vue"),
        meta: { title: "仪表盘" },
      },
      {
        path: "transactions",
        name: "Transactions",
        component: () => import("../views/Transactions.vue"),
        meta: { title: "记账记录" },
      },
      {
        path: "categories",
        name: "Categories",
        component: () => import("../views/Categories.vue"),
        meta: { title: "分类管理" },
      },
      {
        path: "budgets",
        name: "Budgets",
        component: () => import("../views/Budgets.vue"),
        meta: { title: "预算管理" },
      },
      {
        path: "reports",
        name: "Reports",
        component: () => import("../views/Reports.vue"),
        meta: { title: "统计报表" },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore();

  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    next("/login");
  } else if (to.meta.requiresGuest && authStore.isLoggedIn) {
    next("/dashboard");
  } else {
    next();
  }
});

export default router;
