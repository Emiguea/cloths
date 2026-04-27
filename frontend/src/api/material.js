import request from '@/utils/request'

export function getMaterialList(params) {
  return request({
    url: '/materials/page',
    method: 'get',
    params
  })
}

export function getMaterialAll(params) {
  return request({
    url: '/materials/list',
    method: 'get',
    params
  })
}

export function getMaterialById(id) {
  return request({
    url: `/materials/${id}`,
    method: 'get'
  })
}

export function createMaterial(data) {
  return request({
    url: '/materials',
    method: 'post',
    data
  })
}

export function updateMaterial(data) {
  return request({
    url: '/materials',
    method: 'put',
    data
  })
}

export function deleteMaterial(id) {
  return request({
    url: `/materials/${id}`,
    method: 'delete'
  })
}

export function batchDeleteMaterials(ids) {
  return request({
    url: '/materials/batchDelete',
    method: 'post',
    data: ids
  })
}
