import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'vehicle/list',
        name: 'VehicleList',
        component: () => import('@/views/vehicle/index.vue'),
        meta: { title: '车辆列表' }
      },
      {
        path: 'dispatch/my',
        name: 'MyDispatch',
        component: () => import('@/views/dispatch/my.vue'),
        meta: { title: '我的申请' }
      },
      {
        path: 'dispatch/approve',
        name: 'ApproveDispatch',
        component: () => import('@/views/dispatch/approve.vue'),
        meta: { title: '待我审批' }
      },
      {
        path: 'dispatch/all',
        name: 'AllDispatch',
        component: () => import('@/views/dispatch/all.vue'),
        meta: { title: '所有申请' }
      },
      {
        path: 'usage/list',
        name: 'UsageList',
        component: () => import('@/views/usage/index.vue'),
        meta: { title: '使用记录' }
      },
      {
        path: 'fuel/list',
        name: 'FuelList',
        component: () => import('@/views/fuel/index.vue'),
        meta: { title: '油耗记录' }
      },
      {
        path: 'maintenance/list',
        name: 'MaintenanceList',
        component: () => import('@/views/maintenance/index.vue'),
        meta: { title: '维保记录' }
      },
      {
        path: 'system/user',
        name: 'UserManage',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/log',
        name: 'OperationLog',
        component: () => import('@/views/system/log.vue'),
        meta: { title: '操作日志' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (!userStore.isLoggedIn && to.meta.requiresAuth !== false) {
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
