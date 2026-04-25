import request from './request'

export function getMyOrders(params) {
  return request({
    url: '/orders',
    method: 'get',
    params
  })
}

export function getFarmerOrders(params) {
  return request({
    url: '/orders/farmer',
    method: 'get',
    params
  })
}

export function getOrder(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

export function createOrder(data) {
  return request({
    url: '/orders',
    method: 'post',
    data
  })
}

export function payOrder(id, paymentMethod) {
  return request({
    url: `/orders/${id}/pay`,
    method: 'post',
    params: { paymentMethod }
  })
}

export function shipOrder(id) {
  return request({
    url: `/orders/${id}/ship`,
    method: 'post'
  })
}

export function confirmDelivery(id) {
  return request({
    url: `/orders/${id}/confirm`,
    method: 'post'
  })
}
