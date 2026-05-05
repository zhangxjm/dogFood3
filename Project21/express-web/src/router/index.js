import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'package-in',
        name: 'PackageIn',
        component: () => import('../views/PackageIn.vue'),
        meta: { title: '快递入库' }
      },
      {
        path: 'package-list',
        name: 'PackageList',
        component: () => import('../views/PackageList.vue'),
        meta: { title: '库存管理' }
      },
      {
        path: 'pickup',
        name: 'Pickup',
        component: () => import('../views/Pickup.vue'),
        meta: { title: '取件出库' }
      },
      {
        path: 'pickup-records',
        name: 'PickupRecords',
        component: () => import('../views/PickupRecords.vue'),
        meta: { title: '取件记录' }
      },
      {
        path: 'send-order',
        name: 'SendOrder',
        component: () => import('../views/SendOrder.vue'),
        meta: { title: '寄件下单' }
      },
      {
        path: 'retention',
        name: 'Retention',
        component: () => import('../views/Retention.vue'),
        meta: { title: '滞留管理' }
      },
      {
        path: 'employee',
        name: 'Employee',
        component: () => import('../views/Employee.vue'),
        meta: { title: '员工管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '快递驿站管理系统'
  const token = localStorage.getItem('employee')
  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
