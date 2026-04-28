import request from '@/utils/request'

export function getLatestNotices(limit) {
  return request({
    url: '/notice/latest',
    method: 'get',
    params: { limit }
  })
}

export function getNotices(params) {
  return request({
    url: '/notice',
    method: 'get',
    params
  })
}

export function getNoticeById(id) {
  return request({
    url: `/notice/${id}`,
    method: 'get'
  })
}
