import request from './request'

export function toggleCollection(data) {
  return request.post('/collection/toggle', data)
}

export function getCollectionList(params) {
  return request.get('/collection/list', { params })
}

export function checkCollection(targetType, targetId) {
  return request.get('/collection/check', { params: { targetType, targetId } })
}
