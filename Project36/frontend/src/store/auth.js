import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const admin = ref(JSON.parse(localStorage.getItem('admin') || 'null'))

  const isAuthenticated = computed(() => !!token.value)

  const login = async (username, password) => {
    const response = await authApi.login(username, password)
    if (response.success) {
      token.value = response.data.token
      admin.value = response.data.admin
      localStorage.setItem('token', response.data.token)
      localStorage.setItem('admin', JSON.stringify(response.data.admin))
    }
    return response
  }

  const logout = () => {
    token.value = ''
    admin.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('admin')
  }

  const setToken = (newToken) => {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  return {
    token,
    admin,
    isAuthenticated,
    login,
    logout,
    setToken
  }
})
