import request from './request'

// 获取所有模块
export const getModules = () => {
  return request({
    url: '/modules',
    method: 'get'
  })
}

// 获取模块详情
export const getModuleById = (id) => {
  return request({
    url: `/modules/${id}`,
    method: 'get'
  })
}

// 创建模块
export const createModule = (data) => {
  return request({
    url: '/modules',
    method: 'post',
    data
  })
}

// 更新模块
export const updateModule = (id, data) => {
  return request({
    url: `/modules/${id}`,
    method: 'put',
    data
  })
}

// 删除模块
export const deleteModule = (id) => {
  return request({
    url: `/modules/${id}`,
    method: 'delete'
  })
}

// 根据项目ID获取模块
export const getModulesByProjectId = (projectId) => {
  return request({
    url: `/modules/project/${projectId}`,
    method: 'get'
  })
}

// 根据负责学生ID获取模块
export const getModulesByResponsibleStudentId = (studentId) => {
  return request({
    url: `/modules/responsible/${studentId}`,
    method: 'get'
  })
}

// 根据学生ID获取模块
export const getModulesByStudentId = (studentId) => {
  return request({
    url: `/modules/student/${studentId}`,
    method: 'get'
  })
}

// 根据教师ID获取模块
export const getModulesByTeacherId = (teacherId) => {
  return request({
    url: `/modules/teacher/${teacherId}`,
    method: 'get'
  })
}

// 搜索模块
export const searchModules = (moduleName) => {
  return request({
    url: '/modules/search',
    method: 'get',
    params: { moduleName }
  })
}

// 分配模块给学生
export const assignModuleToStudent = (moduleId, studentId) => {
  return request({
    url: `/modules/${moduleId}/assign/${studentId}`,
    method: 'post'
  })
}

// 取消模块分配
export const unassignModule = (moduleId) => {
  return request({
    url: `/modules/${moduleId}/unassign`,
    method: 'post'
  })
}

// 根据团队ID获取模块
export const getModulesByTeamId = (teamId) => {
  return request({
    url: `/modules/team/${teamId}`,
    method: 'get'
  })
}