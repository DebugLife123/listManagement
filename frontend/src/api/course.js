import request from '../utils/request'

export function getCourseList(weekIndex) {
  return request.get('/course/list', { params: { weekIndex } })
}

export function addCourse(data) {
  return request.post('/course', data)
}

export function updateCourse(id, data) {
  return request.put(`/course/${id}`, data)
}

export function deleteCourse(id) {
  return request.delete(`/course/${id}`)
}
