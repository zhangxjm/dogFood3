import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const API_PREFIX = '/api/v1'

const api = axios.create({
  baseURL: API_PREFIX,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    const token = userStore.token
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    const response = error.response
    if (response) {
      switch (response.status) {
        case 401:
          const userStore = useUserStore()
          userStore.logout()
          ElMessage.error('登录已过期，请重新登录')
          break
        case 403:
          ElMessage.error('权限不足')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 400:
          ElMessage.error(response.data?.detail || '请求参数错误')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(response.data?.detail || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default api

export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => {
    const formData = new URLSearchParams()
    formData.append('username', data.username)
    formData.append('password', data.password)
    return api.post('/auth/login', formData, {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    })
  },
  getCurrentUser: () => api.get('/auth/me'),
  logout: () => api.post('/auth/logout')
}

export const userApi = {
  getUser: (userId) => api.get(`/users/${userId}`),
  updateUser: (data) => api.put('/users/me', data),
  changePassword: (oldPassword, newPassword) => api.put('/users/me/password', null, {
    params: { old_password: oldPassword, new_password: newPassword }
  })
}

export const poetryApi = {
  list: (params) => api.get('/poetries', { params }),
  getById: (id) => api.get(`/poetries/${id}`),
  getHot: (limit = 10) => api.get('/poetries/recommend/hot', { params: { limit } }),
  getLatest: (limit = 10) => api.get('/poetries/recommend/latest', { params: { limit } }),
  getMyPoems: (params) => api.get('/poetries/user/my-poems', { params }),
  getMyFavorites: (params) => api.get('/poetries/user/my-favorites', { params })
}

export const submissionApi = {
  create: (data) => api.post('/submissions', data),
  list: (params) => api.get('/submissions', { params }),
  getById: (id) => api.get(`/submissions/${id}`),
  update: (id, data) => api.put(`/submissions/${id}`, data),
  delete: (id) => api.delete(`/submissions/${id}`)
}

export const reviewApi = {
  listSubmissions: (params) => api.get('/reviews/submissions', { params }),
  getSubmission: (id) => api.get(`/reviews/submissions/${id}`),
  approve: (data) => api.post('/reviews/approve', data),
  getHistory: (params) => api.get('/reviews/history', { params })
}

export const interactionApi = {
  toggleLike: (poetryId) => api.post(`/interactions/likes/${poetryId}`),
  checkLike: (poetryId) => api.get(`/interactions/likes/check/${poetryId}`),
  toggleFavorite: (poetryId) => api.post(`/interactions/favorites/${poetryId}`),
  checkFavorite: (poetryId) => api.get(`/interactions/favorites/check/${poetryId}`),
  createComment: (data) => api.post('/interactions/comments', data),
  getPoetryComments: (poetryId, params) => api.get(`/interactions/comments/poetry/${poetryId}`, { params }),
  deleteComment: (commentId) => api.delete(`/interactions/comments/${commentId}`)
}

export const adminApi = {
  getDynasties: () => api.get('/admin/dynasties/all'),
  createDynasty: (data) => api.post('/admin/dynasties', data),
  updateDynasty: (id, data) => api.put(`/admin/dynasties/${id}`, data),
  deleteDynasty: (id) => api.delete(`/admin/dynasties/${id}`),
  
  getAuthors: (params) => api.get('/admin/authors', { params }),
  getAllAuthors: (dynastyId) => api.get('/admin/authors/all', { params: { dynasty_id: dynastyId } }),
  createAuthor: (data) => api.post('/admin/authors', data),
  updateAuthor: (id, data) => api.put(`/admin/authors/${id}`, data),
  deleteAuthor: (id) => api.delete(`/admin/authors/${id}`),
  
  getCategories: () => api.get('/admin/categories/all'),
  createCategory: (data) => api.post('/admin/categories', data),
  updateCategory: (id, data) => api.put(`/admin/categories/${id}`, data),
  deleteCategory: (id) => api.delete(`/admin/categories/${id}`),
  
  getUsers: (params) => api.get('/admin/users', { params }),
  toggleUserActive: (userId) => api.put(`/admin/users/${userId}/toggle-active`),
  makeAdmin: (userId, isAdmin) => api.put(`/admin/users/${userId}/make-admin`, null, {
    params: { is_admin: isAdmin }
  }),
  
  updatePoetry: (id, data) => api.put(`/admin/poetries/${id}`, data),
  deletePoetry: (id) => api.delete(`/admin/poetries/${id}`),
  togglePoetryPublish: (id) => api.put(`/admin/poetries/${id}/toggle-publish`),
  
  getComments: (params) => api.get('/admin/comments', { params }),
  deleteComment: (id) => api.delete(`/admin/comments/${id}`)
}
