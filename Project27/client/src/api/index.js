import request from '@/utils/request'

export const authApi = {
  login: (data) => request.post('/auth/login', data),
  getProfile: () => request.get('/auth/profile'),
  changePassword: (data) => request.put('/auth/change-password', data)
}

export const serviceApi = {
  getAll: (params) => request.get('/services', { params }),
  getById: (id) => request.get(`/services/${id}`),
  create: (data) => request.post('/services', data),
  update: (id, data) => request.put(`/services/${id}`, data),
  delete: (id) => request.delete(`/services/${id}`)
}

export const technicianApi = {
  getAll: (params) => request.get('/technicians', { params }),
  getById: (id) => request.get(`/technicians/${id}`),
  create: (data) => request.post('/technicians', data),
  update: (id, data) => request.put(`/technicians/${id}`, data),
  delete: (id) => request.delete(`/technicians/${id}`)
}

export const scheduleApi = {
  getAll: (params) => request.get('/schedules', { params }),
  create: (data) => request.post('/schedules', data),
  batchCreate: (data) => request.post('/schedules/batch', data),
  update: (id, data) => request.put(`/schedules/${id}`, data),
  delete: (id) => request.delete(`/schedules/${id}`)
}

export const memberApi = {
  getAll: (params) => request.get('/members', { params }),
  getById: (id) => request.get(`/members/${id}`),
  getByPhone: (phone) => request.get(`/members/phone/${phone}`),
  create: (data) => request.post('/members', data),
  update: (id, data) => request.put(`/members/${id}`, data),
  recharge: (id, data) => request.post(`/members/${id}/recharge`, data),
  updatePoints: (id, data) => request.post(`/members/${id}/points`, data),
  delete: (id) => request.delete(`/members/${id}`),
  getRecords: (id, params) => request.get(`/consumptions/member/${id}`, { params })
}

export const appointmentApi = {
  getAll: (params) => request.get('/appointments', { params }),
  getById: (id) => request.get(`/appointments/${id}`),
  create: (data) => request.post('/appointments', data),
  updateStatus: (id, data) => request.put(`/appointments/${id}/status`, data),
  cancel: (id, data) => request.post(`/appointments/${id}/cancel`, data)
}

export const consumptionApi = {
  getAll: (params) => request.get('/consumptions', { params }),
  getById: (id) => request.get(`/consumptions/${id}`),
  create: (data) => request.post('/consumptions', data)
}

export const statisticsApi = {
  getDashboard: () => request.get('/statistics/dashboard'),
  getRevenue: (params) => request.get('/statistics/revenue', { params }),
  getServices: (params) => request.get('/statistics/services', { params }),
  getTechnicians: (params) => request.get('/statistics/technicians', { params }),
  getMembers: () => request.get('/statistics/members'),
  getAppointmentsTrend: (params) => request.get('/statistics/appointments-trend', { params })
}
