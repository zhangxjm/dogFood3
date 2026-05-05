import request from '../utils/request'

const propertiesApi = {
  getProperties(params) {
    return request.get('/properties', { params })
  },
  
  getProperty(id) {
    return request.get(`/properties/${id}`)
  },
  
  checkAvailability(id, params) {
    return request.get(`/properties/${id}/availability`, { params })
  },
  
  getCities() {
    return request.get('/properties/cities')
  },
  
  getPropertyTypes() {
    return request.get('/properties/types')
  }
}

export default propertiesApi
