import request from '@/utils/request'

export function checkIn(data) {
  return request({
    url: '/attendance/check-in',
    method: 'post',
    data
  })
}

export function checkOut(data) {
  return request({
    url: '/attendance/check-out',
    method: 'post',
    data
  })
}

export function getTodayAttendance() {
  return request({
    url: '/attendance/today',
    method: 'get'
  })
}

export function getAttendanceList(params) {
  return request({
    url: '/attendance',
    method: 'get',
    params
  })
}

export function getMonthAttendance(date) {
  return request({
    url: '/attendance/month',
    method: 'get',
    params: { date }
  })
}

export function getAttendanceStatistics(date) {
  return request({
    url: '/attendance/statistics',
    method: 'get',
    params: { date }
  })
}
