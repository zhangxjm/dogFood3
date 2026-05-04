import request from '@/utils/request'

export function getBookingList(params) {
  return request.get('/bookings/', { params })
}

export function getBookingDetail(id) {
  return request.get(`/bookings/${id}/`)
}

export function createBooking(data) {
  return request.post('/bookings/', data)
}

export function updateBooking(id, data) {
  return request.put(`/bookings/${id}/`, data)
}

export function deleteBooking(id) {
  return request.delete(`/bookings/${id}/`)
}

export function getMyBookings() {
  return request.get('/bookings/my_bookings/')
}

export function confirmBooking(id) {
  return request.post(`/bookings/${id}/confirm/`)
}

export function cancelBooking(id) {
  return request.post(`/bookings/${id}/cancel/`)
}

export function payBooking(id) {
  return request.post(`/bookings/${id}/pay/`)
}

export function getConsumptionRecords() {
  return request.get('/bookings/consumption_records/')
}

export function updateBookingStatus(id, data) {
  return request.post(`/bookings/${id}/update_status/`, data)
}
