import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register, getProfile } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refresh_token') || '')

  const isLoggedIn = computed(() => !!token.value)

  function setUser(userData) {
    user.value = userData
    localStorage.setItem('user', JSON.stringify(userData))
  }

  function setToken(accessToken, refresh) {
    token.value = accessToken
    refreshToken.value = refresh
    localStorage.setItem('token', accessToken)
    localStorage.setItem('refresh_token', refresh)
  }

  function clearUser() {
    user.value = null
    token.value = ''
    refreshToken.value = ''
    localStorage.removeItem('user')
    localStorage.removeItem('token')
    localStorage.removeItem('refresh_token')
  }

  async function loginAction(loginData) {
    const result = await login(loginData)
    setUser(result.user)
    setToken(result.access, result.refresh)
    return result
  }

  async function registerAction(registerData) {
    const result = await register(registerData)
    setUser(result.user)
    setToken(result.access, result.refresh)
    return result
  }

  async function fetchProfile() {
    if (token.value) {
      try {
        const result = await getProfile()
        setUser(result)
        return result
      } catch (error) {
        clearUser()
        throw error
      }
    }
  }

  function logout() {
    clearUser()
  }

  return {
    user,
    token,
    refreshToken,
    isLoggedIn,
    setUser,
    setToken,
    clearUser,
    loginAction,
    registerAction,
    fetchProfile,
    logout
  }
})
