import request from '../utils/request'

const favoritesApi = {
  getFavorites() {
    return request.get('/favorites')
  },
  
  toggleFavorite(propertyId) {
    return request.post(`/favorites/${propertyId}`)
  },
  
  checkFavorite(propertyId) {
    return request.get(`/favorites/check/${propertyId}`)
  }
}

export default favoritesApi
