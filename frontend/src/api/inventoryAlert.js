import request from '@/utils/request'

export function getInventoryAlertList(params) {
  return request({
    url: '/inventory-alerts/page',
    method: 'get',
    params
  })
}

export function getActiveAlerts() {
  return request({
    url: '/inventory-alerts/active',
    method: 'get'
  })
}

export function getInventoryAlertById(id) {
  return request({
    url: `/inventory-alerts/${id}`,
    method: 'get'
  })
}

export function handleAlert(id, data) {
  return request({
    url: `/inventory-alerts/${id}/handle`,
    method: 'put',
    data
  })
}

export function manualCheck() {
  return request({
    url: '/inventory-alerts/check',
    method: 'post'
  })
}
