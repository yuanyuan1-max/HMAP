import request from './request'

/**
 * 获取用户统计数据
 */
export const getUserStats = (userId, userType) => {
  return request({
    url: `/stats/user/${userId}`,
    method: 'get',
    params: { userType }
  })
}

/**
 * 获取系统总体统计
 */
export const getOverviewStats = () => {
  return request({
    url: '/stats/overview',
    method: 'get'
  })
}
