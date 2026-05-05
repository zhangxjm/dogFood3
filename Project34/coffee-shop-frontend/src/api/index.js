import request from '@/utils/request'

export function getCategories() {
  return request.get('/category/list')
}

export function saveCategory(data) {
  return request.post('/category/save', data)
}

export function deleteCategory(id) {
  return request.delete(`/category/${id}`)
}

export function getProducts() {
  return request.get('/product/list')
}

export function getProductsByCategory(categoryId) {
  return request.get(`/product/category/${categoryId}`)
}

export function saveProduct(data) {
  return request.post('/product/save', data)
}

export function deleteProduct(id) {
  return request.delete(`/product/${id}`)
}

export function createOrder(data) {
  return request.post('/order/create', data)
}

export function payOrder(orderId, paymentMethod, receivedAmount) {
  return request.post(`/order/pay/${orderId}`, null, {
    params: { paymentMethod, receivedAmount }
  })
}

export function getOrderDetail(id) {
  return request.get(`/order/${id}`)
}

export function getTodayOrders() {
  return request.get('/order/today')
}

export function getOrdersByDate(date) {
  return request.get(`/order/date/${date}`)
}

export function getTodayStatistics() {
  return request.get('/order/statistics/today')
}

export function getMembers() {
  return request.get('/member/list')
}

export function getMemberByPhone(phone) {
  return request.get(`/member/phone/${phone}`)
}

export function saveMember(data) {
  return request.post('/member/save', data)
}

export function deleteMember(id) {
  return request.delete(`/member/${id}`)
}

export function rechargeMember(memberId, amount) {
  return request.post(`/member/recharge/${memberId}`, null, {
    params: { amount }
  })
}

export function getStatisticsToday() {
  return request.get('/statistics/today')
}

export function getStatisticsRange(startDate, endDate) {
  return request.get('/statistics/range', {
    params: { startDate, endDate }
  })
}

export function getProductStatistics(startDate, endDate) {
  return request.get('/statistics/products', {
    params: { startDate, endDate }
  })
}

export function printReceipt(orderId) {
  return request.post(`/order/print/${orderId}`)
}