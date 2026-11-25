import request from './request'

export function getMerchantInfo() {
  return request.get('/merchant/info')
}

export function getMerchantDetail(id) {
  return request.get(`/merchant/detail/${id}`)
}

export function updateMerchantInfo(data) {
  return request.put('/merchant/update', data)
}

export function getMerchantList(params) {
  return request.get('/merchant/list', { params })
}

export function auditMerchant(id, data) {
  return request.put(`/merchant/audit/${id}`, data)
}
