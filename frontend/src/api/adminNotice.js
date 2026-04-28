import request from '@/utils/request'

export function getNotices(params) {
  return request({
    url: '/admin/notices',
    method: 'get',
    params
  })
}

export function getNoticeById(id) {
  return request({
    url: `/admin/notices/${id}`,
    method: 'get'
  })
}

export function createNotice(data) {
  return request({
    url: '/admin/notices',
    method: 'post',
    data
  })
}

export function updateNotice(id, data) {
  return request({
    url: `/admin/notices/${id}`,
    method: 'put',
    data
  })
}

export function deleteNotice(id) {
  return request({
    url: `/admin/notices/${id}`,
    method: 'delete'
  })
}

export function deleteNotices(ids) {
  return request({
    url: '/admin/notices/delete',
    method: 'post',
    data: { ids }
  })
}

export function publishNotice(id) {
  return request({
    url: `/admin/notices/${id}/publish`,
    method: 'post'
  })
}

export function revokeNotice(id) {
  return request({
    url: `/admin/notices/${id}/revoke`,
    method: 'post'
  })
}
