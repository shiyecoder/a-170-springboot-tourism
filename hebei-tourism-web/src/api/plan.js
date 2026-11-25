import request from './request'

export function getPlanList() {
  return request.get('/plan/list')
}

export function getPlanDetail(id) {
  return request.get(`/plan/detail/${id}`)
}

export function savePlan(data) {
  return request.post('/plan/save', data)
}

export function deletePlan(id) {
  return request.delete(`/plan/delete/${id}`)
}
