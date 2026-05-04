import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard/index.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'error-books',
        name: 'ErrorBooks',
        component: () => import('@/views/ErrorBooks/index.vue'),
        meta: { title: '错题列表', requiresAuth: true }
      },
      {
        path: 'error-books/add',
        name: 'ErrorBookAdd',
        component: () => import('@/views/ErrorBooks/Edit.vue'),
        meta: { title: '添加错题', requiresAuth: true }
      },
      {
        path: 'error-books/edit/:id',
        name: 'ErrorBookEdit',
        component: () => import('@/views/ErrorBooks/Edit.vue'),
        meta: { title: '编辑错题', requiresAuth: true }
      },
      {
        path: 'error-books/detail/:id',
        name: 'ErrorBookDetail',
        component: () => import('@/views/ErrorBooks/Detail.vue'),
        meta: { title: '错题详情', requiresAuth: true }
      },
      {
        path: 'practice',
        name: 'Practice',
        component: () => import('@/views/Practice/index.vue'),
        meta: { title: '错题重做', requiresAuth: true }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/Statistics/index.vue'),
        meta: { title: '学习统计', requiresAuth: true }
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('@/views/Favorites/index.vue'),
        meta: { title: '收藏夹', requiresAuth: true }
      },
      {
        path: 'tags',
        name: 'Tags',
        component: () => import('@/views/Tags/index.vue'),
        meta: { title: '标签管理', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile/index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 在线错题本` : '在线错题本学习平台'
  
  const userStore = useUserStore()
  const token = userStore.token || localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if ((to.name === 'Login' || to.name === 'Register') && token) {
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
