import request from '@/utils/request'

export function getDocuments(params) {
  return request({
    url: '/admin/documents',
    method: 'get',
    params
  })
}

export function getDocumentById(id) {
  return request({
    url: `/admin/documents/${id}`,
    method: 'get'
  })
}

export function createDocument(data) {
  return request({
    url: '/admin/documents',
    method: 'post',
    data
  })
}

export function updateDocument(id, data) {
  return request({
    url: `/admin/documents/${id}`,
    method: 'put',
    data
  })
}

export function deleteDocument(id) {
  return request({
    url: `/admin/documents/${id}`,
    method: 'delete'
  })
}

export function deleteDocuments(ids) {
  return request({
    url: '/admin/documents/delete',
    method: 'post',
    data: { ids }
  })
}

export function publishDocument(id) {
  return request({
    url: `/admin/documents/${id}/publish`,
    method: 'post'
  })
}

export function revokeDocument(id) {
  return request({
    url: `/admin/documents/${id}/revoke`,
    method: 'post'
  })
}

export function getDeletedDocuments(params) {
  return request({
    url: '/admin/documents/recycle',
    method: 'get',
    params
  })
}

export function restoreDocument(id) {
  return request({
    url: `/admin/documents/${id}/restore`,
    method: 'post'
  })
}

export function restoreDocuments(ids) {
  return request({
    url: '/admin/documents/restore',
    method: 'post',
    data: { ids }
  })
}

export function permanentDeleteDocument(id) {
  return request({
    url: `/admin/documents/${id}/permanent`,
    method: 'delete'
  })
}

export function permanentDeleteDocuments(ids) {
  return request({
    url: '/admin/documents/permanent-delete',
    method: 'post',
    data: { ids }
  })
}
