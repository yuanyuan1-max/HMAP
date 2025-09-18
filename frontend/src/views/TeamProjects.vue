<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>团队项目</h2>
        <p>查看团队 {{ teamName }} 的所有项目</p>
      </div>
      <div class="header-actions">
        <el-button @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回团队管理
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 项目列表 -->
      <div class="projects-table">
        <el-table :data="projects" style="width: 100%" v-loading="loading">
          <el-table-column prop="projectName" label="项目名称" min-width="200">
            <template #default="{ row }">
              <el-button type="text" @click="viewProjectDetail(row)">
                {{ row.projectName }}
              </el-button>
            </template>
          </el-table-column>
          
          <el-table-column prop="competitionType" label="比赛类型" width="150">
            <template #default="{ row }">
              <el-tag type="info" size="small">
                {{ row.competitionType }}
              </el-tag>
            </template>
          </el-table-column>
          
          <el-table-column prop="moduleCount" label="模块数量" width="100">
            <template #default="{ row }">
              <el-tag type="success" size="small">
                {{ row.moduleCount || 0 }} 个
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
              <el-button size="small" @click="viewProjectDetail(row)">
                查看详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="projects.length === 0 && !loading" description="该团队暂无项目" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getProjectsByTeamId } from '@/api/project'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()

// 响应式数据
const projects = ref([])
const loading = ref(false)
const teamName = ref('')

// 加载项目列表
const loadProjects = async () => {
  try {
    loading.value = true
    const teamId = route.params.id
    const response = await getProjectsByTeamId(teamId)
    
    if (response.code === 200) {
      projects.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载项目列表失败')
      projects.value = []
    }
  } catch (error) {
    ElMessage.error('加载项目列表失败')
    projects.value = []
  } finally {
    loading.value = false
  }
}

// 查看项目详情
const viewProjectDetail = (project) => {
  router.push(`/projects/${project.id}`)
}

// 返回团队管理
const goBack = () => {
  router.push('/teams')
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 组件挂载时加载数据
onMounted(async () => {
  teamName.value = route.query.teamName || '未知团队'
  await loadProjects()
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

.projects-table {
  background: var(--background-lighter);
  border-radius: 8px;
  padding: 20px;
}
</style>
