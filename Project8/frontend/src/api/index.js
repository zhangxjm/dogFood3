import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    const userStore = useUserStore()
    
    if (error.response) {
      const { status, data } = error.response
      
      switch (status) {
        case 401:
          ElMessage.error('登录已过期，请重新登录')
          userStore.logout()
          window.location.href = '/login'
          break
        case 403:
          ElMessage.error(data.message || '权限不足')
          break
        case 404:
          ElMessage.error(data.message || '资源不存在')
          break
        case 500:
          ElMessage.error(data.message || '服务器错误')
          break
        default:
          ElMessage.error(data.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请稍后重试')
    }
    
    return Promise.reject(error)
  }
)

export const authApi = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  refresh: () => api.post('/auth/refresh'),
  getProfile: () => api.get('/auth/profile'),
  updateProfile: (data) => api.put('/auth/profile', data),
  changePassword: (data) => api.post('/auth/change-password', data)
}

export const userApi = {
  getInfo: () => api.get('/user/info'),
  updateInfo: (data) => api.put('/user/info', data),
  getStats: () => api.get('/user/stats'),
  getPublicProfile: (userId) => api.get(`/user/${userId}`)
}

export const categoryApi = {
  getAll: (params) => api.get('/categories/', { params }),
  getDetail: (id) => api.get(`/categories/${id}`),
  create: (data) => api.post('/categories/', data),
  update: (id, data) => api.put(`/categories/${id}`, data),
  delete: (id) => api.delete(`/categories/${id}`)
}

export const jobApi = {
  getList: (params) => api.get('/jobs/', { params }),
  getDetail: (id) => api.get(`/jobs/${id}`),
  getHot: (params) => api.get('/jobs/hot', { params }),
  getRecommended: (params) => api.get('/jobs/recommended', { params }),
  create: (data) => api.post('/jobs/', data),
  update: (id, data) => api.put(`/jobs/${id}`, data),
  delete: (id) => api.delete(`/jobs/${id}`),
  getMyJobs: (params) => api.get('/jobs/my', { params }),
  getStats: (id) => api.get(`/jobs/${id}/stats`)
}

export const resumeApi = {
  getMy: () => api.get('/resume/'),
  save: (data) => api.post('/resume/', data),
  getPublic: (userId) => api.get(`/resume/${userId}`),
  preview: (applicationId) => api.get('/resume/preview', { params: { application_id: applicationId } })
}

export const applicationApi = {
  getList: (params) => api.get('/applications/', { params }),
  getDetail: (id) => api.get(`/applications/${id}`),
  create: (data) => api.post('/applications/', data),
  accept: (id) => api.post(`/applications/${id}/accept`),
  reject: (id, data) => api.post(`/applications/${id}/reject`, data),
  start: (id) => api.post(`/applications/${id}/start`),
  complete: (id) => api.post(`/applications/${id}/complete`),
  cancel: (id) => api.post(`/applications/${id}/cancel`)
}

export const favoriteApi = {
  getList: (params) => api.get('/favorites/', { params }),
  check: (jobId) => api.get(`/favorites/check/${jobId}`),
  toggle: (jobId) => api.post('/favorites/', { job_id: jobId }),
  delete: (id) => api.delete(`/favorites/${id}`),
  deleteByJob: (jobId) => api.delete(`/favorites/job/${jobId}`)
}

export const reviewApi = {
  getList: (params) => api.get('/reviews/', { params }),
  getDetail: (id) => api.get(`/reviews/${id}`),
  create: (data) => api.post('/reviews/', data),
  update: (id, data) => api.put(`/reviews/${id}`, data),
  reply: (id, data) => api.post(`/reviews/${id}/reply`, data),
  getMy: (params) => api.get('/reviews/my', { params }),
  getStats: (jobId) => api.get(`/reviews/stats/${jobId}`)
}

export const uploadApi = {
  uploadImage: (file, folder = 'avatars') => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('folder', folder)
    return api.post('/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  uploadAvatar: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/upload/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  uploadResumeFile: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/upload/resume', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  uploadJobImage: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/upload/job-image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export default {
  auth: authApi,
  user: userApi,
  category: categoryApi,
  job: jobApi,
  resume: resumeApi,
  application: applicationApi,
  favorite: favoriteApi,
  review: reviewApi,
  upload: uploadApi
}
