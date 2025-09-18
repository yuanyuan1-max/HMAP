<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <el-button type="text" @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <div class="project-title">
          <h2>{{ project?.projectName || '项目详情' }}</h2>
          <p>{{ project?.competitionType }}</p>
        </div>
      </div>
      <div class="header-actions">
        <!-- 只有CEO可以编辑项目 -->
        <el-button v-if="canManageProject" @click="showEditDialog">
          <el-icon><Edit /></el-icon>
          编辑项目
        </el-button>
        <!-- 只有CEO可以添加模块 -->
        <el-button v-if="canManageProject" type="primary" @click="showCreateModuleDialog">
          <el-icon><Plus /></el-icon>
          添加模块
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 项目信息卡片 -->
      <div class="info-card">
        <div class="card-header">
          <h3>项目信息</h3>
        </div>
        <div class="card-body">
          <div class="info-grid">
            <div class="info-item">
              <label>项目名称</label>
              <span>{{ project?.projectName }}</span>
            </div>
            <div class="info-item">
              <label>比赛类型</label>
              <span>{{ project?.competitionType }}</span>
            </div>
            <div class="info-item">
              <label>所属团队</label>
              <span>{{ getTeamName(project?.teamId) }}</span>
            </div>
            <div class="info-item">
              <label>创建时间</label>
              <span>{{ formatDate(project?.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 项目进度 -->
      <div class="progress-card">
        <div class="card-header">
          <h3>项目进度</h3>
        </div>
        <div class="card-body">
          <div class="progress-overview">
            <div class="progress-stats">
              <div class="stat-item">
                <div class="stat-number">{{ modules.length }}</div>
                <div class="stat-label">总模块数</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ completedModules }}</div>
                <div class="stat-label">已完成</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ inProgressModules }}</div>
                <div class="stat-label">进行中</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ pendingModules }}</div>
                <div class="stat-label">待开始</div>
              </div>
            </div>
            <div class="progress-bar">
              <el-progress
                :percentage="projectProgress"
                :color="getProgressColor(projectProgress)"
                :stroke-width="12"
              />
            </div>
          </div>
        </div>
      </div>
      
      <!-- 模块列表 -->
      <div class="modules-card">
        <div class="card-header">
          <h3>模块列表</h3>
          <el-button type="primary" size="small" @click="showCreateModuleDialog">
            <el-icon><Plus /></el-icon>
            添加模块
          </el-button>
        </div>
        <div class="card-body">
          <div class="modules-grid">
            <div
              v-for="module in modules"
              :key="module.id"
              class="module-card"
              @click="viewModuleDetail(module)"
            >
              <div class="module-header">
                <h4>{{ module.moduleName }}</h4>
                <el-dropdown @command="(command) => handleModuleAction(command, module)">
                  <el-button type="text" @click.stop>
                    <el-icon><MoreFilled /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <!-- 只有CEO可以编辑模块 -->
                      <el-dropdown-item v-if="canManageProject" command="edit">
                        <el-icon><Edit /></el-icon>
                        编辑
                      </el-dropdown-item>
                      <!-- 只有CEO可以分配负责人 -->
                      <el-dropdown-item v-if="canManageProject" command="assign">
                        <el-icon><User /></el-icon>
                        分配负责人
                      </el-dropdown-item>
                      <!-- 只有CEO可以删除模块 -->
                      <el-dropdown-item v-if="canManageProject" command="delete" divided>
                        <el-icon><Delete /></el-icon>
                        删除
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
              
              <div class="module-info">
                <div class="info-item">
                  <el-icon><User /></el-icon>
                  <span>{{ getResponsibleStudentName(module.responsibleStudentId) || '未分配' }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Calendar /></el-icon>
                  <span>{{ formatDate(module.createdAt) }}</span>
                </div>
              </div>
              
              <div class="module-status">
                <el-tag :type="getModuleStatusType(module)" size="small">
                  {{ getModuleStatus(module) }}
                </el-tag>
              </div>
            </div>
          </div>
          
          <!-- 空状态 -->
          <el-empty v-if="modules.length === 0" description="暂无模块数据" />
        </div>
      </div>
    </div>
    
    <!-- 编辑项目对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑项目"
      width="600px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="editForm.projectName" />
        </el-form-item>
        <el-form-item label="比赛类型" prop="competitionType">
          <el-select v-model="editForm.competitionType" style="width: 100%">
            <el-option label="创新创业大赛" value="创新创业大赛" />
            <el-option label="程序设计竞赛" value="程序设计竞赛" />
            <el-option label="数学建模竞赛" value="数学建模竞赛" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="handleEditSubmit">
          更新
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 创建模块对话框 -->
    <el-dialog
      v-model="createModuleDialogVisible"
      title="创建模块"
      width="500px"
    >
      <el-form
        ref="moduleFormRef"
        :model="moduleForm"
        :rules="moduleRules"
        label-width="80px"
      >
        <el-form-item label="模块名称" prop="moduleName">
          <el-input v-model="moduleForm.moduleName" placeholder="请输入模块名称" />
        </el-form-item>
        <el-form-item label="负责人" prop="responsibleStudentId">
          <el-select
            v-model="moduleForm.responsibleStudentId"
            placeholder="选择负责人"
            style="width: 100%"
            clearable
          >
            <el-option
              v-for="student in teamStudents"
              :key="student.id"
              :label="student.realName"
              :value="student.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="createModuleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="createModuleLoading" @click="handleCreateModule">
          创建
        </el-button>
      </template>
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
  Plus,
  MoreFilled,
  User,
  Calendar,
  Delete
} from '@element-plus/icons-vue'
import { getProjectById, updateProject } from '@/api/project'
import { getModulesByProjectId, createModule, updateModule, deleteModule } from '@/api/module'
import { getTeamStudents, getTeamById, getUserRoleInTeam } from '@/api/team'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const project = ref(null)
const modules = ref([])
const teamStudents = ref([])
const teamData = ref(null)
const loading = ref(false)
const editDialogVisible = ref(false)
const createModuleDialogVisible = ref(false)
const editLoading = ref(false)
const createModuleLoading = ref(false)
const canManageProject = ref(false)

// 表单引用
const editFormRef = ref()
const moduleFormRef = ref()

// 编辑表单数据
const editForm = reactive({
  projectName: '',
  competitionType: ''
})

// 模块表单数据
const moduleForm = reactive({
  moduleName: '',
  responsibleStudentId: ''
})

// 表单验证规则
const editRules = {
  projectName: [
    { required: true, message: '请输入项目名称', trigger: 'blur' }
  ],
  competitionType: [
    { required: true, message: '请选择比赛类型', trigger: 'change' }
  ]
}

const moduleRules = {
  moduleName: [
    { required: true, message: '请输入模块名称', trigger: 'blur' }
  ]
}

// 计算属性
const completedModules = computed(() => {
  return modules.value.filter(module => getModuleStatus(module) === '已完成').length
})

const inProgressModules = computed(() => {
  return modules.value.filter(module => getModuleStatus(module) === '进行中').length
})

const pendingModules = computed(() => {
  return modules.value.filter(module => getModuleStatus(module) === '待开始').length
})

const projectProgress = computed(() => {
  if (modules.value.length === 0) return 0
  return Math.round((completedModules.value / modules.value.length) * 100)
})

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 获取团队名称
const getTeamName = (teamId) => {
  if (!teamId || !teamData.value) return '未知团队'
  return teamData.value.teamName || '未知团队'
}

// 获取负责人姓名
const getResponsibleStudentName = (studentId) => {
  if (!studentId) return null
  const student = teamStudents.value.find(s => s.id === studentId)
  return student ? student.realName : '未知'
}

// 获取模块状态
const getModuleStatus = (module) => {
  // 这里可以根据实际业务逻辑判断模块状态
  // 暂时返回随机状态作为示例
  const statuses = ['待开始', '进行中', '已完成']
  return statuses[Math.floor(Math.random() * statuses.length)]
}

// 获取模块状态类型
const getModuleStatusType = (module) => {
  const status = getModuleStatus(module)
  switch (status) {
    case '已完成': return 'success'
    case '进行中': return 'warning'
    case '待开始': return 'info'
    default: return 'info'
  }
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

// 加载项目详情
const loadProjectDetail = async () => {
  try {
    loading.value = true
    const response = await getProjectById(route.params.id)
    project.value = response.data
    
    // 设置编辑表单数据
    editForm.projectName = project.value.projectName
    editForm.competitionType = project.value.competitionType
  } catch (error) {
    ElMessage.error('加载项目详情失败')
  } finally {
    loading.value = false
  }
}

// 加载模块列表
const loadModules = async () => {
  try {
    const response = await getModulesByProjectId(route.params.id)
    modules.value = response.data || []
  } catch (error) {
    ElMessage.error('加载模块列表失败')
  }
}

// 加载团队数据
const loadTeamData = async () => {
  try {
    if (project.value?.teamId) {
      const response = await getTeamById(project.value.teamId)
      teamData.value = response.data
    }
  } catch (error) {
    console.error('加载团队数据失败:', error)
    ElMessage.error('加载团队数据失败')
  }
}

// 加载团队成员
const loadTeamStudents = async () => {
  try {
    if (project.value?.teamId) {
      const response = await getTeamStudents(project.value.teamId)
      teamStudents.value = response.data || []
    }
  } catch (error) {
    ElMessage.error('加载团队成员失败')
  }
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
    await updateProject(project.value.id, editForm)
    ElMessage.success('项目更新成功')
    editDialogVisible.value = false
    loadProjectDetail()
  } catch (error) {
    ElMessage.error('项目更新失败')
  } finally {
    editLoading.value = false
  }
}

// 显示创建模块对话框
const showCreateModuleDialog = () => {
  createModuleDialogVisible.value = true
}

// 处理创建模块
const handleCreateModule = async () => {
  if (!moduleFormRef.value) return
  
  try {
    const valid = await moduleFormRef.value.validate()
    if (!valid) return
    
    createModuleLoading.value = true
    await createModule({
      ...moduleForm,
      projectId: project.value.id
    })
    ElMessage.success('模块创建成功')
    createModuleDialogVisible.value = false
    loadModules()
    
    // 重置表单
    moduleForm.moduleName = ''
    moduleForm.responsibleStudentId = ''
  } catch (error) {
    ElMessage.error('模块创建失败')
  } finally {
    createModuleLoading.value = false
  }
}

// 查看模块详情
const viewModuleDetail = (module) => {
  router.push(`/modules/${module.id}`)
}

// 处理模块操作
const handleModuleAction = (command, module) => {
  switch (command) {
    case 'edit':
      // 编辑模块
      break
    case 'assign':
      // 分配负责人
      break
    case 'delete':
      handleDeleteModule(module)
      break
  }
}

// 删除模块
const handleDeleteModule = async (module) => {
  try {
    await ElMessageBox.confirm('确定要删除该模块吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteModule(module.id)
    ElMessage.success('模块删除成功')
    loadModules()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('模块删除失败')
    }
  }
}

// 组件挂载时加载数据
onMounted(async () => {
  await loadProjectDetail()
  await loadTeamData()
  await loadModules()
  await loadTeamStudents()
  await checkProjectPermission()
})

// 检查项目权限
const checkProjectPermission = async () => {
  try {
    // 老师端不能管理项目
    if (userStore.userType === 'teacher') {
      canManageProject.value = false
      return
    }
    
    const projectId = route.params.id
    if (project.value?.teamId) {
      // 获取用户在团队中的角色
      const response = await getUserRoleInTeam(project.value.teamId)
      const userRole = response.data
      // 只有学生端的CEO可以管理项目
      canManageProject.value = userRole === '总经理CEO'
    } else {
      canManageProject.value = false
    }
  } catch (error) {
    console.error('检查项目权限失败:', error)
    canManageProject.value = false
  }
}
</script>

<style lang="scss" scoped>
.page-header {
  .header-content {
    display: flex;
    align-items: center;
    gap: 15px;
    
    .back-btn {
      font-size: 16px;
    }
    
    .project-title {
      h2 {
        margin: 0;
        color: var(--text-primary);
      }
      
      p {
        margin: 5px 0 0 0;
        color: var(--text-secondary);
        font-size: 14px;
      }
    }
  }
}

.info-card,
.progress-card,
.modules-card {
  background: var(--background-lighter);
  border-radius: 12px;
  margin-bottom: 20px;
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

.info-grid {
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

.progress-overview {
  .progress-stats {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
    gap: 20px;
    margin-bottom: 20px;
    
    .stat-item {
      text-align: center;
      
      .stat-number {
        font-size: 24px;
        font-weight: bold;
        color: var(--primary-color);
        margin-bottom: 5px;
      }
      
      .stat-label {
        font-size: 14px;
        color: var(--text-secondary);
      }
    }
  }
}

.modules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
}

.module-card {
  background: var(--background-base);
  border-radius: 8px;
  padding: 15px;
  border: 1px solid var(--border-lighter);
  transition: all 0.3s ease;
  cursor: pointer;
  
  &:hover {
    border-color: var(--primary-color);
    box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
  }
  
  .module-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
    
    h4 {
      margin: 0;
      color: var(--text-primary);
      font-size: 16px;
      font-weight: 600;
    }
  }
  
  .module-info {
    margin-bottom: 10px;
    
    .info-item {
      display: flex;
      align-items: center;
      margin-bottom: 5px;
      font-size: 14px;
      color: var(--text-regular);
      
      .el-icon {
        margin-right: 8px;
        color: var(--text-secondary);
        width: 16px;
      }
    }
  }
  
  .module-status {
    text-align: right;
  }
}

// 响应式
@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .progress-stats {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .modules-grid {
    grid-template-columns: 1fr;
  }
}
</style>
