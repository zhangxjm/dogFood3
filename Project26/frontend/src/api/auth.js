import instance from './index'

const auth = {
  login(username, password) {
    return instance.post('/auth/login', { username, password })
  },
  
  register(data) {
    return instance.post('/auth/register', data)
  },
  
  getProfile() {
    return instance.get('/auth/profile')
  },
  
  updateProfile(data) {
    return instance.put('/auth/profile', data)
  },
  
  getUsers(params) {
    return instance.get('/auth/users', { params })
  }
}

export default auth
