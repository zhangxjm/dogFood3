import request from '../utils/request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  register: (data) => request.post('/auth/register', data),
  getCurrentUser: () => request.get('/auth/me'),
  updateProfile: (data) => request.put('/auth/profile', data),
  changePassword: (data) => request.put('/auth/password', data)
}

export const userApi = {
  getList: (params) => request.get('/users', { params }),
  getById: (id) => request.get(`/users/${id}`),
  create: (data) => request.post('/users', data),
  update: (id, data) => request.put(`/users/${id}`, data),
  delete: (id) => request.delete(`/users/${id}`),
  resetPassword: (id, data) => request.post(`/users/${id}/reset-password`, data)
}

export const petApi = {
  getMyPets: () => request.get('/pets/my'),
  getList: (params) => request.get('/pets', { params }),
  getById: (id) => request.get(`/pets/${id}`),
  create: (data) => request.post('/pets', data),
  update: (id, data) => request.put(`/pets/${id}`, data),
  delete: (id) => request.delete(`/pets/${id}`)
}

export const roomApi = {
  getList: (params) => request.get('/rooms', { params }),
  getAvailable: () => request.get('/rooms/available'),
  getById: (id) => request.get(`/rooms/${id}`),
  create: (data) => request.post('/rooms', data),
  update: (id, data) => request.put(`/rooms/${id}`, data),
  delete: (id) => request.delete(`/rooms/${id}`),
  updateStatus: (id, data) => request.put(`/rooms/${id}/status`, data)
}

export const bookingApi = {
  getMyBookings: (params) => request.get('/bookings/my', { params }),
  getList: (params) => request.get('/bookings', { params }),
  getById: (id) => request.get(`/bookings/${id}`),
  create: (data) => request.post('/bookings', data),
  updateStatus: (id, data) => request.put(`/bookings/${id}/status`, data),
  cancel: (id) => request.post(`/bookings/${id}/cancel`)
}

export const feedingRecordApi = {
  getByBooking: (bookingId) => request.get(`/feeding-records/booking/${bookingId}`),
  create: (data) => request.post('/feeding-records', data),
  update: (id, data) => request.put(`/feeding-records/${id}`, data),
  delete: (id) => request.delete(`/feeding-records/${id}`)
}

export const orderApi = {
  getStatistics: (params) => request.get('/orders/statistics', { params }),
  getMyOrders: (params) => request.get('/orders/my', { params }),
  getList: (params) => request.get('/orders', { params }),
  getById: (id) => request.get(`/orders/${id}`),
  createFromBooking: (data) => request.post('/orders/from-booking', data),
  pay: (id, data) => request.post(`/orders/${id}/pay`, data),
  updateStatus: (id, data) => request.put(`/orders/${id}/status`, data)
}
