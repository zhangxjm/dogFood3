import request from './index'

export function getFavorites() {
  return request({
    url: '/favorites/',
    method: 'get'
  })
}

export function addFavorite(data) {
  return request({
    url: '/favorites/',
    method: 'post',
    data
  })
}

export function removeFavorite(id) {
  return request({
    url: `/favorites/${id}/`,
    method: 'delete'
  })
}

export function toggleFavorite(data) {
  return request({
    url: '/favorites/toggle/',
    method: 'post',
    data
  })
}

export function checkFavorite(params) {
  return request({
    url: '/favorites/check/',
    method: 'get',
    params
  })
}
