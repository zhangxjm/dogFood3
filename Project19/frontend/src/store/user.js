import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))
  const roles = ref(JSON.parse(localStorage.getItem('roles') || '[]'))

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => roles.value.includes('ADMIN'))
  const isManager = computed(() => roles.value.includes('ADMIN') || roles.value.includes('MANAGER'))

  function setToken(newToken) {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  function setUser(newUser) {
    user.value = newUser
    localStorage.setItem('user', JSON.stringify(newUser))
  }

  function setRoles(newRoles) {
    roles.value = newRoles
    localStorage.setItem('roles', JSON.stringify(newRoles))
  }

  function logout() {
    token.value = ''
    user.value = {}
    roles.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    localStorage.removeItem('roles')
  }

  return {
    token,
    user,
    roles,
    isLoggedIn,
    isAdmin,
    isManager,
    setToken,
    setUser,
    setRoles,
    logout
  }
})
