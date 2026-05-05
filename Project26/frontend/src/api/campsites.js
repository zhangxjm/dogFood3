import instance from './index'

const campsites = {
  getList(params) {
    return instance.get('/campsites', { params })
  },
  
  getDetail(id) {
    return instance.get(`/campsites/${id}`)
  },
  
  create(data) {
    return instance.post('/campsites', data)
  },
  
  update(id, data) {
    return instance.put(`/campsites/${id}`, data)
  },
  
  delete(id) {
    return instance.delete(`/campsites/${id}`)
  }
}

export default campsites
