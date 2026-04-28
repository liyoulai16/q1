import request from '@/utils/request'

export function getLeaves(params) {
  return request({
    url: '/admin/leave',
    method: 'get',
    params
  })
}

export function getLeaveById(id) {
  return request({
    url: `/admin/leave/${id}`,
    method: 'get'
  })
}

export function approveLeave(id, data) {
  return request({
    url: `/admin/leave/${id}/approve`,
    method: 'post',
    data
  })
}

export function deleteLeave(id) {
  return request({
    url: `/admin/leave/${id}`,
    method: 'delete'
  })
}

export function deleteLeaves(ids) {
  return request({
    url: '/admin/leave/delete',
    method: 'post',
    data: { ids }
  })
}

export function getDeletedLeaves(params) {
  return request({
    url: '/admin/leave/recycle',
    method: 'get',
    params
  })
}

export function restoreLeave(id) {
  return request({
    url: `/admin/leave/${id}/restore`,
    method: 'post'
  })
}

export function restoreLeaves(ids) {
  return request({
    url: '/admin/leave/restore',
    method: 'post',
    data: { ids }
  })
}

export function permanentDeleteLeave(id) {
  return request({
    url: `/admin/leave/${id}/permanent`,
    method: 'delete'
  })
}

export function permanentDeleteLeaves(ids) {
  return request({
    url: '/admin/leave/permanent-delete',
    method: 'post',
    data: { ids }
  })
}

export function getLeaveStatistics(startDate, endDate) {
  return request({
    url: '/admin/leave/statistics',
    method: 'get',
    params: { startDate, endDate }
  })
}
