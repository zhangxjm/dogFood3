import request from '../utils/request'

const hostApi = {
  getProperties() {
    return request.get('/host/properties')
  },
  
  createProperty(formData) {
    return request.post('/host/properties', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  updateProperty(id, formData) {
    return request.put(`/host/properties/${id}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  deleteProperty(id) {
    return request.delete(`/host/properties/${id}`)
  },
  
  getBookings(status) {
    const params = status ? { status } : {}
    return request.get('/host/bookings', { params })
  },
  
  confirmBooking(id) {
    return request.post(`/host/bookings/${id}/confirm`)
  },
  
  checkinBooking(id) {
    return request.post(`/host/bookings/${id}/checkin`)
  },
  
  checkoutBooking(id) {
    return request.post(`/host/bookings/${id}/checkout`)
  },
  
  cancelBooking(id) {
    return request.post(`/host/bookings/${id}/cancel`)
  }
}

export default hostApi
