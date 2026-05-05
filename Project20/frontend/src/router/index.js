import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' },
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', guest: true },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', guest: true },
  },
  {
    path: '/recipes',
    name: 'Recipes',
    component: () => import('@/views/RecipeList.vue'),
    meta: { title: '菜谱列表' },
  },
  {
    path: '/recipes/:id',
    name: 'RecipeDetail',
    component: () => import('@/views/RecipeDetail.vue'),
    meta: { title: '菜谱详情' },
  },
  {
    path: '/publish',
    name: 'Publish',
    component: () => import('@/views/PublishRecipe.vue'),
    meta: { title: '发布菜谱', requiresAuth: true },
  },
  {
    path: '/edit/:id',
    name: 'EditRecipe',
    component: () => import('@/views/PublishRecipe.vue'),
    meta: { title: '编辑菜谱', requiresAuth: true },
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true },
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('@/views/Favorites.vue'),
    meta: { title: '我的收藏', requiresAuth: true },
  },
  {
    path: '/my-recipes',
    name: 'MyRecipes',
    component: () => import('@/views/MyRecipes.vue'),
    meta: { title: '我的菜谱', requiresAuth: true },
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { title: '管理后台', requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据概览' },
      },
      {
        path: 'recipes',
        name: 'AdminRecipes',
        component: () => import('@/views/admin/RecipeManage.vue'),
        meta: { title: '菜谱管理' },
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('@/views/admin/CategoryManage.vue'),
        meta: { title: '分类管理' },
      },
      {
        path: 'cuisines',
        name: 'AdminCuisines',
        component: () => import('@/views/admin/CuisineManage.vue'),
        meta: { title: '菜系管理' },
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理' },
      },
      {
        path: 'comments',
        name: 'AdminComments',
        component: () => import('@/views/admin/CommentManage.vue'),
        meta: { title: '评论管理' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 美食菜谱分享系统` : '美食菜谱分享系统'

  const userStore = useUserStore()
  const isAuthenticated = userStore.isLoggedIn
  const isAdmin = userStore.user?.is_admin || userStore.user?.is_staff

  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }

  if (to.meta.requiresAdmin && !isAdmin) {
    next({ name: 'Home' })
    return
  }

  if (to.meta.guest && isAuthenticated) {
    next({ name: 'Home' })
    return
  }

  next()
})

export default router
