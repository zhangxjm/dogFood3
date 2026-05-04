import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/views/Layout.vue'

const routes = [
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页概览' }
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/List.vue'),
        meta: { title: '乐器分类' }
      },
      {
        path: 'course',
        name: 'Course',
        component: () => import('@/views/course/List.vue'),
        meta: { title: '课程管理' }
      },
      {
        path: 'teacher',
        name: 'Teacher',
        component: () => import('@/views/teacher/List.vue'),
        meta: { title: '教师管理' }
      },
      {
        path: 'student',
        name: 'Student',
        component: () => import('@/views/student/List.vue'),
        meta: { title: '学员管理' }
      },
      {
        path: 'parent',
        name: 'Parent',
        component: () => import('@/views/parent/List.vue'),
        meta: { title: '家长管理' }
      },
      {
        path: 'class',
        name: 'Class',
        component: () => import('@/views/class/List.vue'),
        meta: { title: '班级管理' }
      },
      {
        path: 'schedule',
        name: 'Schedule',
        component: () => import('@/views/schedule/List.vue'),
        meta: { title: '课表安排' }
      },
      {
        path: 'attendance',
        name: 'Attendance',
        component: () => import('@/views/attendance/List.vue'),
        meta: { title: '考勤管理' }
      },
      {
        path: 'payment',
        name: 'Payment',
        component: () => import('@/views/payment/List.vue'),
        meta: { title: '缴费记录' }
      },
      {
        path: 'lesson',
        name: 'Lesson',
        component: () => import('@/views/lesson/List.vue'),
        meta: { title: '课时记录' }
      },
      {
        path: 'homework',
        name: 'Homework',
        component: () => import('@/views/homework/List.vue'),
        meta: { title: '作业通知' }
      },
      {
        path: 'review',
        name: 'Review',
        component: () => import('@/views/review/List.vue'),
        meta: { title: '课程评价' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/Index.vue'),
        meta: { title: '营收统计' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
