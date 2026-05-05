import request from './index'

export function getAddresses() {
  return request({
    url: '/addresses/',
    method: 'get'
  })
}

export function getAddressDetail(id) {
  return request({
    url: `/addresses/${id}/`,
    method: 'get'
  })
}

export function createAddress(data) {
  return request({
    url: '/addresses/',
    method: 'post',
    data
  })
}

export function updateAddress(id, data) {
  return request({
    url: `/addresses/${id}/`,
    method: 'put',
    data
  })
}

export function deleteAddress(id) {
  return request({
    url: `/addresses/${id}/`,
    method: 'delete'
  })
}
