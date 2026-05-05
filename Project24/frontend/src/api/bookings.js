import request from '../utils/request'

const bookingsApi = {
  createBooking(data) {
    return request.post('/bookings', data)
  },
  
  getMyBookings(status) {
    const params = status ? { status } : {}
    return request.get('/bookings/my', { params })
  },
  
  getBooking(id) {
    return request.get(`/bookings/${id}`)
  },
  
  cancelBooking(id) {
    return request.post(`/bookings/${id}/cancel`)
  }
}

export default bookingsApi
