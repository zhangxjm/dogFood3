import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo, logout } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const roles = ref([])
  const permissions = ref([])
  const menus = ref([])

  const isLoggedIn = computed(() => !!token.value)

  async function doLogin(loginForm) {
    const res = await login(loginForm)
    token.value = res.data.token
    userInfo.value = res.data.user
    roles.value = res.data.roles
    permissions.value = res.data.permissions
    menus.value = res.data.menus
    localStorage.setItem('token', token.value)
    localStorage.setItem('userInfo', JSON.stringify(res.data.user))
    localStorage.setItem('roles', JSON.stringify(res.data.roles))
    localStorage.setItem('menus', JSON.stringify(res.data.menus))
    return res
  }

  async function fetchUserInfo() {
    if (!token.value) {
      return
    }
    try {
      const res = await getUserInfo()
      userInfo.value = res.data.user
      roles.value = res.data.roles
      permissions.value = res.data.permissions
      menus.value = res.data.menus
      localStorage.setItem('userInfo', JSON.stringify(res.data.user))
      localStorage.setItem('roles', JSON.stringify(res.data.roles))
      localStorage.setItem('menus', JSON.stringify(res.data.menus))
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  async function doLogout() {
    try {
      await logout()
    } catch (error) {
      console.error('登出失败:', error)
    } finally {
      token.value = ''
      userInfo.value = null
      roles.value = []
      permissions.value = []
      menus.value = []
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('roles')
      localStorage.removeItem('menus')
      router.push('/login')
    }
  }

  function initFromStorage() {
    const storedToken = localStorage.getItem('token')
    const storedUser = localStorage.getItem('userInfo')
    const storedRoles = localStorage.getItem('roles')
    const storedMenus = localStorage.getItem('menus')
    
    if (storedToken) {
      token.value = storedToken
    }
    if (storedUser) {
      userInfo.value = JSON.parse(storedUser)
    }
    if (storedRoles) {
      roles.value = JSON.parse(storedRoles)
    }
    if (storedMenus) {
      menus.value = JSON.parse(storedMenus)
    }
  }

  function hasPermission(permission) {
    return permissions.value.includes(permission) || roles.value.includes('ADMIN')
  }

  return {
    token,
    userInfo,
    roles,
    permissions,
    menus,
    isLoggedIn,
    login: doLogin,
    getUserInfo: fetchUserInfo,
    logout: doLogout,
    initFromStorage,
    hasPermission
  }
})
