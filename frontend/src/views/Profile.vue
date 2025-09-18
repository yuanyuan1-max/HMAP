<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>个人资料</h2>
        <p>管理您的个人信息和账户设置</p>
      </div>
    </div>
    
    <div class="page-content">
      <div class="profile-container">
        <!-- 个人信息卡片 -->
        <div class="profile-card">
          <div class="card-header">
            <h3>个人信息</h3>
            <!-- <el-button type="primary" @click="showEditDialog">
              <el-icon><Edit /></el-icon>
              编辑资料
            </el-button> -->
          </div>
          <div class="card-body">
            <div class="profile-info">
              <div class="avatar-section">
                <el-avatar :size="100" :src="userInfo.avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <el-button type="text" @click="changeAvatar">
                  更换头像
                </el-button>
              </div>
              
              <div class="info-section">
                <div class="info-item">
                  <label>用户名</label>
                  <span>{{ userInfo.username }}</span>
                </div>
                <div class="info-item">
                  <label>真实姓名</label>
                  <span>{{ userInfo.realName }}</span>
                </div>
                <div class="info-item" v-if="userStore.userType === 'student'">
                  <label>学号</label>
                  <span>{{ userInfo.stdno }}</span>
                </div>
                <div class="info-item" v-if="userStore.userType === 'teacher'">
                  <label>工号</label>
                  <span>{{ userInfo.teacherNo }}</span>
                </div>
                <div class="info-item">
                  <label>用户类型</label>
                  <el-tag :type="userStore.userType === 'student' ? 'success' : 'primary'">
                    {{ userStore.userType === 'student' ? '学生' : '教师' }}
                  </el-tag>
                </div>
                <div class="info-item">
                  <label>注册时间</label>
                  <span>{{ formatDate(userInfo.createdAt) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 密码修改卡片 -->
        <!-- <div class="password-card">
          <div class="card-header">
            <h3>修改密码</h3>
          </div>
          <div class="card-body">
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
            >
              <el-form-item label="当前密码" prop="currentPassword">
                <el-input
                  v-model="passwordForm.currentPassword"
                  type="password"
                  show-password
                  placeholder="请输入当前密码"
                />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  show-password
                  placeholder="请输入新密码"
                />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  show-password
                  placeholder="请再次输入新密码"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="passwordLoading" @click="handlePasswordChange">
                  修改密码
                </el-button>
                <el-button @click="resetPasswordForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div> -->
      </div>
    </div>
    
    <!-- 编辑资料对话框 -->
    <!-- <el-dialog
      v-model="editDialogVisible"
      title="编辑资料"
      width="500px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="80px"
      >
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editForm.realName" />
        </el-form-item>
        <el-form-item label="学号" prop="stdno" v-if="userStore.userType === 'student'">
          <el-input v-model="editForm.stdno" />
        </el-form-item>
        <el-form-item label="工号" prop="teacherNo" v-if="userStore.userType === 'teacher'">
          <el-input v-model="editForm.teacherNo" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="handleEditSubmit">
          保存
        </el-button>
      </template>
    </el-dialog> -->
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, User } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import { changeStudentPasswordApi, changeTeacherPasswordApi } from '@/api/auth'

const userStore = useUserStore()

// 响应式数据
const userInfo = ref({})
const editDialogVisible = ref(false)
const editLoading = ref(false)
const passwordLoading = ref(false)

// 表单引用
const editFormRef = ref()
const passwordFormRef = ref()

// 编辑表单数据
const editForm = reactive({
  realName: '',
  stdno: '',
  teacherNo: ''
})

// 密码表单数据
const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 表单验证规则
const editRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  stdno: [
    { required: true, message: '请输入学号', trigger: 'blur' }
  ],
  teacherNo: [
    { required: true, message: '请输入工号', trigger: 'blur' }
  ]
}

const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 加载用户信息
const loadUserInfo = () => {
  // 这里应该调用API获取用户详细信息
  // 暂时使用用户store中的信息
  userInfo.value = {
    ...userStore.userInfo,
    createdAt: new Date() // 模拟创建时间
  }
  
  // 设置编辑表单数据
  editForm.realName = userInfo.value.realName || ''
  editForm.stdno = userInfo.value.stdno || ''
  editForm.teacherNo = userInfo.value.teacherNo || ''
}

// 显示编辑对话框
const showEditDialog = () => {
  editDialogVisible.value = true
}

// 处理编辑提交
const handleEditSubmit = async () => {
  if (!editFormRef.value) return
  
  try {
    const valid = await editFormRef.value.validate()
    if (!valid) return
    
    editLoading.value = true
    
    // 这里应该调用API更新用户信息
    // 暂时只更新本地状态
    userStore.updateUserInfo(editForm)
    userInfo.value = { ...userInfo.value, ...editForm }
    
    ElMessage.success('资料更新成功')
    editDialogVisible.value = false
  } catch (error) {
    ElMessage.error('资料更新失败')
  } finally {
    editLoading.value = false
  }
}

const changeAvatar = () => {
  ElMessage.info('更换头像功能待实现')
}

// 处理密码修改
const handlePasswordChange = async () => {
  if (!passwordFormRef.value) return
  
  try {
    const valid = await passwordFormRef.value.validate()
    if (!valid) return
    
    passwordLoading.value = true
    
    // 调用API修改密码
    if (userStore.userType === 'student') {
      await changeStudentPasswordApi(passwordForm)
    } else {
      await changeTeacherPasswordApi(passwordForm)
    }
    
    ElMessage.success('密码修改成功')
    resetPasswordForm()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}

// 重置密码表单
const resetPasswordForm = () => {
  passwordForm.currentPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  if (passwordFormRef.value) {
    passwordFormRef.value.resetFields()
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadUserInfo()
})
</script>

<style lang="scss" scoped>
.profile-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.profile-card,
.password-card {
  background: var(--background-lighter);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  
  .card-header {
    padding: 20px 20px 0;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h3 {
      margin: 0;
      color: var(--text-primary);
      font-size: 18px;
      font-weight: 600;
    }
  }
  
  .card-body {
    padding: 20px;
  }
}

.profile-info {
  display: flex;
  gap: 30px;
  align-items: flex-start;
  
  .avatar-section {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 10px;
  }
  
  .info-section {
    flex: 1;
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 20px;
    
    .info-item {
      display: flex;
      flex-direction: column;
      gap: 5px;
      
      label {
        font-size: 14px;
        color: var(--text-secondary);
        font-weight: 500;
      }
      
      span {
        font-size: 16px;
        color: var(--text-primary);
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .profile-info {
    flex-direction: column;
    align-items: center;
    text-align: center;
    
    .info-section {
      grid-template-columns: 1fr;
      width: 100%;
    }
  }
}
</style>
