import request from './request'

export function login(data) {
  return request.post('/user/login', data)
}

export function register(data) {
  return request.post('/user/register', data)
}

export function resetPassword(data) {
  return request.post('/user/resetPassword', data)
}

export function getUserInfo() {
  return request.get('/user/info')
}

export function updateUserInfo(data) {
  return request.put('/user/update', data)
}

export function changePassword(data) {
  return request.put('/user/password', data)
}

export function getUserList(params) {
  return request.get('/user/list', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/user/status/${id}`, null, { params: { status } })
}

export function addManagedUser(data) {
  return request.post('/user/manage/add', data)
}

export function updateManagedUser(data) {
  return request.put('/user/manage/update', data)
}

export function deleteManagedUser(id) {
  return request.delete(`/user/manage/delete/${id}`)
}
