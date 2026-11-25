import request from './request'

export function getAuditList(params) {
  return request.get('/audit/list', { params })
}

export function getAuditDetail(id) {
  return request.get(`/audit/detail/${id}`)
}

export function handleAudit(id, data) {
  return request.put(`/audit/handle/${id}`, data)
}
