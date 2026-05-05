import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => user.value?.role === 'admin')
  const userName = computed(() => user.value?.name || '')
  const userRole = computed(() => user.value?.role || '')

  const login = async (username, password) => {
    const res = await request.post('/auth/login', { username, password })
    
    token.value = res.data.token
    user.value = res.data.user
    
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('user', JSON.stringify(res.data.user))
    
    return res
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  const fetchUserInfo = async () => {
    if (!user.value && token.value) {
      try {
        const res = await request.get('/auth/profile')
        user.value = res.data
        localStorage.setItem('user', JSON.stringify(res.data))
      } catch (error) {
        logout()
        throw error
      }
    }
    return user.value
  }

  const changePassword = async (oldPassword, newPassword) => {
    return await request.put('/auth/change-password', { oldPassword, newPassword })
  }

  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    userName,
    userRole,
    login,
    logout,
    fetchUserInfo,
    changePassword
  }
})
