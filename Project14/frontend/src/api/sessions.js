import request from '@/utils/request'

export function getSessionList(params) {
  return request.get('/sessions/', { params })
}

export function getSessionDetail(id) {
  return request.get(`/sessions/${id}/`)
}

export function createSession(data) {
  return request.post('/sessions/', data)
}

export function updateSession(id, data) {
  return request.put(`/sessions/${id}/`, data)
}

export function deleteSession(id) {
  return request.delete(`/sessions/${id}/`)
}

export function getAvailableSessions() {
  return request.get('/sessions/available/')
}

export function getMySessions() {
  return request.get('/sessions/my_sessions/')
}

export function joinSession(id, data) {
  return request.post(`/sessions/${id}/join/`, data)
}

export function leaveSession(id) {
  return request.post(`/sessions/${id}/leave/`)
}

export function getSessionPlayers(id) {
  return request.get(`/sessions/${id}/players/`)
}
