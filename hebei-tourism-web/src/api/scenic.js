import request from './request'

export function getScenicList(params) {
  return request.get('/scenic/list', { params })
}

export function getScenicDetail(id) {
  return request.get(`/scenic/detail/${id}`)
}

export function addScenic(data) {
  return request.post('/scenic/add', data)
}

export function updateScenic(data) {
  return request.put('/scenic/update', data)
}

export function updateScenicStatus(id, status) {
  return request.put(`/scenic/status/${id}`, null, { params: { status } })
}

export function deleteScenic(id) {
  return request.delete(`/scenic/delete/${id}`)
}

export function getTopRated(limit = 6) {
  return request.get('/scenic/topRated', { params: { limit } })
}

export function getCities() {
  return request.get('/scenic/cities')
}
