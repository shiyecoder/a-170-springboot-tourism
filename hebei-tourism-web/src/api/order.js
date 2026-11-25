import request from './request'

export function createOrder(data) {
  return request.post('/order/create', data)
}

export function payOrder(id) {
  return request.put(`/order/pay/${id}`)
}

export function cancelOrder(id) {
  return request.put(`/order/cancel/${id}`)
}

export function verifyOrder(id) {
  return request.put(`/order/verify/${id}`)
}

export function refundOrder(id, reason) {
  return request.put(`/order/refund/${id}`, { reason })
}

export function getOrderList(params) {
  return request.get('/order/list', { params })
}

export function getMyOrders(params) {
  return request.get('/order/my', { params })
}

export function getOrderDetail(id) {
  return request.get(`/order/detail/${id}`)
}
