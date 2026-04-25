import request from './request'

export function getPublicProducts(params) {
  return request({
    url: '/products/public/list',
    method: 'get',
    params
  })
}

export function getPublicProduct(id) {
  return request({
    url: `/products/public/${id}`,
    method: 'get'
  })
}

export function getMyProducts(params) {
  return request({
    url: '/products/my',
    method: 'get',
    params
  })
}

export function createProduct(data) {
  return request({
    url: '/products',
    method: 'post',
    data
  })
}

export function updateProduct(id, data) {
  return request({
    url: `/products/${id}`,
    method: 'put',
    data
  })
}

export function deleteProduct(id) {
  return request({
    url: `/products/${id}`,
    method: 'delete'
  })
}

export function toggleProductStatus(id) {
  return request({
    url: `/products/${id}/toggle-status`,
    method: 'post'
  })
}

export function onShelfProduct(id) {
  return request({
    url: `/products/${id}/on-shelf`,
    method: 'post'
  })
}

export function offShelfProduct(id) {
  return request({
    url: `/products/${id}/off-shelf`,
    method: 'post'
  })
}
