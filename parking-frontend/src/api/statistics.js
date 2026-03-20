import request from '@/utils/request'

export function getDashboard() {
  return request({
    url: '/statistics/dashboard',
    method: 'get'
  })
}

export function getRevenue(days) {
  return request({
    url: '/statistics/revenue',
    method: 'get',
    params: { days }
  })
}

export function getReservationTrend(days) {
  return request({
    url: '/statistics/reservations',
    method: 'get',
    params: { days }
  })
}
