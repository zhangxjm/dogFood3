import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/packages',
    name: 'Packages',
    component: () => import('@/views/package/PackageList.vue'),
    meta: { title: '套餐列表' }
  },
  {
    path: '/packages/:id',
    name: 'PackageDetail',
    component: () => import('@/views/package/PackageDetail.vue'),
    meta: { title: '套餐详情' }
  },
  {
    path: '/user',
    component: () => import('@/views/layout/UserLayout.vue'),
    meta: { title: '用户中心', requiresAuth: true },
    children: [
      {
        path: '',
        redirect: 'profile'
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人信息' }
      },
      {
        path: 'subscriptions',
        name: 'UserSubscriptions',
        component: () => import('@/views/user/Subscriptions.vue'),
        meta: { title: '我的订阅' }
      },
      {
        path: 'orders',
        name: 'UserOrders',
        component: () => import('@/views/user/Orders.vue'),
        meta: { title: '我的订单' }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/views/layout/AdminLayout.vue'),
    meta: { title: '管理后台', requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: 'dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'packages',
        name: 'AdminPackages',
        component: () => import('@/views/admin/PackageManage.vue'),
        meta: { title: '套餐管理' }
      },
      {
        path: 'subscriptions',
        name: 'AdminSubscriptions',
        component: () => import('@/views/admin/SubscriptionManage.vue'),
        meta: { title: '订阅管理' }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/OrderManage.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: 'deliveries',
        name: 'AdminDeliveries',
        component: () => import('@/views/admin/DeliveryManage.vue'),
        meta: { title: '配送管理' }
      },
      {
        path: 'snacks',
        name: 'AdminSnacks',
        component: () => import('@/views/admin/SnackManage.vue'),
        meta: { title: '零食管理' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 零食订阅平台` : '零食订阅平台'

  const userStore = useUserStore()
  const isLoggedIn = userStore.isLoggedIn
  const isAdmin = userStore.isAdmin

  if (to.meta.requiresAuth && !isLoggedIn) {
    next('/login')
    return
  }

  if (to.meta.requiresAdmin && !isAdmin) {
    next('/home')
    return
  }

  if ((to.path === '/login' || to.path === '/register') && isLoggedIn) {
    next('/home')
    return
  }

  next()
})

export default router
