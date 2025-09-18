import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, studentLogin, teacherLogin } from '@/api/auth'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  
  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const userType = computed(() => userInfo.value.userType || '')
  const userId = computed(() => userInfo.value.userId || null)
  const username = computed(() => userInfo.value.username || '')
  const realName = computed(() => userInfo.value.realName || '')
  const avatar = computed(() => userInfo.value.avatar || '')
  
  // 登录
  const loginUser = async (loginData) => {
    try {
      let response
      
      // 根据用户类型选择不同的登录API
      if (loginData.userType === 'student') {
        response = await studentLogin(loginData)
      } else if (loginData.userType === 'teacher') {
        response = await teacherLogin(loginData)
      } else {
        response = await login(loginData)
      }
      
      if (response.code === 200) {
        token.value = response.data.token
        userInfo.value = {
          userId: response.data.userId,
          stdno: response.data.stdno,
          teacherNo: response.data.teacherNo,
          username: response.data.username,
          realName: response.data.realName,
          avatar: response.data.avatar,
          userType: response.data.userType
        }
        
        // 保存到本地存储
        localStorage.setItem('token', token.value)
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
        
        ElMessage.success('登录成功')
        return true
      } else {
        ElMessage.error(response.message || '登录失败')
        return false
      }
    } catch (error) {
      ElMessage.error('登录失败：' + error.message)
      return false
    }
  }
  
  // 退出登录
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  // 初始化用户信息
  const initUser = () => {
    const savedToken = localStorage.getItem('token')
    const savedUserInfo = localStorage.getItem('userInfo')
    
    if (savedToken && savedUserInfo) {
      token.value = savedToken
      userInfo.value = JSON.parse(savedUserInfo)
    }
  }
  
  // 更新用户信息
  const updateUserInfo = (newUserInfo) => {
    userInfo.value = { ...userInfo.value, ...newUserInfo }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }
  
  return {
    // 状态
    token,
    userInfo,
    
    // 计算属性
    isLoggedIn,
    userType,
    userId,
    username,
    realName,
    avatar,
    
    // 方法
    loginUser,
    logout,
    initUser,
    updateUserInfo
  }
})
