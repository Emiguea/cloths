import request from '@/utils/request'

export function getRecordList(params) {
  return request({
    url: '/records/page',
    method: 'get',
    params
  })
}

export function getRecordById(id) {
  return request({
    url: `/records/${id}`,
    method: 'get'
  })
}

export function createRecord(data) {
  return request({
    url: '/records',
    method: 'post',
    data
  })
}

export function updateRecord(data) {
  return request({
    url: '/records',
    method: 'put',
    data
  })
}

export function deleteRecord(id) {
  return request({
    url: `/records/${id}`,
    method: 'delete'
  })
}

export function getDailyStatistics(params) {
  return request({
    url: '/records/statistics/daily',
    method: 'get',
    params
  })
}

export function getOrderStatistics(orderId) {
  return request({
    url: `/records/statistics/order/${orderId}`,
    method: 'get'
  })
}

export function getWorkerStatistics(params) {
  return request({
    url: '/records/statistics/worker',
    method: 'get',
    params
  })
}
