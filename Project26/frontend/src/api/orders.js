import instance from './index'

const orders = {
  getList(params) {
    return instance.get('/orders', { params })
  },
  
  getDetail(id) {
    return instance.get(`/orders/${id}`)
  },
  
  create(data) {
    return instance.post('/orders', data)
  },
  
  pay(id, paymentMethod) {
    return instance.post(`/orders/${id}/pay`, { payment_method: paymentMethod })
  },
  
  cancel(id) {
    return instance.post(`/orders/${id}/cancel`)
  },
  
  updateStatus(id, status) {
    return instance.put(`/orders/${id}/status`, { status })
  }
}

export default orders
