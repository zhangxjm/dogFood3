import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/utils/api'

export const useUserStore = defineStore(
  'user',
  () => {
    const token = ref('')
    const refreshToken = ref('')
    const user = ref(null)

    const isLoggedIn = computed(() => !!token.value)
    const isAdmin = computed(() => user.value?.is_admin || user.value?.is_staff)

    async function login(username, password) {
      const response = await api.post('/api/auth/login/', {
        username,
        password,
      })
      const data = response.data
      token.value = data.access
      refreshToken.value = data.refresh
      user.value = data.user
      return data
    }

    async function register(userData) {
      const response = await api.post('/api/auth/register/', userData)
      const data = response.data
      token.value = data.access
      refreshToken.value = data.refresh
      user.value = data.user
      return data
    }

    async function fetchUserInfo() {
      const response = await api.get('/api/users/me/')
      user.value = response.data
      return response.data
    }

    async function updateUserInfo(data) {
      const response = await api.patch('/api/users/me/', data)
      user.value = response.data
      return response.data
    }

    function logout() {
      token.value = ''
      refreshToken.value = ''
      user.value = null
    }

    return {
      token,
      refreshToken,
      user,
      isLoggedIn,
      isAdmin,
      login,
      register,
      fetchUserInfo,
      updateUserInfo,
      logout,
    }
  },
  {
    persist: {
      key: 'foodie-user',
      storage: localStorage,
      paths: ['token', 'refreshToken', 'user'],
    },
  }
)
