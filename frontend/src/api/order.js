import request from '@/utils/request'

export function getOrderList(params) {
  return request({
    url: '/orders/page',
    method: 'get',
    params
  })
}

export function getOrderById(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

export function generateOrderNo() {
  return request({
    url: '/orders/generateNo',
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

export function updateOrder(data) {
  return request({
    url: '/orders',
    method: 'put',
    data
  })
}

export function updateOrderStatus(id, status) {
  return request({
    url: `/orders/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function deleteOrder(id) {
  return request({
    url: `/orders/${id}`,
    method: 'delete'
  })
}

export function batchDeleteOrders(ids) {
  return request({
    url: '/orders/batchDelete',
    method: 'post',
    data: ids
  })
}
