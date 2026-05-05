import request from '../utils/request'

export function login(username, password) {
  return request.post('/employee/login', null, {
    params: { username, password }
  })
}

export function getPackagePage(pageNum, pageSize, status, keyword) {
  return request.get('/package/page', {
    params: { pageNum, pageSize, status, keyword }
  })
}

export function getPackageById(id) {
  return request.get(`/package/${id}`)
}

export function getPackageByCode(pickupCode) {
  return request.get(`/package/code/${pickupCode}`)
}

export function createPackage(data) {
  return request.post('/package/in-storage', data)
}

export function updatePackage(id, data) {
  return request.put(`/package/${id}`, data)
}

export function deletePackage(id) {
  return request.delete(`/package/${id}`)
}

export function pickup(pickupCode, pickupPersonName, pickupPersonPhone, idCardNumber) {
  return request.post('/package/pickup', null, {
    params: { pickupCode, pickupPersonName, pickupPersonPhone, idCardNumber }
  })
}

export function getPickupRecords(pageNum, pageSize, keyword) {
  return request.get('/pickup-record/page', {
    params: { pageNum, pageSize, keyword }
  })
}

export function getRetentionPackages(warningDays) {
  return request.get('/package/retention', {
    params: { warningDays }
  })
}

export function getExpiredPackages() {
  return request.get('/package/expired')
}

export function markAsExpired(id) {
  return request.post(`/package/mark-expired/${id}`)
}

export function calculateFreight(expressCompany, weight, packageType) {
  return request.post('/freight/calculate', null, {
    params: { expressCompany, weight, packageType }
  })
}

export function getCompanies() {
  return request.get('/freight/companies')
}

export function getTodayStatistics() {
  return request.get('/statistics/today')
}

export function getDashboardStats() {
  return request.get('/statistics/dashboard')
}

export function getEmployeePage(pageNum, pageSize, keyword) {
  return request.get('/employee/page', {
    params: { pageNum, pageSize, keyword }
  })
}

export function getEmployeeById(id) {
  return request.get(`/employee/${id}`)
}

export function createEmployee(data) {
  return request.post('/employee', data)
}

export function updateEmployee(id, data) {
  return request.put(`/employee/${id}`, data)
}

export function deleteEmployee(id) {
  return request.delete(`/employee/${id}`)
}

export function resetPassword(id, newPassword) {
  return request.post(`/employee/reset-password/${id}`, null, {
    params: { newPassword }
  })
}
