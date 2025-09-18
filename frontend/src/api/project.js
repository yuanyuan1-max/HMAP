import request from './request'

// 获取所有项目
export const getProjects = () => {
  return request({
    url: '/projects',
    method: 'get'
  })
}

// 获取项目详情
export const getProjectById = (id) => {
  return request({
    url: `/projects/${id}`,
    method: 'get'
  })
}

// 创建项目
export const createProject = (data) => {
  return request({
    url: '/projects',
    method: 'post',
    data
  })
}

// 更新项目
export const updateProject = (id, data) => {
  return request({
    url: `/projects/${id}`,
    method: 'put',
    data
  })
}

// 删除项目
export const deleteProject = (id) => {
  return request({
    url: `/projects/${id}`,
    method: 'delete'
  })
}

// 根据团队ID获取项目
export const getProjectsByTeamId = (teamId) => {
  return request({
    url: `/projects/team/${teamId}`,
    method: 'get'
  })
}

// 根据比赛类型获取项目
export const getProjectsByCompetitionType = (competitionType) => {
  return request({
    url: `/projects/competition/${competitionType}`,
    method: 'get'
  })
}

// 根据学生ID获取项目
export const getProjectsByStudentId = (studentId) => {
  return request({
    url: `/projects/student/${studentId}`,
    method: 'get'
  })
}

// 根据教师ID获取项目
export const getProjectsByTeacherId = (teacherId) => {
  return request({
    url: `/projects/teacher/${teacherId}`,
    method: 'get'
  })
}

// 搜索项目
export const searchProjects = (projectName) => {
  return request({
    url: '/projects/search',
    method: 'get',
    params: { projectName }
  })
}
