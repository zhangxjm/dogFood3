import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '../utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'admin')
  const isStaff = computed(() => userInfo.value?.role === 'admin' || userInfo.value?.role === 'staff')
  const isCustomer = computed(() => userInfo.value?.role === 'customer')

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('user', JSON.stringify(info))
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const login = async (username, password) => {
    const res = await request.post('/auth/login', { username, password })
    setToken(res.data.token)
    setUserInfo(res.data.user)
    return res
  }

  const register = async (userData) => {
    const res = await request.post('/auth/register', userData)
    setToken(res.data.token)
    setUserInfo(res.data.user)
    return res
  }

  const fetchUserInfo = async () => {
    const res = await request.get('/auth/me')
    setUserInfo(res.data)
    return res
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    isStaff,
    isCustomer,
    setToken,
    setUserInfo,
    logout,
    login,
    register,
    fetchUserInfo
  }
})
