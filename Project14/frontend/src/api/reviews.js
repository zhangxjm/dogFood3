import request from '@/utils/request'

export function getReviewList(params) {
  return request.get('/reviews/', { params })
}

export function getReviewDetail(id) {
  return request.get(`/reviews/${id}/`)
}

export function createReview(data) {
  return request.post('/reviews/', data)
}

export function updateReview(id, data) {
  return request.put(`/reviews/${id}/`, data)
}

export function deleteReview(id) {
  return request.delete(`/reviews/${id}/`)
}

export function likeReview(id) {
  return request.post(`/reviews/${id}/like/`)
}

export function replyReview(id, data) {
  return request.post(`/reviews/${id}/reply/`, data)
}

export function approveReview(id) {
  return request.post(`/reviews/${id}/approve/`)
}

export function rejectReview(id) {
  return request.post(`/reviews/${id}/reject/`)
}

export function getMyReviews() {
  return request.get('/reviews/my_reviews/')
}
