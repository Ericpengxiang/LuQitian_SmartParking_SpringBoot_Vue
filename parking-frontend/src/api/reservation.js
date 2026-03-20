import request from '@/utils/request'

export function getMyReservations() {
  return request({
    url: '/reservations/my',
    method: 'get'
  })
}

export function getAllReservations(params) {
  return request({
    url: '/reservations',
    method: 'get',
    params
  })
}

export function createReservation(data) {
  return request({
    url: '/reservations',
    method: 'post',
    data
  })
}

export function cancelReservation(id) {
  return request({
    url: '/reservations/' + id + '/cancel',
    method: 'post'
  })
}

export function cancelReservationAdmin(id) {
  return request({
    url: '/reservations/' + id + '/cancel-admin',
    method: 'post'
  })
}
