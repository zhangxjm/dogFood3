import request from '@/utils/request'

export function getQuestionList(params) {
  return request({
    url: '/admin/questions',
    method: 'get',
    params
  })
}

export function getQuestionById(id) {
  return request({
    url: `/admin/questions/${id}`,
    method: 'get'
  })
}

export function createQuestion(data) {
  return request({
    url: '/admin/questions',
    method: 'post',
    data
  })
}

export function createQuestionBatch(data) {
  return request({
    url: '/admin/questions/batch',
    method: 'post',
    data
  })
}

export function updateQuestion(id, data) {
  return request({
    url: `/admin/questions/${id}`,
    method: 'put',
    data
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/admin/questions/${id}`,
    method: 'delete'
  })
}

export function deleteQuestionBatch(ids) {
  return request({
    url: '/admin/questions/batch',
    method: 'delete',
    data: ids
  })
}
