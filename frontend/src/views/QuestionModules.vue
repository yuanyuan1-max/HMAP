<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>引导性题目</h2>
        <p>完成以下题目，为你的创业项目做好准备</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="checkProgress">
          <el-icon><Refresh /></el-icon>
          刷新进度
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 进度概览 -->
      <div class="progress-overview" v-if="progressData">
        <el-card class="progress-card">
          <div class="progress-content">
            <div class="progress-info">
              <h3>完成进度</h3>
              <div class="progress-percentage">{{ progressData.progressPercentage }}%</div>
            </div>
            <div class="progress-bar">
              <el-progress 
                :percentage="progressData.progressPercentage" 
                :color="progressColors"
                :stroke-width="20"
              />
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 模块列表 -->
      <div class="modules-grid">
        <el-card 
          v-for="module in modules" 
          :key="module.id"
          class="module-card"
          :class="{ 'completed': module.isCompleted }"
          @click="viewModule(module)"
        >
          <div class="module-header">
            <div class="module-title">
              <h3>{{ module.moduleName }}</h3>
              <p>{{ module.description }}</p>
            </div>
            <div class="module-status">
              <el-tag 
                :type="module.isCompleted ? 'success' : 'warning'"
                size="large"
              >
                {{ module.isCompleted ? '已完成' : '进行中' }}
              </el-tag>
            </div>
          </div>
          
          <div class="module-progress">
            <div class="progress-text">
              {{ module.completedQuestions }}/{{ module.totalQuestions }} 题
            </div>
            <el-progress 
              :percentage="getModuleProgressPercentage(module)"
              :show-text="false"
              :stroke-width="8"
            />
          </div>
          
          <div class="module-actions">
            <el-button 
              type="primary" 
              :icon="module.isCompleted ? 'View' : 'Edit'"
              @click.stop="viewModule(module)"
            >
              {{ module.isCompleted ? '查看' : '开始答题' }}
            </el-button>
          </div>
        </el-card>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="modules.length === 0 && !loading" description="暂无题目模块" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getStudentQuestionModules, getStudentProgress } from '@/api/question'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const modules = ref([])
const progressData = ref(null)
const loading = ref(false)

// 进度条颜色配置
const progressColors = [
  { color: '#f56c6c', percentage: 20 },
  { color: '#e6a23c', percentage: 40 },
  { color: '#5cb87a', percentage: 60 },
  { color: '#1989fa', percentage: 80 },
  { color: '#6f7ad3', percentage: 100 }
]

// 计算模块进度百分比
const getModuleProgressPercentage = (module) => {
  if (module.totalQuestions === 0) return 100
  return Math.round((module.completedQuestions / module.totalQuestions) * 100)
}

// 加载学生题目模块
const loadStudentModules = async () => {
  try {
    loading.value = true
    const response = await getStudentQuestionModules(userStore.userId)
    modules.value = response.data || []
  } catch (error) {
    ElMessage.error('加载题目模块失败')
  } finally {
    loading.value = false
  }
}

// 检查进度
const checkProgress = async () => {
  try {
    const response = await getStudentProgress(userStore.userId)
    progressData.value = response.data
    await loadStudentModules()
  } catch (error) {
    ElMessage.error('获取进度失败')
  }
}

// 查看模块
const viewModule = (module) => {
  router.push(`/questions/module/${module.id}`)
}

// 组件挂载时加载数据
onMounted(async () => {
  await checkProgress()
})
</script>

<style lang="scss" scoped>
.progress-overview {
  margin-bottom: 24px;
  
  .progress-card {
    .progress-content {
      display: flex;
      align-items: center;
      gap: 24px;
      
      .progress-info {
        flex-shrink: 0;
        
        h3 {
          margin: 0 0 8px 0;
          color: #303133;
          font-size: 16px;
        }
        
        .progress-percentage {
          font-size: 32px;
          font-weight: bold;
          color: #409eff;
        }
      }
      
      .progress-bar {
        flex: 1;
      }
    }
  }
}

.modules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  
  .module-card {
    cursor: pointer;
    transition: all 0.3s ease;
    border: 2px solid transparent;
    
    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
    }
    
    &.completed {
      border-color: #67c23a;
      background: linear-gradient(135deg, #f0f9ff 0%, #e6f7ff 100%);
    }
    
    .module-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 16px;
      
      .module-title {
        flex: 1;
        
        h3 {
          margin: 0 0 8px 0;
          color: #303133;
          font-size: 18px;
        }
        
        p {
          margin: 0;
          color: #606266;
          font-size: 14px;
          line-height: 1.4;
        }
      }
      
      .module-status {
        flex-shrink: 0;
        margin-left: 16px;
      }
    }
    
    .module-progress {
      margin-bottom: 16px;
      
      .progress-text {
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
      }
    }
    
    .module-actions {
      display: flex;
      justify-content: flex-end;
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .modules-grid {
    grid-template-columns: 1fr;
  }
  
  .progress-overview .progress-card .progress-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    
    .progress-bar {
      width: 100%;
    }
  }
}
</style>
