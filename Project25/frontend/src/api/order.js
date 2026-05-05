import request from '@/utils/request'

export const orderApi = {
  getAllOrders() {
    return request.get('/orders')
  },
  
  getMyOrders() {
    return request.get('/orders/my')
  },
  
  getOrderById(id) {
    return request.get(`/orders/${id}`)
  },
  
  payOrder(id, paymentMethod) {
    return request.put(`/orders/${id}/pay`, null, { 
      params: { paymentMethod } 
    })
  }
}
