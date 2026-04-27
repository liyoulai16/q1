import request from '@/utils/request'

export function getUsers(params) {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'get'
  })
}

export function createUser(data) {
  return request({
    url: '/admin/users',
    method: 'post',
    data
  })
}

export function updateUser(id, data) {
  return request({
    url: `/admin/users/${id}`,
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/admin/users/${id}`,
    method: 'delete'
  })
}

export function deleteUsers(ids) {
  return request({
    url: '/admin/users/delete',
    method: 'post',
    data: { ids }
  })
}

export function resetPassword(id, newPassword) {
  return request({
    url: `/admin/users/${id}/reset-password`,
    method: 'post',
    params: { newPassword }
  })
}

export function checkUsername(username) {
  return request({
    url: '/admin/users/check-username',
    method: 'get',
    params: { username }
  })
}

export function checkEmail(email, excludeId) {
  return request({
    url: '/admin/users/check-email',
    method: 'get',
    params: { email, excludeId }
  })
}

export function checkPhone(phone, excludeId) {
  return request({
    url: '/admin/users/check-phone',
    method: 'get',
    params: { phone, excludeId }
  })
}
