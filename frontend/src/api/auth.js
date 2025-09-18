import request from './request'

// 用户登录
export const loginApi = (data) => {
  return request.post('/auth/login', data)
}

// 学生登录
export const studentLoginApi = (data) => {
  return request.post('/auth/student/login', data)
}

// 教师登录
export const teacherLoginApi = (data) => {
  return request.post('/auth/teacher/login', data)
}

// 别名导出，保持向后兼容
export const login = loginApi
export const studentLogin = studentLoginApi
export const teacherLogin = teacherLoginApi

// 学生修改密码
export const changeStudentPasswordApi = (data) => {
  return request.post('/auth/student/change-password', data)
}

// 教师修改密码
export const changeTeacherPasswordApi = (data) => {
  return request.post('/auth/teacher/change-password', data)
}