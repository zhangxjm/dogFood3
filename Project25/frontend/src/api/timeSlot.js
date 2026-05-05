import request from '@/utils/request'

export const timeSlotApi = {
  getAllTimeSlots() {
    return request.get('/time-slots')
  },
  
  getTimeSlotById(id) {
    return request.get(`/time-slots/${id}`)
  },
  
  createTimeSlot(data) {
    return request.post('/time-slots', data)
  },
  
  updateTimeSlot(id, data) {
    return request.put(`/time-slots/${id}`, data)
  },
  
  deleteTimeSlot(id) {
    return request.delete(`/time-slots/${id}`)
  },
  
  updateStatus(id, status) {
    return request.put(`/time-slots/${id}/status`, null, { params: { status } })
  }
}
