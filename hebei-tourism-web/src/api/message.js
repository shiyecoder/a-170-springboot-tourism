import request from './request'

export function getMessageList(params) {
  return request.get('/message/list', { params })
}

export function markRead(id) {
  return request.put(`/message/read/${id}`)
}

export function markAllRead() {
  return request.put('/message/readAll')
}

export function getUnreadCount() {
  return request.get('/message/unreadCount')
}
