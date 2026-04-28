import request from '@/utils/request'

export function getAttendances(params) {
  return request({
    url: '/admin/attendance',
    method: 'get',
    params
  })
}

export function getAttendanceById(id) {
  return request({
    url: `/admin/attendance/${id}`,
    method: 'get'
  })
}

export function createAttendance(data) {
  return request({
    url: '/admin/attendance',
    method: 'post',
    data
  })
}

export function updateAttendance(id, data) {
  return request({
    url: `/admin/attendance/${id}`,
    method: 'put',
    data
  })
}

export function deleteAttendance(id) {
  return request({
    url: `/admin/attendance/${id}`,
    method: 'delete'
  })
}

export function deleteAttendances(ids) {
  return request({
    url: '/admin/attendance/delete',
    method: 'post',
    data: { ids }
  })
}

export function addComment(id, adminComment) {
  return request({
    url: `/admin/attendance/${id}/comment`,
    method: 'post',
    data: { adminComment }
  })
}

export function getDeletedAttendances(params) {
  return request({
    url: '/admin/attendance/recycle',
    method: 'get',
    params
  })
}

export function restoreAttendance(id) {
  return request({
    url: `/admin/attendance/${id}/restore`,
    method: 'post'
  })
}

export function restoreAttendances(ids) {
  return request({
    url: '/admin/attendance/restore',
    method: 'post',
    data: { ids }
  })
}

export function permanentDeleteAttendance(id) {
  return request({
    url: `/admin/attendance/${id}/permanent`,
    method: 'delete'
  })
}

export function permanentDeleteAttendances(ids) {
  return request({
    url: '/admin/attendance/permanent-delete',
    method: 'post',
    data: { ids }
  })
}
