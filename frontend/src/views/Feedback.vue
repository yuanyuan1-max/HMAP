<template>
  <div class="feedback-container">
    <div class="feedback-header">
      <h1>意见反馈</h1>
      <p class="feedback-subtitle">我们重视您的每一个建议，请告诉我们您的想法</p>
    </div>

    <div class="feedback-content">
      <!-- 反馈表单卡片 -->
      <el-card class="feedback-form-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><Edit /></el-icon>
            <span>提交反馈</span>
          </div>
        </template>
        <el-form
          ref="feedbackFormRef"
          :model="feedbackForm"
          :rules="feedbackRules"
          label-width="100px"
          class="feedback-form"
        >
          <el-form-item label="反馈类型" prop="type">
            <el-select v-model="feedbackForm.type" placeholder="请选择反馈类型" style="width: 100%">
              <el-option label="功能建议" value="feature" />
              <el-option label="问题反馈" value="bug" />
              <el-option label="界面优化" value="ui" />
              <el-option label="性能问题" value="performance" />
              <el-option label="其他" value="other" />
            </el-select>
          </el-form-item>

          <el-form-item label="优先级" prop="priority">
            <el-radio-group v-model="feedbackForm.priority">
              <el-radio label="low">低</el-radio>
              <el-radio label="medium">中</el-radio>
              <el-radio label="high">高</el-radio>
              <el-radio label="urgent">紧急</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="标题" prop="title">
            <el-input
              v-model="feedbackForm.title"
              placeholder="请简要描述您的反馈"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="详细描述" prop="description">
            <el-input
              v-model="feedbackForm.description"
              type="textarea"
              :rows="6"
              placeholder="请详细描述您的反馈内容，包括具体的操作步骤和期望的结果"
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="联系方式" prop="contact">
            <el-input
              v-model="feedbackForm.contact"
              placeholder="请输入您的联系方式（邮箱、电话或微信）"
              maxlength="50"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="submitFeedback" :loading="submitting">
              <el-icon><Upload /></el-icon>
              提交反馈
            </el-button>
            <el-button @click="resetForm">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 常见问题卡片 -->
      <el-card class="faq-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><QuestionFilled /></el-icon>
            <span>常见问题</span>
          </div>
        </template>
        <el-collapse v-model="activeFaq">
          <el-collapse-item title="如何创建团队？" name="1">
            <p>在团队管理页面点击"创建团队"按钮，填写团队名称和描述即可创建新团队。</p>
          </el-collapse-item>
          <el-collapse-item title="如何邀请成员加入团队？" name="2">
            <p>创建团队后，对方可搜索团队，CEO通过申请，其他用户即可加入团队。</p>
          </el-collapse-item>
          <el-collapse-item title="如何编辑文档？" name="3">
            <p>在模块详情页面点击文档的"编辑"按钮，即可在线编辑Word文档。</p>
          </el-collapse-item>
          <el-collapse-item title="如何下载文档？" name="4">
            <p>在文档列表中点击"下载"按钮，即可将文档下载到本地。</p>
          </el-collapse-item>
          <el-collapse-item title="忘记密码怎么办？" name="5">
            <p>请进入今唐大道进行密码重置。</p>
          </el-collapse-item>
        </el-collapse>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  User, 
  Edit, 
  Upload, 
  Refresh, 
  QuestionFilled 
} from '@element-plus/icons-vue'
import { submitFeedbackApi } from '@/api/feedback'
import { useUserStore } from '@/stores/user'

// 反馈表单数据
const feedbackForm = reactive({
  type: '',
  priority: 'medium',
  title: '',
  description: '',
  contact: ''
})


// 表单验证规则
const feedbackRules = {
  type: [
    { required: true, message: '请选择反馈类型', trigger: 'change' }
  ],
  priority: [
    { required: true, message: '请选择优先级', trigger: 'change' }
  ],
  title: [
    { required: true, message: '请输入反馈标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度在 5 到 100 个字符', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入详细描述', trigger: 'blur' },
    { min: 10, max: 1000, message: '描述长度在 10 到 1000 个字符', trigger: 'blur' }
  ],
  contact: [
    { required: true, message: '请输入联系方式', trigger: 'blur' }
  ]
}

const feedbackFormRef = ref()
const submitting = ref(false)
const activeFaq = ref(['1'])
const userStore = useUserStore()

// 提交反馈
const submitFeedback = async () => {
  try {
    // 验证表单
    await feedbackFormRef.value.validate()
    
    submitting.value = true
    
    // 调用后端API提交反馈
    const response = await submitFeedbackApi(feedbackForm)
    
    if (response.code === 200) {
      ElMessage.success('反馈提交成功！我们会尽快处理您的反馈。')
      // 重置表单
      resetForm()
    } else {
      ElMessage.error(response.message || '反馈提交失败')
    }
    
  } catch (error) {
    console.error('反馈提交失败:', error)
    ElMessage.error('反馈提交失败：' + (error.response?.data?.message || error.message))
  } finally {
    submitting.value = false
  }
}

// 获取反馈类型标签
const getTypeLabel = (type) => {
  const typeMap = {
    'feature': '功能建议',
    'bug': '问题反馈',
    'ui': '界面优化',
    'performance': '性能问题',
    'other': '其他'
  }
  return typeMap[type] || type
}

// 获取优先级标签
const getPriorityLabel = (priority) => {
  const priorityMap = {
    'low': '低',
    'medium': '中',
    'high': '高',
    'urgent': '紧急'
  }
  return priorityMap[priority] || priority
}

// 重置表单
const resetForm = () => {
  feedbackFormRef.value?.resetFields()
  Object.assign(feedbackForm, {
    type: '',
    priority: 'medium',
    title: '',
    description: '',
    contact: ''
  })
}

</script>

<style scoped>
.feedback-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.feedback-header {
  text-align: center;
  margin-bottom: 30px;
}

.feedback-header h1 {
  color: #303133;
  font-size: 2.5rem;
  margin-bottom: 10px;
}

.feedback-subtitle {
  color: #909399;
  font-size: 1.1rem;
}

.feedback-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.creator-info-card,
.feedback-form-card,
.faq-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

.project-details,
.creator-details {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}

.project-item,
.creator-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.project-item:last-child,
.creator-item:last-child {
  border-bottom: none;
}

.creator-item {
  border-bottom: none;
  flex: 1;
}

.creator-item:first-child {
  justify-content: flex-start;
}

.creator-item:last-child {
  justify-content: flex-end;
}

.label {
  font-weight: 600;
  color: #606266;
  min-width: 80px;
  margin-right: 10px;
}

.value {
  color: #303133;
  flex: 1;
}

.contact-link {
  color: #409eff;
  text-decoration: none;
  transition: color 0.3s;
}

.contact-link:hover {
  color: #66b1ff;
  text-decoration: underline;
}

.feedback-form {
  max-width: 600px;
  margin: 0 auto;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .feedback-header h1 {
    font-size: 2rem;
  }
  
  .feedback-container {
    padding: 15px;
  }
  
  .creator-details {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .creator-item {
    justify-content: flex-start !important;
  }
}

/* 卡片悬停效果 */
.creator-info-card:hover,
.feedback-form-card:hover,
.faq-card:hover {
  transform: translateY(-2px);
  transition: transform 0.3s ease;
}

/* 表单样式优化 */
:deep(.el-form-item__label) {
  font-weight: 600;
  color: #606266;
}

:deep(.el-input__inner),
:deep(.el-textarea__inner) {
  border-radius: 6px;
}

:deep(.el-button) {
  border-radius: 6px;
  font-weight: 500;
}

/* FAQ 样式 */
:deep(.el-collapse-item__header) {
  font-weight: 600;
  color: #303133;
}

:deep(.el-collapse-item__content) {
  color: #606266;
  line-height: 1.6;
}
</style>
