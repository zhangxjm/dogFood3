import request from '@/utils/request'

export function getList(apiPath, params) {
  return request({
    url: apiPath + '/list',
    method: 'get',
    params
  })
}

export function getPage(apiPath, params) {
  return request({
    url: apiPath + '/page',
    method: 'get',
    params
  })
}

export function getById(apiPath, id) {
  return request({
    url: apiPath + '/' + id,
    method: 'get'
  })
}

export function add(apiPath, data) {
  return request({
    url: apiPath,
    method: 'post',
    data
  })
}

export function update(apiPath, data) {
  return request({
    url: apiPath,
    method: 'put',
    data
  })
}

export function remove(apiPath, id) {
  return request({
    url: apiPath + '/' + id,
    method: 'delete'
  })
}

export const categoryApi = {
  list: (params) => getList('/category', params),
  page: (params) => getPage('/category', params),
  getById: (id) => getById('/category', id),
  add: (data) => add('/category', data),
  update: (data) => update('/category', data),
  remove: (id) => remove('/category', id)
}

export const courseApi = {
  list: (params) => getList('/course', params),
  page: (params) => getPage('/course', params),
  getById: (id) => getById('/course', id),
  add: (data) => add('/course', data),
  update: (data) => update('/course', data),
  remove: (id) => remove('/course', id)
}

export const teacherApi = {
  list: (params) => getList('/teacher', params),
  page: (params) => getPage('/teacher', params),
  getById: (id) => getById('/teacher', id),
  add: (data) => add('/teacher', data),
  update: (data) => update('/teacher', data),
  remove: (id) => remove('/teacher', id)
}

export const studentApi = {
  list: (params) => getList('/student', params),
  page: (params) => getPage('/student', params),
  getById: (id) => getById('/student', id),
  add: (data) => add('/student', data),
  update: (data) => update('/student', data),
  remove: (id) => remove('/student', id)
}

export const parentApi = {
  list: (params) => getList('/parent', params),
  page: (params) => getPage('/parent', params),
  getById: (id) => getById('/parent', id),
  add: (data) => add('/parent', data),
  update: (data) => update('/parent', data),
  remove: (id) => remove('/parent', id)
}

export const classApi = {
  list: (params) => getList('/class', params),
  page: (params) => getPage('/class', params),
  getById: (id) => getById('/class', id),
  add: (data) => add('/class', data),
  update: (data) => update('/class', data),
  remove: (id) => remove('/class', id)
}

export const scheduleApi = {
  list: (params) => getList('/schedule', params),
  page: (params) => getPage('/schedule', params),
  getById: (id) => getById('/schedule', id),
  add: (data) => add('/schedule', data),
  update: (data) => update('/schedule', data),
  remove: (id) => remove('/schedule', id)
}

export const paymentApi = {
  list: (params) => getList('/payment', params),
  page: (params) => getPage('/payment', params),
  getById: (id) => getById('/payment', id),
  add: (data) => add('/payment', data),
  update: (data) => update('/payment', data),
  remove: (id) => remove('/payment', id)
}

export const lessonApi = {
  list: (params) => getList('/lesson', params),
  page: (params) => getPage('/lesson', params),
  getById: (id) => getById('/lesson', id),
  add: (data) => add('/lesson', data),
  update: (data) => update('/lesson', data),
  remove: (id) => remove('/lesson', id)
}

export const homeworkApi = {
  list: (params) => getList('/homework', params),
  page: (params) => getPage('/homework', params),
  getById: (id) => getById('/homework', id),
  add: (data) => add('/homework', data),
  update: (data) => update('/homework', data),
  remove: (id) => remove('/homework', id)
}

export const reviewApi = {
  list: (params) => getList('/review', params),
  page: (params) => getPage('/review', params),
  getById: (id) => getById('/review', id),
  add: (data) => add('/review', data),
  update: (data) => update('/review', data),
  remove: (id) => remove('/review', id)
}

export const attendanceApi = {
  list: (params) => getList('/attendance', params),
  page: (params) => getPage('/attendance', params),
  getById: (id) => getById('/attendance', id),
  add: (data) => add('/attendance', data),
  update: (data) => update('/attendance', data),
  remove: (id) => remove('/attendance', id)
}
