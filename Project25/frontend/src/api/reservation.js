import request from '@/utils/request'

export const reservationApi = {
  getAllReservations() {
    return request.get('/reservations')
  },
  
  getMyReservations() {
    return request.get('/reservations/my')
  },
  
  getReservationById(id) {
    return request.get(`/reservations/${id}`)
  },
  
  createReservation(data) {
    return request.post('/reservations', data)
  },
  
  cancelReservation(id) {
    return request.put(`/reservations/${id}/cancel`)
  },
  
  approveReservation(id) {
    return request.put(`/reservations/${id}/approve`)
  },
  
  rejectReservation(id, reason) {
    return request.put(`/reservations/${id}/reject`, null, { 
      params: { reason } 
    })
  }
}
