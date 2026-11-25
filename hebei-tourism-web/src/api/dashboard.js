import request from './request'

export function getAdminDashboard() {
  return request.get('/dashboard/admin')
}

export function getMerchantDashboard() {
  return request.get('/dashboard/merchant')
}
