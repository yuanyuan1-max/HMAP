import request from './request'

// 获取所有评论
export const getComments = () => {
  return request({
    url: '/comments',
    method: 'get'
  })
}

// 获取评论详情
export const getCommentById = (id) => {
  return request({
    url: `/comments/${id}`,
    method: 'get'
  })
}

// 创建评论
export const createComment = (data) => {
  return request({
    url: '/comments',
    method: 'post',
    data
  })
}

// 更新评论
export const updateComment = (id, data) => {
  return request({
    url: `/comments/${id}`,
    method: 'put',
    data
  })
}

// 删除评论
export const deleteComment = (id) => {
  return request({
    url: `/comments/${id}`,
    method: 'delete'
  })
}

// 根据教师ID获取评论
export const getCommentsByTeacherId = (teacherId) => {
  return request({
    url: `/comments/teacher/${teacherId}`,
    method: 'get'
  })
}

// 根据项目ID获取评论
export const getCommentsByProjectId = (projectId) => {
  return request({
    url: `/comments/project/${projectId}`,
    method: 'get'
  })
}

// 根据模块ID获取评论
export const getCommentsByModuleId = (moduleId) => {
  return request({
    url: `/comments/module/${moduleId}`,
    method: 'get'
  })
}

// 根据教师ID和项目ID获取评论
export const getCommentsByTeacherAndProject = (teacherId, projectId) => {
  return request({
    url: `/comments/teacher/${teacherId}/project/${projectId}`,
    method: 'get'
  })
}

// 根据教师ID和模块ID获取评论
export const getCommentsByTeacherAndModule = (teacherId, moduleId) => {
  return request({
    url: `/comments/teacher/${teacherId}/module/${moduleId}`,
    method: 'get'
  })
}

// 根据学生ID获取评论
export const getCommentsByStudentId = (studentId) => {
  return request({
    url: `/comments/student/${studentId}`,
    method: 'get'
  })
}
