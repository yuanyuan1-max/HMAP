import request from './request'

// 提交反馈
export const submitFeedbackApi = (data) => {
  return request.post('/feedbacks', data)
}

// 获取所有反馈（管理员）
export const getAllFeedbacksApi = () => {
  return request.get('/feedbacks')
}

// 获取用户反馈
export const getUserFeedbacksApi = (userId) => {
  return request.get(`/feedbacks/user/${userId}`)
}

// 更新反馈状态（管理员）
export const updateFeedbackStatusApi = (feedbackId, status, adminReply) => {
  return request.put(`/feedbacks/${feedbackId}/status`, null, {
    params: { status, adminReply }
  })
}
