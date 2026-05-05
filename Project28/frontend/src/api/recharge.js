import request from '@/utils/request'

export function getRechargeList(params) {
  return request({
    url: '/recharges',
    method: 'get',
    params
  })
}

export function recharge(data) {
  return request({
    url: '/recharges',
    method: 'post',
    data
  })
}
