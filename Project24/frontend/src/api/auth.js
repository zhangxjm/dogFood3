import request from '../utils/request'

const authApi = {
  register(userData) {
    return request.post('/auth/register', userData)
  },
  
  login(credentials) {
    return request.post('/auth/login', credentials)
  },
  
  getCurrentUser() {
    return request.get('/auth/me')
  },
  
  updateCurrentUser(userData) {
    return request.put('/auth/me', userData)
  }
}

export default authApi
