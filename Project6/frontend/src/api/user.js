import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/users/login/',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/users/register/',
    method: 'post',
    data
  })
}

export function logout(data) {
  return request({
    url: '/users/logout/',
    method: 'post',
    data
  })
}

export function getUserProfile() {
  return request({
    url: '/users/profile/',
    method: 'get'
  })
}

export function updateUserProfile(data) {
  return request({
    url: '/users/profile/update/',
    method: 'put',
    data
  })
}

export function changePassword(data) {
  return request({
    url: '/users/password/change/',
    method: 'post',
    data
  })
}
