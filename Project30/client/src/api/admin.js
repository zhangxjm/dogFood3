import request from '@/utils/request'

export const getDashboard = () => {
  return request.get('/admin/dashboard')
}

export const getUsers = (params) => {
  return request.get('/admin/users', { params })
}

export const updateUserStatus = (id, status) => {
  return request.put(`/admin/users/${id}/status`, { status })
}

export const updateUserRole = (id, role) => {
  return request.put(`/admin/users/${id}/role`, { role })
}

export const getCategories = () => {
  return request.get('/admin/categories')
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

export const getOrdersAudit = (params) => {
  return request.get('/admin/orders/audit', { params })
}
