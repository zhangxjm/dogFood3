import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'scripts',
        name: 'ScriptList',
        component: () => import('@/views/scripts/List.vue'),
        meta: { title: '剧本列表' }
      },
      {
        path: 'scripts/:id',
        name: 'ScriptDetail',
        component: () => import('@/views/scripts/Detail.vue'),
        meta: { title: '剧本详情' }
      },
      {
        path: 'sessions',
        name: 'SessionList',
        component: () => import('@/views/sessions/List.vue'),
        meta: { title: '场次列表' }
      },
      {
        path: 'sessions/:id',
        name: 'SessionDetail',
        component: () => import('@/views/sessions/Detail.vue'),
        meta: { title: '场次详情' }
      },
      {
        path: 'rooms',
        name: 'RoomList',
        component: () => import('@/views/rooms/List.vue'),
        meta: { title: '包间列表' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'my-bookings',
        name: 'MyBookings',
        component: () => import('@/views/user/Bookings.vue'),
        meta: { title: '我的预约', requiresAuth: true }
      },
      {
        path: 'my-sessions',
        name: 'MySessions',
        component: () => import('@/views/user/Sessions.vue'),
        meta: { title: '我的场次', requiresAuth: true }
      },
      {
        path: 'consumption-records',
        name: 'ConsumptionRecords',
        component: () => import('@/views/user/ConsumptionRecords.vue'),
        meta: { title: '消费记录', requiresAuth: true }
      },
      {
        path: 'my-reviews',
        name: 'MyReviews',
        component: () => import('@/views/user/Reviews.vue'),
        meta: { title: '我的评价', requiresAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录', guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册', guest: true }
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '控制台' }
      },
      {
        path: 'scripts',
        name: 'AdminScripts',
        component: () => import('@/views/admin/Scripts.vue'),
        meta: { title: '剧本管理' }
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/Categories.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'tags',
        name: 'AdminTags',
        component: () => import('@/views/admin/Tags.vue'),
        meta: { title: '标签管理' }
      },
      {
        path: 'sessions',
        name: 'AdminSessions',
        component: () => import('@/views/admin/Sessions.vue'),
        meta: { title: '场次管理' }
      },
      {
        path: 'rooms',
        name: 'AdminRooms',
        component: () => import('@/views/admin/Rooms.vue'),
        meta: { title: '包间管理' }
      },
      {
        path: 'bookings',
        name: 'AdminBookings',
        component: () => import('@/views/admin/Bookings.vue'),
        meta: { title: '预约管理' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'reviews',
        name: 'AdminReviews',
        component: () => import('@/views/admin/Reviews.vue'),
        meta: { title: '评价管理' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 剧本杀预约系统` : '剧本杀预约系统'
  
  const userStore = useUserStore()
  const isAuthenticated = userStore.isAuthenticated
  const isAdmin = userStore.isAdmin
  
  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.requiresAdmin && !isAdmin) {
    next({ name: 'Home' })
  } else if (to.meta.guest && isAuthenticated) {
    next({ name: 'Home' })
  } else {
    next()
  }
})

export default router
