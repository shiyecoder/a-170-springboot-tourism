import request from './request'

export function addReview(data) {
  return request.post('/review/add', data)
}

export function updateReview(data) {
  return request.put('/review/update', data)
}

export function deleteReview(id) {
  return request.delete(`/review/delete/${id}`)
}

export function updateReviewStatus(id, status) {
  return request.put(`/review/status/${id}`, null, { params: { status } })
}

export function getReviewList(params) {
  return request.get('/review/list', { params })
}
