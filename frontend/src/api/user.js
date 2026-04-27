import request from '@/utils/request'

export function getProfile() {
  return request({
    url: '/user/profile',
    method: 'get'
  })
}

export function updateProfile(data) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

export function changePassword(data) {
  return request({
    url: '/user/change-password',
    method: 'post',
    data
  })
}

export function checkEmailExcludeSelf(email) {
  return request({
    url: '/user/check-email-exclude-self',
    method: 'get',
    params: { email }
  })
}

export function checkPhoneExcludeSelf(phone) {
  return request({
    url: '/user/check-phone-exclude-self',
    method: 'get',
    params: { phone }
  })
}
