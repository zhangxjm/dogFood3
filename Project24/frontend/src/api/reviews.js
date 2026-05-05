import request from '../utils/request'

const reviewsApi = {
  getPropertyReviews(propertyId, params) {
    return request.get(`/reviews/property/${propertyId}`, { params })
  },
  
  createReview(data) {
    return request.post('/reviews', data)
  },
  
  getMyReviews() {
    return request.get('/reviews/my')
  }
}

export default reviewsApi
