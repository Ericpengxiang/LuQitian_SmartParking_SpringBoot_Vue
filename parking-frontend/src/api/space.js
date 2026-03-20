import request from '@/utils/request'

export function getSpaces(params) {
  return request({
    url: '/spaces',
    method: 'get',
    params
  })
}

export function getSpace(id) {
  return request({
    url: '/spaces/' + id,
    method: 'get'
  })
}

export function addSpace(data) {
  return request({
    url: '/spaces',
    method: 'post',
    data
  })
}

export function updateSpace(id, data) {
  return request({
    url: '/spaces/' + id,
    method: 'put',
    data
  })
}

export function updateSpaceStatus(id, status) {
  return request({
    url: '/spaces/' + id + '/status',
    method: 'put',
    params: { status }
  })
}

export function deleteSpace(id) {
  return request({
    url: '/spaces/' + id,
    method: 'delete'
  })
}
