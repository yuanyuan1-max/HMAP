<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>项目管理</h2>
        <p>管理团队项目，跟踪项目进度</p>
      </div>
      <div class="header-actions">
        <!-- 只有学生端可以创建项目 -->
        <el-button v-if="userStore.userType === 'student'" type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          创建项目
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索项目名称"
          :prefix-icon="Search"
          clearable
          @input="handleSearch"
          class="search-input"
        />
        <el-select
          v-model="selectedTeam"
          placeholder="选择团队"
          clearable
          @change="handleTeamFilter"
          class="team-select"
        >
          <el-option
            v-for="team in teams"
            :key="team.id"
            :label="team.teamName"
            :value="team.id"
          />
        </el-select>
        <el-select
          v-model="selectedCompetitionType"
          placeholder="选择比赛类型"
          clearable
          @change="handleCompetitionFilter"
          class="competition-select"
        >
          <el-option label="创新创业大赛" value="创新创业大赛" />
          <el-option label="程序设计竞赛" value="程序设计竞赛" />
          <el-option label="数学建模竞赛" value="数学建模竞赛" />
          <el-option label="其他" value="其他" />
        </el-select>
        <el-button type="primary" @click="loadProjects">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
      
      <!-- 项目列表 -->
      <div class="projects-grid">
        <div
          v-for="project in projects"
          :key="project.id"
          class="project-card"
          @click="viewProjectDetail(project)"
        >
          <div class="project-header">
            <h3>{{ project.projectName }}</h3>
            <el-dropdown @command="(command) => handleProjectAction(command, project)">
              <el-button type="text" @click.stop>
                <el-icon><MoreFilled /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="edit">
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-dropdown-item>
                  <el-dropdown-item command="modules">
                    <el-icon><Document /></el-icon>
                    模块管理
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" divided>
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          
          <div class="project-info">
            <div class="info-item">
              <el-icon><Trophy /></el-icon>
              <span>{{ project.competitionType }}</span>
            </div>
            <div class="info-item">
              <el-icon><UserFilled /></el-icon>
              <span>团队：{{ getTeamName(project.teamId) }}</span>
            </div>
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <span>创建时间：{{ formatDate(project.createdAt) }}</span>
            </div>
            <div class="info-item">
              <el-icon><Document /></el-icon>
              <span>模块数量：{{ project.moduleCount }} 个</span>
            </div>
          </div>
          
          <!-- 项目进度 -->
          <div class="project-progress">
            <div class="progress-header">
              <span>项目进度</span>
              <span>{{ getProjectProgress(project) }}%</span>
            </div>
            <el-progress
              :percentage="getProjectProgress(project)"
              :color="getProgressColor(getProjectProgress(project))"
              :show-text="false"
            />
          </div>
          
          <div class="project-actions">
            <el-button size="small" @click.stop="viewProjectDetail(project)">
              查看详情
            </el-button>
            <!-- 只有学生端可以管理模块 -->
            <el-button v-if="userStore.userType === 'student'" size="small" type="primary" @click.stop="manageModules(project)">
              管理模块
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="projects.length === 0 && !loading" description="暂无项目数据" />
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>
    </div>
    
    <!-- 创建/编辑项目对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑项目' : '创建项目'"
      width="600px"
      @close="resetForm"
    >
      <el-form
        ref="projectFormRef"
        :model="projectForm"
        :rules="projectRules"
        label-width="100px"
      >
        <el-form-item label="项目名称" prop="projectName">
          <el-input
            v-model="projectForm.projectName"
            placeholder="请输入项目名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="比赛类型" prop="competitionType">
          <el-select
            v-model="projectForm.competitionType"
            placeholder="请选择比赛类型"
            style="width: 100%"
          >
            <el-option label="创新创业大赛" value="创新创业大赛" />
            <el-option label="程序设计竞赛" value="程序设计竞赛" />
            <el-option label="数学建模竞赛" value="数学建模竞赛" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="所属团队" prop="teamId">
          <el-select
            v-model="projectForm.teamId"
            placeholder="请选择所属团队"
            style="width: 100%"
            @change="handleTeamChange"
          >
            <el-option
              v-for="team in teams"
              :key="team.id"
              :label="`${team.teamName} (${team.studentCount}人)`"
              :value="team.id"
            />
          </el-select>
          <div v-if="selectedTeamInfo" class="team-info">
            <el-alert
              v-if="selectedTeamInfo.studentCount < 5 || selectedTeamInfo.studentCount > 15"
              :type="isProduction() ? 'error' : 'warning'"
              :title="`⚠️ 团队人数为${selectedTeamInfo.studentCount}人，不符合要求（5-15人）`"
              :description="isProduction() 
                ? `当前团队人数${selectedTeamInfo.studentCount}人，生产环境严格要求5-15人。` 
                : `当前团队人数${selectedTeamInfo.studentCount}人，开发环境允许继续创建。`"
              show-icon
              :closable="false"
            />
            <el-alert
              v-else
              type="success"
              :title="`✅ 团队人数：${selectedTeamInfo.studentCount}人，符合要求`"
              :description="`该团队人数满足项目创建要求，可以正常创建项目。`"
              show-icon
              :closable="false"
            />
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ isEdit ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Search,
  Refresh,
  MoreFilled,
  Edit,
  Document,
  Delete,
  Trophy,
  UserFilled,
  Calendar
} from '@element-plus/icons-vue'
import { getProjects, createProject, updateProject, deleteProject } from '@/api/project'
import { getMyTeams } from '@/api/team'
import { canCreateProject } from '@/api/question'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const projects = ref([])
const teams = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const selectedTeam = ref('')
const selectedCompetitionType = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const selectedTeamInfo = ref(null)

// 表单引用
const projectFormRef = ref()

// 项目表单数据
const projectForm = reactive({
  projectName: '',
  competitionType: '',
  teamId: ''
})

// 表单验证规则
const projectRules = {
  projectName: [
    { required: true, message: '请输入项目名称', trigger: 'blur' },
    { min: 2, max: 100, message: '项目名称长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  competitionType: [
    { required: true, message: '请选择比赛类型', trigger: 'change' }
  ],
  teamId: [
    { required: true, message: '请选择所属团队', trigger: 'change' }
  ]
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 获取团队名称
const getTeamName = (teamId) => {
  const team = teams.value.find(t => t.id === teamId)
  return team ? team.teamName : '未知团队'
}

// 获取项目进度
const getProjectProgress = (project) => {
  if (!project.modules || project.modules.length === 0) {
    return 0
  }
  
  // 根据模块数量计算进度
  // 这里可以根据实际业务逻辑调整进度计算方式
  const moduleCount = project.modules.length
  const progress = Math.min(moduleCount * 20, 100) // 每个模块20%进度，最多100%
  
  return progress
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

// 加载项目列表
const loadProjects = async () => {
  try {
    loading.value = true
    const response = await getProjects()
    projects.value = response.data || []
  } catch (error) {
    ElMessage.error('加载项目列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 加载团队列表
const loadTeams = async () => {
  try {
    console.log('loadTeams')
    const response = await getMyTeams()
    console.log('teams', response)
    teams.value = response.data || []
  } catch (error) {
    ElMessage.error('加载团队列表失败')
  }
}

// 搜索项目
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadProjects()
    return
  }
  
  try {
    loading.value = true
    // 这里应该调用搜索API，暂时使用本地过滤
    const response = await getProjects()
    projects.value = (response.data || []).filter(project =>
      project.projectName.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

// 团队筛选
const handleTeamFilter = () => {
  applyFilters()
}

// 比赛类型筛选
const handleCompetitionFilter = () => {
  applyFilters()
}

// 应用筛选
const applyFilters = () => {
  let filteredProjects = [...projects.value]
  
  if (selectedTeam.value) {
    filteredProjects = filteredProjects.filter(project => project.teamId === selectedTeam.value)
  }
  
  if (selectedCompetitionType.value) {
    filteredProjects = filteredProjects.filter(project => project.competitionType === selectedCompetitionType.value)
  }
  
  projects.value = filteredProjects
}

// 显示创建对话框
const showCreateDialog = async () => {
  try {
    // 检查是否可以创建项目（是否完成了引导性题目）
    const response = await canCreateProject(userStore.userId)
    const canCreate = response.data.canCreate
    
    if (!canCreate) {
      ElMessageBox.confirm(
        '请先完成引导性题目才能创建项目。这些题目将帮助你更好地规划项目。',
        '需要完成引导性题目',
        {
          confirmButtonText: '去答题',
          cancelButtonText: '取消',
          type: 'warning'
        }
      ).then(() => {
        router.push('/questions')
      }).catch(() => {
        // 用户取消
      })
      return
    }
    
    isEdit.value = false
    dialogVisible.value = true
    resetForm()
  } catch (error) {
    ElMessage.error('检查项目创建权限失败')
  }
}

// 重置表单
const resetForm = () => {
  projectForm.projectName = ''
  projectForm.competitionType = ''
  projectForm.teamId = ''
  selectedTeamInfo.value = null
  if (projectFormRef.value) {
    projectFormRef.value.resetFields()
  }
}

// 处理团队选择变化
const handleTeamChange = (teamId) => {
  if (teamId) {
    selectedTeamInfo.value = teams.value.find(team => team.id === teamId)
  } else {
    selectedTeamInfo.value = null
  }
}

// 判断是否为生产环境
const isProduction = () => {
  return import.meta.env.PROD || window.location.hostname !== 'localhost'
}

// 处理提交
const handleSubmit = async () => {
  if (!projectFormRef.value) return
  
  try {
    const valid = await projectFormRef.value.validate()
    if (!valid) return
    
    // 验证团队人数（仅在创建时验证）
    if (!isEdit.value && selectedTeamInfo.value) {
      const studentCount = selectedTeamInfo.value.studentCount
      if (studentCount < 5 || studentCount > 15) {
        if (isProduction()) {
          // 生产环境：严格阻止
          await ElMessageBox.alert(
            `团队人数为${studentCount}人，不符合要求（5-15人）`,
            '人数不符合要求',
            {
              confirmButtonText: '我知道了',
              type: 'error',
              showClose: false
            }
          )
          return
        } else {
          // 开发环境：允许确认后继续
          try {
            await ElMessageBox.confirm(
              `您选择的团队人数为${studentCount}人，不符合项目创建要求（5-15人）。\n\n开发环境允许继续创建，是否继续？`,
              '人数不符合要求（开发环境）',
              {
                confirmButtonText: '继续创建',
                cancelButtonText: '取消',
                type: 'warning',
                showClose: false
              }
            )
          } catch {
            // 用户点击了取消
            return
          }
        }
      }
    }
    
    submitLoading.value = true
    
    if (isEdit.value) {
      await updateProject(currentProject.value.id, projectForm)
      ElMessage.success('项目更新成功')
    } else {
      await createProject(projectForm)
      ElMessage.success('项目创建成功')
    }
    
    dialogVisible.value = false
    loadProjects()
  } catch (error) {
    // 检查是否是后端返回的人数验证错误
    if (error.response && error.response.data && error.response.data.message) {
      const errorMessage = error.response.data.message
      if (errorMessage.includes('不符合要求')) {
        await ElMessageBox.alert(
          errorMessage,
          '人数不符合要求',
          {
            confirmButtonText: '我知道了',
            type: 'warning',
            showClose: false
          }
        )
        return
      }
    }
    ElMessage.error(isEdit.value ? '项目更新失败' : '项目创建失败')
  } finally {
    submitLoading.value = false
  }
}

// 查看项目详情
const viewProjectDetail = (project) => {
  router.push(`/projects/${project.id}`)
}

// 管理模块
const manageModules = (project) => {
  router.push(`/projects/${project.id}`)
}

// 处理项目操作
const handleProjectAction = (command, project) => {
  switch (command) {
    case 'edit':
      isEdit.value = true
      currentProject.value = project
      projectForm.projectName = project.projectName
      projectForm.competitionType = project.competitionType
      projectForm.teamId = project.teamId
      dialogVisible.value = true
      break
    case 'modules':
      manageModules(project)
      break
    case 'delete':
      handleDelete(project)
      break
  }
}

// 删除项目
const handleDelete = async (project) => {
  try {
    await ElMessageBox.confirm('确定要删除该项目吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteProject(project.id)
    ElMessage.success('项目删除成功')
    loadProjects()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('项目删除失败')
    }
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadProjects()
  loadTeams()
})
</script>

<style lang="scss" scoped>
.projects-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.project-card {
  background: var(--background-lighter);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  }
  
  .project-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    h3 {
      margin: 0;
      color: var(--text-primary);
      font-size: 18px;
      font-weight: 600;
    }
  }
  
  .project-info {
    margin-bottom: 20px;
    
    .info-item {
      display: flex;
      align-items: center;
      margin-bottom: 8px;
      color: var(--text-regular);
      font-size: 14px;
      
      .el-icon {
        margin-right: 8px;
        color: var(--text-secondary);
        width: 16px;
      }
    }
  }
  
  .project-progress {
    margin-bottom: 20px;
    
    .progress-header {
      display: flex;
      justify-content: space-between;
      margin-bottom: 8px;
      font-size: 14px;
      color: var(--text-regular);
    }
  }
  
  .project-actions {
    display: flex;
    gap: 10px;
  }
}

.search-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  
  .search-input {
    flex: 1;
    min-width: 200px;
  }
  
  .team-select,
  .competition-select {
    width: 150px;
  }
}

.loading-container {
  padding: 20px;
}

.team-info {
  margin-top: 12px;
  
  .el-alert {
    margin-bottom: 8px;
    border-radius: 8px;
    font-size: 14px;
    
    &.el-alert--warning {
      border: 2px solid #e6a23c;
      background-color: #fdf6ec;
    }
    
    &.el-alert--error {
      border: 2px solid #f56c6c;
      background-color: #fef0f0;
    }
    
    &.el-alert--success {
      border: 2px solid #67c23a;
      background-color: #f0f9ff;
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .projects-grid {
    grid-template-columns: 1fr;
  }
  
  .search-bar {
    flex-direction: column;
    
    .search-input,
    .team-select,
    .competition-select {
      width: 100%;
    }
  }
}
</style>
