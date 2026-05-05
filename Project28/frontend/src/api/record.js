import request from '@/utils/request'

export function getRecordList(params) {
  return request({
    url: '/records',
    method: 'get',
    params
  })
}
