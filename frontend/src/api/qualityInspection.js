import request from '@/utils/request'

export function getQualityInspectionList(params) {
  return request({
    url: '/quality-inspections/page',
    method: 'get',
    params
  })
}

export function getQualityInspectionById(id) {
  return request({
    url: `/quality-inspections/${id}`,
    method: 'get'
  })
}

export function getQualityInspectionByBatch(batchNo) {
  return request({
    url: `/quality-inspections/batch/${batchNo}`,
    method: 'get'
  })
}

export function createQualityInspection(data) {
  return request({
    url: '/quality-inspections',
    method: 'post',
    data
  })
}

export function updateQualityInspection(data) {
  return request({
    url: '/quality-inspections',
    method: 'put',
    data
  })
}

export function deleteQualityInspection(id) {
  return request({
    url: `/quality-inspections/${id}`,
    method: 'delete'
  })
}
