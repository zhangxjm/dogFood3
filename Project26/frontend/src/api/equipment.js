import instance from './index'

const equipment = {
  getList(params) {
    return instance.get('/equipment', { params })
  },
  
  getCategories() {
    return instance.get('/equipment/categories')
  },
  
  getDetail(id) {
    return instance.get(`/equipment/${id}`)
  },
  
  create(data) {
    return instance.post('/equipment', data)
  },
  
  update(id, data) {
    return instance.put(`/equipment/${id}`, data)
  },
  
  delete(id) {
    return instance.delete(`/equipment/${id}`)
  }
}

export default equipment
