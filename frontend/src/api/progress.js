import request from '@/utils/request'

export function getProgressList(params) {
  return request({
    url: '/progress/page',
    method: 'get',
    params
  })
}

export function getProgressByOrderId(orderId) {
  return request({
    url: `/progress/order/${orderId}`,
    method: 'get'
  })
}

export function getProgressById(id) {
  return request({
    url: `/progress/${id}`,
    method: 'get'
  })
}

export function createProgress(data) {
  return request({
    url: '/progress',
    method: 'post',
    data
  })
}

export function updateProgress(data) {
  return request({
    url: '/progress',
    method: 'put',
    data
  })
}

export function startProgress(id) {
  return request({
    url: `/progress/${id}/start`,
    method: 'put'
  })
}

export function completeProgress(id) {
  return request({
    url: `/progress/${id}/complete`,
    method: 'put'
  })
}

export function deleteProgress(id) {
  return request({
    url: `/progress/${id}`,
    method: 'delete'
  })
}
