import request from '@/utils/request'

export function getVolunteerPage(params) {
  return request({
    url: '/volunteer/page',
    method: 'get',
    params
  })
}

export function getVolunteerById(id) {
  return request({
    url: `/volunteer/${id}`,
    method: 'get'
  })
}

export function getMyVolunteer() {
  return request({
    url: '/volunteer/my',
    method: 'get'
  })
}

export function applyVolunteer(data) {
  return request({
    url: '/volunteer/apply',
    method: 'post',
    data
  })
}

export function auditVolunteer(id, status, remark) {
  return request({
    url: `/volunteer/${id}/audit`,
    method: 'put',
    params: { status, remark }
  })
}

export function getVolunteerRecords(params, volunteerId) {
  const config = {
    url: '/volunteer/records',
    method: 'get',
    params: { ...params }
  }
  if (volunteerId) {
    config.params.volunteerId = volunteerId
  }
  return request(config)
}

export function addVolunteerRecord(data) {
  return request({
    url: '/volunteer/record',
    method: 'post',
    data
  })
}

export function confirmVolunteerRecord(recordId) {
  return request({
    url: `/volunteer/record/${recordId}/confirm`,
    method: 'put'
  })
}
