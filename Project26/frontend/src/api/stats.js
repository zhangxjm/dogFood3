import instance from './index'

const stats = {
  getOverview() {
    return instance.get('/stats/overview')
  },
  
  getRevenue(days) {
    return instance.get('/stats/revenue', { params: { days } })
  },
  
  getTopCampsites(limit) {
    return instance.get('/stats/top-campsites', { params: { limit } })
  },
  
  getEquipmentStats() {
    return instance.get('/stats/equipment-stats')
  }
}

export default stats
