import request from '@/utils/request'

export function getTodayStatistics() {
  return request({
    url: '/statistics/today',
    method: 'get'
  })
}

export function getDateRangeStatistics(params) {
  return request({
    url: '/statistics/range',
    method: 'get',
    params
  })
}

export function getDashboardStatistics() {
  return request({
    url: '/statistics/dashboard',
    method: 'get'
  })
}
