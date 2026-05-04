import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'jobs',
        name: 'JobList',
        component: () => import('@/views/jobs/JobList.vue'),
        meta: { title: '兼职岗位' }
      },
      {
        path: 'jobs/:id',
        name: 'JobDetail',
        component: () => import('@/views/jobs/JobDetail.vue'),
        meta: { title: '岗位详情' }
      },
      {
        path: 'hot-jobs',
        name: 'HotJobs',
        component: () => import('@/views/jobs/HotJobs.vue'),
        meta: { title: '热门兼职' }
      },
      {
        path: 'login',
        name: 'Login',
        component: () => import('@/views/auth/Login.vue'),
        meta: { title: '登录', guest: true }
      },
      {
        path: 'register',
        name: 'Register',
        component: () => import('@/views/auth/Register.vue'),
        meta: { title: '注册', guest: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'resume',
        name: 'Resume',
        component: () => import('@/views/user/Resume.vue'),
        meta: { title: '我的简历', requiresAuth: true, roles: ['student'] }
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('@/views/user/Favorites.vue'),
        meta: { title: '我的收藏', requiresAuth: true, roles: ['student'] }
      },
      {
        path: 'my-applications',
        name: 'MyApplications',
        component: () => import('@/views/user/MyApplications.vue'),
        meta: { title: '我的申请', requiresAuth: true, roles: ['student'] }
      },
      {
        path: 'my-jobs',
        name: 'MyJobs',
        component: () => import('@/views/company/MyJobs.vue'),
        meta: { title: '我的岗位', requiresAuth: true, roles: ['company'] }
      },
      {
        path: 'job-publish',
        name: 'JobPublish',
        component: () => import('@/views/company/JobPublish.vue'),
        meta: { title: '发布岗位', requiresAuth: true, roles: ['company'] }
      },
      {
        path: 'job-edit/:id',
        name: 'JobEdit',
        component: () => import('@/views/company/JobEdit.vue'),
        meta: { title: '编辑岗位', requiresAuth: true, roles: ['company'] }
      },
      {
        path: 'applications',
        name: 'ApplicationsManage',
        component: () => import('@/views/company/ApplicationsManage.vue'),
        meta: { title: '申请管理', requiresAuth: true, roles: ['company'] }
      },
      {
        path: 'reviews',
        name: 'Reviews',
        component: () => import('@/views/reviews/ReviewList.vue'),
        meta: { title: '评价管理', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园兼职招聘系统` : '校园兼职招聘系统'
  
  const userStore = useUserStore()
  const isLoggedIn = userStore.isLoggedIn
  const userRole = userStore.user?.role
  
  if (to.meta.requiresAuth && !isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }
  
  if (to.meta.guest && isLoggedIn) {
    next({ name: 'Home' })
    return
  }
  
  if (to.meta.roles && to.meta.roles.length > 0) {
    if (!to.meta.roles.includes(userRole)) {
      next({ name: 'Home' })
      return
    }
  }
  
  next()
})

export default router
