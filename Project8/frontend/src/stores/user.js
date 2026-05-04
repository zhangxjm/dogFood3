import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')

  const isLoggedIn = computed(() => !!token.value && !!user.value)
  const userRole = computed(() => user.value?.role || '')

  const setToken = (newToken, newRefreshToken) => {
    token.value = newToken
    refreshToken.value = newRefreshToken
    localStorage.setItem('token', newToken)
    localStorage.setItem('refreshToken', newRefreshToken)
  }

  const clearToken = () => {
    token.value = ''
    refreshToken.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
  }

  const login = async (loginData) => {
    const response = await api.auth.login(loginData)
    if (response.success) {
      const { access_token, refresh_token, user: userData } = response.data
      setToken(access_token, refresh_token)
      user.value = userData
      return { success: true }
    }
    return { success: false, message: response.message || '登录失败' }
  }

  const register = async (registerData) => {
    const response = await api.auth.register(registerData)
    if (response.success) {
      const { access_token, refresh_token, user: userData } = response.data
      setToken(access_token, refresh_token)
      user.value = userData
      return { success: true }
    }
    return { success: false, message: response.message || '注册失败' }
  }

  const logout = () => {
    clearToken()
    user.value = null
  }

  const fetchProfile = async () => {
    if (!token.value) {
      return { success: false, message: '未登录' }
    }
    try {
      const response = await api.auth.getProfile()
      if (response.success) {
        user.value = response.data
        return { success: true }
      }
      return { success: false, message: response.message }
    } catch (error) {
      logout()
      return { success: false, message: 'Token已过期，请重新登录' }
    }
  }

  const updateProfile = async (data) => {
    const response = await api.auth.updateProfile(data)
    if (response.success) {
      user.value = { ...user.value, ...response.data }
      return { success: true }
    }
    return { success: false, message: response.message }
  }

  const changePassword = async (oldPassword, newPassword) => {
    const response = await api.auth.changePassword({ old_password: oldPassword, new_password: newPassword })
    return { success: response.success, message: response.message }
  }

  const initAuth = async () => {
    if (token.value) {
      await fetchProfile()
    }
  }

  return {
    user,
    token,
    refreshToken,
    isLoggedIn,
    userRole,
    login,
    register,
    logout,
    fetchProfile,
    updateProfile,
    changePassword,
    initAuth,
    setToken
  }
})
