import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    redirect: '/campsites'
  },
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
    path: '/campsites',
    name: 'Campsites',
    component: () => import('@/views/campsites/Index.vue'),
    meta: { title: '营地列表' }
  },
  {
    path: '/campsites/:id',
    name: 'CampsiteDetail',
    component: () => import('@/views/campsites/Detail.vue'),
    meta: { title: '营地详情' }
  },
  {
    path: '/equipment',
    name: 'Equipment',
    component: () => import('@/views/equipment/Index.vue'),
    meta: { title: '装备租赁' }
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('@/views/orders/Index.vue'),
    meta: { title: '我的订单', requiresAuth: true }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('@/views/orders/Detail.vue'),
    meta: { title: '订单详情', requiresAuth: true }
  },
  {
    path: '/booking',
    name: 'Booking',
    component: () => import('@/views/booking/Index.vue'),
    meta: { title: '预订确认', requiresAuth: true }
  },
  {
    path: '/reviews',
    name: 'Reviews',
    component: () => import('@/views/reviews/Index.vue'),
    meta: { title: '我的评价', requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/admin/Layout.vue'),
    meta: { title: '管理后台', requiresAuth: true, requiresAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'campsites',
        name: 'AdminCampsites',
        component: () => import('@/views/admin/campsites/Index.vue'),
        meta: { title: '营地管理' }
      },
      {
        path: 'sessions',
        name: 'AdminSessions',
        component: () => import('@/views/admin/sessions/Index.vue'),
        meta: { title: '场次管理' }
      },
      {
        path: 'equipment',
        name: 'AdminEquipment',
        component: () => import('@/views/admin/equipment/Index.vue'),
        meta: { title: '装备管理' }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/orders/Index.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/users/Index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'reviews',
        name: 'AdminReviews',
        component: () => import('@/views/admin/reviews/Index.vue'),
        meta: { title: '评价管理' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 露营预订平台` : '露营预订平台'
  
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  if (to.meta.requiresAdmin && userStore.user?.role !== 'admin') {
    next({ path: '/' })
    return
  }
  
  next()
})

export default router
