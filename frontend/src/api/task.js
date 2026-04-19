import request from '../utils/request'

export function getTaskList(date) {
  return request.get('/task/list', { params: { date } })
}

export function addTask(data) {
  return request.post('/task', data)
}

export function updateTask(id, data) {
  return request.put(`/task/${id}`, data)
}

export function deleteTask(id) {
  return request.delete(`/task/${id}`)
}

export function toggleTaskStatus(id) {
  return request.put(`/task/${id}/toggle`)
}
