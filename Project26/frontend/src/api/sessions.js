import instance from './index'

const sessions = {
  getList(params) {
    return instance.get('/sessions', { params })
  },
  
  getDetail(id) {
    return instance.get(`/sessions/${id}`)
  },
  
  create(data) {
    return instance.post('/sessions', data)
  },
  
  batchCreate(data) {
    return instance.post('/sessions/batch', data)
  },
  
  update(id, data) {
    return instance.put(`/sessions/${id}`, data)
  },
  
  delete(id) {
    return instance.delete(`/sessions/${id}`)
  }
}

export default sessions
