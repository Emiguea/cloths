import request from '@/utils/request'

export function getNotificationList(params) {
  return request({
    url: '/notifications/page',
    method: 'get',
    params
  })
}

export function getUnreadNotifications() {
  return request({
    url: '/notifications/unread',
    method: 'get'
  })
}

export function getUnreadCount() {
  return request({
    url: '/notifications/unread/count',
    method: 'get'
  })
}

export function markAsRead(id) {
  return request({
    url: `/notifications/${id}/read`,
    method: 'put'
  })
}

export function markAllAsRead() {
  return request({
    url: '/notifications/read-all',
    method: 'put'
  })
}
