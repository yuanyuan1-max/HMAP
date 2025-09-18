<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>团队模块</h2>
        <p>查看团队 {{ teamName }} 的所有模块</p>
      </div>
      <div class="header-actions">
        <el-button @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回团队管理
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 模块列表 -->
      <div class="modules-table">
        <el-table :data="modules" style="width: 100%" v-loading="loading">
          <el-table-column prop="moduleName" label="模块名称" min-width="200">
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
          
          <el-table-column prop="createdAt" label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button size="small" @click="viewModuleDetail(row)">
                查看详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="modules.length === 0 && !loading" description="该团队暂无模块" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, User } from '@element-plus/icons-vue'
import { getModulesByTeamId } from '@/api/module'
import { getProjects } from '@/api/project'
import { getStudents } from '@/api/student'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

// 响应式数据
const modules = ref([])
const projects = ref([])
const students = ref([])
const loading = ref(false)
const teamName = ref('')

// 加载模块列表
const loadModules = async () => {
  try {
    loading.value = true
    const teamId = route.params.id
    const response = await getModulesByTeamId(teamId)
    
    if (response.code === 200) {
      modules.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载模块列表失败')
      modules.value = []
    }
  } catch (error) {
    ElMessage.error('加载模块列表失败')
    modules.value = []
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
    students.value = response.data || []
  } catch (error) {
    ElMessage.error('加载学生列表失败')
  }
}

// 查看模块详情
const viewModuleDetail = (module) => {
  router.push(`/modules/${module.id}`)
}

// 返回团队管理
const goBack = () => {
  router.push('/teams')
}

// 获取项目名称
const getProjectName = (projectId) => {
  const project = projects.value.find(p => p.id === projectId)
  return project ? project.projectName : '未知项目'
}

// 获取负责人姓名
const getResponsibleStudentName = (studentId) => {
  const student = students.value.find(s => s.id === studentId)
  return student ? student.realName : '未知学生'
}

// 获取模块状态
const getModuleStatus = (module) => {
  if (module.responsibleStudentId) {
    return '已分配'
  }
  return '未分配'
}

// 获取模块状态类型
const getModuleStatusType = (module) => {
  if (module.responsibleStudentId) {
    return 'success'
  }
  return 'warning'
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 组件挂载时加载数据
onMounted(async () => {
  teamName.value = route.query.teamName || '未知团队'
  await Promise.all([
    loadModules(),
    loadProjects(),
    loadStudents()
  ])
})
</script>

<style lang="scss" scoped>
.page-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  .header-content {
    h2 {
      margin: 0 0 8px 0;
      color: var(--text-primary);
    }
    
    p {
      margin: 0;
      color: var(--text-secondary);
    }
  }
}

.modules-table {
  background: var(--background-lighter);
  border-radius: 8px;
  padding: 20px;
}

.responsible-student {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
