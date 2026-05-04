import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'admin')

  async function login(username, password) {
    try {
      const result = await authApi.login({ username, password })
      token.value = result.access_token
      userInfo.value = result.user
      
      localStorage.setItem('token', result.access_token)
      localStorage.setItem('userInfo', JSON.stringify(result.user))
      
      return result
    } catch (error) {
      throw error
    }
  }

  async function register(userData) {
    try {
      const result = await authApi.register(userData)
      return result
    } catch (error) {
      throw error
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  async function fetchUserInfo() {
    try {
      const result = await authApi.getCurrentUser()
      userInfo.value = result
      localStorage.setItem('userInfo', JSON.stringify(result))
      return result
    } catch (error) {
      logout()
      throw error
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    login,
    register,
    logout,
    fetchUserInfo
  }
})
