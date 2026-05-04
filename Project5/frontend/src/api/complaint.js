import request from '@/utils/request'

export function getComplaintPage(params) {
  return request({
    url: '/complaint/page',
    method: 'get',
    params
  })
}

export function getMyComplaintPage(params) {
  return request({
    url: '/complaint/my',
    method: 'get',
    params
  })
}

export function getComplaintById(id) {
  return request({
    url: `/complaint/${id}`,
    method: 'get'
  })
}

export function createComplaint(data) {
  return request({
    url: '/complaint',
    method: 'post',
    data
  })
}

export function updateComplaint(id, data) {
  return request({
    url: `/complaint/${id}`,
    method: 'put',
    data
  })
}

export function processComplaint(id) {
  return request({
    url: `/complaint/${id}/process`,
    method: 'put'
  })
}

export function replyComplaint(id, data) {
  return request({
    url: `/complaint/${id}/reply`,
    method: 'put',
    data
  })
}

export function feedbackComplaint(id, data) {
  return request({
    url: `/complaint/${id}/feedback`,
    method: 'put',
    data
  })
}

export function deleteComplaint(id) {
  return request({
    url: `/complaint/${id}`,
    method: 'delete'
  })
}
