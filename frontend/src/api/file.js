import request from './request'

// 上传文件
export const uploadFile = (formData) => {
  return request({
    url: '/files/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载文件
export const downloadFile = (fileId) => {
  return request({
    url: `/files/download/${fileId}`,
    method: 'get',
    responseType: 'blob'
  })
}

// 下载文件为PDF
export const downloadAsPdf = (fileId) => {
  return request({
    url: `/files/download/${fileId}/pdf`,
    method: 'get',
    responseType: 'blob'
  })
}

// 预览Word文件为PDF
export const previewWordAsPdf = (fileId) => {
  return request({
    url: `/files/${fileId}/preview-pdf`,
    method: 'get',
    responseType: 'blob'
  })
}

// 根据模块ID获取文件
export const getFilesByModuleId = (moduleId) => {
  return request({
    url: `/files/module/${moduleId}`,
    method: 'get'
  })
}

// 根据项目ID获取文件
export const getFilesByProjectId = (projectId) => {
  return request({
    url: `/files/project/${projectId}`,
    method: 'get'
  })
}

// 根据学生ID获取文件
export const getFilesByStudentId = (studentId) => {
  return request({
    url: `/files/student/${studentId}`,
    method: 'get'
  })
}

// 根据教师ID获取文件
export const getFilesByTeacherId = (teacherId) => {
  return request({
    url: `/files/teacher/${teacherId}`,
    method: 'get'
  })
}

// 删除文件
export const deleteFile = (fileId) => {
  return request({
    url: `/files/${fileId}`,
    method: 'delete'
  })
}

// 创建文档
export const createDocument = (data) => {
  return request({
    url: '/files/document',
    method: 'post',
    data
  })
}

// 获取文件内容
export const getFileContent = (fileId) => {
  return request({
    url: `/files/${fileId}/content`,
    method: 'get'
  })
}