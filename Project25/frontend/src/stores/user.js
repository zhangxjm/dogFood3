import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')
  const username = computed(() => userInfo.value?.username || '')

  const login = async (loginData) => {
    try {
      const res = await authApi.login(loginData)
      if (res.data.code === 200) {
        token.value = res.data.data.token
        userInfo.value = res.data.data
        localStorage.setItem('token', res.data.data.token)
        localStorage.setItem('userInfo', JSON.stringify(res.data.data))
        return { success: true, message: '登录成功' }
      } else {
        return { success: false, message: res.data.message }
      }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '登录失败' }
    }
  }

  const register = async (registerData) => {
    try {
      const res = await authApi.register(registerData)
      return { success: res.data.code === 200, message: res.data.message }
    } catch (error) {
      return { success: false, message: error.response?.data?.message || '注册失败' }
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/login')
  }

  const fetchUserInfo = async () => {
    try {
      const res = await authApi.getCurrentUser()
      if (res.data.code === 200) {
        userInfo.value = res.data.data
        localStorage.setItem('userInfo', JSON.stringify(res.data.data))
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    username,
    login,
    register,
    logout,
    fetchUserInfo
  }
})
