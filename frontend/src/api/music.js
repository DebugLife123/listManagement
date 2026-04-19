import request from '../utils/request'

export const getMusicList = () => {
  return request.get('/music/list')
}

export const uploadMusic = (formData) => {
  return request.post('/music/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

export const deleteMusic = (id) => {
  return request.delete(`/music/${id}`)
}
