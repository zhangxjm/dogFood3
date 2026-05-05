import request from '@/utils/request'

export function getTableList(params) {
  return request({
    url: '/tables',
    method: 'get',
    params
  })
}

export function getAllTables() {
  return request({
    url: '/tables/all',
    method: 'get'
  })
}

export function getAvailableTables() {
  return request({
    url: '/tables/available',
    method: 'get'
  })
}

export function getTableById(id) {
  return request({
    url: `/tables/${id}`,
    method: 'get'
  })
}

export function createTable(data) {
  return request({
    url: '/tables',
    method: 'post',
    data
  })
}

export function updateTable(data) {
  return request({
    url: '/tables',
    method: 'put',
    data
  })
}

export function deleteTable(id) {
  return request({
    url: `/tables/${id}`,
    method: 'delete'
  })
}
