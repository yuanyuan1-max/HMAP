import request from './request'

// 获取所有题目模块
export function getQuestionModules() {
  return request.get('/questions/modules')
}

// 获取学生的题目模块进度
export function getStudentQuestionModules(studentId) {
  return request.get(`/questions/modules/student/${studentId}`)
}

// 获取指定模块的题目
export function getQuestionsByModuleId(moduleId, studentId) {
  return request.get(`/questions/module/${moduleId}/student/${studentId}`)
}

// 获取指定关卡的题目
export function getQuestionsByLevel(moduleId, levelNumber, studentId) {
  return request.get(`/questions/module/${moduleId}/level/${levelNumber}/student/${studentId}`)
}

// 获取学生的关卡进度
export function getStudentLevelProgress(moduleId, studentId) {
  return request.get(`/questions/module/${moduleId}/levels/student/${studentId}`)
}

// 检查关卡是否解锁
export function isLevelUnlocked(moduleId, levelNumber, studentId) {
  return request.get(`/questions/module/${moduleId}/level/${levelNumber}/unlocked/student/${studentId}`)
}

// 提交答案
export function submitAnswer(data) {
  return request.post('/questions/answer', data)
}

// 检查学生是否可以创建项目
export function canCreateProject(studentId) {
  return request.get(`/questions/can-create-project/${studentId}`)
}

// 获取学生完成进度
export function getStudentProgress(studentId) {
  return request.get(`/questions/progress/${studentId}`)
}
