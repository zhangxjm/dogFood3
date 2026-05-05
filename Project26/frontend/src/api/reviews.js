import instance from './index'

const reviews = {
  getList(params) {
    return instance.get('/reviews', { params })
  },
  
  getDetail(id) {
    return instance.get(`/reviews/${id}`)
  },
  
  create(data) {
    return instance.post('/reviews', data)
  },
  
  delete(id) {
    return instance.delete(`/reviews/${id}`)
  }
}

export default reviews
