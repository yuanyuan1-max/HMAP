import request from './request'

/**
 * 创建教师
 */
export const createTeacher = (data) => {
  return request({
    url: '/teachers',
    method: 'post',
    data
  })
}

/**
 * 根据ID获取教师
 */
export const getTeacherById = (id) => {
  return request({
    url: `/teachers/${id}`,
    method: 'get'
  })
}

/**
 * 获取所有教师
 */
export const getTeachers = () => {
  return request({
    url: '/teachers',
    method: 'get'
  })
}

/**
 * 更新教师信息
 */
export const updateTeacher = (id, data) => {
  return request({
    url: `/teachers/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除教师
 */
export const deleteTeacher = (id) => {
  return request({
    url: `/teachers/${id}`,
    method: 'delete'
  })
}

/**
 * 教师指导团队
 */
export const guideTeam = (teacherId, teamId) => {
  return request({
    url: `/teachers/${teacherId}/teams/${teamId}`,
    method: 'post'
  })
}

/**
 * 教师停止指导团队
 */
export const stopGuidingTeam = (teacherId, teamId) => {
  return request({
    url: `/teachers/${teacherId}/teams/${teamId}`,
    method: 'delete'
  })
}

/**
 * 获取教师指导的团队
 */
export const getTeacherTeams = (teacherId) => {
  return request({
    url: `/teachers/${teacherId}/teams`,
    method: 'get'
  })
}

/**
 * 搜索教师
 */
export const searchTeachersByName = (name) => {
  return request({
    url: '/teachers/search',
    method: 'get',
    params: { name }
  })
}
