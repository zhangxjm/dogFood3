import request from '@/utils/request'

export const getOrders = (params) => {
  return request.get('/orders', { params })
}

export const getOrderById = (id) => {
  return request.get(`/orders/${id}`)
}

export const createOrder = (data) => {
  return request.post('/orders', data)
}

export const takeOrder = (id) => {
  return request.post(`/orders/${id}/take`)
}

export const updateOrderProgress = (id, progress) => {
  return request.post(`/orders/${id}/progress`, { progress })
}

export const completeOrder = (id) => {
  return request.post(`/orders/${id}/complete`)
}

export const confirmOrder = (id) => {
  return request.post(`/orders/${id}/confirm`)
}

export const cancelOrder = (id, reason) => {
  return request.post(`/orders/${id}/cancel`, { reason })
}
