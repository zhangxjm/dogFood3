import request from './request'

export const authApi = {
  login: (username, password) => request.post('/auth/login', { username, password }),
  register: (data) => request.post('/auth/register', data)
}

export const studioApi = {
  getList: () => request.get('/studios'),
  getDetail: (id) => request.get(`/studios/${id}`),
  create: (data) => request.post('/studios', data),
  update: (id, data) => request.put(`/studios/${id}`, data),
  delete: (id) => request.delete(`/studios/${id}`)
}

export const teacherApi = {
  getList: () => request.get('/teachers'),
  getDetail: (id) => request.get(`/teachers/${id}`),
  create: (data) => request.post('/teachers', data),
  update: (id, data) => request.put(`/teachers/${id}`, data),
  delete: (id) => request.delete(`/teachers/${id}`)
}

export const studentApi = {
  getList: () => request.get('/students'),
  getDetail: (id) => request.get(`/students/${id}`),
  create: (data) => request.post('/students', data),
  update: (id, data) => request.put(`/students/${id}`, data),
  recharge: (id, hours) => request.put(`/students/${id}/recharge`, { hours }),
  delete: (id) => request.delete(`/students/${id}`)
}

export const courseApi = {
  getList: () => request.get('/courses'),
  getDetail: (id) => request.get(`/courses/${id}`),
  create: (data) => request.post('/courses', data),
  update: (id, data) => request.put(`/courses/${id}`, data),
  delete: (id) => request.delete(`/courses/${id}`)
}

export const bookingApi = {
  getList: (params) => request.get('/bookings', { params }),
  getDetail: (id) => request.get(`/bookings/${id}`),
  create: (data) => request.post('/bookings', data),
  update: (id, data) => request.put(`/bookings/${id}`, data),
  confirm: (id) => request.put(`/bookings/${id}/confirm`),
  cancel: (id) => request.put(`/bookings/${id}/cancel`),
  delete: (id) => request.delete(`/bookings/${id}`)
}

export const checkInApi = {
  getList: (params) => request.get('/checkins', { params }),
  getDetail: (id) => request.get(`/checkins/${id}`),
  create: (data) => request.post('/checkins', data),
  checkout: (id) => request.put(`/checkins/${id}/checkout`),
  delete: (id) => request.delete(`/checkins/${id}`)
}

export const artworkApi = {
  getList: (params) => request.get('/artworks', { params }),
  getDetail: (id) => request.get(`/artworks/${id}`),
  create: (data) => request.post('/artworks', data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  update: (id, data) => request.put(`/artworks/${id}`, data, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  delete: (id) => request.delete(`/artworks/${id}`)
}

export const statsApi = {
  getDashboard: () => request.get('/stats/dashboard'),
  getHours: (params) => request.get('/stats/hours', { params }),
  getPopularCourses: () => request.get('/stats/courses-popular'),
  getTeachersPerformance: () => request.get('/stats/teachers-performance'),
  getMonthlyRevenue: (year) => request.get('/stats/monthly-revenue', { params: { year } })
}
