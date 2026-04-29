import request from '@/utils/request'

export function getProjects(params) {
  return request({
    url: '/project',
    method: 'get',
    params
  })
}

export function getProjectById(id) {
  return request({
    url: `/project/${id}`,
    method: 'get'
  })
}

export function createProject(data) {
  return request({
    url: '/project',
    method: 'post',
    data
  })
}

export function updateProject(id, data) {
  return request({
    url: `/project/${id}`,
    method: 'put',
    data
  })
}

export function deleteProject(id) {
  return request({
    url: `/project/${id}`,
    method: 'delete'
  })
}

export function advanceProject(data) {
  return request({
    url: '/project/advance',
    method: 'post',
    data
  })
}

export function addProjectMember(data) {
  return request({
    url: '/project/members',
    method: 'post',
    data
  })
}

export function removeProjectMember(projectId, userId) {
  return request({
    url: `/project/members/${projectId}/${userId}`,
    method: 'delete'
  })
}

export function getProjectMembers(id) {
  return request({
    url: `/project/${id}/members`,
    method: 'get'
  })
}

export function getProjectProgress(id) {
  return request({
    url: `/project/${id}/progress`,
    method: 'get'
  })
}

export function getProjectTasks(id) {
  return request({
    url: `/project/${id}/tasks`,
    method: 'get'
  })
}

export function calculateProjectProgress(id) {
  return request({
    url: `/project/${id}/calculate-progress`,
    method: 'post'
  })
}

export function getProjectStatistics() {
  return request({
    url: '/project/statistics',
    method: 'get'
  })
}
