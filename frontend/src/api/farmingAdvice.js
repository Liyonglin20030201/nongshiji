import request from './request'

export function getCurrentAdvice(latitude, longitude) {
  return request({
    url: '/farming-advice/current',
    method: 'get',
    params: { latitude, longitude }
  })
}

export function getAdviceByLocation(data) {
  return request({
    url: '/farming-advice/by-location',
    method: 'post',
    data
  })
}
