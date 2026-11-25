import request from './request'

export function getProductList(params) {
  return request.get('/product/list', { params })
}

export function getProductDetail(id) {
  return request.get(`/product/detail/${id}`)
}

export function addProduct(data) {
  return request.post('/product/add', data)
}

export function updateProduct(data) {
  return request.put('/product/update', data)
}

export function updateProductStatus(id, status) {
  return request.put(`/product/status/${id}`, null, { params: { status } })
}

export function batchUpdateProductStatus(ids, status) {
  return request.put('/product/batchStatus', { ids, status })
}
