import request from '@/utils/request'

export const createReview = (data) => {
  return request.post('/reviews', data)
}

export const getUserReviews = (userId) => {
  return request.get(`/reviews/user/${userId}`)
}
