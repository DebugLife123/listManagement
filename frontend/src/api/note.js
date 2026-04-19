import request from '../utils/request'

export function getNoteList(params) {
  return request.get('/note/list', { params })
}

export function addNote(data) {
  return request.post('/note', data)
}

export function updateNote(id, data) {
  return request.put(`/note/${id}`, data)
}

export function deleteNote(id) {
  return request.delete(`/note/${id}`)
}
