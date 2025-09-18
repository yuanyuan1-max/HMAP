<template>
  <div class="activities">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <el-button @click="goBack" :icon="ArrowLeft">返回</el-button>
        <div class="header-title">
          <h1>活动记录</h1>
          <p class="header-subtitle">查看所有活动历史记录</p>
        </div>
      </div>
      <div class="header-actions">
        <el-button @click="refreshActivities" :icon="Refresh" :loading="loading">
          刷新
        </el-button>
      </div>
    </div>

    <!-- 筛选器 -->
    <div class="filters-section">
      <el-card>
        <div class="filters">
          <div class="filter-item">
            <label>活动类型：</label>
            <el-select v-model="filters.type" placeholder="全部类型" clearable>
              <el-option label="全部类型" value="" />
              <el-option label="项目创建" value="project" />
              <el-option label="文件上传" value="file" />
              <el-option label="评论发表" value="comment" />
              <el-option label="模块创建" value="module" />
            </el-select>
          </div>
          <div class="filter-item">
            <label>时间范围：</label>
            <el-date-picker
              v-model="filters.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="YYYY-MM-DD"
              value-format="YYYY-MM-DD"
            />
          </div>
          <div class="filter-item">
            <el-button type="primary" @click="applyFilters">筛选</el-button>
            <el-button @click="resetFilters">重置</el-button>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 活动列表 -->
    <div class="activities-section">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>活动记录 ({{ filteredActivities.length }})</span>
            <div class="view-options">
              <el-radio-group v-model="viewMode" size="small">
                <el-radio-button label="timeline">时间线</el-radio-button>
                <el-radio-button label="list">列表</el-radio-button>
              </el-radio-group>
            </div>
          </div>
        </template>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-container">
          <el-skeleton :rows="5" animated />
        </div>

        <!-- 时间线视图 -->
        <div v-else-if="viewMode === 'timeline'" class="timeline-view">
          <el-timeline>
            <el-timeline-item
              v-for="activity in paginatedActivities"
              :key="activity.id"
              :timestamp="formatDateTime(activity.time)"
              :type="getActivityType(activity.type)"
              :icon="getActivityIcon(activity.type)"
            >
              <el-card class="activity-card">
                <div class="activity-header">
                  <div class="activity-title">
                    <el-icon :color="activity.color">
                      <component :is="getActivityIcon(activity.type)" />
                    </el-icon>
                    <span>{{ activity.title }}</span>
                  </div>
                  <el-tag :type="getActivityTagType(activity.type)" size="small">
                    {{ getActivityTypeLabel(activity.type) }}
                  </el-tag>
                </div>
                <div class="activity-content">
                  <p>{{ activity.description }}</p>
                  <div v-if="activity.details" class="activity-details">
                    <div v-for="(value, key) in activity.details" :key="key" class="detail-item">
                      <span class="detail-label">{{ key }}：</span>
                      <span class="detail-value">{{ value }}</span>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <!-- 列表视图 -->
        <div v-else class="list-view">
          <div
            v-for="activity in paginatedActivities"
            :key="activity.id"
            class="activity-item"
          >
            <div class="activity-icon">
              <el-icon :color="activity.color">
                <component :is="getActivityIcon(activity.type)" />
              </el-icon>
            </div>
            <div class="activity-content">
              <div class="activity-header">
                <h4>{{ activity.title }}</h4>
                <div class="activity-meta">
                  <el-tag :type="getActivityTagType(activity.type)" size="small">
                    {{ getActivityTypeLabel(activity.type) }}
                  </el-tag>
                  <span class="activity-time">{{ formatDateTime(activity.time) }}</span>
                </div>
              </div>
              <p class="activity-description">{{ activity.description }}</p>
              <div v-if="activity.details" class="activity-details">
                <div v-for="(value, key) in activity.details" :key="key" class="detail-item">
                  <span class="detail-label">{{ key }}：</span>
                  <span class="detail-value">{{ value }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <el-empty v-if="filteredActivities.length === 0 && !loading" description="暂无活动记录" />

        <!-- 分页 -->
        <div v-if="filteredActivities.length > 0" class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="filteredActivities.length"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  Refresh,
  FolderOpened,
  Upload,
  ChatDotRound,
  Document,
  Calendar
} from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { 
  getProjectsByStudentId, 
  getProjectsByTeacherId, 
  getFilesByStudentId, 
  getFilesByTeacherId, 
  getCommentsByTeacherId,
  getModulesByProjectId
} from '@/api'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const activities = ref([])
const viewMode = ref('timeline')
const currentPage = ref(1)
const pageSize = ref(20)

// 筛选器
const filters = reactive({
  type: '',
  dateRange: null
})

// 计算属性
const filteredActivities = computed(() => {
  let result = activities.value

  // 按类型筛选
  if (filters.type) {
    result = result.filter(activity => activity.type === filters.type)
  }

  // 按日期范围筛选
  if (filters.dateRange && filters.dateRange.length === 2) {
    const [startDate, endDate] = filters.dateRange
    result = result.filter(activity => {
      const activityDate = dayjs(activity.time).format('YYYY-MM-DD')
      return activityDate >= startDate && activityDate <= endDate
    })
  }

  // 按时间倒序排列
  return result.sort((a, b) => new Date(b.time) - new Date(a.time))
})

const paginatedActivities = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredActivities.value.slice(start, end)
})

// 格式化日期时间
const formatDateTime = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

// 获取活动类型
const getActivityType = (type) => {
  const typeMap = {
    project: 'primary',
    file: 'success',
    comment: 'warning',
    module: 'info'
  }
  return typeMap[type] || 'info'
}

// 获取活动图标
const getActivityIcon = (type) => {
  const iconMap = {
    project: FolderOpened,
    file: Upload,
    comment: ChatDotRound,
    module: Document
  }
  return iconMap[type] || Document
}

// 获取活动标签类型
const getActivityTagType = (type) => {
  const typeMap = {
    project: 'primary',
    file: 'success',
    comment: 'warning',
    module: 'info'
  }
  return typeMap[type] || 'info'
}

// 获取活动类型标签
const getActivityTypeLabel = (type) => {
  const labelMap = {
    project: '项目',
    file: '文件',
    comment: '评论',
    module: '模块'
  }
  return labelMap[type] || '其他'
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 加载活动数据
const loadActivities = async () => {
  try {
    loading.value = true
    const user = userStore.user
    if (!user) return

    const allActivities = []

    // 获取项目活动
    const projectsRes = user.userType === 'student' 
      ? await getProjectsByStudentId(user.userId)
      : await getProjectsByTeacherId(user.userId)
    
    const projects = projectsRes.data || []
    projects.forEach(project => {
      allActivities.push({
        id: `project_${project.id}`,
        type: 'project',
        title: '创建了新项目',
        description: `项目名称：${project.projectName}`,
        time: new Date(project.createdAt),
        color: '#409eff',
        details: {
          '项目名称': project.projectName,
          '比赛类型': project.competitionType,
          '创建时间': formatDateTime(project.createdAt)
        }
      })
    })

    // 获取文件活动
    const filesRes = user.userType === 'student'
      ? await getFilesByStudentId(user.userId)
      : await getFilesByTeacherId(user.userId)
    
    const files = filesRes.data || []
    files.forEach(file => {
      allActivities.push({
        id: `file_${file.id}`,
        type: 'file',
        title: '上传了文件',
        description: `文件名：${file.originalName}`,
        time: new Date(file.createdAt),
        color: '#67c23a',
        details: {
          '文件名': file.originalName,
          '文件大小': formatFileSize(file.fileSize),
          '文件类型': file.fileType,
          '上传时间': formatDateTime(file.createdAt)
        }
      })
    })

    // 获取评论活动（仅教师）
    if (user.userType === 'teacher') {
      const commentsRes = await getCommentsByTeacherId(user.userId)
      const comments = commentsRes.data || []
      comments.forEach(comment => {
        allActivities.push({
          id: `comment_${comment.id}`,
          type: 'comment',
          title: '发表了评论',
          description: `评论内容：${comment.content.substring(0, 50)}${comment.content.length > 50 ? '...' : ''}`,
          time: new Date(comment.createdAt),
          color: '#e6a23c',
          details: {
            '评论内容': comment.content,
            '评论时间': formatDateTime(comment.createdAt)
          }
        })
      })
    }

    // 获取模块活动
    for (const project of projects) {
      try {
        const modulesRes = await getModulesByProjectId(project.id)
        const modules = modulesRes.data || []
        modules.forEach(module => {
          allActivities.push({
            id: `module_${module.id}`,
            type: 'module',
            title: '创建了新模块',
            description: `模块名称：${module.moduleName}`,
            time: new Date(module.createdAt),
            color: '#909399',
            details: {
              '模块名称': module.moduleName,
              '所属项目': project.projectName,
              '创建时间': formatDateTime(module.createdAt)
            }
          })
        })
      } catch (error) {
        console.error(`获取项目 ${project.id} 模块失败:`, error)
      }
    }

    activities.value = allActivities
  } catch (error) {
    console.error('加载活动数据失败:', error)
    ElMessage.error('加载活动数据失败')
  } finally {
    loading.value = false
  }
}

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 刷新活动
const refreshActivities = () => {
  loadActivities()
}

// 应用筛选
const applyFilters = () => {
  currentPage.value = 1
}

// 重置筛选
const resetFilters = () => {
  filters.type = ''
  filters.dateRange = null
  currentPage.value = 1
}

// 处理分页大小变化
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

// 处理当前页变化
const handleCurrentChange = (val) => {
  currentPage.value = val
}

// 组件挂载时加载数据
onMounted(() => {
  loadActivities()
})
</script>

<style lang="scss" scoped>
.activities {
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

.filters-section {
  margin-bottom: 30px;
  
  .filters {
    display: flex;
    align-items: center;
    gap: 20px;
    flex-wrap: wrap;
    
    .filter-item {
      display: flex;
      align-items: center;
      gap: 10px;
      
      label {
        font-size: 14px;
        color: var(--text-primary);
        white-space: nowrap;
      }
    }
  }
}

.activities-section {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .view-options {
      display: flex;
      align-items: center;
      gap: 10px;
    }
  }
  
  .loading-container {
    padding: 40px;
  }
}

.timeline-view {
  .activity-card {
    margin-bottom: 10px;
    
    .activity-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      
      .activity-title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-weight: 500;
        color: var(--text-primary);
      }
    }
    
    .activity-content {
      p {
        margin: 0 0 10px 0;
        color: var(--text-secondary);
        line-height: 1.5;
      }
      
      .activity-details {
        background: var(--background-lighter);
        padding: 10px;
        border-radius: 6px;
        margin-top: 10px;
        
        .detail-item {
          display: flex;
          margin-bottom: 5px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .detail-label {
            font-weight: 500;
            color: var(--text-primary);
            min-width: 80px;
          }
          
          .detail-value {
            color: var(--text-secondary);
          }
        }
      }
    }
  }
}

.list-view {
  .activity-item {
    display: flex;
    gap: 15px;
    padding: 20px;
    background: var(--background-lighter);
    border-radius: 8px;
    margin-bottom: 15px;
    transition: all 0.3s ease;
    
    &:hover {
      background: var(--background-hover);
    }
    
    .activity-icon {
      width: 40px;
      height: 40px;
      border-radius: 8px;
      background: var(--background-color);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 18px;
      flex-shrink: 0;
    }
    
    .activity-content {
      flex: 1;
      
      .activity-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;
        
        h4 {
          margin: 0;
          color: var(--text-primary);
        }
        
        .activity-meta {
          display: flex;
          align-items: center;
          gap: 10px;
          
          .activity-time {
            font-size: 12px;
            color: var(--text-secondary);
          }
        }
      }
      
      .activity-description {
        margin: 0 0 10px 0;
        color: var(--text-secondary);
        line-height: 1.5;
      }
      
      .activity-details {
        background: var(--background-color);
        padding: 10px;
        border-radius: 6px;
        margin-top: 10px;
        
        .detail-item {
          display: flex;
          margin-bottom: 5px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .detail-label {
            font-weight: 500;
            color: var(--text-primary);
            min-width: 80px;
          }
          
          .detail-value {
            color: var(--text-secondary);
          }
        }
      }
    }
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

@media (max-width: 768px) {
  .filters {
    flex-direction: column;
    align-items: stretch !important;
    
    .filter-item {
      justify-content: space-between;
    }
  }
  
  .list-view .activity-item {
    flex-direction: column;
    
    .activity-header {
      flex-direction: column;
      align-items: flex-start !important;
      gap: 10px;
    }
  }
}
</style>
