import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import authApi from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || null)
  
  const isLoggedIn = computed(() => !!token.value)
  const isHost = computed(() => user.value?.role === 'host')
  
  const initAuth = async () => {
    if (token.value) {
      try {
        const response = await authApi.getCurrentUser()
        user.value = response.data
      } catch (error) {
        logout()
      }
    }
  }
  
  const login = async (credentials) => {
    const response = await authApi.login(credentials)
    token.value = response.data.access_token
    user.value = response.data.user
    localStorage.setItem('token', token.value)
    return response
  }
  
  const register = async (userData) => {
    const response = await authApi.register(userData)
    token.value = response.data.access_token
    user.value = response.data.user
    localStorage.setItem('token', token.value)
    return response
  }
  
  const logout = () => {
    user.value = null
    token.value = null
    localStorage.removeItem('token')
  }
  
  const updateUser = async (userData) => {
    const response = await authApi.updateCurrentUser(userData)
    user.value = response.data
    return response
  }
  
  return {
    user,
    token,
    isLoggedIn,
    isHost,
    initAuth,
    login,
    register,
    logout,
    updateUser
  }
})
