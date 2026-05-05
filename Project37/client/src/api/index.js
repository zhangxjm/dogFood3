import request from '@/utils/request'

export function getDashboardStats() {
  return request({
    url: '/stats/dashboard',
    method: 'get'
  })
}

export function getOrderStats(params) {
  return request({
    url: '/stats/orders',
    method: 'get',
    params
  })
}

export function getSubscriptionStats() {
  return request({
    url: '/stats/subscriptions',
    method: 'get'
  })
}

export function getPackages(params) {
  return request({
    url: '/packages',
    method: 'get',
    params
  })
}

export function getPackageById(id) {
  return request({
    url: `/packages/${id}`,
    method: 'get'
  })
}

export function createPackage(data) {
  return request({
    url: '/packages',
    method: 'post',
    data
  })
}

export function updatePackage(id, data) {
  return request({
    url: `/packages/${id}`,
    method: 'put',
    data
  })
}

export function deletePackage(id) {
  return request({
    url: `/packages/${id}`,
    method: 'delete'
  })
}

export function getMySubscriptions(params) {
  return request({
    url: '/subscriptions/my',
    method: 'get',
    params
  })
}

export function createSubscription(data) {
  return request({
    url: '/subscriptions',
    method: 'post',
    data
  })
}

export function getMySubscriptionById(id) {
  return request({
    url: `/subscriptions/my/${id}`,
    method: 'get'
  })
}

export function updateSubscriptionStatus(id, data) {
  return request({
    url: `/subscriptions/my/${id}/status`,
    method: 'put',
    data
  })
}

export function getAllSubscriptions(params) {
  return request({
    url: '/subscriptions',
    method: 'get',
    params
  })
}

export function getMyOrders(params) {
  return request({
    url: '/orders/my',
    method: 'get',
    params
  })
}

export function createOrder(data) {
  return request({
    url: '/orders',
    method: 'post',
    data
  })
}

export function getMyOrderById(id) {
  return request({
    url: `/orders/my/${id}`,
    method: 'get'
  })
}

export function updateMyOrderStatus(id, data) {
  return request({
    url: `/orders/my/${id}/status`,
    method: 'put',
    data
  })
}

export function getAllOrders(params) {
  return request({
    url: '/orders',
    method: 'get',
    params
  })
}

export function adminUpdateOrderStatus(id, data) {
  return request({
    url: `/orders/${id}/status`,
    method: 'put',
    data
  })
}

export function getDeliveries(params) {
  return request({
    url: '/deliveries',
    method: 'get',
    params
  })
}

export function createDelivery(data) {
  return request({
    url: '/deliveries',
    method: 'post',
    data
  })
}

export function getDeliveryById(id) {
  return request({
    url: `/deliveries/${id}`,
    method: 'get'
  })
}

export function updateDelivery(id, data) {
  return request({
    url: `/deliveries/${id}`,
    method: 'put',
    data
  })
}

export function deleteDelivery(id) {
  return request({
    url: `/deliveries/${id}`,
    method: 'delete'
  })
}

export function getSnacks(params) {
  return request({
    url: '/snacks',
    method: 'get',
    params
  })
}

export function getSnackCategories() {
  return request({
    url: '/snacks/categories',
    method: 'get'
  })
}

export function getSnackById(id) {
  return request({
    url: `/snacks/${id}`,
    method: 'get'
  })
}

export function createSnack(data) {
  return request({
    url: '/snacks',
    method: 'post',
    data
  })
}

export function updateSnack(id, data) {
  return request({
    url: `/snacks/${id}`,
    method: 'put',
    data
  })
}

export function deleteSnack(id) {
  return request({
    url: `/snacks/${id}`,
    method: 'delete'
  })
}

export function getUsers(params) {
  return request({
    url: '/users',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

export function updateUser(id, data) {
  return request({
    url: `/users/${id}`,
    method: 'put',
    data
  })
}

export function resetUserPassword(id, data) {
  return request({
    url: `/users/${id}/reset-password`,
    method: 'post',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}
