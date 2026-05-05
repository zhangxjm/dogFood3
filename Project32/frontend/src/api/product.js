import request from './index'

export function getCategories() {
  return request({
    url: '/products/categories/',
    method: 'get'
  })
}

export function getProducts(params) {
  return request({
    url: '/products/',
    method: 'get',
    params
  })
}

export function getProductDetail(id) {
  return request({
    url: `/products/${id}/`,
    method: 'get'
  })
}

export function getHotProducts() {
  return request({
    url: '/products/hot/',
    method: 'get'
  })
}

export function getNewProducts() {
  return request({
    url: '/products/new/',
    method: 'get'
  })
}
