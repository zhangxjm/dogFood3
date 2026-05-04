import request from '@/utils/request'

export function getSubjects() {
  return request({
    url: '/errors/subjects/',
    method: 'get'
  })
}

export function getKnowledgePoints(params) {
  return request({
    url: '/errors/knowledge-points/',
    method: 'get',
    params
  })
}

export function getTags() {
  return request({
    url: '/errors/tags/',
    method: 'get'
  })
}

export function createTag(data) {
  return request({
    url: '/errors/tags/',
    method: 'post',
    data
  })
}

export function updateTag(id, data) {
  return request({
    url: `/errors/tags/${id}/`,
    method: 'put',
    data
  })
}

export function deleteTag(id) {
  return request({
    url: `/errors/tags/${id}/`,
    method: 'delete'
  })
}

export function getErrorBooks(params) {
  return request({
    url: '/errors/error-books/',
    method: 'get',
    params
  })
}

export function getErrorBookDetail(id) {
  return request({
    url: `/errors/error-books/${id}/`,
    method: 'get'
  })
}

export function createErrorBook(data) {
  return request({
    url: '/errors/error-books/',
    method: 'post',
    data
  })
}

export function updateErrorBook(id, data) {
  return request({
    url: `/errors/error-books/${id}/`,
    method: 'put',
    data
  })
}

export function deleteErrorBook(id) {
  return request({
    url: `/errors/error-books/${id}/`,
    method: 'delete'
  })
}

export function batchDeleteErrorBooks(ids) {
  return request({
    url: '/errors/error-books/batch-delete/',
    method: 'post',
    data: { ids }
  })
}

export function toggleFavorite(id) {
  return request({
    url: `/errors/error-books/${id}/favorite/`,
    method: 'post'
  })
}

export function submitReview(errorBookId, data) {
  return request({
    url: `/errors/error-books/${errorBookId}/review/`,
    method: 'post',
    data
  })
}

export function getReviews(errorBookId, params) {
  return request({
    url: `/errors/error-books/${errorBookId}/reviews/`,
    method: 'get',
    params
  })
}
