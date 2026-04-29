import request from '@/utils/request'

export function getProjects(params) {
  return request({
    url: '/admin/projects',
    method: 'get',
    params
  })
}

export function getProjectById(id) {
  return request({
    url: `/admin/projects/${id}`,
    method: 'get'
  })
}

export function createProject(data) {
  return request({
    url: '/admin/projects',
    method: 'post',
    data
  })
}

export function updateProject(id, data) {
  return request({
    url: `/admin/projects/${id}`,
    method: 'put',
    data
  })
}

export function deleteProject(id) {
  return request({
    url: `/admin/projects/${id}`,
    method: 'delete'
  })
}

export function deleteProjects(ids) {
  return request({
    url: '/admin/projects/delete',
    method: 'post',
    data: { ids }
  })
}

export function advanceProject(data) {
  return request({
    url: '/admin/projects/advance',
    method: 'post',
    data
  })
}

export function addProjectMember(data) {
  return request({
    url: '/admin/projects/members',
    method: 'post',
    data
  })
}

export function removeProjectMember(projectId, userId) {
  return request({
    url: `/admin/projects/members/${projectId}/${userId}`,
    method: 'delete'
  })
}

export function getProjectMembers(id) {
  return request({
    url: `/admin/projects/${id}/members`,
    method: 'get'
  })
}

export function getProjectProgress(id) {
  return request({
    url: `/admin/projects/${id}/progress`,
    method: 'get'
  })
}

export function getProjectTasks(id) {
  return request({
    url: `/admin/projects/${id}/tasks`,
    method: 'get'
  })
}

export function calculateProjectProgress(id) {
  return request({
    url: `/admin/projects/${id}/calculate-progress`,
    method: 'post'
  })
}

export function getDeletedProjects(params) {
  return request({
    url: '/admin/projects/recycle',
    method: 'get',
    params
  })
}

export function restoreProject(id) {
  return request({
    url: `/admin/projects/${id}/restore`,
    method: 'post'
  })
}

export function restoreProjects(ids) {
  return request({
    url: '/admin/projects/restore',
    method: 'post',
    data: { ids }
  })
}

export function permanentDeleteProject(id) {
  return request({
    url: `/admin/projects/${id}/permanent`,
    method: 'delete'
  })
}

export function permanentDeleteProjects(ids) {
  return request({
    url: '/admin/projects/permanent-delete',
    method: 'post',
    data: { ids }
  })
}
