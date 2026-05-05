import request from '@/utils/request'

export function getCourseCategoryTree() {
  return request({
    url: '/public/course-categories/tree',
    method: 'get'
  })
}

export function getCourseCategoryList() {
  return request({
    url: '/admin/course-categories',
    method: 'get'
  })
}

export function createCourseCategory(data) {
  return request({
    url: '/admin/course-categories',
    method: 'post',
    data
  })
}

export function updateCourseCategory(id, data) {
  return request({
    url: `/admin/course-categories/${id}`,
    method: 'put',
    data
  })
}

export function deleteCourseCategory(id) {
  return request({
    url: `/admin/course-categories/${id}`,
    method: 'delete'
  })
}

export function getCourseList(params) {
  return request({
    url: '/public/courses',
    method: 'get',
    params
  })
}

export function getCourseListAdmin(params) {
  return request({
    url: '/admin/courses',
    method: 'get',
    params
  })
}

export function getCourseById(id) {
  return request({
    url: `/public/courses/${id}`,
    method: 'get'
  })
}

export function createCourse(data) {
  return request({
    url: '/admin/courses',
    method: 'post',
    data
  })
}

export function updateCourse(id, data) {
  return request({
    url: `/admin/courses/${id}`,
    method: 'put',
    data
  })
}

export function deleteCourse(id) {
  return request({
    url: `/admin/courses/${id}`,
    method: 'delete'
  })
}

export function startLearnCourse(id) {
  return request({
    url: `/user/courses/${id}/start`,
    method: 'post'
  })
}

export function updateCourseProgress(id, data) {
  return request({
    url: `/user/courses/${id}/progress`,
    method: 'post',
    params: data
  })
}

export function getMyCourses(params) {
  return request({
    url: '/user/my-courses',
    method: 'get',
    params
  })
}
