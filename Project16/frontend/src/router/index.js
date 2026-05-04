import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/poetries',
    name: 'PoetryList',
    component: () => import('@/views/poetry/List.vue'),
    meta: { title: '诗词库' }
  },
  {
    path: '/poetries/:id',
    name: 'PoetryDetail',
    component: () => import('@/views/poetry/Detail.vue'),
    meta: { title: '诗词详情' }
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
    path: '/user',
    name: 'UserCenter',
    component: () => import('@/views/user/Index.vue'),
    meta: { title: '个人中心', requiresAuth: true },
    children: [
      {
        path: '',
        redirect: '/user/profile'
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人信息' }
      },
      {
        path: 'submissions',
        name: 'UserSubmissions',
        component: () => import('@/views/user/Submissions.vue'),
        meta: { title: '我的投稿' }
      },
      {
        path: 'favorites',
        name: 'UserFavorites',
        component: () => import('@/views/user/Favorites.vue'),
        meta: { title: '我的收藏' }
      }
    ]
  },
  {
    path: '/submit',
    name: 'Submit',
    component: () => import('@/views/submit/Index.vue'),
    meta: { title: '投稿', requiresAuth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/admin/Index.vue'),
    meta: { title: '管理后台', requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        redirect: '/admin/submissions'
      },
      {
        path: 'submissions',
        name: 'AdminSubmissions',
        component: () => import('@/views/admin/Submissions.vue'),
        meta: { title: '投稿审核' }
      },
      {
        path: 'dynasties',
        name: 'AdminDynasties',
        component: () => import('@/views/admin/Dynasties.vue'),
        meta: { title: '朝代管理' }
      },
      {
        path: 'authors',
        name: 'AdminAuthors',
        component: () => import('@/views/admin/Authors.vue'),
        meta: { title: '作者管理' }
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/Categories.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'comments',
        name: 'AdminComments',
        component: () => import('@/views/admin/Comments.vue'),
        meta: { title: '评论管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 诗词赏析平台` : '诗词赏析平台'
  
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }
  
  if (to.meta.requiresAdmin && !userStore.isAdmin) {
    next({ name: 'Home' })
    return
  }
  
  if (to.meta.guest && userStore.isLoggedIn) {
    next({ name: 'Home' })
    return
  }
  
  next()
})

export default router
