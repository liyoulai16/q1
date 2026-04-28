import request from '@/utils/request'

export function getLatestDocuments(limit) {
  return request({
    url: '/document/latest',
    method: 'get',
    params: { limit }
  })
}

export function getDocuments(params) {
  return request({
    url: '/document',
    method: 'get',
    params
  })
}

export function getDocumentById(id) {
  return request({
    url: `/document/${id}`,
    method: 'get'
  })
}

export function recordDownload(id) {
  return request({
    url: `/document/${id}/download`,
    method: 'post'
  })
}
