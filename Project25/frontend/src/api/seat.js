import request from '@/utils/request'

export const seatApi = {
  getAllSeats(params) {
    return request.get('/seats', { params })
  },
  
  getSeatById(id) {
    return request.get(`/seats/${id}`)
  },
  
  createSeat(data) {
    return request.post('/seats', data)
  },
  
  updateSeat(id, data) {
    return request.put(`/seats/${id}`, data)
  },
  
  deleteSeat(id) {
    return request.delete(`/seats/${id}`)
  },
  
  updateStatus(id, status) {
    return request.put(`/seats/${id}/status`, null, { params: { status } })
  }
}
