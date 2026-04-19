import request from '../utils/request'

export function getWebsiteList() {
  return request.get('/website/list')
}

export function addWebsite(data) {
  return request.post('/website', data)
}

export function updateWebsite(id, data) {
  return request.put(`/website/${id}`, data)
}

export function deleteWebsite(id) {
  return request.delete(`/website/${id}`)
}
