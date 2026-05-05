import request from './index'

export function getCart() {
  return request({
    url: '/carts/',
    method: 'get'
  })
}

export function addToCart(data) {
  return request({
    url: '/carts/add/',
    method: 'post',
    data
  })
}

export function updateCartItem(data) {
  return request({
    url: '/carts/update_item/',
    method: 'post',
    data
  })
}

export function removeCartItem(data) {
  return request({
    url: '/carts/remove_item/',
    method: 'post',
    data
  })
}

export function clearCart() {
  return request({
    url: '/carts/clear/',
    method: 'post'
  })
}
