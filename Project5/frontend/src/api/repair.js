import request from '@/utils/request'

export function getRepairPage(params) {
  return request({
    url: '/repair/page',
    method: 'get',
    params
  })
}

export function getMyRepairPage(params) {
  return request({
    url: '/repair/my',
    method: 'get',
    params
  })
}

export function getRepairById(id) {
  return request({
    url: `/repair/${id}`,
    method: 'get'
  })
}

export function createRepair(data) {
  return request({
    url: '/repair',
    method: 'post',
    data
  })
}

export function updateRepair(id, data) {
  return request({
    url: `/repair/${id}`,
    method: 'put',
    data
  })
}

export function assignRepair(id, data) {
  return request({
    url: `/repair/${id}/assign`,
    method: 'put',
    data
  })
}

export function processRepair(id) {
  return request({
    url: `/repair/${id}/process`,
    method: 'put'
  })
}

export function completeRepair(id, data) {
  return request({
    url: `/repair/${id}/complete`,
    method: 'put',
    data
  })
}

export function closeRepair(id) {
  return request({
    url: `/repair/${id}/close`,
    method: 'put'
  })
}

export function deleteRepair(id) {
  return request({
    url: `/repair/${id}`,
    method: 'delete'
  })
}
