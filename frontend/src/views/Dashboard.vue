<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>仪表盘</h2>
        <p>欢迎使用哈信息创客map项目管理系统</p>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon teams">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.teams }}</div>
            <div class="stat-label">我的团队</div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon projects">
            <el-icon><FolderOpened /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.projects }}</div>
            <div class="stat-label">参与项目</div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon modules">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.modules }}</div>
            <div class="stat-label">负责模块</div>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon files">
            <el-icon><Folder /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.files }}</div>
            <div class="stat-label">文件数量</div>
          </div>
        </div>
      </div>
      
      <!-- 主要内容区域 -->
      <div class="main-content">
        <!-- 最近活动 -->
        <div class="activity-card">
          <div class="card-header">
            <h3>最近活动</h3>
            <el-button type="text" @click="viewAllActivities">
              查看全部
            </el-button>
          </div>
          <div class="card-body">
            <div class="activity-list">
              <div
                v-for="activity in recentActivities"
                :key="activity.id"
                class="activity-item"
              >
                <div class="activity-icon">
                  <el-icon :color="activity.color">
                    <component :is="activity.icon" />
                  </el-icon>
                </div>
                <div class="activity-content">
                  <div class="activity-title">{{ activity.title }}</div>
                  <div class="activity-desc">{{ activity.description }}</div>
                  <div class="activity-time">{{ formatDate(activity.time) }}</div>
                </div>
              </div>
            </div>
            
            <!-- 空状态 -->
            <el-empty v-if="recentActivities.length === 0" description="暂无活动记录" />
          </div>
        </div>
        
        <!-- 项目进度 -->
        <div class="progress-card">
          <div class="card-header">
            <h3>项目进度</h3>
          </div>
          <div class="card-body">
            <div class="progress-list">
              <div
                v-for="project in projectProgress"
                :key="project.id"
                class="progress-item"
              >
                <div class="project-info">
                  <div class="project-name">{{ project.name }}</div>
                  <div class="project-desc">{{ project.description }}</div>
                </div>
                <div class="progress-bar">
                  <el-progress
                    :percentage="project.progress"
                    :color="getProgressColor(project.progress)"
                    :stroke-width="8"
                  />
                </div>
              </div>
            </div>
            
            <!-- 空状态 -->
            <el-empty v-if="projectProgress.length === 0" description="暂无项目数据" />
          </div>
        </div>
      </div>
      
      <!-- 快捷操作 -->
      <div v-if="userStore.userType !== 'teacher'" class="quick-actions">
        <h3>快捷操作</h3>
        <div class="actions-grid">
          <el-button
            v-for="action in quickActions"
            :key="action.name"
            :type="action.type"
            :icon="action.icon"
            @click="handleQuickAction(action)"
            class="action-btn"
          >
            {{ action.name }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { getUserStats, getProjectsByStudentId, getProjectsByTeacherId, getFilesByStudentId, getFilesByTeacherId, getCommentsByTeacherId, getModulesByProjectId } from '@/api'
import {
  UserFilled,
  FolderOpened,
  Document,
  Folder,
  Plus,
  Upload,
  ChatDotRound,
  Setting
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const stats = reactive({
  teams: 0,
  projects: 0,
  modules: 0,
  files: 0
})

const recentActivities = ref([])
const projectProgress = ref([])

// 快捷操作
const quickActions = ref([
  {
    name: '创建团队',
    type: 'primary',
    icon: Plus,
    action: 'createTeam'
  },
  {
    name: '创建项目',
    type: 'success',
    icon: FolderOpened,
    action: 'createProject'
  },
  {
    name: '上传文件',
    type: 'warning',
    icon: Upload,
    action: 'uploadFile'
  },
  {
    name: '查看评论',
    type: 'info',
    icon: ChatDotRound,
    action: 'viewComments'
  }
])

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('MM-DD HH:mm')
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

// 加载统计数据
const loadStats = async () => {
  try {
    const userStore = useUserStore()
    console.log('用户信息:', userStore.userInfo)
    console.log('用户ID:', userStore.userId)
    console.log('用户类型:', userStore.userType)
    
    if (userStore.userId && userStore.userType) {
      console.log('开始调用getUserStats API...')
      const response = await getUserStats(userStore.userId, userStore.userType)
      console.log('API响应:', response)
      
      if (response && response.code === 200) {
        const data = response.data
        console.log('统计数据:', data)
        
        if (userStore.userType === 'student') {
          stats.teams = data.teams || 0
          stats.projects = data.projects || 0
          stats.modules = data.modules || 0
          stats.files = data.files || 0
        } else if (userStore.userType === 'teacher') {
          stats.teams = data.teams || 0
          stats.projects = data.projects || 0
          stats.modules = data.modules || 0
          stats.files = data.comments || 0 // 教师显示评论数
        }
        console.log('更新后的统计数据:', stats)
      } else {
        console.error('API调用失败:', response)
        ElMessage.error('获取统计数据失败: ' + (response?.message || '未知错误'))
      }
    } else {
      console.error('用户信息不完整:', { userId: userStore.userId, userType: userStore.userType })
      ElMessage.error('用户信息不完整，请重新登录')
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败: ' + error.message)
  }
}

// 加载最近活动
const loadRecentActivities = async () => {
  try {
    const userStore = useUserStore()
    if (userStore.user) {
      // 获取最近的项目、文件和评论作为活动记录
      const [projectsRes, filesRes, commentsRes] = await Promise.all([
        userStore.user.userType === 'student' 
          ? getProjectsByStudentId(userStore.user.userId)
          : getProjectsByTeacherId(userStore.user.userId),
        userStore.user.userType === 'student'
          ? getFilesByStudentId(userStore.user.userId)
          : getFilesByTeacherId(userStore.user.userId),
        userStore.user.userType === 'teacher'
          ? getCommentsByTeacherId(userStore.user.userId)
          : Promise.resolve({ data: [] })
      ])
      
      const activities = []
      
      // 添加最近项目
      const recentProjects = (projectsRes.data || []).slice(0, 2)
      recentProjects.forEach(project => {
        activities.push({
          id: `project_${project.id}`,
          title: '创建了新项目',
          description: `项目名称：${project.projectName}`,
          time: new Date(project.createdAt),
          icon: 'FolderOpened',
          color: '#409eff'
        })
      })
      
      // 添加最近文件
      const recentFiles = (filesRes.data || []).slice(0, 2)
      recentFiles.forEach(file => {
        activities.push({
          id: `file_${file.id}`,
          title: '上传了文件',
          description: file.originalName,
          time: new Date(file.createdAt),
          icon: 'Upload',
          color: '#67c23a'
        })
      })
      
      // 添加最近评论（仅教师）
      if (userStore.user.userType === 'teacher') {
        const recentComments = (commentsRes.data || []).slice(0, 1)
        recentComments.forEach(comment => {
          activities.push({
            id: `comment_${comment.id}`,
            title: '发表了评论',
            description: comment.content.length > 20 
              ? comment.content.substring(0, 20) + '...'
              : comment.content,
            time: new Date(comment.createdAt),
            icon: 'ChatDotRound',
            color: '#e6a23c'
          })
        })
      }
      
      // 按时间排序，取最新的5条
      recentActivities.value = activities
        .sort((a, b) => new Date(b.time) - new Date(a.time))
        .slice(0, 5)
    }
  } catch (error) {
    console.error('加载最近活动失败:', error)
    ElMessage.error('加载最近活动失败')
  }
}

// 加载项目进度
const loadProjectProgress = async () => {
  try {
    const userStore = useUserStore()
    if (userStore.user) {
      // 获取用户的项目列表
      const projectsRes = userStore.user.userType === 'student' 
        ? await getProjectsByStudentId(userStore.user.userId)
        : await getProjectsByTeacherId(userStore.user.userId)
      
      const projects = projectsRes.data || []
      
      // 为每个项目计算进度
      const progressData = await Promise.all(
        projects.slice(0, 5).map(async (project) => {
          try {
            // 获取项目的模块列表
            const modulesRes = await getModulesByProjectId(project.id)
            const modules = modulesRes.data || []
            
            // 计算进度（这里可以根据实际业务逻辑调整）
            // 暂时使用模块数量作为进度指标
            const progress = modules.length > 0 ? Math.min(modules.length * 20, 100) : 0
            
            return {
              id: project.id,
              name: project.projectName,
              description: project.competitionType,
              progress: progress
            }
          } catch (error) {
            console.error(`获取项目 ${project.id} 进度失败:`, error)
            return {
              id: project.id,
              name: project.projectName,
              description: project.competitionType,
              progress: 0
            }
          }
        })
      )
      
      projectProgress.value = progressData
    }
  } catch (error) {
    console.error('加载项目进度失败:', error)
    ElMessage.error('加载项目进度失败')
  }
}

// 查看所有活动
const viewAllActivities = () => {
  router.push('/activities')
}

// 处理快捷操作
const handleQuickAction = (action) => {
  switch (action.action) {
    case 'createTeam':
      router.push('/teams')
      break
    case 'createProject':
      router.push('/projects')
      break
    case 'uploadFile':
      router.push('/files')
      break
    case 'viewComments':
      if (userStore.user.userType === 'teacher') {
        router.push('/comments')
      } else {
        ElMessage.info('只有教师可以查看评论')
      }
      break
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadStats()
  loadRecentActivities()
  loadProjectProgress()
})
</script>

<style lang="scss" scoped>
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: var(--background-lighter);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  }
  
  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    color: white;
    
    &.teams {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    
    &.projects {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }
    
    &.modules {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
    
    &.files {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
    }
  }
  
  .stat-content {
    .stat-number {
      font-size: 28px;
      font-weight: bold;
      color: var(--text-primary);
      margin-bottom: 5px;
    }
    
    .stat-label {
      font-size: 14px;
      color: var(--text-secondary);
    }
  }
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 30px;
}

.activity-card,
.progress-card {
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

.activity-list {
  .activity-item {
    display: flex;
    align-items: flex-start;
    gap: 15px;
    padding: 15px 0;
    border-bottom: 1px solid var(--border-lighter);
    
    &:last-child {
      border-bottom: none;
    }
    
    .activity-icon {
      width: 40px;
      height: 40px;
      border-radius: 8px;
      background: var(--background-base);
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
    }
    
    .activity-content {
      flex: 1;
      
      .activity-title {
        font-size: 14px;
        color: var(--text-primary);
        font-weight: 500;
        margin-bottom: 5px;
      }
      
      .activity-desc {
        font-size: 12px;
        color: var(--text-regular);
        margin-bottom: 5px;
      }
      
      .activity-time {
        font-size: 11px;
        color: var(--text-secondary);
      }
    }
  }
}

.progress-list {
  .progress-item {
    padding: 15px 0;
    border-bottom: 1px solid var(--border-lighter);
    
    &:last-child {
      border-bottom: none;
    }
    
    .project-info {
      margin-bottom: 10px;
      
      .project-name {
        font-size: 14px;
        color: var(--text-primary);
        font-weight: 500;
        margin-bottom: 5px;
      }
      
      .project-desc {
        font-size: 12px;
        color: var(--text-secondary);
      }
    }
  }
}

.quick-actions {
  background: var(--background-lighter);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  
  h3 {
    margin: 0 0 20px 0;
    color: var(--text-primary);
    font-size: 18px;
    font-weight: 600;
  }
  
  .actions-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    gap: 15px;
    
    .action-btn {
      height: 50px;
      font-size: 14px;
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
