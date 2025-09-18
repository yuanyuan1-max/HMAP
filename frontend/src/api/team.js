import request from './request'

// 获取所有团队
export const getTeams = () => {
  return request({
    url: '/teams',
    method: 'get'
  })
}

// 获取我的团队
export const getMyTeams = () => {
  return request({
    url: '/teams/my-teams',
    method: 'get'
  })
}

// 获取团队详情
export const getTeamById = (id) => {
  return request({
    url: `/teams/${id}`,
    method: 'get'
  })
}

// 创建团队
export const createTeam = (data) => {
  return request({
    url: '/teams',
    method: 'post',
    data
  })
}

// 更新团队
export const updateTeam = (id, data) => {
  return request({
    url: `/teams/${id}`,
    method: 'put',
    data
  })
}

// 删除团队
export const deleteTeam = (id) => {
  return request({
    url: `/teams/${id}`,
    method: 'delete'
  })
}

// 添加学生到团队
export const addStudentToTeam = (teamId, studentId, role) => {
  return request({
    url: `/teams/${teamId}/students/${studentId}`,
    method: 'post',
    params: { role }
  })
}

// 从团队中移除学生
export const removeStudentFromTeam = (teamId, studentId) => {
  return request({
    url: `/teams/${teamId}/students/${studentId}`,
    method: 'delete'
  })
}

// 添加教师到团队
export const addTeacherToTeam = (teamId, teacherId) => {
  return request({
    url: `/teams/${teamId}/teachers/${teacherId}`,
    method: 'post'
  })
}

// 从团队中移除教师
export const removeTeacherFromTeam = (teamId, teacherId) => {
  return request({
    url: `/teams/${teamId}/teachers/${teacherId}`,
    method: 'delete'
  })
}

// 获取团队成员
export const getTeamStudents = (teamId) => {
  return request({
    url: `/teams/${teamId}/students`,
    method: 'get'
  })
}

// 获取团队教师
export const getTeamTeachers = (teamId) => {
  return request({
    url: `/teams/${teamId}/teachers`,
    method: 'get'
  })
}

// 搜索团队
export const searchTeams = (teamName) => {
  return request({
    url: '/teams/search',
    method: 'get',
    params: { teamName }
  })
}

// 根据学生ID获取团队
export const getTeamsByStudentId = (studentId) => {
  return request({
    url: `/teams/student/${studentId}`,
    method: 'get'
  })
}

// 根据教师ID获取团队
export const getTeamsByTeacherId = (teacherId) => {
  return request({
    url: `/teachers/${teacherId}/teams`,
    method: 'get'
  })
}

// 生成团队邀请码
export const generateTeamInviteCode = (teamId) => {
  return request({
    url: `/teams/${teamId}/invite-code`,
    method: 'post'
  })
}

// 通过邀请码加入团队
export const joinTeamByInviteCode = (inviteCode) => {
  return request({
    url: '/teams/join-by-invite',
    method: 'post',
    data: {
      inviteCode
    }
  })
}

// 踢出团队成员
export const removeTeamMember = (teamId, studentId) => {
  return request({
    url: `/teams/${teamId}/members/${studentId}`,
    method: 'delete'
  })
}

// 解散团队
export const dissolveTeam = (teamId) => {
  return request({
    url: `/teams/${teamId}/dissolve`,
    method: 'delete'
  })
}

// 获取用户在团队中的角色
export const getUserRoleInTeam = (teamId) => {
  return request({
    url: `/teams/${teamId}/user-role`,
    method: 'get'
  })
}

// 搜索所有可搜索的团队
export const searchAllTeams = () => {
  return request({
    url: '/teams/search',
    method: 'get'
  })
}

// 根据团队名称搜索团队
export const searchTeamsByName = (teamName) => {
  return request({
    url: '/teams/search/name',
    method: 'get',
    params: { teamName }
  })
}

// 设置团队是否可搜索
export const setTeamSearchable = (teamId, isSearchable) => {
  return request({
    url: `/teams/${teamId}/searchable`,
    method: 'put',
    params: { isSearchable }
  })
}

// 创建加入申请
export const createJoinRequest = (teamId, requestMessage) => {
  return request({
    url: '/team-join-requests',
    method: 'post',
    data: { teamId, requestMessage }
  })
}

// 获取团队的所有申请
export const getTeamJoinRequests = (teamId) => {
  return request({
    url: `/team-join-requests/team/${teamId}`,
    method: 'get'
  })
}

// 获取我的所有申请
export const getMyJoinRequests = () => {
  return request({
    url: '/team-join-requests/my-requests',
    method: 'get'
  })
}

// 审核申请
export const reviewJoinRequest = (requestId, status, responseMessage) => {
  return request({
    url: `/team-join-requests/${requestId}/review`,
    method: 'put',
    data: { status, responseMessage }
  })
}

// 取消申请
export const cancelJoinRequest = (requestId) => {
  return request({
    url: `/team-join-requests/${requestId}`,
    method: 'delete'
  })
}

// 转让CEO角色
export const transferCEORole = (teamId, targetStudentId) => {
  return request({
    url: `/teams/${teamId}/transfer-ceo`,
    method: 'post',
    params: { targetStudentId }
  })
}

// 修改团队成员角色
export const updateMemberRole = (teamId, studentId, newRole) => {
  return request({
    url: `/teams/${teamId}/members/${studentId}/role`,
    method: 'put',
    params: { newRole }
  })
}

// 获取团队成员角色列表
export const getTeamMemberRoles = (teamId) => {
  return request({
    url: `/teams/${teamId}/member-roles`,
    method: 'get'
  })
}