import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'create',
        name: 'CreateSurvey',
        component: () => import('@/views/CreateSurvey.vue'),
        meta: { title: '创建问卷', requiresAuth: true }
      },
      {
        path: 'edit/:id',
        name: 'EditSurvey',
        component: () => import('@/views/CreateSurvey.vue'),
        meta: { title: '编辑问卷', requiresAuth: true }
      },
      {
        path: 'my',
        name: 'MySurveys',
        component: () => import('@/views/MySurveys.vue'),
        meta: { title: '我的问卷', requiresAuth: true }
      },
      {
        path: 'answered',
        name: 'AnsweredSurveys',
        component: () => import('@/views/AnsweredSurveys.vue'),
        meta: { title: '已填问卷', requiresAuth: true }
      },
      {
        path: 'statistics/:id',
        name: 'Statistics',
        component: () => import('@/views/Statistics.vue'),
        meta: { title: '问卷统计', requiresAuth: true }
      },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/Admin.vue'),
        meta: { title: '管理员面板', requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  {
    path: '/survey/:id',
    name: 'FillSurvey',
    component: () => import('@/views/FillSurvey.vue'),
    meta: { title: '填写问卷' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 问卷调研系统` : '问卷调研系统'
  
  const userStore = useUserStore()
  const isLoggedIn = userStore.isLoggedIn
  const isAdmin = userStore.isAdmin
  
  // 需要登录的路由
  if (to.meta.requiresAuth && !isLoggedIn) {
    next('/login')
    return
  }
  
  // 需要管理员权限的路由
  if (to.meta.requiresAdmin && !isAdmin) {
    next('/dashboard')
    return
  }
  
  // 已登录用户访问登录/注册页，跳转到首页
  if (isLoggedIn && (to.path === '/login' || to.path === '/register')) {
    next('/dashboard')
    return
  }
  
  next()
})

export default router
