import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userId = ref<number>(parseInt(localStorage.getItem('userId') || '0'))
  const username = ref<string>(localStorage.getItem('username') || '')
  const realName = ref<string>(localStorage.getItem('realName') || '')
  const role = ref<number>(parseInt(localStorage.getItem('role') || '2'))
  const classId = ref<number>(parseInt(localStorage.getItem('classId') || '0'))
  const avatar = ref<string>(localStorage.getItem('avatar') || '')

  const login = async (username: string, password: string) => {
    const res = await loginApi({ username, password })
    if (res.code === 200) {
      const data = res.data
      token.value = data.token
      userId.value = data.userId
      username.value = data.username
      realName.value = data.realName
      role.value = data.role
      classId.value = data.classId || 0
      avatar.value = data.avatar || ''

      localStorage.setItem('token', data.token)
      localStorage.setItem('userId', data.userId.toString())
      localStorage.setItem('username', data.username)
      localStorage.setItem('realName', data.realName)
      localStorage.setItem('role', data.role.toString())
      localStorage.setItem('classId', (data.classId || 0).toString())
      localStorage.setItem('avatar', data.avatar || '')

      return true
    }
    throw new Error(res.message || '登录失败')
  }

  const logout = () => {
    token.value = ''
    userId.value = 0
    username.value = ''
    realName.value = ''
    role.value = 2
    classId.value = 0
    avatar.value = ''

    localStorage.removeItem('token')
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('realName')
    localStorage.removeItem('role')
    localStorage.removeItem('classId')
    localStorage.removeItem('avatar')
  }

  const getRoleName = () => {
    switch (role.value) {
      case 0:
        return '管理员'
      case 1:
        return '老师'
      case 2:
        return '家长'
      default:
        return '未知'
    }
  }

  return {
    token,
    userId,
    username,
    realName,
    role,
    classId,
    avatar,
    login,
    logout,
    getRoleName
  }
})