import request from '@/utils/request'

export function getExamPaperListPublic(params) {
  return request({
    url: '/public/exam-papers',
    method: 'get',
    params
  })
}

export function getExamPaperList(params) {
  return request({
    url: '/admin/exam-papers',
    method: 'get',
    params
  })
}

export function getExamPaperById(id) {
  return request({
    url: `/admin/exam-papers/${id}`,
    method: 'get'
  })
}

export function getExamPaperByIdPublic(id) {
  return request({
    url: `/public/exam-papers/${id}`,
    method: 'get'
  })
}

export function createExamPaper(data) {
  return request({
    url: '/admin/exam-papers',
    method: 'post',
    data
  })
}

export function updateExamPaper(id, data) {
  return request({
    url: `/admin/exam-papers/${id}`,
    method: 'put',
    data
  })
}

export function deleteExamPaper(id) {
  return request({
    url: `/admin/exam-papers/${id}`,
    method: 'delete'
  })
}

export function publishExamPaper(id) {
  return request({
    url: `/admin/exam-papers/${id}/publish`,
    method: 'post'
  })
}

export function archiveExamPaper(id) {
  return request({
    url: `/admin/exam-papers/${id}/archive`,
    method: 'post'
  })
}

export function addQuestionsToPaper(id, questionIds) {
  return request({
    url: `/admin/exam-papers/${id}/questions`,
    method: 'post',
    data: { questionIds }
  })
}

export function removeQuestionFromPaper(paperId, questionId) {
  return request({
    url: `/admin/exam-papers/${paperId}/questions/${questionId}`,
    method: 'delete'
  })
}

export function updateQuestionOrder(paperId, questionId, sortOrder) {
  return request({
    url: `/admin/exam-papers/${paperId}/questions/${questionId}/order`,
    method: 'put',
    params: { sortOrder }
  })
}

export function startExam(paperId) {
  return request({
    url: `/user/exams/${paperId}/start`,
    method: 'post'
  })
}

export function submitExam(examRecordId) {
  return request({
    url: `/user/exams/${examRecordId}/submit`,
    method: 'post'
  })
}

export function saveAnswer(examRecordId, data) {
  return request({
    url: `/user/exams/${examRecordId}/answers`,
    method: 'post',
    data
  })
}

export function getMyExamRecords(params) {
  return request({
    url: '/user/exams/my-records',
    method: 'get',
    params
  })
}

export function getExamRecordById(id) {
  return request({
    url: `/user/exams/${id}`,
    method: 'get'
  })
}

export function getAllExamRecords(params) {
  return request({
    url: '/admin/exam-records',
    method: 'get',
    params
  })
}

export function getExamRecordDetail(id) {
  return request({
    url: `/admin/exam-records/${id}`,
    method: 'get'
  })
}

export function gradeExam(id) {
  return request({
    url: `/admin/exam-records/${id}/grade`,
    method: 'post'
  })
}
