import request from '@/utils/request'

export function getTasks(params) {
  return request({
    url: '/admin/tasks',
    method: 'get',
    params
  })
}

export function getTaskById(id) {
  return request({
    url: `/admin/tasks/${id}`,
    method: 'get'
  })
}

export function createTask(data) {
  return request({
    url: '/admin/tasks',
    method: 'post',
    data
  })
}

export function updateTask(id, data) {
  return request({
    url: `/admin/tasks/${id}`,
    method: 'put',
    data
  })
}

export function deleteTask(id) {
  return request({
    url: `/admin/tasks/${id}`,
    method: 'delete'
  })
}

export function deleteTasks(ids) {
  return request({
    url: '/admin/tasks/delete',
    method: 'post',
    data: { ids }
  })
}

export function advanceTask(data) {
  return request({
    url: '/admin/tasks/advance',
    method: 'post',
    data
  })
}

export function addTaskMember(data) {
  return request({
    url: '/admin/tasks/members',
    method: 'post',
    data
  })
}

export function removeTaskMember(taskId, userId) {
  return request({
    url: `/admin/tasks/members/${taskId}/${userId}`,
    method: 'delete'
  })
}

export function getTaskMembers(id) {
  return request({
    url: `/admin/tasks/${id}/members`,
    method: 'get'
  })
}

export function getTaskProgress(id) {
  return request({
    url: `/admin/tasks/${id}/progress`,
    method: 'get'
  })
}

export function getDeletedTasks(params) {
  return request({
    url: '/admin/tasks/recycle',
    method: 'get',
    params
  })
}

export function restoreTask(id) {
  return request({
    url: `/admin/tasks/${id}/restore`,
    method: 'post'
  })
}

export function restoreTasks(ids) {
  return request({
    url: '/admin/tasks/restore',
    method: 'post',
    data: { ids }
  })
}

export function permanentDeleteTask(id) {
  return request({
    url: `/admin/tasks/${id}/permanent`,
    method: 'delete'
  })
}

export function permanentDeleteTasks(ids) {
  return request({
    url: '/admin/tasks/permanent-delete',
    method: 'post',
    data: { ids }
  })
}
