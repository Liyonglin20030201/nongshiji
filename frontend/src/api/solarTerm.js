import request from './request'

export function getCurrentSolarTerm() {
  return request({
    url: '/solar-terms/current',
    method: 'get'
  })
}

export function getAllSolarTerms(year) {
  return request({
    url: '/solar-terms',
    method: 'get',
    params: { year }
  })
}
