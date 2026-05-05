import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'admin')
  
  async function login(username, password) {
    const response = await api.auth.login(username, password)
    if (response.success) {
      token.value = response.data.token
      user.value = response.data.user
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('user', JSON.stringify(response.data.user))
      api.setToken(response.data.token)
    }
    return response
  }
  
  async function register(userData) {
    const response = await api.auth.register(userData)
    if (response.success) {
      token.value = response.data.token
      user.value = response.data.user
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('user', JSON.stringify(response.data.user))
      api.setToken(response.data.token)
    }
    return response
  }
  
  async function fetchProfile() {
    try {
      const response = await api.auth.getProfile()
      if (response.success) {
        user.value = response.data
        localStorage.setItem('user', JSON.stringify(response.data))
      }
      return response
    } catch (error) {
      return { success: false, message: '获取用户信息失败' }
    }
  }
  
  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    api.setToken('')
  }
  
  function init() {
    if (token.value) {
      api.setToken(token.value)
    }
  }
  
  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    login,
    register,
    fetchProfile,
    logout,
    init
  }
})
