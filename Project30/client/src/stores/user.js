import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value && !!user.value)
  const isAdmin = computed(() => user.value?.role === 'admin')

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (newUser) => {
    user.value = newUser
    localStorage.setItem('user', JSON.stringify(newUser))
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const login = async (username, password) => {
    const data = await request.post('/auth/login', { username, password })
    setToken(data.token)
    setUser(data.user)
    return data
  }

  const register = async (userData) => {
    const data = await request.post('/auth/register', userData)
    setToken(data.token)
    setUser(data.user)
    return data
  }

  const getProfile = async () => {
    const data = await request.get('/auth/profile')
    setUser(data)
    return data
  }

  const updateProfile = async (profileData) => {
    const data = await request.put('/auth/profile', profileData)
    if (user.value) {
      setUser({ ...user.value, ...profileData })
    }
    return data
  }

  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    setToken,
    setUser,
    logout,
    login,
    register,
    getProfile,
    updateProfile
  }
})
