import request from '@/utils/request'

export function getRooms(params) {
  return request({
    url: '/rooms',
    method: 'get',
    params
  })
}

export function getAvailableRooms() {
  return request({
    url: '/rooms/available',
    method: 'get'
  })
}

export function getRoom(id) {
  return request({
    url: `/rooms/${id}`,
    method: 'get'
  })
}

export function addRoom(data) {
  return request({
    url: '/rooms',
    method: 'post',
    data
  })
}

export function updateRoom(id, data) {
  return request({
    url: `/rooms/${id}`,
    method: 'put',
    data
  })
}

export function deleteRoom(id) {
  return request({
    url: `/rooms/${id}`,
    method: 'delete'
  })
}

export function updateRoomStatus(id, status) {
  return request({
    url: `/rooms/${id}/status`,
    method: 'put',
    params: { status }
  })
}
