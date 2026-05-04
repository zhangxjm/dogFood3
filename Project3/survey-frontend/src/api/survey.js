import request from '@/utils/request'

export function saveSurvey(data) {
  return request({
    url: '/survey/save',
    method: 'post',
    data
  })
}

export function publishSurvey(surveyId) {
  return request({
    url: `/survey/publish/${surveyId}`,
    method: 'post'
  })
}

export function closeSurvey(surveyId) {
  return request({
    url: `/survey/close/${surveyId}`,
    method: 'post'
  })
}

export function deleteSurvey(surveyId) {
  return request({
    url: `/survey/${surveyId}`,
    method: 'delete'
  })
}

export function getMySurveys(params) {
  return request({
    url: '/survey/my',
    method: 'get',
    params
  })
}

export function getAllSurveys(params) {
  return request({
    url: '/survey/all',
    method: 'get',
    params
  })
}

export function getSurveyDetail(surveyId) {
  return request({
    url: `/survey/detail/${surveyId}`,
    method: 'get'
  })
}

export function getStatistics(surveyId) {
  return request({
    url: `/survey/statistics/${surveyId}`,
    method: 'get'
  })
}

export function getAnsweredSurveys(params) {
  return request({
    url: '/survey/answered',
    method: 'get',
    params
  })
}

// 公开接口（无需登录）
export function getPublicSurvey(surveyId) {
  return request({
    url: `/survey/public/${surveyId}`,
    method: 'get'
  })
}

export function submitAnswer(data) {
  return request({
    url: '/survey/public/submit',
    method: 'post',
    data
  })
}
