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
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/courses',
    children: [
      {
        path: 'courses',
        name: 'Courses',
        component: () => import('@/views/CourseList.vue'),
        meta: { title: '课程列表', requiresAuth: true }
      },
      {
        path: 'courses/:id',
        name: 'CourseDetail',
        component: () => import('@/views/CourseDetail.vue'),
        meta: { title: '课程详情', requiresAuth: true }
      },
      {
        path: 'my-courses',
        name: 'MyCourses',
        component: () => import('@/views/MyCourses.vue'),
        meta: { title: '我的课程', requiresAuth: true }
      },
      {
        path: 'exams',
        name: 'ExamList',
        component: () => import('@/views/ExamList.vue'),
        meta: { title: '考试列表', requiresAuth: true }
      },
      {
        path: 'exam/:recordId',
        name: 'ExamPage',
        component: () => import('@/views/ExamPage.vue'),
        meta: { title: '在线考试', requiresAuth: true }
      },
      {
        path: 'exam-result/:recordId',
        name: 'ExamResult',
        component: () => import('@/views/ExamResult.vue'),
        meta: { title: '考试结果', requiresAuth: true }
      },
      {
        path: 'my-exams',
        name: 'MyExams',
        component: () => import('@/views/MyExams.vue'),
        meta: { title: '我的考试', requiresAuth: true }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据概览' }
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'course-categories',
        name: 'CourseCategoryManage',
        component: () => import('@/views/admin/CourseCategoryManage.vue'),
        meta: { title: '课程分类管理' }
      },
      {
        path: 'courses',
        name: 'CourseManage',
        component: () => import('@/views/admin/CourseManage.vue'),
        meta: { title: '课程管理' }
      },
      {
        path: 'questions',
        name: 'QuestionManage',
        component: () => import('@/views/admin/QuestionManage.vue'),
        meta: { title: '题库管理' }
      },
      {
        path: 'exam-papers',
        name: 'ExamPaperManage',
        component: () => import('@/views/admin/ExamPaperManage.vue'),
        meta: { title: '试卷管理' }
      },
      {
        path: 'exam-papers/:id/edit',
        name: 'ExamPaperEdit',
        component: () => import('@/views/admin/ExamPaperEdit.vue'),
        meta: { title: '试卷编辑' }
      },
      {
        path: 'exam-records',
        name: 'ExamRecordManage',
        component: () => import('@/views/admin/ExamRecordManage.vue'),
        meta: { title: '考试记录' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 企业培训考试系统` : '企业培训考试系统'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  if (token && !userStore.userInfo) {
    try {
      await userStore.getCurrentUser()
    } catch (error) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      next('/login')
      return
    }
  }
  
  if (to.meta.requiresAdmin && userStore.userInfo?.role !== 'ADMIN') {
    next('/')
    return
  }
  
  if ((to.path === '/login' || to.path === '/register') && token) {
    next('/')
    return
  }
  
  next()
})

export default router
