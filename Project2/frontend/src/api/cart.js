import request from '@/utils/request'

export function getCart() {
  return request.get('/carts')
}

export function addToCart(data) {
  return request.post('/carts', data)
}

export function updateCart(id, data) {
  return request.put(`/carts/${id}`, data)
}

export function removeFromCart(id) {
  return request.delete(`/carts/${id}`)
}

export function clearCart() {
  return request.delete('/carts')
}
