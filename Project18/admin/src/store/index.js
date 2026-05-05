import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, getInfo, logout } from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const login = async (username, password) => {
    try {
      const res = await login(username, password)
      token.value = res.access_token
      localStorage.setItem('token', res.access_token)
      return res
    } catch (e) {
      throw e
    }
  }

  const getInfo = async () => {
    try {
      const res = await getInfo()
      userInfo.value = res.user
      return res
    } catch (e) {
      throw e
    }
  }

  const logout = async () => {
    try {
      await logout()
    } finally {
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
    }
  }

  return {
    token,
    userInfo,
    login,
    getInfo,
    logout
  }
})
