import request from '@/utils/request'

export function getMyOrders() {
  return request({
    url: '/orders/my',
    method: 'get'
  })
}

export function getAllOrders(params) {
  return request({
    url: '/orders',
    method: 'get',
    params
  })
}

export function getOrder(id) {
  return request({
    url: '/orders/' + id,
    method: 'get'
  })
}

export function updatePayStatus(id, payStatus) {
  return request({
    url: '/orders/' + id + '/pay',
    method: 'put',
    params: { payStatus }
  })
}

export function completeOrder(id, exitTime) {
  return request({
    url: '/orders/' + id + '/complete',
    method: 'put',
    params: { exitTime }
  })
}
