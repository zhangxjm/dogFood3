import request from '@/utils/request'

export function getScriptList(params) {
  return request.get('/scripts/', { params })
}

export function getScriptDetail(id) {
  return request.get(`/scripts/${id}/`)
}

export function createScript(data) {
  return request.post('/scripts/', data)
}

export function updateScript(id, data) {
  return request.put(`/scripts/${id}/`, data)
}

export function deleteScript(id) {
  return request.delete(`/scripts/${id}/`)
}

export function getHotScripts() {
  return request.get('/scripts/hot/')
}

export function getRecommendedScripts() {
  return request.get('/scripts/recommended/')
}

export function getNewScripts() {
  return request.get('/scripts/new/')
}

export function getCategories(params) {
  return request.get('/scripts/categories/', { params })
}

export function createCategory(data) {
  return request.post('/scripts/categories/', data)
}

export function updateCategory(id, data) {
  return request.put(`/scripts/categories/${id}/`, data)
}

export function deleteCategory(id) {
  return request.delete(`/scripts/categories/${id}/`)
}

export function getTags(params) {
  return request.get('/scripts/tags/', { params })
}

export function createTag(data) {
  return request.post('/scripts/tags/', data)
}

export function updateTag(id, data) {
  return request.put(`/scripts/tags/${id}/`, data)
}

export function deleteTag(id) {
  return request.delete(`/scripts/tags/${id}/`)
}
