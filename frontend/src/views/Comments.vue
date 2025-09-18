<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>评论管理</h2>
        <p>查看和管理您对项目和模块的评论</p>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索评论内容"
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
          v-model="selectedModule"
          placeholder="选择模块"
          clearable
          @change="handleModuleFilter"
          class="module-select"
        >
          <el-option
            v-for="module in modules"
            :key="module.id"
            :label="module.moduleName"
            :value="module.id"
          />
        </el-select>
        <el-button type="primary" @click="loadComments">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
      
      <!-- 评论列表 -->
      <div class="comments-list">
        <div
          v-for="comment in comments"
          :key="comment.id"
          class="comment-card"
        >
          <div class="comment-header">
            <div class="comment-author">
              <el-avatar :size="40" :src="comment.teacher?.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="author-info">
                <div class="author-name">{{ comment.teacher?.name }}</div>
                <div class="comment-time">{{ formatDate(comment.createdAt) }}</div>
              </div>
            </div>
            <div class="comment-actions">
              <el-button size="small" @click="editComment(comment)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button size="small" type="danger" @click="deleteComment(comment)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
          
          <div class="comment-content">
            <p>{{ comment.content }}</p>
          </div>
          
          <div class="comment-target">
            <el-tag type="info" size="small">
              <el-icon><FolderOpened /></el-icon>
              {{ getTargetInfo(comment) }}
            </el-tag>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="comments.length === 0 && !loading" description="暂无评论数据" />
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>
    </div>
    
    <!-- 编辑评论对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑评论"
      width="500px"
    >
      <el-form label-width="80px">
        <el-form-item label="评论内容">
          <el-input
            v-model="editForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入评论内容..."
            maxlength="500"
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  User,
  Edit,
  Delete,
  FolderOpened
} from '@element-plus/icons-vue'
import { getCommentsByTeacherId, updateComment, deleteComment as deleteCommentApi } from '@/api/comment'
import { getProjectsByTeacherId } from '@/api/project'
import { getModulesByTeacherId } from '@/api/module'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const userStore = useUserStore()

// 响应式数据
const comments = ref([])
const projects = ref([])
const modules = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const selectedProject = ref('')
const selectedModule = ref('')
const editDialogVisible = ref(false)
const editLoading = ref(false)
const currentComment = ref(null)

// 编辑表单数据
const editForm = reactive({
  content: ''
})

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 获取评论目标信息
const getTargetInfo = (comment) => {
  if (comment.projectId) {
    const project = projects.value.find(p => p.id === comment.projectId)
    return `项目：${project ? project.projectName : '未知项目'}`
  } else if (comment.moduleId) {
    const module = modules.value.find(m => m.id === comment.moduleId)
    return `模块：${module ? module.moduleName : '未知模块'}`
  }
  return '未知目标'
}

// 加载评论列表
const loadComments = async () => {
  try {
    loading.value = true
    const response = await getCommentsByTeacherId(userStore.userId)
    comments.value = response.data || []
  } catch (error) {
    ElMessage.error('加载评论列表失败')
  } finally {
    loading.value = false
  }
}

// 加载项目列表
const loadProjects = async () => {
  try {
    const response = await getProjectsByTeacherId(userStore.userId)
    projects.value = response.data || []
  } catch (error) {
    ElMessage.error('加载项目列表失败')
  }
}

// 加载模块列表
const loadModules = async () => {
  try {
    const response = await getModulesByTeacherId(userStore.userId)
    modules.value = response.data || []
  } catch (error) {
    ElMessage.error('加载模块列表失败')
  }
}

// 搜索评论
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadComments()
    return
  }
  
  try {
    loading.value = true
    // 这里应该调用搜索API，暂时使用本地过滤
    const response = await getCommentsByTeacherId(userStore.userId)
    comments.value = (response.data || []).filter(comment =>
      comment.content.toLowerCase().includes(searchKeyword.value.toLowerCase())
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

// 模块筛选
const handleModuleFilter = () => {
  applyFilters()
}

// 应用筛选
const applyFilters = () => {
  let filteredComments = [...comments.value]
  
  if (selectedProject.value) {
    filteredComments = filteredComments.filter(comment => comment.projectId === selectedProject.value)
  }
  
  if (selectedModule.value) {
    filteredComments = filteredComments.filter(comment => comment.moduleId === selectedModule.value)
  }
  
  comments.value = filteredComments
}

// 编辑评论
const editComment = (comment) => {
  currentComment.value = comment
  editForm.content = comment.content
  editDialogVisible.value = true
}

// 处理编辑提交
const handleEditSubmit = async () => {
  if (!editForm.content.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  try {
    editLoading.value = true
    await updateComment(currentComment.value.id, editForm)
    ElMessage.success('评论更新成功')
    editDialogVisible.value = false
    loadComments()
  } catch (error) {
    ElMessage.error('评论更新失败')
  } finally {
    editLoading.value = false
  }
}

// 删除评论
const deleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除该评论吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteCommentApi(comment.id)
    ElMessage.success('评论删除成功')
    loadComments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('评论删除失败')
    }
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadComments()
  loadProjects()
  loadModules()
})
</script>

<style lang="scss" scoped>
.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 20px;
}

.comment-card {
  background: var(--background-lighter);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  }
  
  .comment-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    .comment-author {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .author-info {
        .author-name {
          font-size: 16px;
          color: var(--text-primary);
          font-weight: 600;
          margin-bottom: 4px;
        }
        
        .comment-time {
          font-size: 12px;
          color: var(--text-secondary);
        }
      }
    }
    
    .comment-actions {
      display: flex;
      gap: 8px;
    }
  }
  
  .comment-content {
    margin-bottom: 15px;
    
    p {
      margin: 0;
      font-size: 14px;
      color: var(--text-regular);
      line-height: 1.6;
    }
  }
  
  .comment-target {
    text-align: right;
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
  
  .project-select,
  .module-select {
    width: 150px;
  }
}

.loading-container {
  padding: 20px;
}

// 响应式
@media (max-width: 768px) {
  .search-bar {
    flex-direction: column;
    
    .search-input,
    .project-select,
    .module-select {
      width: 100%;
    }
  }
  
  .comment-card {
    .comment-header {
      flex-direction: column;
      align-items: stretch;
      gap: 15px;
      
      .comment-actions {
        justify-content: flex-end;
      }
    }
  }
}
</style>
