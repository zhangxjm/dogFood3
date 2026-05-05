import request from '@/utils/request'

export function getReservations(params) {
  return request({
    url: '/reservations',
    method: 'get',
    params
  })
}

export function getReservation(id) {
  return request({
    url: `/reservations/${id}`,
    method: 'get'
  })
}

export function createReservation(data) {
  return request({
    url: '/reservations',
    method: 'post',
    data
  })
}

export function cancelReservation(id) {
  return request({
    url: `/reservations/${id}/cancel`,
    method: 'put'
  })
}

export function approveReservation(data) {
  return request({
    url: '/reservations/approve',
    method: 'put',
    data
  })
}

export function checkConflict(params) {
  return request({
    url: '/reservations/check-conflict',
    method: 'get',
    params
  })
}

export function getStatistics() {
  return request({
    url: '/reservations/statistics',
    method: 'get'
  })
}

export function getMyHistory() {
  return request({
    url: '/reservations/my-history',
    method: 'get'
  })
}
