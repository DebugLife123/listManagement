import request from '../utils/request'

export function addPomodoroRecord(data) {
  return request.post('/pomodoro', data)
}

export function getPomodoroList(date) {
  return request.get('/pomodoro/list', { params: { date } })
}

export function getPomodoroStatistics() {
  return request.get('/pomodoro/statistics')
}
