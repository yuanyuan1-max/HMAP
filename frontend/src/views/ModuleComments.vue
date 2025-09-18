<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <el-button type="text" @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回模块详情
        </el-button>
        <div class="module-title">
          <h2>{{ module?.moduleName || '模块评论' }}</h2>
          <p>{{ getProjectName(module?.projectId) }}</p>
        </div>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 评论列表 -->
      <div class="comments-section">
        <div class="section-header">
          <h3>评论列表</h3>
          <el-button type="primary" @click="showAddCommentDialog">
            <el-icon><Plus /></el-icon>
            添加评论
          </el-button>
        </div>
        
        <div class="comments-list" v-loading="loading">
          <div v-if="comments.length === 0 && !loading" class="empty-state">
            <el-empty description="暂无评论" />
          </div>
          
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <div class="comment-header">
              <div class="comment-author">
                <el-avatar :size="32" :src="comment.teacher?.avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="author-info">
                  <span class="author-name">{{ comment.teacher?.realName || '未知用户' }}</span>
                  <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
                </div>
              </div>
              <div class="comment-actions" v-if="canManageComment(comment)">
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
              <div v-html="renderMarkdown(comment.content)" class="markdown-content"></div>
            </div>
            
          </div>
        </div>
      </div>
    </div>
    
    <!-- 添加/编辑评论对话框 -->
    <el-dialog
      v-model="commentDialogVisible"
      :title="isEdit ? '编辑评论' : '添加评论'"
      width="600px"
    >
      <el-form
        ref="commentFormRef"
        :model="commentForm"
        :rules="commentRules"
        label-width="80px"
      >
        
        <el-form-item label="评论内容" prop="content">
          <el-input
            v-model="commentForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入评论内容"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="commentDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="commentLoading" @click="handleSubmitComment">
          {{ isEdit ? '更新' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Plus,
  User,
  Edit,
  Delete
} from '@element-plus/icons-vue'
import { getModuleById } from '@/api/module'
import { getCommentsByModuleId, createComment, updateComment, deleteComment as deleteCommentApi } from '@/api/comment'
import { getProjects } from '@/api/project'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const loading = ref(false)
const module = ref(null)
const comments = ref([])
const projects = ref([])
const commentDialogVisible = ref(false)
const commentLoading = ref(false)
const isEdit = ref(false)
const currentComment = ref(null)

// 评论表单
const commentForm = reactive({
  content: ''
})

const commentRules = {
  content: [
    { required: true, message: '请输入评论内容', trigger: 'blur' }
  ]
}

// 加载模块信息
const loadModule = async () => {
  try {
    const moduleId = route.params.id
    const response = await getModuleById(moduleId)
    
    if (response.code === 200) {
      module.value = response.data
    } else {
      ElMessage.error(response.message || '加载模块信息失败')
    }
  } catch (error) {
    ElMessage.error('加载模块信息失败')
  }
}

// 加载评论列表
const loadComments = async () => {
  try {
    loading.value = true
    const moduleId = route.params.id
    const response = await getCommentsByModuleId(moduleId)
    
    if (response.code === 200) {
      comments.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载评论失败')
      comments.value = []
    }
  } catch (error) {
    ElMessage.error('加载评论失败')
    comments.value = []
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

// 获取项目名称
const getProjectName = (projectId) => {
  const project = projects.value.find(p => p.id === projectId)
  return project ? project.projectName : '未知项目'
}

// 检查是否可以管理评论
const canManageComment = (comment) => {
  // 老师端只能管理自己的评论
  if (userStore.userType === 'teacher') {
    return comment.teacherId === userStore.userId
  }
  // 学生端可以管理自己的评论
  return comment.teacherId === userStore.userId
}

// 显示添加评论对话框
const showAddCommentDialog = () => {
  isEdit.value = false
  currentComment.value = null
  commentForm.content = ''
  commentDialogVisible.value = true
}

// 编辑评论
const editComment = (comment) => {
  isEdit.value = true
  currentComment.value = comment
  commentForm.content = comment.content
  commentDialogVisible.value = true
}

// 提交评论
const handleSubmitComment = async () => {
  try {
    commentLoading.value = true
    
    if (isEdit.value) {
      // 更新评论
      await updateComment(currentComment.value.id, {
        content: commentForm.content
      })
      ElMessage.success('更新评论成功')
    } else {
      // 创建评论
      await createComment({
        moduleId: module.value.id,
        content: commentForm.content,
        teacherId: userStore.userId
      })
      ElMessage.success('添加评论成功')
    }
    
    commentDialogVisible.value = false
    await loadComments()
  } catch (error) {
    ElMessage.error(isEdit.value ? '更新评论失败' : '添加评论失败')
  } finally {
    commentLoading.value = false
  }
}

// 删除评论
const deleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条评论吗？',
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await deleteCommentApi(comment.id)
    ElMessage.success('删除评论成功')
    await loadComments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除评论失败')
    }
  }
}

// 渲染Markdown（简化版本）
const renderMarkdown = (content) => {
  if (!content) return ''
  // 简单的Markdown渲染，只处理换行
  return content.replace(/\n/g, '<br>')
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 组件挂载时加载数据
onMounted(async () => {
  await Promise.all([
    loadModule(),
    loadComments(),
    loadProjects()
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
    display: flex;
    align-items: center;
    gap: 16px;
    
    .back-btn {
      font-size: 16px;
    }
    
    .module-title {
      h2 {
        margin: 0 0 4px 0;
        color: var(--text-primary);
      }
      
      p {
        margin: 0;
        color: var(--text-secondary);
        font-size: 14px;
      }
    }
  }
}

.comments-section {
  background: var(--background-lighter);
  border-radius: 8px;
  padding: 20px;
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      margin: 0;
      color: var(--text-primary);
    }
  }
}

.comments-list {
  .empty-state {
    text-align: center;
    padding: 40px 0;
  }
  
  .comment-item {
    background: var(--background);
    border-radius: 8px;
    padding: 16px;
    margin-bottom: 16px;
    border: 1px solid var(--border-color);
    
    .comment-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .comment-author {
        display: flex;
        align-items: center;
        gap: 12px;
        
        .author-info {
          .author-name {
            display: block;
            font-weight: 500;
            color: var(--text-primary);
          }
          
          .comment-time {
            display: block;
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
      margin-bottom: 12px;
      
      .markdown-content {
        line-height: 1.6;
        color: var(--text-primary);
        
        :deep(p) {
          margin: 0 0 8px 0;
        }
        
        :deep(p:last-child) {
          margin-bottom: 0;
        }
      }
    }
    
    .comment-meta {
      display: flex;
      gap: 8px;
    }
  }
}
</style>