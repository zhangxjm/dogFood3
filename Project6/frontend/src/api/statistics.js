import request from '@/utils/request'

export function getDashboardStats() {
  return request({
    url: '/statistics/dashboard/',
    method: 'get'
  })
}

export function getStudyTrend(days = 7) {
  return request({
    url: '/statistics/trend/',
    method: 'get',
    params: { days }
  })
}

export function getWeakKnowledgePoints(limit = 10) {
  return request({
    url: '/statistics/weak-points/',
    method: 'get',
    params: { limit }
  })
}

export function getSubjectDetailStats(subjectId) {
  return request({
    url: `/statistics/subject/${subjectId}/`,
    method: 'get'
  })
}

export function getTagStats() {
  return request({
    url: '/statistics/tags/',
    method: 'get'
  })
}

export function getReviewPerformance(days = 30) {
  return request({
    url: '/statistics/review-performance/',
    method: 'get',
    params: { days }
  })
}
