import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => {
    return userInfo.value && ['admin', 'super_admin'].includes(userInfo.value.role)
  })

  function setToken(newToken, newRefreshToken) {
    token.value = newToken
    refreshToken.value = newRefreshToken
    localStorage.setItem('token', newToken)
    localStorage.setItem('refreshToken', newRefreshToken)
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  function clearToken() {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('userInfo')
  }

  async function handleLogin(credentials) {
    const res = await login(credentials)
    setToken(res.access, res.refresh)
    setUserInfo(res.user)
    return res
  }

  async function handleRegister(userData) {
    const res = await register(userData)
    setToken(res.access, res.refresh)
    setUserInfo(res.user)
    return res
  }

  async function fetchUserInfo() {
    const res = await getUserInfo()
    setUserInfo(res)
    return res
  }

  function logout() {
    clearToken()
  }

  return {
    token,
    refreshToken,
    userInfo,
    isAuthenticated,
    isAdmin,
    setToken,
    setUserInfo,
    clearToken,
    handleLogin,
    handleRegister,
    fetchUserInfo,
    logout
  }
})
