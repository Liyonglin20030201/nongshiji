import request from './request'

export function getCart() {
  return request({
    url: '/cart',
    method: 'get'
  })
}

export function addToCart(data) {
  return request({
    url: '/cart/add',
    method: 'post',
    data
  })
}

export function updateCartItem(id, data) {
  return request({
    url: `/cart/${id}`,
    method: 'put',
    data
  })
}

export function removeFromCart(id) {
  return request({
    url: `/cart/${id}`,
    method: 'delete'
  })
}
