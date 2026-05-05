import request from '@/utils/request'

export function getOrderList(params) {
  return request({
    url: '/orders',
    method: 'get',
    params
  })
}

export function getOrderById(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

export function getActiveOrderByTableId(tableId) {
  return request({
    url: `/orders/active/${tableId}`,
    method: 'get'
  })
}

export function calculateCost(data) {
  return request({
    url: '/orders/calculate',
    method: 'post',
    data
  })
}

export function openTable(data) {
  return request({
    url: '/orders/open',
    method: 'post',
    data
  })
}

export function settlementOrder(data) {
  return request({
    url: '/orders/settlement',
    method: 'post',
    data
  })
}
