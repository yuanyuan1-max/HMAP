import request from './request'

// 获取所有学生
export const getStudents = () => {
  return request({
    url: '/students',
    method: 'get'
  })
}

// 获取学生详情
export const getStudentById = (id) => {
  return request({
    url: `/students/${id}`,
    method: 'get'
  })
}

// 创建学生
export const createStudent = (data) => {
  return request({
    url: '/students',
    method: 'post',
    data
  })
}

// 更新学生
export const updateStudent = (id, data) => {
  return request({
    url: `/students/${id}`,
    method: 'put',
    data
  })
}

// 删除学生
export const deleteStudent = (id) => {
  return request({
    url: `/students/${id}`,
    method: 'delete'
  })
}

// 学生加入团队
export const joinTeam = (studentId, teamId, role) => {
  return request({
    url: `/students/${studentId}/teams/${teamId}`,
    method: 'post',
    params: { role }
  })
}

// 学生退出团队
export const leaveTeam = (studentId, teamId) => {
  return request({
    url: `/students/${studentId}/teams/${teamId}`,
    method: 'delete'
  })
}

// 获取学生所属团队
export const getStudentTeams = (studentId) => {
  return request({
    url: `/students/${studentId}/teams`,
    method: 'get'
  })
}

// 搜索学生
export const searchStudents = (realName) => {
  return request({
    url: '/students/search',
    method: 'get',
    params: { realName }
  })
}
