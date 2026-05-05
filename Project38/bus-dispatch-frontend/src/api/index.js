import request from '@/utils/request'

export function getVehiclePage(params) {
  return request({
    url: '/vehicle/page',
    method: 'get',
    params
  })
}

export function getVehicleList(params) {
  return request({
    url: '/vehicle/list',
    method: 'get',
    params
  })
}

export function getVehicleById(id) {
  return request({
    url: `/vehicle/${id}`,
    method: 'get'
  })
}

export function addVehicle(data) {
  return request({
    url: '/vehicle',
    method: 'post',
    data
  })
}

export function updateVehicle(data) {
  return request({
    url: '/vehicle',
    method: 'put',
    data
  })
}

export function deleteVehicle(id) {
  return request({
    url: `/vehicle/${id}`,
    method: 'delete'
  })
}

export function getMyDispatchRequests(params) {
  return request({
    url: '/dispatch/my',
    method: 'get',
    params
  })
}

export function getPendingApprovals(params) {
  return request({
    url: '/dispatch/approve',
    method: 'get',
    params
  })
}

export function getAllDispatchRequests(params) {
  return request({
    url: '/dispatch/all',
    method: 'get',
    params
  })
}

export function getDispatchRequestById(id) {
  return request({
    url: `/dispatch/${id}`,
    method: 'get'
  })
}

export function createDispatchRequest(data) {
  return request({
    url: '/dispatch',
    method: 'post',
    data
  })
}

export function updateDispatchRequest(data) {
  return request({
    url: '/dispatch',
    method: 'put',
    data
  })
}

export function submitDispatchRequest(id) {
  return request({
    url: `/dispatch/submit/${id}`,
    method: 'post'
  })
}

export function approveDispatchRequest(id, data) {
  return request({
    url: `/dispatch/approve/${id}`,
    method: 'post',
    data
  })
}

export function rejectDispatchRequest(id, data) {
  return request({
    url: `/dispatch/reject/${id}`,
    method: 'post',
    data
  })
}

export function cancelDispatchRequest(id) {
  return request({
    url: `/dispatch/cancel/${id}`,
    method: 'post'
  })
}

export function completeDispatchRequest(id, data) {
  return request({
    url: `/dispatch/complete/${id}`,
    method: 'post',
    data
  })
}

export function getUsagePage(params) {
  return request({
    url: '/usage/page',
    method: 'get',
    params
  })
}

export function getUsageById(id) {
  return request({
    url: `/usage/${id}`,
    method: 'get'
  })
}

export function addUsage(data) {
  return request({
    url: '/usage',
    method: 'post',
    data
  })
}

export function updateUsage(data) {
  return request({
    url: '/usage',
    method: 'put',
    data
  })
}

export function deleteUsage(id) {
  return request({
    url: `/usage/${id}`,
    method: 'delete'
  })
}

export function getFuelPage(params) {
  return request({
    url: '/fuel/page',
    method: 'get',
    params
  })
}

export function getFuelById(id) {
  return request({
    url: `/fuel/${id}`,
    method: 'get'
  })
}

export function addFuel(data) {
  return request({
    url: '/fuel',
    method: 'post',
    data
  })
}

export function updateFuel(data) {
  return request({
    url: '/fuel',
    method: 'put',
    data
  })
}

export function deleteFuel(id) {
  return request({
    url: `/fuel/${id}`,
    method: 'delete'
  })
}

export function getMaintenancePage(params) {
  return request({
    url: '/maintenance/page',
    method: 'get',
    params
  })
}

export function getMaintenanceById(id) {
  return request({
    url: `/maintenance/${id}`,
    method: 'get'
  })
}

export function addMaintenance(data) {
  return request({
    url: '/maintenance',
    method: 'post',
    data
  })
}

export function updateMaintenance(data) {
  return request({
    url: '/maintenance',
    method: 'put',
    data
  })
}

export function deleteMaintenance(id) {
  return request({
    url: `/maintenance/${id}`,
    method: 'delete'
  })
}

export function getUserPage(params) {
  return request({
    url: '/user/page',
    method: 'get',
    params
  })
}

export function getUserList() {
  return request({
    url: '/user/list',
    method: 'get'
  })
}

export function getUserById(id) {
  return request({
    url: `/user/${id}`,
    method: 'get'
  })
}

export function addUser(data) {
  return request({
    url: '/user',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/user',
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/user/${id}`,
    method: 'delete'
  })
}

export function resetUserPassword(id) {
  return request({
    url: `/user/resetPassword/${id}`,
    method: 'put'
  })
}

export function getLogPage(params) {
  return request({
    url: '/log/page',
    method: 'get',
    params
  })
}

export function getLogById(id) {
  return request({
    url: `/log/${id}`,
    method: 'get'
  })
}

export function deleteLog(id) {
  return request({
    url: `/log/${id}`,
    method: 'delete'
  })
}

export function clearLog() {
  return request({
    url: '/log/clear',
    method: 'delete'
  })
}

export const getVehicles = getVehiclePage
export const getFuelRecords = getFuelPage
export const createFuelRecord = addFuel
export const getMaintenanceRecords = getMaintenancePage
export const createMaintenanceRecord = addMaintenance
export const getUsageRecords = getUsagePage
export const getOperationLogs = getLogPage
export const getUsers = getUserPage
export const createUser = addUser
