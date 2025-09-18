<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>模块管理</h2>
        <p v-if="userStore.userType === 'student'">管理项目模块，分配任务给团队成员</p>
        <p v-else>查看和管理您指导团队的项目模块</p>
      </div>
      <div class="header-actions" v-if="userStore.userType === 'student'">
        <el-button 
          v-if="canManageModules"
          type="primary" 
          @click="showCreateDialog"
        >
          <el-icon><Plus /></el-icon>
          创建模块
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索模块名称"
          :prefix-icon="Search"
          clearable
          @input="handleSearch"
          class="search-input"
        />
        <el-select
          v-model="selectedProject"
          placeholder="选择项目"
          clearable
          @change="handleProjectFilter"
          class="project-select"
        >
          <el-option
            v-for="project in projects"
            :key="project.id"
            :label="project.projectName"
            :value="project.id"
          />
        </el-select>
        <el-select
          v-model="selectedStudent"
          placeholder="选择负责人"
          clearable
          @change="handleStudentFilter"
          class="student-select"
        >
          <el-option
            v-for="student in students"
            :key="student.id"
            :label="student.realName"
            :value="student.id"
          />
        </el-select>
        <el-button type="primary" @click="loadModules">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
      
      <!-- 模块列表 -->
      <div class="modules-table">
        <el-table :data="modules" style="width: 100%" v-loading="loading">
          <el-table-column prop="moduleName" label="模块名称" min-width="150">
            <template #default="{ row }">
              <el-button type="text" @click="viewModuleDetail(row)">
                {{ row.moduleName }}
              </el-button>
            </template>
          </el-table-column>
          
          <el-table-column prop="projectName" label="所属项目" min-width="150">
            <template #default="{ row }">
              <el-tag type="info" size="small">
                {{ getProjectName(row.projectId) }}
              </el-tag>
            </template>
          </el-table-column>
          
          <el-table-column prop="responsibleStudentName" label="负责人" min-width="120">
            <template #default="{ row }">
              <div class="responsible-student">
                <el-avatar :size="24" :src="row.responsibleStudent?.avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span>{{ getResponsibleStudentName(row.responsibleStudentId) || '未分配' }}</span>
              </div>
            </template>
          </el-table-column>
          
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getModuleStatusType(row)" size="small">
                {{ getModuleStatus(row) }}
              </el-tag>
            </template>
          </el-table-column>
          
          <el-table-column prop="createdAt" label="创建时间" width="150">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="viewModuleDetail(row)">
                查看
              </el-button>
              
              <!-- 学生端操作 -->
              <template v-if="userStore.userType === 'student'">
                <el-button 
                  v-if="canManageModule(row)"
                  size="small" 
                  type="primary" 
                  @click="editModule(row)"
                >
                  编辑
                </el-button>
                <el-button 
                  v-if="canManageModule(row)"
                  size="small" 
                  type="warning" 
                  @click="assignModule(row)"
                >
                  分配
                </el-button>
                <el-button 
                  v-if="canManageModule(row)"
                  size="small" 
                  type="danger" 
                  @click="deleteModule(row)"
                >
                  删除
                </el-button>
              </template>
              
              <!-- 老师端操作 -->
              <template v-else>
                <el-button 
                  size="small" 
                  type="primary" 
                  @click="viewModuleComments(row)"
                >
                  评论
                </el-button>
                <el-button 
                  size="small" 
                  type="success" 
                  @click="viewModuleFiles(row)"
                >
                  文件
                </el-button>
              </template>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="modules.length === 0 && !loading" description="暂无模块数据" />
    </div>
    
    <!-- 创建/编辑模块对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑模块' : '创建模块'"
      width="600px"
      @close="resetForm"
    >
      <el-form
        ref="moduleFormRef"
        :model="moduleForm"
        :rules="moduleRules"
        label-width="100px"
      >
        <el-form-item label="模块名称" prop="moduleName">
          <el-input
            v-model="moduleForm.moduleName"
            placeholder="请输入模块名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="所属项目" prop="projectId">
          <el-select
            v-model="moduleForm.projectId"
            placeholder="请选择所属项目"
            style="width: 100%"
            @change="handleProjectChange"
          >
            <el-option
              v-for="project in projects"
              :key="project.id"
              :label="project.projectName"
              :value="project.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="负责人" prop="responsibleStudentId">
          <el-select
            v-model="moduleForm.responsibleStudentId"
            placeholder="请先选择项目，然后选择负责人"
            style="width: 100%"
            clearable
            :disabled="!moduleForm.projectId"
          >
            <el-option
              v-for="student in projectTeamStudents"
              :key="student.id"
              :label="`${student.realName} (${student.stdno})`"
              :value="student.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          {{ isEdit ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 分配模块对话框 -->
    <el-dialog
      v-model="assignDialogVisible"
      title="分配模块负责人"
      width="400px"
    >
      <el-form label-width="80px">
        <el-form-item label="模块名称">
          <el-input :value="currentModule?.moduleName" disabled />
        </el-form-item>
        
        <el-form-item label="负责人">
          <el-select
            v-model="selectedResponsibleStudent"
            placeholder="请选择负责人"
            style="width: 100%"
            clearable
          >
            <el-option
              v-for="student in assignTeamStudents"
              :key="student.id"
              :label="`${student.realName} (${student.stdno})`"
              :value="student.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="assignLoading" @click="handleAssign">
          分配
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
  User
} from '@element-plus/icons-vue'
import { getModules, createModule, updateModule, deleteModule as deleteModuleApi, assignModuleToStudent, getModulesByTeacherId } from '@/api/module'
import { getProjects, getProjectById } from '@/api/project'
import { getStudents } from '@/api/student'
import { getUserRoleInTeam, getMyTeams, getTeamStudents } from '@/api/team'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const modules = ref([])
const projects = ref([])
const students = ref([])
const projectTeamStudents = ref([]) // 项目团队成员列表
const assignTeamStudents = ref([]) // 分配模块时的团队成员列表
const loading = ref(false)
const searchKeyword = ref('')
const selectedProject = ref('')
const selectedStudent = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const assignDialogVisible = ref(false)
const assignLoading = ref(false)
const currentModule = ref(null)
const selectedResponsibleStudent = ref('')

// 权限控制
const userRoles = ref({}) // 存储用户在各个团队中的角色
const canManageModules = ref(false) // 是否可以管理模块（CEO权限）
const projectTeamMap = ref({}) // 存储项目ID到团队ID的映射

// 表单引用
const moduleFormRef = ref()

// 模块表单数据
const moduleForm = reactive({
  moduleName: '',
  projectId: '',
  responsibleStudentId: ''
})

// 表单验证规则
const moduleRules = {
  moduleName: [
    { required: true, message: '请输入模块名称', trigger: 'blur' },
    { min: 2, max: 100, message: '模块名称长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  projectId: [
    { required: true, message: '请选择所属项目', trigger: 'change' }
  ]
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 获取项目名称
const getProjectName = (projectId) => {
  const project = projects.value.find(p => p.id === projectId)
  return project ? project.projectName : '未知项目'
}

// 获取负责人姓名
const getResponsibleStudentName = (studentId) => {
  if (!studentId) return null
  const student = students.value.find(s => s.id === studentId)
  return student ? student.realName : '未知'
}

// 获取模块状态
const getModuleStatus = (module) => {
  // 根据模块是否有负责学生和文件来判断状态
  if (!module.responsibleStudentId) {
    return '待分配'
  }
  
  // 这里可以根据模块的文件数量或其他业务逻辑判断状态
  // 暂时根据创建时间判断
  const createdTime = new Date(module.createdAt)
  const now = new Date()
  const daysDiff = (now - createdTime) / (1000 * 60 * 60 * 24)
  
  if (daysDiff < 1) {
    return '待开始'
  } else if (daysDiff < 7) {
    return '进行中'
  } else {
    return '已完成'
  }
}

// 获取模块状态类型
const getModuleStatusType = (module) => {
  const status = getModuleStatus(module)
  switch (status) {
    case '已完成': return 'success'
    case '进行中': return 'warning'
    case '待开始': return 'info'
    case '待分配': return 'danger'
    default: return 'info'
  }
}

// 检查用户权限
const checkUserPermissions = async () => {
  try {
    // 获取用户可访问的团队列表
    const response = await getMyTeams()
    const teams = response.data || []
    if (!teams || teams.length === 0) {
      canManageModules.value = false
      return
    }
    
    // 获取用户在各个团队中的角色
    for (const team of teams) {
      const roleResponse = await getUserRoleInTeam(team.id)
      userRoles.value[team.id] = roleResponse.data
    }
    
    // 构建项目到团队的映射关系
    await buildProjectTeamMap()
    
    // 检查是否有任何CEO权限
    const hasAnyCEORole = Object.values(userRoles.value).some(role => role === '总经理CEO')
    canManageModules.value = hasAnyCEORole
  } catch (error) {
    console.error('检查用户权限失败:', error)
    canManageModules.value = false
  }
}

// 构建项目到团队的映射关系
const buildProjectTeamMap = async () => {
  try {
    for (const project of projects.value) {
      if (project.teamId) {
        projectTeamMap.value[project.id] = project.teamId
      }
    }
  } catch (error) {
    console.error('构建项目团队映射失败:', error)
  }
}

// 检查特定模块的权限
const canManageModule = (module) => {
  // 只有模块负责人可以管理自己的模块
  return module.responsibleStudentId === userStore.userId
}

// 加载模块列表
const loadModules = async () => {
  try {
    loading.value = true
    let response
    
    // 根据用户类型加载不同的模块数据
    if (userStore.userType === 'teacher') {
      // 老师端：获取自己指导团队的模块
      response = await getModulesByTeacherId(userStore.userId)
    } else {
      // 学生端：获取所有模块，然后根据权限过滤
      response = await getModules()
    }
    
    let allModules = response.data || []
    
    // 学生端：如果不是CEO，只显示自己负责的模块
    // CEO可以看到所有模块，但只能管理自己负责的模块
    if (userStore.userType === 'student' && !canManageModules.value) {
      allModules = allModules.filter(module => 
        module.responsibleStudentId === userStore.userId
      )
    }
    
    modules.value = allModules
  } catch (error) {
    ElMessage.error('加载模块列表失败')
  } finally {
    loading.value = false
  }
}

// 加载项目列表
const loadProjects = async () => {
  try {
    const response = await getProjects()
    projects.value = response.data || []
  } catch (error) {
    ElMessage.error('加载项目列表失败')
  }
}

// 加载学生列表
const loadStudents = async () => {
  try {
    const response = await getStudents()
    let allStudents = response.data || []
    
    // 如果不是CEO，只显示自己
    if (!canManageModules.value) {
      allStudents = allStudents.filter(student => 
        student.id === userStore.userId
      )
    }
    
    students.value = allStudents
  } catch (error) {
    ElMessage.error('加载学生列表失败')
  }
}

// 处理项目选择变化
const handleProjectChange = async (projectId) => {
  if (!projectId) {
    projectTeamStudents.value = []
    moduleForm.responsibleStudentId = null
    return
  }
  
  try {
    // 获取项目信息
    const projectResponse = await getProjectById(projectId)
    const project = projectResponse.data
    
    if (project?.teamId) {
      // 获取项目所属团队的成员
      const teamResponse = await getTeamStudents(project.teamId)
      projectTeamStudents.value = teamResponse.data || []
    } else {
      projectTeamStudents.value = []
      ElMessage.warning('该项目没有关联的团队')
    }
    
    // 清空负责人选择
    moduleForm.responsibleStudentId = null
  } catch (error) {
    console.error('获取项目团队成员失败:', error)
    ElMessage.error('获取项目团队成员失败')
    projectTeamStudents.value = []
  }
}

// 搜索模块
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadModules()
    return
  }
  
  try {
    loading.value = true
    let response
    
    // 根据用户类型调用不同的API
    if (userStore.userType === 'teacher') {
      response = await getModulesByTeacherId(userStore.userId)
    } else {
      response = await getModules()
    }
    
    let allModules = response.data || []
    
    // 学生端：如果不是CEO，只搜索自己负责的模块
    if (userStore.userType === 'student' && !canManageModules.value) {
      allModules = allModules.filter(module => 
        module.responsibleStudentId === userStore.userId
      )
    }
    
    modules.value = allModules.filter(module =>
      module.moduleName.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

// 项目筛选
const handleProjectFilter = () => {
  applyFilters()
}

// 学生筛选
const handleStudentFilter = () => {
  applyFilters()
}

// 应用筛选
const applyFilters = async () => {
  try {
    let response
    
    // 根据用户类型调用不同的API
    if (userStore.userType === 'teacher') {
      response = await getModulesByTeacherId(userStore.userId)
    } else {
      response = await getModules()
    }
    
    let allModules = response.data || []
    
    // 学生端：如果不是CEO，只显示自己负责的模块
    // CEO可以看到所有模块，但只能管理自己负责的模块
    if (userStore.userType === 'student' && !canManageModules.value) {
      allModules = allModules.filter(module => 
        module.responsibleStudentId === userStore.userId
      )
    }
    
    let filteredModules = [...allModules]
    
    if (selectedProject.value) {
      filteredModules = filteredModules.filter(module => module.projectId === selectedProject.value)
    }
    
    if (selectedStudent.value) {
      filteredModules = filteredModules.filter(module => module.responsibleStudentId === selectedStudent.value)
    }
    
    modules.value = filteredModules
  } catch (error) {
    ElMessage.error('筛选失败')
  }
}

// 显示创建对话框
const showCreateDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
  resetForm()
}

// 重置表单
const resetForm = () => {
  moduleForm.moduleName = ''
  moduleForm.projectId = ''
  moduleForm.responsibleStudentId = ''
  projectTeamStudents.value = [] // 清空项目团队成员列表
  if (moduleFormRef.value) {
    moduleFormRef.value.resetFields()
  }
}

// 处理提交
const handleSubmit = async () => {
  if (!moduleFormRef.value) return
  
  try {
    const valid = await moduleFormRef.value.validate()
    if (!valid) return
    
    submitLoading.value = true
    
    if (isEdit.value) {
      await updateModule(currentModule.value.id, moduleForm)
      ElMessage.success('模块更新成功')
    } else {
      await createModule(moduleForm)
      ElMessage.success('模块创建成功')
    }
    
    dialogVisible.value = false
    loadModules()
  } catch (error) {
    ElMessage.error(isEdit.value ? '模块更新失败' : '模块创建失败')
  } finally {
    submitLoading.value = false
  }
}

// 查看模块详情
const viewModuleDetail = (module) => {
  router.push(`/modules/${module.id}`)
}

// 老师端：查看模块评论
const viewModuleComments = (module) => {
  router.push(`/modules/${module.id}/comments`)
}

// 老师端：查看模块文件
const viewModuleFiles = (module) => {
  router.push(`/modules/${module.id}/files`)
}

// 编辑模块
const editModule = async (module) => {
  isEdit.value = true
  currentModule.value = module
  moduleForm.moduleName = module.moduleName
  moduleForm.projectId = module.projectId
  moduleForm.responsibleStudentId = module.responsibleStudentId
  
  // 加载项目团队成员
  if (module.projectId) {
    await handleProjectChange(module.projectId)
  }
  
  dialogVisible.value = true
}

// 分配模块
const assignModule = async (module) => {
  currentModule.value = module
  selectedResponsibleStudent.value = module.responsibleStudentId || ''
  
  // 获取模块所属项目的团队成员
  try {
    if (module.projectId) {
      const projectResponse = await getProjectById(module.projectId)
      const project = projectResponse.data
      
      if (project?.teamId) {
        const teamResponse = await getTeamStudents(project.teamId)
        assignTeamStudents.value = teamResponse.data || []
      } else {
        assignTeamStudents.value = []
        ElMessage.warning('该模块所属项目没有关联的团队')
      }
    } else {
      assignTeamStudents.value = []
      ElMessage.warning('该模块没有关联的项目')
    }
  } catch (error) {
    console.error('获取模块团队成员失败:', error)
    ElMessage.error('获取模块团队成员失败')
    assignTeamStudents.value = []
  }
  
  assignDialogVisible.value = true
}

// 处理分配
const handleAssign = async () => {
  if (!selectedResponsibleStudent.value) {
    ElMessage.warning('请选择负责人')
    return
  }
  
  try {
    assignLoading.value = true
    await assignModuleToStudent(currentModule.value.id, selectedResponsibleStudent.value)
    ElMessage.success('模块分配成功')
    assignDialogVisible.value = false
    loadModules()
  } catch (error) {
    ElMessage.error('模块分配失败')
  } finally {
    assignLoading.value = false
  }
}

// 删除模块
const deleteModule = async (module) => {
  try {
    await ElMessageBox.confirm('确定要删除该模块吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteModuleApi(module.id)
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
  // 先加载项目数据，再检查权限
  await loadProjects()
  await checkUserPermissions()
  // 权限检查完成后，再加载模块和学生数据
  await loadModules()
  await loadStudents()
})
</script>

<style lang="scss" scoped>
.search-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  
  .search-input {
    flex: 1;
    min-width: 200px;
  }
  
  .project-select,
  .student-select {
    width: 150px;
  }
}

.modules-table {
  .responsible-student {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

// 响应式
@media (max-width: 768px) {
  .search-bar {
    flex-direction: column;
    
    .search-input,
    .project-select,
    .student-select {
      width: 100%;
    }
  }
  
  .modules-table {
    :deep(.el-table) {
      font-size: 12px;
    }
  }
}
</style>
