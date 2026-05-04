import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getUserProfile, login, logout, register } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refresh_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value.username || '')
  const avatar = computed(() => userInfo.value.avatar || '')

  function setToken(newToken, newRefreshToken) {
    token.value = newToken
    refreshToken.value = newRefreshToken
    localStorage.setItem('token', newToken)
    localStorage.setItem('refresh_token', newRefreshToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  function clearAuth() {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('refresh_token')
    localStorage.removeItem('userInfo')
  }

  async function doLogin(credentials) {
    const res = await login(credentials)
    if (res.code === 200) {
      setToken(res.data.access, res.data.refresh)
      setUserInfo(res.data.user)
      return { success: true }
    }
    return { success: false, message: res.message }
  }

  async function doRegister(userData) {
    const res = await register(userData)
    if (res.code === 200) {
      setToken(res.data.access, res.data.refresh)
      setUserInfo(res.data.user)
      return { success: true }
    }
    return { success: false, message: res.message }
  }

  async function fetchUserInfo() {
    if (!token.value) return
    
    try {
      const res = await getUserProfile()
      if (res.code === 200) {
        setUserInfo(res.data)
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  async function doLogout() {
    try {
      await logout({ refresh: refreshToken.value })
    } catch (error) {
      console.error('登出请求失败:', error)
    } finally {
      clearAuth()
    }
  }

  return {
    token,
    refreshToken,
    userInfo,
    isLoggedIn,
    username,
    avatar,
    setToken,
    setUserInfo,
    clearAuth,
    doLogin,
    doRegister,
    fetchUserInfo,
    doLogout
  }
})
