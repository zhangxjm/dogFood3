import request from '@/utils/request'

export const login = (username, password) => {
  return request.post('/auth/login', { username, password })
}

export const logout = () => {
  return request.post('/auth/logout')
}

export const getInfo = () => {
  return request.get('/auth/me')
}

export const getDashboardStats = () => {
  return request.get('/admin/stats')
}

export const getProducts = (params) => {
  return request.get('/admin/products', { params })
}

export const getPendingProducts = (params) => {
  return request.get('/admin/products/pending', { params })
}

export const getProductDetail = (id) => {
  return request.get(`/admin/products/${id}`)
}

export const approveProduct = (id) => {
  return request.post(`/admin/products/${id}/approve`)
}

export const rejectProduct = (id, reason) => {
  return request.post(`/admin/products/${id}/reject`, { reason })
}

export const offlineProduct = (id, reason) => {
  return request.post(`/admin/products/${id}/offline`, { reason })
}

export const getUsers = (params) => {
  return request.get('/admin/users', { params })
}

export const getUserDetail = (id) => {
  return request.get(`/admin/users/${id}`)
}

export const banUser = (id, reason) => {
  return request.post(`/admin/users/${id}/ban`, { reason })
}

export const unbanUser = (id) => {
  return request.post(`/admin/users/${id}/unban`)
}

export const getCategories = (params) => {
  return request.get('/admin/categories', { params })
}

export const createCategory = (data) => {
  return request.post('/admin/categories', data)
}

export const updateCategory = (id, data) => {
  return request.put(`/admin/categories/${id}`, data)
}

export const deleteCategory = (id) => {
  return request.delete(`/admin/categories/${id}`)
}

export const getTransactions = (params) => {
  return request.get('/admin/transactions', { params })
}
