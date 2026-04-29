import request from '@/utils/request'

export function getTasks(params) {
  return request({
    url: '/task',
    method: 'get',
    params
  })
}

export function getTaskById(id) {
  return request({
    url: `/task/${id}`,
    method: 'get'
  })
}

export function createTask(data) {
  return request({
    url: '/task',
    method: 'post',
    data
  })
}

export function updateTask(id, data) {
  return request({
    url: `/task/${id}`,
    method: 'put',
    data
  })
}

export function deleteTask(id) {
  return request({
    url: `/task/${id}`,
    method: 'delete'
  })
}

export function advanceTask(data) {
  return request({
    url: '/task/advance',
    method: 'post',
    data
  })
}

export function addTaskMember(data) {
  return request({
    url: '/task/members',
    method: 'post',
    data
  })
}

export function removeTaskMember(taskId, userId) {
  return request({
    url: `/task/members/${taskId}/${userId}`,
    method: 'delete'
  })
}

export function getTaskMembers(id) {
  return request({
    url: `/task/${id}/members`,
    method: 'get'
  })
}

export function getTaskProgress(id) {
  return request({
    url: `/task/${id}/progress`,
    method: 'get'
  })
}

export function getTaskStatistics() {
  return request({
    url: '/task/statistics',
    method: 'get'
  })
}
