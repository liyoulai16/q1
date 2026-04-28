import request from '@/utils/request'

export function createLeave(data) {
  return request({
    url: '/leave',
    method: 'post',
    data
  })
}

export function updateLeave(id, data) {
  return request({
    url: `/leave/${id}`,
    method: 'put',
    data
  })
}

export function cancelLeave(id) {
  return request({
    url: `/leave/${id}/cancel`,
    method: 'post'
  })
}

export function getLeaveList(params) {
  return request({
    url: '/leave',
    method: 'get',
    params
  })
}

export function getLeaveById(id) {
  return request({
    url: `/leave/${id}`,
    method: 'get'
  })
}

export function getLeaveStatistics(date) {
  return request({
    url: '/leave/statistics',
    method: 'get',
    params: { date }
  })
}
