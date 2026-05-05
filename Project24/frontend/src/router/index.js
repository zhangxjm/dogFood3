import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/properties',
    name: 'Properties',
    component: () => import('../views/Properties.vue')
  },
  {
    path: '/properties/:id',
    name: 'PropertyDetail',
    component: () => import('../views/PropertyDetail.vue')
  },
  {
    path: '/bookings/my',
    name: 'MyBookings',
    component: () => import('../views/MyBookings.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: () => import('../views/Favorites.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/host/properties',
    name: 'HostProperties',
    component: () => import('../views/host/Properties.vue'),
    meta: { requiresAuth: true, requiresHost: true }
  },
  {
    path: '/host/properties/new',
    name: 'NewProperty',
    component: () => import('../views/host/PropertyForm.vue'),
    meta: { requiresAuth: true, requiresHost: true }
  },
  {
    path: '/host/properties/:id/edit',
    name: 'EditProperty',
    component: () => import('../views/host/PropertyForm.vue'),
    meta: { requiresAuth: true, requiresHost: true }
  },
  {
    path: '/host/bookings',
    name: 'HostBookings',
    component: () => import('../views/host/Bookings.vue'),
    meta: { requiresAuth: true, requiresHost: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/')
  } else if (to.meta.requiresHost && userStore.user?.role !== 'host') {
    next('/')
  } else {
    next()
  }
})

export default router
