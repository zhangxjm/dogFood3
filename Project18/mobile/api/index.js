import { get, post, put, del, uploadFile } from '@/utils/request'

export const auth = {
  login: (data) => post('/api/auth/login', data),
  register: (data) => post('/api/auth/register', data),
  getProfile: () => get('/api/auth/profile'),
  updateProfile: (data) => put('/api/auth/profile', data),
  changePassword: (data) => put('/api/auth/password', data)
}

export const product = {
  getList: (params) => get('/api/products', params),
  getDetail: (id) => get(`/api/products/${id}`),
  create: (data) => post('/api/products', data),
  update: (id, data) => put(`/api/products/${id}`, data),
  delete: (id) => del(`/api/products/${id}`),
  getRecommended: (params) => get('/api/products/recommended', params),
  getLatest: (params) => get('/api/products/latest', params)
}

export const category = {
  getList: (params) => get('/api/categories', params),
  getTree: () => get('/api/categories/tree'),
  getDetail: (id) => get(`/api/categories/${id}`)
}

export const user = {
  getInfo: (id) => get(`/api/users/${id}`),
  getProducts: (id, params) => get(`/api/users/${id}/products`, params),
  getMyProducts: (params) => get('/api/users/me/my-products', params),
  getMyPurchases: (params) => get('/api/users/me/my-purchases', params),
  getMySales: (params) => get('/api/users/me/my-sales', params),
  getStatistics: () => get('/api/users/me/statistics')
}

export const favorite = {
  getList: (params) => get('/api/favorites', params),
  check: (productId) => get(`/api/favorites/check/${productId}`),
  toggle: (data) => post('/api/favorites', data),
  remove: (productId) => del(`/api/favorites/${productId}`),
  batchRemove: (data) => del('/api/favorites/batch', data)
}

export const chat = {
  getSessions: (params) => get('/api/chats/sessions', params),
  getMessages: (sessionId, params) => get(`/api/chats/sessions/${sessionId}/messages`, params),
  createSession: (data) => post('/api/chats/sessions', data),
  sendMessage: (sessionId, data) => post(`/api/chats/sessions/${sessionId}/messages`, data),
  markRead: (sessionId) => post(`/api/chats/sessions/${sessionId}/read`),
  getUnreadCount: () => get('/api/chats/unread-count')
}

export const transaction = {
  create: (data) => post('/api/transactions', data),
  getDetail: (id) => get(`/api/transactions/${id}`),
  getList: (params) => get('/api/transactions', params),
  pay: (id) => post(`/api/transactions/${id}/pay`),
  cancel: (id, data) => post(`/api/transactions/${id}/cancel`, data),
  confirm: (id) => post(`/api/transactions/${id}/confirm`),
  ship: (id) => post(`/api/transactions/${id}/ship`)
}

export const search = {
  products: (params) => get('/api/search/products', params),
  suggestions: (params) => get('/api/search/suggestions', params),
  hotKeywords: (params) => get('/api/search/hot-keywords', params),
  nearby: (params) => get('/api/search/nearby', params)
}

export const upload = {
  image: (filePath) => uploadFile(filePath, '/api/upload/image'),
  avatar: (filePath) => uploadFile(filePath, '/api/upload/avatar')
}

export default {
  auth,
  product,
  category,
  user,
  favorite,
  chat,
  transaction,
  search,
  upload
}
