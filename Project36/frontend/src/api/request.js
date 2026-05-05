import axios from 'axios'
import { ElMessage } from 'element-plus'

const getToken = () => {
  return localStorage.getItem('token')
}

const clearAuth = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('admin')
}

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

request.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.success) {
      return res
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  (error) => {
    const message = error.response?.data?.message || error.message || '网络错误'
    
    if (error.response?.status === 401) {
      clearAuth()
      window.location.href = '/login'
      ElMessage.error('登录已过期，请重新登录')
    } else {
      ElMessage.error(message)
    }
    
    return Promise.reject(error)
  }
)

export default request
