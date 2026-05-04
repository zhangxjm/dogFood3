import { defineStore } from 'pinia'
import { ref } from 'vue'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref<any>(null)

  const setUserInfo = (info: any) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const getUserInfo = () => {
    if (userInfo.value) return userInfo.value
    const stored = localStorage.getItem('userInfo')
    if (stored) {
      userInfo.value = JSON.parse(stored)
      return userInfo.value
    }
    return null
  }

  const logout = () => {
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/login')
  }

  const isAdmin = () => {
    const info = getUserInfo()
    return info && info.role === 'admin'
  }

  return {
    userInfo,
    setUserInfo,
    getUserInfo,
    logout,
    isAdmin
  }
})
