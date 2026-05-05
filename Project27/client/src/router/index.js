import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'services',
        name: 'Services',
        component: () => import('@/views/services/Index.vue'),
        meta: { title: '项目管理', icon: 'List', requiresAdmin: true }
      },
      {
        path: 'technicians',
        name: 'Technicians',
        component: () => import('@/views/technicians/Index.vue'),
        meta: { title: '技师管理', icon: 'User', requiresAdmin: true }
      },
      {
        path: 'schedules',
        name: 'Schedules',
        component: () => import('@/views/schedules/Index.vue'),
        meta: { title: '排班管理', icon: 'Calendar', requiresAdmin: true }
      },
      {
        path: 'appointments',
        name: 'Appointments',
        component: () => import('@/views/appointments/Index.vue'),
        meta: { title: '预约管理', icon: 'Document' }
      },
      {
        path: 'appointments/create',
        name: 'CreateAppointment',
        component: () => import('@/views/appointments/Create.vue'),
        meta: { title: '新建预约', icon: 'Plus' }
      },
      {
        path: 'members',
        name: 'Members',
        component: () => import('@/views/members/Index.vue'),
        meta: { title: '会员管理', icon: 'UserFilled' }
      },
      {
        path: 'consumptions',
        name: 'Consumptions',
        component: () => import('@/views/consumptions/Index.vue'),
        meta: { title: '消费记录', icon: 'Receipt' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/Index.vue'),
        meta: { title: '营收统计', icon: 'DataLine', requiresAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 美甲美睫预约管理系统` : '美甲美睫预约管理系统'

  const userStore = useUserStore()
  const token = localStorage.getItem('token')

  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
    return
  }

  if (to.path === '/login' && token) {
    next('/dashboard')
    return
  }

  if (to.meta.requiresAdmin) {
    await userStore.fetchUserInfo()
    if (userStore.user.role !== 'admin') {
      ElMessage.error('需要管理员权限')
      next(from.path || '/dashboard')
      return
    }
  }

  next()
})

export default router
