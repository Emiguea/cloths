import request from '@/utils/request'

export function getDefectiveProductList(params) {
  return request({
    url: '/defective-products/page',
    method: 'get',
    params
  })
}

export function getDefectiveProductById(id) {
  return request({
    url: `/defective-products/${id}`,
    method: 'get'
  })
}

export function getDefectiveProductByBatch(batchNo) {
  return request({
    url: `/defective-products/batch/${batchNo}`,
    method: 'get'
  })
}

export function getDefectiveProductByWorker(workerCode) {
  return request({
    url: `/defective-products/worker/${workerCode}`,
    method: 'get'
  })
}

export function getTraceByBatch(batchNo) {
  return request({
    url: `/defective-products/trace/batch/${batchNo}`,
    method: 'get'
  })
}

export function getTraceByWorker(workerCode) {
  return request({
    url: `/defective-products/trace/worker/${workerCode}`,
    method: 'get'
  })
}

export function getDefectiveStatistics() {
  return request({
    url: '/defective-products/statistics',
    method: 'get'
  })
}

export function createDefectiveProduct(data) {
  return request({
    url: '/defective-products',
    method: 'post',
    data
  })
}

export function updateDefectiveProduct(data) {
  return request({
    url: '/defective-products',
    method: 'put',
    data
  })
}

export function deleteDefectiveProduct(id) {
  return request({
    url: `/defective-products/${id}`,
    method: 'delete'
  })
}
