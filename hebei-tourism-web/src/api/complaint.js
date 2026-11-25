import request from './request'

export function submitComplaint(data) {
  return request.post('/complaint/submit', data)
}

export function handleComplaint(id, data) {
  return request.put(`/complaint/handle/${id}`, data)
}

export function withdrawComplaint(id) {
  return request.put(`/complaint/withdraw/${id}`)
}

export function getComplaintList(params) {
  return request.get('/complaint/list', { params })
}

export function getMyComplaints(params) {
  return request.get('/complaint/my', { params })
}

export function getComplaintDetail(id) {
  return request.get(`/complaint/detail/${id}`)
}
