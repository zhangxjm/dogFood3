import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/Login.vue'),
      meta: { requiresAuth: false }
    },
    {
      path: '/',
      component: () => import('@/views/layout/Layout.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'dashboard',
          component: () => import('@/views/dashboard/Dashboard.vue'),
          meta: { title: '首页' }
        },
        {
          path: 'user',
          name: 'user',
          component: () => import('@/views/system/User.vue'),
          meta: { title: '用户管理', roles: [0] }
        },
        {
          path: 'class',
          name: 'class',
          component: () => import('@/views/school/Class.vue'),
          meta: { title: '班级管理', roles: [0, 1] }
        },
        {
          path: 'child',
          name: 'child',
          component: () => import('@/views/school/Child.vue'),
          meta: { title: '幼儿档案', roles: [0, 1, 2] }
        },
        {
          path: 'notice',
          name: 'notice',
          component: () => import('@/views/notify/Notice.vue'),
          meta: { title: '校园通知' }
        },
        {
          path: 'recipe',
          name: 'recipe',
          component: () => import('@/views/notify/Recipe.vue'),
          meta: { title: '每日食谱' }
        },
        {
          path: 'growth',
          name: 'growth',
          component: () => import('@/views/school/Growth.vue'),
          meta: { title: '成长动态', roles: [0, 1, 2] }
        },
        {
          path: 'leave',
          name: 'leave',
          component: () => import('@/views/school/Leave.vue'),
          meta: { title: '请假管理' }
        },
        {
          path: 'homework',
          name: 'homework',
          component: () => import('@/views/school/Homework.vue'),
          meta: { title: '作业管理', roles: [0, 1, 2] }
        },
        {
          path: 'activity',
          name: 'activity',
          component: () => import('@/views/school/Activity.vue'),
          meta: { title: '亲子活动' }
        }
      ]
    }
  ]
})

router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()
  const token = userStore.token
  
  if (to.meta.requiresAuth === false) {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    if (!token) {
      next('/login')
    } else {
      const roles = to.meta.roles as number[]
      if (roles && !roles.includes(userStore.role)) {
        next('/dashboard')
      } else {
        next()
      }
    }
  }
})

export default router