<template>
  <div class="team-detail">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="goBack" :icon="ArrowLeft">返回</el-button>
        <div class="header-title">
          <h1>{{ team?.teamName || '团队详情' }}</h1>
          <p class="header-subtitle">创建时间：{{ formatDate(team?.createdAt) }}</p>
        </div>
      </div>
      <div class="header-actions">
        <!-- 学生端操作 -->
        <template v-if="userStore.userType === 'student'">
          <!-- 只有CEO可以编辑团队 -->
          <el-button v-if="userRole === '总经理CEO'" type="primary" @click="editTeam" :icon="Edit">
            编辑团队
          </el-button>
          <!-- 只有CEO可以管理成员 -->
          <el-button v-if="userRole === '总经理CEO'" @click="manageMembers" :icon="User">
            管理成员
          </el-button>
          <!-- 只有创建者可以解散团队 -->
          <el-button v-if="userRole === '创建者'" type="danger" @click="dissolveTeam" :icon="Delete">
            解散团队
          </el-button>
          <!-- 普通成员只能退出团队 -->
          <el-button v-if="userRole && userRole !== '总经理CEO' && userRole !== '创建者'" type="danger" @click="leaveTeam" :icon="Delete">
            退出团队
          </el-button>
        </template>
        
        <!-- 老师端操作 -->
        <template v-else>
          <el-button type="primary" @click="viewTeamProjects" :icon="FolderOpened">
            查看项目
          </el-button>
          <el-button type="success" @click="viewTeamModules" :icon="Document">
            查看模块
          </el-button>
        </template>
        
        <!-- 调试信息 -->
        <!-- <div style="color: red; font-size: 12px;">
          当前角色: {{ userRole || '未获取' }}
        </div> -->
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 团队详情内容 -->
    <div v-else class="team-content">
      <!-- 团队概览 -->
      <div class="overview-section">
        <el-card class="overview-card">
          <template #header>
            <div class="card-header">
              <span>团队概览</span>
              <el-tag type="success" size="small">活跃</el-tag>
            </div>
          </template>
          <div class="overview-grid">
            <div class="overview-item">
              <div class="item-icon">
                <el-icon><User /></el-icon>
              </div>
              <div class="item-content">
                <div class="item-number">{{ teamMembers.length }}</div>
                <div class="item-label">团队成员</div>
              </div>
            </div>
            <div class="overview-item">
              <div class="item-icon">
                <el-icon><FolderOpened /></el-icon>
              </div>
              <div class="item-content">
                <div class="item-number">{{ teamProjects.length }}</div>
                <div class="item-label">项目数量</div>
              </div>
            </div>
            <div class="overview-item">
              <div class="item-icon">
                <el-icon><Document /></el-icon>
              </div>
              <div class="item-content">
                <div class="item-number">{{ totalModules }}</div>
                <div class="item-label">模块总数</div>
              </div>
            </div>
            <div class="overview-item">
              <div class="item-icon">
                <el-icon><Upload /></el-icon>
              </div>
              <div class="item-content">
                <div class="item-number">{{ totalFiles }}</div>
                <div class="item-label">文件总数</div>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 主要内容区域 -->
      <div class="main-content">
        <!-- 团队成员 -->
        <div class="members-section">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>团队成员</span>
                <el-button v-if="userStore.userType === 'student' && userRole === '总经理CEO'" size="small" type="primary" @click="manageMembers">
                  管理成员
                </el-button>
              </div>
            </template>
            <div class="members-grid">
              <div
                v-for="member in teamMembers"
                :key="member.id"
                class="member-card"
              >
                <div class="member-avatar">
                  <el-avatar :size="50" :src="member.avatar">
                    {{ member.realName?.charAt(0) }}
                  </el-avatar>
                </div>
                <div class="member-info">
                  <div class="member-name">{{ member.realName }}</div>
                  <div class="member-stdno">{{ member.stdno }}</div>
                  <div class="member-role">
                    <el-tag size="small" type="info">成员</el-tag>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-if="teamMembers.length === 0" description="暂无团队成员" />
          </el-card>
        </div>

        <!-- 团队项目 -->
        <div class="projects-section">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>团队项目</span>
                <!-- 只有学生端的CEO可以创建项目 -->
                <el-button v-if="userStore.userType === 'student' && userRole === '总经理CEO'" size="small" type="primary" @click="createProject">
                  创建项目
                </el-button>
              </div>
            </template>
            <div class="projects-list">
              <div
                v-for="project in teamProjects"
                :key="project.id"
                class="project-item"
                @click="viewProject(project)"
              >
                <div class="project-header">
                  <h4>{{ project.projectName }}</h4>
                  <el-tag :type="getProjectStatusType(project)">
                    {{ getProjectStatus(project) }}
                  </el-tag>
                </div>
                <div class="project-info">
                  <div class="info-item">
                    <el-icon><Calendar /></el-icon>
                    <span>{{ formatDate(project.createdAt) }}</span>
                  </div>
                  <div class="info-item">
                    <el-icon><Document /></el-icon>
                    <span>{{ project.competitionType }}</span>
                  </div>
                </div>
                <div class="project-progress">
                  <el-progress
                    :percentage="getProjectProgress(project)"
                    :color="getProgressColor(getProjectProgress(project))"
                    :show-text="false"
                  />
                  <span class="progress-text">{{ getProjectProgress(project) }}%</span>
                </div>
              </div>
            </div>
            <el-empty v-if="teamProjects.length === 0" description="暂无项目" />
          </el-card>
        </div>
      </div>
    </div>

    <!-- 编辑团队对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑团队"
      width="500px"
      @close="resetEditForm"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="80px"
      >
        <el-form-item label="团队名称" prop="teamName">
          <el-input
            v-model="editForm.teamName"
            placeholder="请输入团队名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="handleEditSubmit">
          更新
        </el-button>
      </template>
    </el-dialog>

    <!-- 成员管理对话框 -->
    <el-dialog
      v-model="memberDialogVisible"
      title="成员管理"
      width="800px"
    >
      <div class="member-management">
        <!-- 添加成员 -->
        <div class="add-member-section">
          <h4>添加成员</h4>
          <div class="add-member-form">
            <el-select
              v-model="selectedStudent"
              filterable
              remote
              reserve-keyword
              placeholder="搜索学生"
              :remote-method="searchStudents"
              :loading="studentLoading"
              style="width: 200px; margin-right: 10px;"
            >
              <el-option
                v-for="student in availableStudents"
                :key="student.id"
                :label="`${student.realName} (${student.stdno})`"
                :value="student.id"
              />
            </el-select>
            <el-select
              v-model="selectedRole"
              placeholder="选择角色"
              style="width: 120px; margin-right: 10px;"
            >
              <el-option label="成员" value="成员" />
              <el-option label="组长" value="组长" />
            </el-select>
            <el-button type="primary" @click="addMember" :loading="addMemberLoading">
              添加
            </el-button>
          </div>
        </div>
        
        <!-- 成员列表 -->
        <div class="member-list-section">
          <h4>团队成员</h4>
          <el-table :data="teamMembers" style="width: 100%">
            <el-table-column prop="realName" label="姓名" />
            <el-table-column prop="stdno" label="学号" />
            <el-table-column prop="role" label="职位" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="danger"
                  @click="removeMember(row)"
                >
                  移除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Edit,
  User,
  FolderOpened,
  Document,
  Upload,
  Calendar,
  Delete
} from '@element-plus/icons-vue'
import { getTeamById, updateTeam, getTeamStudents, addStudentToTeam, removeStudentFromTeam, getUserRoleInTeam } from '@/api/team'
import { getProjectsByTeamId } from '@/api/project'
import { getStudents } from '@/api/student'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const team = ref(null)
const teamMembers = ref([])
const teamProjects = ref([])
const editDialogVisible = ref(false)
const editLoading = ref(false)
const memberDialogVisible = ref(false)
const selectedStudent = ref('')
const selectedRole = ref('成员')
const availableStudents = ref([])
const studentLoading = ref(false)
const addMemberLoading = ref(false)
const userRole = ref('')
const canManageTeam = ref(false)

// 表单引用
const editFormRef = ref()

// 编辑表单数据
const editForm = reactive({
  teamName: ''
})

// 表单验证规则
const editRules = {
  teamName: [
    { required: true, message: '请输入团队名称', trigger: 'blur' },
    { min: 2, max: 50, message: '团队名称长度在 2 到 50 个字符', trigger: 'blur' }
  ]
}

// 计算属性
const totalModules = computed(() => {
  return teamProjects.value.reduce((total, project) => {
    return total + (project.modules?.length || 0)
  }, 0)
})

const totalFiles = computed(() => {
  return teamProjects.value.reduce((total, project) => {
    return total + (project.files?.length || 0)
  }, 0)
})

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 获取项目状态
const getProjectStatus = (project) => {
  if (!project.modules || project.modules.length === 0) {
    return '未开始'
  }
  const completedModules = project.modules.filter(module => 
    module.status === 'completed'
  ).length
  if (completedModules === 0) {
    return '进行中'
  } else if (completedModules === project.modules.length) {
    return '已完成'
  } else {
    return '进行中'
  }
}

// 获取项目状态类型
const getProjectStatusType = (project) => {
  const status = getProjectStatus(project)
  switch (status) {
    case '已完成': return 'success'
    case '进行中': return 'warning'
    case '未开始': return 'info'
    default: return 'info'
  }
}

// 获取项目进度
const getProjectProgress = (project) => {
  if (!project.modules || project.modules.length === 0) {
    return 0
  }
  const completedModules = project.modules.filter(module => 
    module.status === 'completed'
  ).length
  return Math.round((completedModules / project.modules.length) * 100)
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 加载团队详情
const loadTeamDetail = async () => {
  try {
    loading.value = true
    const response = await getTeamById(route.params.id)
    team.value = response.data
    
    // 设置编辑表单数据
    editForm.teamName = team.value.teamName
  } catch (error) {
    ElMessage.error('3加载团队详情失败', error)
  } finally {
    loading.value = false
  }
}

// 加载团队成员
const loadTeamMembers = async () => {
  try {
    const response = await getTeamStudents(route.params.id)
    teamMembers.value = response.data || []
  } catch (error) {
    ElMessage.error('2加载团队成员失败')
  }
}

// 加载团队项目
const loadTeamProjects = async () => {
  try {
    const response = await getProjectsByTeamId(route.params.id)
    teamProjects.value = response.data || []
  } catch (error) {
    ElMessage.error('加载团队项目失败')
  }
}

// 编辑团队
const editTeam = () => {
  editDialogVisible.value = true
}

// 重置编辑表单
const resetEditForm = () => {
  editForm.teamName = team.value?.teamName || ''
}

// 处理编辑提交
const handleEditSubmit = async () => {
  if (!editFormRef.value) return
  
  try {
    const valid = await editFormRef.value.validate()
    if (!valid) return
    
    editLoading.value = true
    await updateTeam(route.params.id, editForm)
    ElMessage.success('团队更新成功')
    editDialogVisible.value = false
    loadTeamDetail()
  } catch (error) {
    ElMessage.error('团队更新失败')
  } finally {
    editLoading.value = false
  }
}

// 管理成员
const manageMembers = () => {
  memberDialogVisible.value = true
}

// 搜索学生
const searchStudents = async (query) => {
  if (!query) return
  
  try {
    studentLoading.value = true
    const response = await getStudents()
    availableStudents.value = (response.data || []).filter(student =>
      student.realName.includes(query) || student.stdno.includes(query)
    )
  } catch (error) {
    ElMessage.error('搜索学生失败')
  } finally {
    studentLoading.value = false
  }
}

// 添加成员
const addMember = async () => {
  if (!selectedStudent.value || !selectedRole.value) {
    ElMessage.warning('请选择学生和角色')
    return
  }
  
  try {
    addMemberLoading.value = true
    await addStudentToTeam(route.params.id, selectedStudent.value, selectedRole.value)
    ElMessage.success('添加成员成功')
    selectedStudent.value = ''
    selectedRole.value = '成员'
    loadTeamMembers()
  } catch (error) {
    ElMessage.error('添加成员失败')
  } finally {
    addMemberLoading.value = false
  }
}

// 移除成员
const removeMember = async (member) => {
  try {
    await ElMessageBox.confirm(
      `确定要移除成员 ${member.realName} 吗？`,
      '确认移除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await removeStudentFromTeam(route.params.id, member.id)
    ElMessage.success('移除成员成功')
    loadTeamMembers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('移除成员失败')
    }
  }
}

// 创建项目
const createProject = () => {
  router.push('/projects')
}

// 查看项目
const viewProject = (project) => {
  router.push(`/projects/${project.id}`)
}

// 老师端：查看团队项目
const viewTeamProjects = () => {
  router.push({
    path: `/teams/${team.value.id}/projects`,
    query: { teamName: team.value.teamName }
  })
}

// 老师端：查看团队模块
const viewTeamModules = () => {
  router.push({
    path: `/teams/${team.value.id}/modules`,
    query: { teamName: team.value.teamName }
  })
}

// 组件挂载时加载数据
onMounted(() => {
  loadTeamDetail()
  loadTeamMembers()
  loadTeamProjects()
  loadUserRole()
})

// 获取用户角色
const loadUserRole = async () => {
  try {
    const teamId = route.params.id
    console.log('获取团队角色，teamId:', teamId)
    
    // 先重置权限
    userRole.value = ''
    canManageTeam.value = false
    
    const response = await getUserRoleInTeam(teamId)
    console.log('用户角色响应:', response)
    
    if (response && response.code === 200 && response.data) {
      userRole.value = response.data
      // 只有CEO可以管理团队
      canManageTeam.value = userRole.value === '总经理CEO'
      console.log('用户角色:', userRole.value, '可以管理团队:', canManageTeam.value)
    } else {
      console.error('获取用户角色失败:', response?.message || '未知错误')
      userRole.value = ''
      canManageTeam.value = false
    }
  } catch (error) {
    console.error('获取用户角色失败:', error)
    userRole.value = ''
    canManageTeam.value = false
  }
}

// 解散团队
const dissolveTeam = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要解散该团队吗？此操作不可撤销！',
      '确认解散',
      {
        confirmButtonText: '确定解散',
        cancelButtonText: '取消',
        type: 'error'
      }
    )
    
    // 这里需要调用解散团队的API
    ElMessage.success('团队已解散')
    router.push('/teams')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('解散团队失败')
    }
  }
}

// 退出团队
const leaveTeam = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出该团队吗？',
      '确认退出',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 这里需要调用退出团队的API
    ElMessage.success('已退出团队')
    router.push('/teams')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('退出团队失败')
    }
  }
}
</script>

<style lang="scss" scoped>
.team-detail {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color);
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .header-title {
      h1 {
        margin: 0;
        font-size: 24px;
        color: var(--text-primary);
      }
      
      .header-subtitle {
        margin: 5px 0 0 0;
        color: var(--text-secondary);
        font-size: 14px;
      }
    }
  }
  
  .header-actions {
    display: flex;
    gap: 10px;
  }
}

.loading-container {
  padding: 40px;
}

.team-content {
  .overview-section {
    margin-bottom: 30px;
    
    .overview-card {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
      
      .overview-grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
        gap: 20px;
        
        .overview-item {
          display: flex;
          align-items: center;
          gap: 15px;
          padding: 20px;
          background: var(--background-lighter);
          border-radius: 8px;
          
          .item-icon {
            width: 50px;
            height: 50px;
            border-radius: 8px;
            background: var(--primary-color);
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 20px;
          }
          
          .item-content {
            .item-number {
              font-size: 24px;
              font-weight: bold;
              color: var(--text-primary);
              margin-bottom: 5px;
            }
            
            .item-label {
              font-size: 14px;
              color: var(--text-secondary);
            }
          }
        }
      }
    }
  }
  
  .main-content {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 30px;
    
    @media (max-width: 768px) {
      grid-template-columns: 1fr;
    }
  }
}

.members-section,
.projects-section {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .members-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 15px;
    
    .member-card {
      display: flex;
      align-items: center;
      gap: 15px;
      padding: 15px;
      background: var(--background-lighter);
      border-radius: 8px;
      transition: all 0.3s ease;
      
      &:hover {
        background: var(--background-hover);
      }
      
      .member-info {
        flex: 1;
        
        .member-name {
          font-weight: 500;
          color: var(--text-primary);
          margin-bottom: 5px;
        }
        
        .member-stdno {
          font-size: 12px;
          color: var(--text-secondary);
          margin-bottom: 5px;
        }
      }
    }
  }
  
  .projects-list {
    .project-item {
      padding: 20px;
      background: var(--background-lighter);
      border-radius: 8px;
      margin-bottom: 15px;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        background: var(--background-hover);
        transform: translateY(-2px);
      }
      
      .project-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
        
        h4 {
          margin: 0;
          color: var(--text-primary);
        }
      }
      
      .project-info {
        display: flex;
        gap: 20px;
        margin-bottom: 15px;
        
        .info-item {
          display: flex;
          align-items: center;
          gap: 5px;
          font-size: 14px;
          color: var(--text-secondary);
        }
      }
      
      .project-progress {
        display: flex;
        align-items: center;
        gap: 10px;
        
        .el-progress {
          flex: 1;
        }
        
        .progress-text {
          font-size: 14px;
          color: var(--text-secondary);
          min-width: 40px;
        }
      }
    }
  }
}

.member-management {
  .add-member-section {
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid var(--border-color);
    
    h4 {
      margin: 0 0 15px 0;
      color: var(--text-primary);
    }
    
    .add-member-form {
      display: flex;
      align-items: center;
    }
  }
  
  .member-list-section {
    h4 {
      margin: 0 0 15px 0;
      color: var(--text-primary);
    }
  }
}
</style>
