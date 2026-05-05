import request from './index'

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

export function getProfile() {
  return request({
    url: '/users/profile/',
    method: 'get'
  })
}

export function updateProfile(data) {
  return request({
    url: '/users/profile/',
    method: 'put',
    data
  })
}
