<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <el-button type="text" @click="goBack" class="back-btn">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <div class="module-title">
          <h2>{{ module?.moduleName || '模块详情' }}</h2>
          <p>{{ getProjectName(module?.projectId) }}</p>
        </div>
      </div>
      <div class="header-actions">
        <el-button v-if="canManageModule" @click="showEditDialog">
          <el-icon><Edit /></el-icon>
          编辑模块
        </el-button>
        <el-button v-if="canEditContent" type="primary" @click="showEditDialog">
          <el-icon><Edit /></el-icon>
          在线编辑
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 模块信息卡片 -->
      <div class="info-card">
        <div class="card-header">
          <h3>模块信息</h3>
        </div>
        <div class="card-body">
          <div class="info-grid">
            <div class="info-item">
              <label>模块名称</label>
              <span>{{ module?.moduleName }}</span>
            </div>
            <div class="info-item">
              <label>所属项目</label>
              <span>{{ getProjectName(module?.projectId) }}</span>
            </div>
            <div class="info-item">
              <label>负责人</label>
              <div class="responsible-info">
                <el-avatar :size="32" :src="getResponsibleStudentAvatar(module?.responsibleStudentId)">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span>{{ getResponsibleStudentName(module?.responsibleStudentId) || '未分配' }}</span>
              </div>
            </div>
            <div class="info-item">
              <label>创建时间</label>
              <span>{{ formatDate(module?.createdAt) }}</span>
            </div>
            <div class="info-item">
              <label>模块状态</label>
              <el-tag :type="getModuleStatusType(module)" size="large">
                {{ getModuleStatus(module) }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
      
      
      <!-- 文档列表 -->
      <div class="documents-card">
        <div class="card-header">
          <h3>文档列表</h3>
          <el-button v-if="canEditContent" type="primary" size="small" @click="showCreateDocumentDialog">
            <el-icon><Plus /></el-icon>
            新建文档
          </el-button>
        </div>
        <div class="card-body">
          <div class="documents-list">
            <div
              v-for="document in documents"
              :key="document.id"
              class="document-item"
            >
              <div class="document-info">
                <el-icon class="document-icon" color="#409EFF">
                  <Document />
                </el-icon>
                <div class="document-details">
                  <div class="document-name">
                    {{ document.originalName || '未命名文件' }}
                  </div>
                  <div class="document-meta">
                    <span>{{ formatDate(document.createdAt) }}</span>
                    <span>大小：{{ formatFileSize(document.fileSize) }}</span>
                    <span>类型：{{ document.fileType }}</span>
                    <span>上传者：{{ getAuthorName(document.uploaderId) }}</span>
                  </div>
                </div>
              </div>
              
              <div class="document-actions">
                <el-button v-if="canViewDocument(document)" size="small" @click="viewDocument(document)">
                  <el-icon><View /></el-icon>
                  预览
                </el-button>
                <el-button v-if="canEditDocument(document)" size="small" @click="editDocument(document)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button size="small" @click="downloadDocument(document)">
                  <el-icon><Download /></el-icon>
                  下载
                </el-button>
                <el-button v-if="canDeleteDocument(document)" size="small" type="danger" @click="deleteDocument(document)">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
            </div>
          </div>
          
          <div v-if="documents.length === 0" class="empty-state">
            <el-icon size="48" color="#c0c4cc"><Document /></el-icon>
            <p>暂无文档</p>
          </div>
        </div>
      </div>
      
      <!-- 评论区域 -->
      <div class="comments-card">
        <div class="card-header">
          <h3>评论</h3>
        </div>
        <div class="card-body">
          <!-- 发表评论 -->
          <div class="comment-form" v-if="userStore.userType === 'teacher'">
            <el-input
              v-model="newComment"
              type="textarea"
              :rows="3"
              placeholder="请输入评论内容..."
              maxlength="500"
              show-word-limit
            />
            <div class="comment-actions">
              <el-button type="primary" @click="submitComment" :loading="commentLoading">
                发表评论
              </el-button>
            </div>
          </div>
          
          <!-- 评论列表 -->
          <div class="comments-list">
            <div
              v-for="comment in comments"
              :key="comment.id"
              class="comment-item"
            >
              <div class="comment-header">
                <div class="comment-author">
                  <el-avatar :size="32" :src="comment.teacher?.avatar">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  <div class="author-info">
                    <div class="author-name">{{ comment.teacher?.name }}</div>
                    <div class="comment-time">{{ formatDate(comment.createdAt) }}</div>
                  </div>
                </div>
                <el-button
                  v-if="userStore.userType === 'teacher' && comment.teacherId === userStore.userId"
                  size="small"
                  type="danger"
                  @click="deleteComment(comment)"
                >
                  删除
                </el-button>
              </div>
              <div class="comment-content">
                {{ comment.content }}
              </div>
            </div>
          </div>
          
          <!-- 空状态 -->
          <el-empty v-if="comments.length === 0" description="暂无评论" />
        </div>
      </div>
    </div>
    
    <!-- 编辑模块对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑模块"
      width="500px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="80px"
      >
        <el-form-item label="模块名称" prop="moduleName">
          <el-input v-model="editForm.moduleName" />
        </el-form-item>
        <el-form-item label="负责人" prop="responsibleStudentId">
          <el-select
            v-model="editForm.responsibleStudentId"
            placeholder="选择负责人"
            style="width: 100%"
            clearable
            :disabled="userRole !== '总经理CEO'"
          >
            <el-option
              v-for="student in teamStudents"
              :key="student.id"
              :label="student.realName"
              :value="student.id"
            />
          </el-select>
          <div v-if="userRole !== '总经理CEO'" class="form-tip">
            只有CEO可以分配模块负责人
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="handleEditSubmit">
          更新
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 在线编辑对话框 -->
    <el-dialog
      v-model="contentEditDialogVisible"
      title="在线编辑"
      width="95%"
      :close-on-click-modal="false"
      class="wps-editor-dialog"
    >
      <div class="editor-container">
        <div class="editor-header">
          <el-form :model="contentForm" label-width="80px" inline>
            <el-form-item label="文档标题">
              <el-input v-model="contentForm.title" placeholder="请输入文档标题" style="width: 200px" />
            </el-form-item>
            <el-form-item label="角色">
              <el-input :value="userRole" readonly style="width: 150px" />
            </el-form-item>
          </el-form>
        </div>
        
        <div class="editor-body">
          <WPSEditor
            v-model="contentForm.content"
            :title="contentForm.title"
            :height="'600px'"
            :readonly="!canEditContent"
            @save="handleContentSave"
            @change="handleContentChange"
          />
        </div>
      </div>
      
      <template #footer>
        <el-button @click="contentEditDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="contentSaveLoading" @click="saveContent">
          保存并发布
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 内容预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      title="内容预览"
      width="80%"
    >
      <div class="preview-container" v-html="renderedPreviewContent"></div>
    </el-dialog>
    
    <!-- 文件上传对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传文件"
      width="500px"
    >
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :on-change="handleFileChange"
        :file-list="fileList"
        drag
        multiple
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持Word文档、图片等格式，单个文件不超过100MB
          </div>
        </template>
      </el-upload>
      
      <el-form label-width="80px" style="margin-top: 20px;">
        <el-form-item label="文件描述">
          <el-input
            v-model="fileDescription"
            type="textarea"
            :rows="2"
            placeholder="请输入文件描述（可选）"
          />
        </el-form-item>
      </el-form>
      
      <!-- 上传进度 -->
      <div v-if="uploadLoading" class="upload-progress">
        <el-progress 
          :percentage="uploadProgress" 
          :status="uploadProgress === 100 ? 'success' : ''"
        />
        <p v-if="currentUploadingFile" class="uploading-file">
          正在上传: {{ currentUploadingFile }}
        </p>
      </div>
      
      <template #footer>
        <el-button @click="uploadDialogVisible = false" :disabled="uploadLoading">取消</el-button>
        <el-button type="primary" :loading="uploadLoading" @click="handleUpload">
          {{ uploadLoading ? '上传中...' : '上传' }}
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 创建文档对话框 -->
    <el-dialog
      v-model="createDocumentDialogVisible"
      :title="`创建新文档 - ${userRole || '学生'}`"
      width="800px"
    >
      <el-form
        ref="createDocumentFormRef"
        :model="createDocumentForm"
        :rules="createDocumentRules"
        label-width="80px"
      >
        <el-form-item label="文档标题" prop="title">
          <el-input
            v-model="createDocumentForm.title"
            placeholder="请输入文档标题"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="文档内容" prop="content">
          <el-input
            v-model="createDocumentForm.content"
            type="textarea"
            :rows="12"
            placeholder="请输入文档内容..."
            maxlength="10000"
            show-word-limit
          />
          <!-- 调试信息 -->
          <!-- <div style="margin-top: 10px; padding: 10px; background: #f5f5f5; border-radius: 4px; font-size: 12px;">
            <p><strong>调试信息：</strong></p>
            <p>内容长度: {{ createDocumentForm.content.length }}</p>
            <p>内容预览: {{ createDocumentForm.content.substring(0, 100) }}...</p>
            <p>用户角色: {{ userRole }}</p>
          </div> -->
        </el-form-item>
        
        <el-form-item label="文档角色" prop="role">
          <el-input 
            v-model="createDocumentForm.role" 
            :value="getRoleDisplayName(userRole)"
            disabled
            placeholder="自动设置为当前团队职位"
          />
          <div class="role-tip">
            <el-text type="info" size="small">
              文档角色已锁定为当前团队职位：{{ getRoleDisplayName(userRole) }}
            </el-text>
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="createDocumentDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="createDocumentLoading" @click="handleCreateDocument">
          创建文档
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 文件预览对话框 -->
    <el-dialog
      v-model="previewDialogVisible"
      :title="previewFileData?.originalName || '文件预览'"
      width="80%"
      :close-on-click-modal="false"
    >
      <div v-loading="previewLoading" class="preview-container">
        <div v-if="previewFileData" class="preview-content">
          <!-- 通用调试信息 -->
          <!-- <div style="background: #e6f7ff; padding: 10px; margin: 10px 0; border: 1px solid #91d5ff; border-radius: 4px;">
            <p><strong>文件预览调试信息：</strong></p>
            <p>文件ID: {{ previewFileData.id }}</p>
            <p>文件名称: {{ previewFileData.originalName }}</p>
            <p>文件类型: {{ previewFileData.fileType }}</p>
            <p>文件大小: {{ previewFileData.fileSize }}</p>
            <p>是否模块内容: {{ previewFileData.isModuleContent }}</p>
            <p>预览URL: {{ getPreviewUrl(previewFileData) }}</p>
            <p>Blob URL: {{ previewBlobUrl }}</p>
            <p>渲染内容长度: {{ renderedPreviewContent.length }}</p>
            <p>是否包含word: {{ previewFileData.fileType?.includes('word') }}</p>
            <p>是否包含document: {{ previewFileData.fileType?.includes('document') }}</p>
            <p>是否包含application: {{ previewFileData.fileType?.includes('application') }}</p>
          </div> -->
          <!-- 图片预览 -->
          <div v-if="previewFileData.fileType?.includes('image')" class="image-preview">
            <!-- <div style="background: yellow; padding: 10px; margin: 10px 0; border: 2px solid red;">
              <p><strong>调试信息：</strong></p>
              <p>文件类型: {{ previewFileData.fileType }}</p>
              <p>是否包含image: {{ previewFileData.fileType?.includes('image') }}</p>
              <p>文件ID: {{ previewFileData.id }}</p>
              <p>原始名称: {{ previewFileData.originalName }}</p>
            </div> -->
            
            <div v-if="previewLoading" class="loading-placeholder">
              <el-icon class="is-loading"><Loading /></el-icon>
              <p>正在加载图片...</p>
            </div>
            <img 
              v-else
              :src="getPreviewUrl(previewFileData)" 
              :alt="previewFileData.originalName"
              class="preview-image"
              @error="handlePreviewError"
              @load="console.log('图片加载成功')"
            />
            <div class="debug-info" style="margin-top: 10px; padding: 10px; background: #f5f5f5; border-radius: 4px; font-size: 12px;">
              <p>图片URL: {{ getPreviewUrl(previewFileData) }}</p>
              <p>文件类型: {{ previewFileData.fileType }}</p>
              <p>文件ID: {{ previewFileData.id }}</p>
            </div>
          </div>
          
          <!-- PDF预览 -->
          <div v-else-if="previewFileData.fileType?.includes('pdf')" class="pdf-preview">
            <iframe 
              :src="getPreviewUrl(previewFileData)" 
              class="preview-pdf"
              frameborder="0"
            ></iframe>
          </div>
          
          <!-- Word文档预览 -->
          <div v-else-if="previewFileData.fileType?.includes('word') || previewFileData.fileType?.includes('document') || previewFileData.fileType?.includes('application/vnd.openxmlformats-officedocument.wordprocessingml.document')" class="word-preview">
            <div class="word-content" v-html="renderedPreviewContent"></div>
          </div>
          
          <!-- 文本文件预览 -->
          <div v-else-if="previewFileData.fileType?.includes('text')" class="text-preview">
            <pre class="preview-text">{{ previewTextContent }}</pre>
          </div>
          
          <!-- 不支持预览的文件类型 -->
          <div v-else class="unsupported-preview">
            <el-icon size="64" color="#ccc"><Document /></el-icon>
            <p>该文件类型不支持在线预览</p>
            <p>请下载后查看</p>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="preview-footer">
          <div class="file-info">
            <span>文件大小: {{ formatFileSize(previewFileData?.fileSize) }}</span>
            <span>上传时间: {{ formatDate(previewFileData?.createdAt) }}</span>
          </div>
          <div class="preview-actions">
            <el-button @click="previewDialogVisible = false">关闭</el-button>
            <el-button type="primary" @click="downloadFile(previewFileData)">
              <el-icon><Download /></el-icon>
              下载文件
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Edit,
  Upload,
  User,
  Download,
  Document,
  Delete,
  UploadFilled,
  View,
  Picture
} from '@element-plus/icons-vue'
import { getModuleById, updateModule } from '@/api/module'
import { getFilesByModuleId, uploadFile, downloadFile as downloadFileApi, downloadAsPdf as downloadAsPdfApi, deleteFile as deleteFileApi, createDocument as createDocumentApi, previewWordAsPdf, getFileContent as getFileContentApi } from '@/api/file'
import { getCommentsByModuleId, createComment, deleteComment as deleteCommentApi } from '@/api/comment'
import { getTeamStudents, getUserRoleInTeam } from '@/api/team'
import { getProjectById } from '@/api/project'
import request from '@/api/request'
import dayjs from 'dayjs'
import WPSEditor from '@/components/WPSEditor.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const module = ref(null)
const files = ref([])
const comments = ref([])
const teamStudents = ref([])
const loading = ref(false)
const editDialogVisible = ref(false)
const editLoading = ref(false)
const uploadDialogVisible = ref(false)
const uploadLoading = ref(false)
const commentLoading = ref(false)
const newComment = ref('')
const fileList = ref([])
const fileDescription = ref('')
const uploadProgress = ref(0)
const currentUploadingFile = ref('')
const userRole = ref('')
const canManageModule = ref(false)
const canUploadFile = ref(false)
const canEditContent = ref(false)

// 内容管理相关
const moduleContent = ref(null)
const documents = ref([])
const contentEditDialogVisible = ref(false)
const contentSaveLoading = ref(false)
const contentForm = reactive({
  title: '',
  content: '',
  role: '',
  originalDocumentId: null // 用于标识是否在编辑现有文档
})
const renderedContent = ref('')
const renderedPreviewContent = ref('')

// 预览相关
const previewDialogVisible = ref(false)
const previewFileData = ref(null)
const previewLoading = ref(false)
const previewBlobUrl = ref('')

// 创建文档相关
const createDocumentDialogVisible = ref(false)
const createDocumentLoading = ref(false)
const createDocumentFormRef = ref()
const createDocumentForm = reactive({
  title: '',
  content: '',
  role: 'student'
})
const createDocumentRules = {
  title: [
    { required: true, message: '请输入文档标题', trigger: 'blur' },
    { min: 1, max: 100, message: '标题长度在1到100个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入文档内容', trigger: 'blur' },
    { min: 1, max: 10000, message: '内容长度在1到10000个字符', trigger: 'blur' }
  ]
  // role 字段不再需要验证，因为它是自动设置的
}

// 表单引用
const editFormRef = ref()
const uploadRef = ref()

// 编辑表单数据
const editForm = reactive({
  moduleName: '',
  projectId: '',
  responsibleStudentId: ''
})

// 表单验证规则
const editRules = {
  moduleName: [
    { required: true, message: '请输入模块名称', trigger: 'blur' }
  ]
}

// 格式化日期
const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

// 格式化文件大小
const formatFileSize = (size) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  return (size / (1024 * 1024)).toFixed(1) + ' MB'
}

// 获取项目名称
const getProjectName = (projectId) => {
  // 使用后端返回的项目名称
  return module.value?.projectName || '项目名称'
}

// 获取负责人姓名
const getResponsibleStudentName = (studentId) => {
  // 优先使用后端返回的负责人姓名
  if (module.value?.responsibleStudentName) {
    return module.value.responsibleStudentName
  }
  // 备用方案：从团队成员中查找
  if (!studentId) return null
  const student = teamStudents.value.find(s => s.id === studentId)
  return student ? student.realName : '未知'
}

// 获取负责人头像
const getResponsibleStudentAvatar = (studentId) => {
  // 优先使用后端返回的负责人头像
  if (module.value?.responsibleStudentAvatar) {
    return module.value.responsibleStudentAvatar
  }
  // 备用方案：从团队成员中查找
  if (!studentId) return null
  const student = teamStudents.value.find(s => s.id === studentId)
  return student ? student.avatar : null
}

// 获取模块状态
const getModuleStatus = (module) => {
  // 这里可以根据实际业务逻辑判断模块状态
  const statuses = ['待开始', '进行中', '已完成']
  return statuses[Math.floor(Math.random() * statuses.length)]
}

// 获取模块状态类型
const getModuleStatusType = (module) => {
  const status = getModuleStatus(module)
  switch (status) {
    case '已完成': return 'success'
    case '进行中': return 'warning'
    case '待开始': return 'info'
    default: return 'info'
  }
}

// 获取文件图标
const getFileIcon = (fileType) => {
  if (fileType?.includes('word')) return 'Document'
  if (fileType?.includes('image')) return 'Picture'
  if (fileType?.includes('pdf')) return 'Document'
  return 'Document'
}

// 获取文件图标颜色
const getFileIconColor = (fileType) => {
  if (fileType?.includes('word')) return '#2b579a'
  if (fileType?.includes('image')) return '#4caf50'
  if (fileType?.includes('pdf')) return '#f44336'
  return '#666'
}

// 判断是否为Word文件
const isWordFile = (fileType) => {
  return fileType?.includes('word') || fileType?.includes('document')
}

// 判断是否可以预览文件
const canPreviewFile = (fileType) => {
  if (!fileType) return false
  
  // 支持预览的文件类型
  const previewableTypes = [
    'image/jpeg',
    'image/png', 
    'image/gif',
    'image/webp',
    'application/pdf',
    'text/plain',
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
  ]
  
  return previewableTypes.some(type => fileType.includes(type.split('/')[1]))
}

// 预览文件
// const previewFile = async (file) => {
//   try {
//     previewLoading.value = true
//     previewFileData.value = file
    
//     // 清理之前的blob URL
//     if (previewBlobUrl.value) {
//       URL.revokeObjectURL(previewBlobUrl.value)
//       previewBlobUrl.value = ''
//     }
    
//     // 如果是文本文件，先加载内容
//     if (file.fileType?.includes('text')) {
//       await loadTextContent(file)
//     }
//     // 如果是Word文档，获取PDF预览
//     else if (file.fileType?.includes('word') || file.fileType?.includes('document')) {
//       await loadWordPreview(file)
//     }
    
//     previewDialogVisible.value = true
//   } catch (error) {
//     ElMessage.error('预览文件失败')
//   } finally {
//     previewLoading.value = false
//   }
// }

// 获取预览URL
const getPreviewUrl = (file) => {
  console.log('生成预览URL，文件信息:', file)
  
  // 对于图片和PDF，直接使用下载链接
  if (file.fileType?.includes('image') || file.fileType?.includes('pdf')) {
    const url = `/api/files/${file.id}/download`
    console.log('图片/PDF预览URL:', url)
    return url
  }
  
  // 对于Word文档，使用blob URL（但现在我们直接显示HTML内容，不需要URL）
  if (file.fileType?.includes('word') || file.fileType?.includes('document') || file.fileType?.includes('application/vnd.openxmlformats-officedocument.wordprocessingml.document')) {
    console.log('Word文档预览URL:', previewBlobUrl.value)
    return previewBlobUrl.value
  }
  
  console.log('不支持预览的文件类型')
  return null
}

// 预览文本内容
const previewTextContent = ref('')

// 加载文本文件内容
const loadTextContent = async (file) => {
  try {
    const response = await fetch(`/api/files/${file.id}/download`)
    if (response.ok) {
      previewTextContent.value = await response.text()
    } else {
      previewTextContent.value = '无法加载文件内容'
    }
  } catch (error) {
    previewTextContent.value = '加载文件内容失败'
  }
}

// 处理预览错误
const handlePreviewError = (event) => {
  console.error('图片预览失败:', event)
  console.error('图片URL:', event.target?.src)
  console.error('文件信息:', previewFileData.value)
  ElMessage.error('文件预览失败，请尝试下载后查看')
}

// 加载模块内容为Word预览
const loadModuleContentAsWord = async (document) => {
  try {
    console.log('开始将模块内容转换为Word预览')
    console.log('原始内容长度:', document.content.length)
    
    // 创建Word兼容的HTML格式文档
    const wordContent = createWordHtmlDocument(document.title || '模块内容', document.content)
    console.log('转换后内容长度:', wordContent.length)
    
    // 创建blob并生成URL
    const blob = new Blob([wordContent], { 
      type: 'application/msword' 
    })
    previewBlobUrl.value = URL.createObjectURL(blob)
    
    // 修改文档类型为Word，以便使用Word预览模板
    previewFileData.value = {
      ...document,
      fileType: 'application/msword'
    }
    
    // 清理HTML内容用于预览显示，保留样式
    const cleanContent = document.content
      .replace(/<div class="resize-handles"[^>]*>.*?<\/div>/gs, '') // 移除调整手柄
      .replace(/<div[^>]*class="[^"]*resize-handle[^"]*"[^>]*>.*?<\/div>/gs, '') // 移除调整手柄元素
      .replace(/class="[^"]*"/g, '') // 移除class属性
      .replace(/title="[^"]*"/g, '') // 移除title属性
      .replace(/data-[^=]*="[^"]*"/g, '') // 移除data属性
      .replace(/\s+/g, ' ') // 压缩空白
      .trim()
    
    // 设置清理后的HTML内容用于预览显示
    renderedPreviewContent.value = cleanContent
    
    console.log('模块内容Word预览URL创建成功:', previewBlobUrl.value)
    console.log('渲染内容设置完成，长度:', renderedPreviewContent.value.length)
  } catch (error) {
    console.error('模块内容Word预览失败:', error)
    throw error
  }
}


// 加载Word文档为HTML预览
const loadWordAsHtml = async (file) => {
  try {
    console.log('开始加载Word文档HTML预览，文件ID:', file.id)
    
    // 使用getFileContentApi获取保存的HTML内容
    const response = await getFileContentApi(file.id)
    console.log('获取文件内容响应:', response)
    
    if (response.data) {
      const htmlContent = response.data
      console.log('获取的HTML内容长度:', htmlContent.length)
      console.log('是否包含图片:', htmlContent.includes('<img'))
      
      // 设置预览内容
      renderedPreviewContent.value = htmlContent
      
      console.log('Word HTML预览内容设置成功')
    } else {
      throw new Error('文件内容为空')
    }
  } catch (error) {
    console.error('Word HTML预览加载失败:', error)
    ElMessage.error(`Word文档预览失败: ${error.message}`)
  }
}

// 加载Word文档预览（PDF转换，已废弃）
const loadWordPreview = async (file) => {
  try {
    console.log('开始加载Word预览，文件ID:', file.id)
    
    // 使用request工具调用API
    const response = await previewWordAsPdf(file.id)
    console.log('API响应:', response)
    
    if (response.data) {
      // 创建blob URL
      const blob = new Blob([response.data], { type: 'application/pdf' })
      previewBlobUrl.value = URL.createObjectURL(blob)
      console.log('Word预览URL创建成功:', previewBlobUrl.value)
    } else {
      throw new Error('PDF文件为空')
    }
  } catch (error) {
    console.error('Word预览加载失败:', error)
    ElMessage.error(`Word文档预览失败: ${error.message}`)
  }
}

// 获取上传者姓名
const getUploaderName = (uploaderId, uploaderType) => {
  if (uploaderType === 'student') {
    // console.log('团队学生', teamStudents.value)
    const student = teamStudents.value.find(s => s.id === uploaderId)
    return student ? student.username : '未知学生'
  } else {
    return '未知'
  }
}

// 检查用户权限
const checkUserPermissions = () => {
  if (!module.value || !userStore.userId) {
    canManageModule.value = false
    canUploadFile.value = false
    canEditContent.value = false
    return
  }
  
  // 老师端可以编辑内容，但不能管理模块
  if (userStore.userType === 'teacher') {
    canManageModule.value = false
    canUploadFile.value = true
    canEditContent.value = true
    return
  }
  
  // 只有模块负责人可以管理自己的模块
  if (module.value.responsibleStudentId === userStore.userId) {
    canManageModule.value = true
    canUploadFile.value = true
    canEditContent.value = true
  }
  // CEO可以查看和上传文件，但不能编辑/删除别人的模块
  else if (userRole.value === '总经理CEO') {
    canManageModule.value = false
    canUploadFile.value = true
    canEditContent.value = true
  }
  // 其他人只能查看，不能编辑
  else {
    canManageModule.value = false
    canUploadFile.value = false
    canEditContent.value = false
  }
  
  console.log('权限检查:', {
    userType: userStore.userType,
    userRole: userRole.value,
    responsibleStudentId: module.value.responsibleStudentId,
    currentUserId: userStore.userId,
    canManageModule: canManageModule.value,
    canUploadFile: canUploadFile.value,
    canEditContent: canEditContent.value
  })
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 加载模块详情
const loadModuleDetail = async () => {
  try {
    loading.value = true
    
    // 检查路由参数
    const moduleId = route.params.id
    if (!moduleId) {
      ElMessage.error('模块ID不存在')
      router.push('/modules')
      return
    }
    
    console.log('加载模块详情，ID:', moduleId)
    const response = await getModuleById(moduleId)
    module.value = response.data
    
    // 设置编辑表单数据
    editForm.moduleName = module.value.moduleName
    editForm.projectId = module.value.projectId
    editForm.responsibleStudentId = module.value.responsibleStudentId
    
    // 加载用户角色（需要先获取项目信息）
    if (module.value.projectId) {
      try {
        const projectResponse = await getProjectById(module.value.projectId)
        if (projectResponse.data && projectResponse.data.teamId) {
          await loadUserRole(projectResponse.data.teamId)
        }
      } catch (error) {
        console.error('获取项目信息失败:', error)
      }
    }
    
    // 检查用户权限
    checkUserPermissions()
    
    // 加载模块内容
    await loadModuleContent()
  } catch (error) {
    console.error('加载模块详情失败:', error)
    ElMessage.error('加载模块详情失败')
  } finally {
    loading.value = false
  }
}

// 加载模块内容
const loadModuleContent = async () => {
  try {
    const response = await request.get(`/modules/${route.params.id}/content`)
    console.log('加载模块内容响应:', response.data)
    if (response.data) {
      moduleContent.value = response.data
      renderedContent.value = renderMarkdown(response.data.content || '')
      console.log('模块内容已设置:', moduleContent.value)
    }
  } catch (error) {
    console.log('模块暂无内容:', error)
  }
}

// 加载文档列表（只加载文件列表）
const loadDocuments = async () => {
  try {
    // 加载文件列表
    const filesResponse = await getFilesByModuleId(route.params.id)
    const files = filesResponse.data || []
    
    // 直接使用文件列表，不再区分模块内容
    documents.value = files
  } catch (error) {
    console.log('加载文档列表失败:', error)
  }
}

// 加载文件列表
const loadFiles = async () => {
  try {
    const response = await getFilesByModuleId(route.params.id)
    files.value = response.data || []
  } catch (error) {
    ElMessage.error('加载文件列表失败')
  }
}

// 加载评论列表
const loadComments = async () => {
  try {
    const response = await getCommentsByModuleId(route.params.id)
    comments.value = response.data || []
  } catch (error) {
    ElMessage.error('加载评论列表失败')
  }
}

// 加载团队成员
const loadTeamStudents = async () => {
  try {
    if (module.value?.projectId) {
      // 先获取项目信息，然后获取项目的团队ID
      const projectResponse = await getProjectById(module.value.projectId)
      const project = projectResponse.data
      
      if (project?.teamId) {
        // 获取团队成员
        const response = await getTeamStudents(project.teamId)
        teamStudents.value = response.data || []
        console.log('加载团队成员成功:', teamStudents.value)
        
        // 获取用户角色
        await loadUserRole(project.teamId)
      }
    }
  } catch (error) {
    console.error('加载团队成员失败:', error)
    ElMessage.error('加载团队成员失败')
  }
}

// 获取用户角色
const loadUserRole = async (teamId) => {
  try {
    const response = await getUserRoleInTeam(teamId)
    userRole.value = response.data || ''
    console.log('用户角色:', userRole.value)
    
    // 检查权限
    checkUserPermissions()
  } catch (error) {
    console.error('获取用户角色失败:', error)
    userRole.value = ''
    checkUserPermissions()
  }
}

// 显示编辑对话框
const showEditDialog = () => {
  // 确保编辑表单数据是最新的
  if (module.value) {
    editForm.moduleName = module.value.moduleName
    editForm.projectId = module.value.projectId
    editForm.responsibleStudentId = module.value.responsibleStudentId
    
    console.log('编辑表单数据已更新:', editForm)
  }
  
  editDialogVisible.value = true
}

// 显示内容编辑对话框
const showContentEditDialog = async () => {
  console.log('=== 开始显示编辑对话框 ===')
  console.log('当前userRole.value:', userRole.value)
  console.log('当前module.value:', module.value)
  
  // 确保用户角色已加载
  if (!userRole.value && module.value?.projectId) {
    console.log('用户角色未加载，重新加载...')
    // 先获取项目信息，然后获取团队ID
    const projectResponse = await getProjectById(module.value.projectId)
    const project = projectResponse.data
    if (project?.teamId) {
      await loadUserRole(project.teamId)
    }
  }
  
  console.log('加载后userRole.value:', userRole.value)
  console.log('moduleContent.value:', moduleContent.value)
  console.log('moduleContent.value?.content:', moduleContent.value?.content)
  console.log('moduleContent.value?.role:', moduleContent.value?.role)
  
  // 如果有现有内容，加载到编辑器中
  if (moduleContent.value && moduleContent.value.content) {
    console.log('有现有内容，加载到编辑器')
    contentForm.title = moduleContent.value.title || ''
    contentForm.content = moduleContent.value.content || ''
  } else {
    console.log('没有现有内容，清空表单')
    // 清空表单
    contentForm.title = ''
    contentForm.content = ''
  }
  
  console.log('当前用户角色:', userRole.value)
  console.log('=== 结束显示编辑对话框 ===')
  
  contentEditDialogVisible.value = true
}

// 生成模板
const generateTemplate = async () => {
  try {
    console.log('生成模板 - 用户角色:', userRole.value)
    
    if (!userRole.value) {
      ElMessage.warning('无法获取用户角色')
      return
    }
    
    const response = await request.post(`/modules/${route.params.id}/generate-template`, null, {
      params: { role: userRole.value }
    })
    console.log('生成模板响应', response)
    
    if (response.data) {
      contentForm.content = response.data.moduleContent || ''
      ElMessage.success('模板生成成功')
    }
  } catch (error) {
    console.error('生成模板失败:', error)
    ElMessage.error('模板生成失败: ' + error.message)
  }
}

// 处理WPS编辑器内容变化
const handleContentChange = (content) => {
  console.log('handleContentChange 被调用，内容长度:', content.length)
  console.log('是否包含图片:', content.includes('<img'))
  if (content.includes('<img')) {
    console.log('图片标签预览:', content.substring(0, 200))
  }
  contentForm.content = content
}

// 处理WPS编辑器保存事件
const handleContentSave = (content) => {
  contentForm.content = content
  // ElMessage.success('内容已自动保存')
}

// 保存内容
const saveContent = async () => {
  try {
    if (!contentForm.title.trim()) {
      ElMessage.warning('请输入文档标题')
      return
    }
    
    if (!contentForm.content.trim()) {
      ElMessage.warning('请输入内容')
      return
    }
    
    contentSaveLoading.value = true
    
    // 检查是否是编辑现有文档
    const isEditingExistingDoc = contentForm.originalDocumentId
    
    if (isEditingExistingDoc) {
      // 编辑现有文档，更新文档内容
      console.log('保存文档 - 标题:', contentForm.title)
      console.log('保存文档 - 内容长度:', contentForm.content.length)
      console.log('保存文档 - 是否包含图片:', contentForm.content.includes('<img'))
      
      const data = {
        title: contentForm.title,
        content: contentForm.content, // 保持HTML格式，包含Word样式
        role: userRole.value,
        fileType: 'application/msword'
      }
      
      console.log('发送保存请求，数据大小:', JSON.stringify(data).length)
      console.log('图片Base64数据预览:', contentForm.content.substring(0, 200))
      
      // 测试：检查图片标签是否存在
      const imgMatches = contentForm.content.match(/<img[^>]*>/g)
      if (imgMatches) {
        console.log('发现图片标签数量:', imgMatches.length)
        console.log('第一个图片标签:', imgMatches[0].substring(0, 100) + '...')
      } else {
        console.log('警告：内容中没有找到图片标签！')
      }
      
      // 调用更新文档的API
      try {
        const response = await request.put(`/files/${contentForm.originalDocumentId}`, data)
        console.log('保存响应:', response)
        ElMessage.success('文档更新成功')
      } catch (error) {
        console.error('保存失败:', error)
        ElMessage.error('文档保存失败: ' + (error.response?.data?.message || error.message))
      }
    } else {
      // 创建新文档
      const data = {
        moduleId: route.params.id,
        title: contentForm.title,
        content: contentForm.content, // 保持HTML格式，包含Word样式
        role: userRole.value,
        authorId: userStore.userId,
        authorType: userStore.userType
      }
      
      await createDocumentApi(data)
      ElMessage.success('文档创建成功')
    }
    
    contentEditDialogVisible.value = false
    
    // 重新加载文档列表
    await loadDocuments()
  } catch (error) {
    ElMessage.error('内容保存失败: ' + error.message)
  } finally {
    contentSaveLoading.value = false
  }
}



// 查看文档
const viewDocument = async (document) => {
  try {
    console.log('预览文档:', document)
    
    // 检查是否可以预览
    if (!canPreviewFile(document.fileType)) {
      ElMessage.warning('该文件类型不支持在线预览，请下载后查看')
      return
    }
    
    previewLoading.value = true
    previewFileData.value = document
    
    // 清理之前的blob URL
    if (previewBlobUrl.value) {
      URL.revokeObjectURL(previewBlobUrl.value)
      previewBlobUrl.value = ''
    }
    
    // 如果是文本文件，先加载内容
    if (document.fileType?.includes('text')) {
      await loadTextContent(document)
    }
    // 如果是Word文档，直接使用HTML预览（不转换为PDF）
    else if (document.fileType?.includes('word') || document.fileType?.includes('document') || document.fileType?.includes('application/msword')) {
      await loadWordAsHtml(document)
    }
    // 如果是图片，直接显示
    else if (document.fileType?.includes('image')) {
      console.log('图片文件，直接显示预览')
    }
    
    previewLoading.value = false
    previewDialogVisible.value = true
  } catch (error) {
    console.error('预览文档失败:', error)
    ElMessage.error('预览文档失败')
  } finally {
    previewLoading.value = false
  }
}

// 编辑文档
const editDocument = (document) => {
  // 对于Word文档，使用WPSEditor编辑
  if (document.fileType?.includes('word') || document.fileType?.includes('document') || document.fileType?.includes('application/msword')) {
    // 加载文档内容到编辑器
    loadDocumentForEdit(document)
    return
  }
  
  // 对于其他文件类型，下载文件让用户本地编辑
  ElMessage.info('文件编辑功能：请下载文件进行本地编辑，然后重新上传')
  downloadDocument(document)
}

// 加载文档内容用于编辑
const loadDocumentForEdit = async (document) => {
  try {
    console.log('加载文档用于编辑:', document)
    
    // 如果是Word文档，尝试获取内容
    if (document.fileType?.includes('word') || document.fileType?.includes('document') || document.fileType?.includes('application/msword')) {
      // 先设置基本信息
      contentForm.title = document.originalName?.replace(/\.doc$/, '') || '文档'
      contentForm.role = userRole.value
      contentForm.originalDocumentId = document.id
      
      // 从后端获取文档内容
      try {
        const response = await getFileContentApi(document.id)
        if (response.data) {
          contentForm.content = response.data
          console.log('从后端获取到文档内容，长度:', response.data.length)
          console.log('是否包含图片:', response.data.includes('<img'))
        } else {
          contentForm.content = ''
          console.log('后端返回的文档内容为空')
        }
      } catch (contentError) {
        console.error('获取文档内容失败:', contentError)
        contentForm.content = ''
      }
      
      console.log('编辑表单设置:', {
        title: contentForm.title,
        content: contentForm.content,
        role: contentForm.role,
        originalDocumentId: contentForm.originalDocumentId
      })
      
      // 显示编辑对话框
      contentEditDialogVisible.value = true
    }
  } catch (error) {
    console.error('加载文档内容失败:', error)
    ElMessage.error('加载文档内容失败')
  }
}

// 显示创建文档对话框
const showCreateDocumentDialog = async () => {
  console.log('=== showCreateDocumentDialog 被调用 ===')
  console.log('当前用户角色:', userRole.value)
  
  // 重置表单
  createDocumentForm.title = ''
  createDocumentForm.content = ''
  // 锁定文档角色为当前用户的团队职位
  createDocumentForm.role = userRole.value || '普通成员'
  
  // 根据用户角色从后端获取模板内容
  console.log('当前用户角色:', userRole.value)
  console.log('用户角色类型:', typeof userRole.value)
  console.log('用户角色是否为空:', !userRole.value)
  
  if (userRole.value) {
    try { 
      const response = await request.get(`/module-templates/default/${userRole.value}`)
      
      if (response.data && response.data.templateContent) {
        createDocumentForm.content = response.data.templateContent
        createDocumentForm.title = response.data.templateName || '项目计划书'
      } else {
        createDocumentForm.content = '请输入项目内容...'
        createDocumentForm.title = '项目计划书'
      }
    } catch (error) {
      console.error('获取模板失败:', error)
      console.error('错误详情:', error.response?.data || error.message)
      ElMessage.error('获取模板失败，请稍后重试')
      createDocumentForm.content = '请输入项目内容...'
      createDocumentForm.title = '项目计划书'
    }
  } else {
    // 如果没有用户角色，使用基本默认内容
    console.log('用户角色为空，使用默认内容')
    createDocumentForm.content = '请输入项目内容...'
    createDocumentForm.title = '项目计划书'
  }
  
  createDocumentDialogVisible.value = true
}

// 获取角色显示名称
const getRoleDisplayName = (role) => {
  if (!role) return '未知角色'
  
  const roleMap = {
    '总经理CEO': '总经理CEO',
    '创建者': '创建者',
    '技术总监': '技术总监',
    '产品经理': '产品经理',
    '市场经理': '市场经理',
    '财务经理': '财务经理',
    '普通成员': '普通成员',
    'student': '学生',
    'teacher': '教师',
    'team': '团队'
  }
  
  return roleMap[role] || role
}

// 创建文档
const handleCreateDocument = async () => {
  try {
    // 验证表单
    await createDocumentFormRef.value.validate()
    
    createDocumentLoading.value = true
    
    // 调用创建文档API
    const response = await createDocumentApi({
      moduleId: route.params.id,
      title: createDocumentForm.title,
      content: createDocumentForm.content,
      role: createDocumentForm.role,
      authorId: userStore.userId,
      authorType: userStore.userType
    })
    
    ElMessage.success('文档创建成功')
    createDocumentDialogVisible.value = false
    
    // 重新加载文档列表
    loadDocuments()
    
  } catch (error) {
    if (error !== false) { // 表单验证失败时error为false
      console.error('创建文档失败:', error)
      ElMessage.error('创建文档失败')
    }
  } finally {
    createDocumentLoading.value = false
  }
}

// 下载文档（文件）
const downloadDocument = async (doc) => {
  try {
    // 统一使用文件下载API
    const response = await downloadFileApi(doc.id)
    
    // 创建下载链接
    const blob = new Blob([response.data])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = doc.originalName || doc.fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('文件下载成功')
  } catch (error) {
    console.error('下载文件失败:', error)
    ElMessage.error('下载文件失败')
  }
}

// 创建Word兼容的HTML文档
const createWordHtmlDocument = (title, content) => {
  // 清理HTML内容，移除调整手柄等编辑元素，但保留样式
  const cleanContent = content
    .replace(/<div class="resize-handles"[^>]*>.*?<\/div>/gs, '') // 移除调整手柄
    .replace(/<div[^>]*class="[^"]*resize-handle[^"]*"[^>]*>.*?<\/div>/gs, '') // 移除调整手柄元素
    .replace(/class="[^"]*"/g, '') // 移除class属性
    .replace(/title="[^"]*"/g, '') // 移除title属性
    .replace(/data-[^=]*="[^"]*"/g, '') // 移除data属性
    .replace(/\s+/g, ' ') // 压缩空白
    .trim()
  
  // 创建Word兼容的HTML格式
  return `<!DOCTYPE html>
<html xmlns:o="urn:schemas-microsoft-com:office:office" 
      xmlns:w="urn:schemas-microsoft-com:office:word" 
      xmlns="http://www.w3.org/TR/REC-html40">
<head>
  <meta charset="UTF-8">
  <title>${escapeHtml(title)}</title>
  <style>
    body { font-family: "Microsoft YaHei", Arial, sans-serif; line-height: 1.6; margin: 20px; }
    h1 { font-size: 24px; font-weight: bold; margin-bottom: 20px; }
    h2 { font-size: 20px; font-weight: bold; margin-bottom: 15px; }
    h3 { font-size: 18px; font-weight: bold; margin-bottom: 10px; }
    p { margin: 10px 0; }
    img { max-width: 100%; height: auto; }
    strong { font-weight: bold; }
    em { font-style: italic; }
    u { text-decoration: underline; }
  </style>
  <!--[if gte mso 9]>
  <xml>
    <w:WordDocument>
      <w:View>Print</w:View>
      <w:Zoom>90</w:Zoom>
    </w:WordDocument>
  </xml>
  <![endif]-->
</head>
<body>
  <h1>${escapeHtml(title)}</h1>
  <div>${cleanContent}</div>
</body>
</html>`
}

// HTML转义函数
const escapeHtml = (text) => {
  if (!text) return ''
  return text.replace(/&/g, '&amp;')
             .replace(/</g, '&lt;')
             .replace(/>/g, '&gt;')
             .replace(/"/g, '&quot;')
             .replace(/'/g, '&#39;')
}

// 删除文档（文件）
const deleteDocument = async (doc) => {
  try {
    await ElMessageBox.confirm('确定要删除该文件吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 统一使用文件删除API
    await deleteFileApi(doc.id)
    ElMessage.success('文件删除成功')
    
    // 重新加载文档列表
    loadDocuments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文件失败:', error)
      ElMessage.error('删除文件失败')
    }
  }
}

// 权限检查方法
const canEditDocument = (doc) => {
  // 只有模块负责人可以编辑文档
  return module.value?.responsibleStudentId === userStore.userId
}

const canDeleteDocument = (doc) => {
  // 只有模块负责人可以删除文档
  return module.value?.responsibleStudentId === userStore.userId
}

const canViewDocument = (doc) => {
  // 所有人都可以查看文档
  return true
}

// 获取作者姓名
const getAuthorName = (authorId) => {
  if (!authorId) return '未知作者'
  
  // 从团队学生中查找
  const student = teamStudents.value.find(s => s.id === authorId)
  if (student) {
    return student.username || student.realName || '未知学生'
  }
  
  // 如果是教师，可以从其他地方获取（这里简化处理）
  return '未知作者'
}

// 渲染Markdown
const renderMarkdown = (content) => {
  // 简单的Markdown渲染，实际项目中可以使用marked.js等库
  let rendered = content
    .replace(/^# (.*$)/gim, '<h1>$1</h1>')
    .replace(/^## (.*$)/gim, '<h2>$1</h2>')
    .replace(/^### (.*$)/gim, '<h3>$1</h3>')
    .replace(/\*\*(.*)\*\*/gim, '<strong>$1</strong>')
    .replace(/\*(.*)\*/gim, '<em>$1</em>')
    .replace(/\n/gim, '<br>')
  
  // 去除所有图片标签
  rendered = rendered.replace(/<img[^>]*>/gi, '')
  rendered = rendered.replace(/<img[^>]*\/>/gi, '')
  
  return rendered
}

// 处理编辑提交
const handleEditSubmit = async () => {
  if (!editFormRef.value) return
  
  try {
    const valid = await editFormRef.value.validate()
    if (!valid) return
    
    editLoading.value = true
    
    // 调试信息：打印要发送的数据
    console.log('更新模块数据:', {
      moduleId: module.value.id,
      editForm: editForm,
      projectId: editForm.projectId
    })
    
    await updateModule(module.value.id, editForm)
    ElMessage.success('模块更新成功')
    editDialogVisible.value = false
    loadModuleDetail()
  } catch (error) {
    console.error('模块更新失败:', error)
    ElMessage.error('模块更新失败: ' + (error.response?.data?.message || error.message))
  } finally {
    editLoading.value = false
  }
}

// 显示上传对话框
const showUploadDialog = () => {
  uploadDialogVisible.value = true
}

// 处理文件选择
const handleFileChange = (file, fileListParam) => {
  console.log('文件选择变化:', file, fileListParam)
  
  // 验证文件大小（100MB限制）
  const maxSize = 100 * 1024 * 1024 // 100MB
  if (file.size > maxSize) {
    ElMessage.error(`文件 ${file.name} 超过100MB限制`)
    return false
  }
  
  // 验证文件类型
  const allowedTypes = [
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    'image/jpeg',
    'image/png',
    'image/gif',
    'application/pdf',
    'text/plain'
  ]
  
  if (!allowedTypes.includes(file.raw.type)) {
    ElMessage.error(`不支持的文件类型: ${file.raw.type}`)
    return false
  }
  
  // 更新文件列表
  fileList.value = fileListParam
  console.log('更新后的文件列表:', fileList.value)
  return true
}

// 处理文件上传
const handleUpload = async () => {
  console.log('开始上传，当前文件列表:', fileList.value)
  console.log('文件列表长度:', fileList.value.length)
  
  if (fileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件')
    return
  }
  
  try {
    uploadLoading.value = true
    
    let successCount = 0
    let failCount = 0
    
    for (let i = 0; i < fileList.value.length; i++) {
      const file = fileList.value[i]
      try {
        currentUploadingFile.value = file.name
        uploadProgress.value = Math.round((i / fileList.value.length) * 100)
        
        const formData = new FormData()
        formData.append('file', file.raw)
        formData.append('moduleId', module.value.id)
        formData.append('uploaderId', userStore.userId)
        formData.append('uploaderType', userStore.userType)
        formData.append('description', fileDescription.value)
        
        const response = await uploadFile(formData)
        console.log('文件上传成功:', response)
        successCount++
      } catch (fileError) {
        console.error('文件上传失败:', fileError)
        failCount++
      }
    }
    
    uploadProgress.value = 100
    currentUploadingFile.value = ''
    
    if (successCount > 0) {
      ElMessage.success(`成功上传 ${successCount} 个文件`)
      uploadDialogVisible.value = false
      loadFiles()
      
      // 重置
      fileList.value = []
      fileDescription.value = ''
      if (uploadRef.value) {
        uploadRef.value.clearFiles()
      }
    }
    
    if (failCount > 0) {
      ElMessage.error(`${failCount} 个文件上传失败`)
    }
  } catch (error) {
    console.error('上传过程出错:', error)
    ElMessage.error('文件上传失败: ' + error.message)
  } finally {
    uploadLoading.value = false
  }
}

// 下载文件
const downloadFile = async (file) => {
  try {
    await downloadFileApi(file.id)
  } catch (error) {
    ElMessage.error('文件下载失败')
  }
}

// 下载为PDF
const downloadAsPdf = async (file) => {
  try {
    await downloadAsPdfApi(file.id)
  } catch (error) {
    ElMessage.error('PDF转换失败')
  }
}

// 删除文件
const deleteFile = async (file) => {
  try {
    await ElMessageBox.confirm('确定要删除该文件吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteFileApi(file.id)
    ElMessage.success('文件删除成功')
    loadFiles()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('文件删除失败')
    }
  }
}

// 提交评论
const submitComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  
  try {
    commentLoading.value = true
    await createComment({
      teacherId: userStore.userId,
      moduleId: module.value.id,
      content: newComment.value
    })
    
    ElMessage.success('评论发表成功')
    newComment.value = ''
    loadComments()
  } catch (error) {
    ElMessage.error('评论发表失败')
  } finally {
    commentLoading.value = false
  }
}

// 删除评论
const deleteComment = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除该评论吗？', '提示', {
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
onMounted(async () => {
  await loadModuleDetail()  // 先加载模块详情，获取teamId
  await loadTeamStudents()  // 然后加载团队信息和用户角色
  await loadFiles()
  await loadComments()
  await loadDocuments()
})

// 组件卸载时清理blob URL
onUnmounted(() => {
  if (previewBlobUrl.value) {
    URL.revokeObjectURL(previewBlobUrl.value)
  }
})
</script>

<style lang="scss" scoped>
.page-header {
  .header-content {
    display: flex;
    align-items: center;
    gap: 15px;
    
    .back-btn {
      font-size: 16px;
    }
    
    .module-title {
      h2 {
        margin: 0;
        color: var(--text-primary);
      }
      
      p {
        margin: 5px 0 0 0;
        color: var(--text-secondary);
        font-size: 14px;
      }
    }
  }
}

.info-card,
.files-card,
.comments-card {
  background: var(--background-lighter);
  border-radius: 12px;
  margin-bottom: 20px;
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

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  
  .info-item {
    display: flex;
    flex-direction: column;
    gap: 5px;
    
    label {
      font-size: 14px;
      color: var(--text-secondary);
      font-weight: 500;
    }
    
    span {
      font-size: 16px;
      color: var(--text-primary);
    }
    
    .responsible-info {
      display: flex;
      align-items: center;
      gap: 10px;
    }
  }
}

.files-list {
  .file-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    border: 1px solid var(--border-lighter);
    border-radius: 8px;
    margin-bottom: 10px;
    
    .file-info {
      display: flex;
      align-items: center;
      gap: 15px;
      flex: 1;
      
      .file-icon {
        font-size: 24px;
      }
      
      .file-details {
        .file-name {
          font-size: 16px;
          color: var(--text-primary);
          margin-bottom: 5px;
        }
        
        .file-meta {
          font-size: 12px;
          color: var(--text-secondary);
          
          span {
            margin-right: 15px;
          }
        }
      }
    }
    
    .file-actions {
      display: flex;
      gap: 8px;
    }
  }
}

.comment-form {
  margin-bottom: 30px;
  
  .comment-actions {
    margin-top: 10px;
    text-align: right;
  }
}

.comments-list {
  .comment-item {
    padding: 15px;
    border: 1px solid var(--border-lighter);
    border-radius: 8px;
    margin-bottom: 15px;
    
    .comment-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;
      
      .comment-author {
        display: flex;
        align-items: center;
        gap: 10px;
        
        .author-info {
          .author-name {
            font-size: 14px;
            color: var(--text-primary);
            font-weight: 500;
          }
          
          .comment-time {
            font-size: 12px;
            color: var(--text-secondary);
          }
        }
      }
    }
    
    .comment-content {
      font-size: 14px;
      color: var(--text-regular);
      line-height: 1.6;
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
  
  .file-item {
    flex-direction: column;
    align-items: stretch !important;
    
    .file-actions {
      margin-top: 10px;
      justify-content: center;
    }
  }
}

.upload-progress {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
  
  .uploading-file {
    margin-top: 10px;
    font-size: 14px;
    color: #606266;
    text-align: center;
  }
}

.form-tip {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}

// 预览相关样式
.preview-container {
  min-height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-content {
  width: 100%;
  height: 100%;
}

.image-preview {
  text-align: center;
  
  .preview-image {
    max-width: 100%;
    max-height: 70vh;
    object-fit: contain;
    border-radius: 4px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
}

.pdf-preview {
  width: 100%;
  height: 70vh;
  
  .preview-pdf {
    width: 100%;
    height: 100%;
    border: 1px solid #ddd;
    border-radius: 4px;
  }
}

.word-preview {
  width: 100%;
  height: 70vh;
  
  .preview-word {
    width: 100%;
    height: 100%;
    border: 1px solid #ddd;
    border-radius: 4px;
  }
}

.module-content-preview {
  max-height: 70vh;
  overflow-y: auto;
  padding: 20px;
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  
  .word-content {
    font-family: Arial, sans-serif;
    line-height: 1.6;
    color: #333;
    
    h1 {
      color: #333;
      border-bottom: 2px solid #333;
      padding-bottom: 10px;
      margin-bottom: 20px;
    }
    
    h2 {
      color: #666;
      border-bottom: 1px solid #666;
      padding-bottom: 8px;
      margin-bottom: 15px;
    }
    
    h3 {
      color: #888;
      margin-bottom: 10px;
    }
    
    strong {
      font-weight: bold;
    }
    
    em {
      font-style: italic;
    }
    
    p {
      margin-bottom: 10px;
    }
  }
}

.text-preview {
  max-height: 70vh;
  overflow-y: auto;
  
  .preview-text {
    background: #f5f5f5;
    padding: 20px;
    border-radius: 4px;
    font-family: 'Courier New', monospace;
    font-size: 14px;
    line-height: 1.5;
    white-space: pre-wrap;
    word-break: break-word;
    margin: 0;
  }
}

.unsupported-preview {
  text-align: center;
  color: #999;
  
  p {
    margin: 10px 0;
    font-size: 14px;
  }
}

.preview-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .file-info {
    display: flex;
    gap: 20px;
    font-size: 12px;
    color: #666;
  }
  
  .preview-actions {
    display: flex;
    gap: 10px;
  }
}

// 内容管理相关样式
.content-card,
.documents-card {
  background: var(--background-lighter);
  border-radius: 12px;
  margin-bottom: 20px;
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
    
    .header-actions {
      display: flex;
      gap: 10px;
    }
  }
  
  .card-body {
    padding: 20px;
  }
}

.content-display {
  .content-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid var(--border-lighter);
    
    .content-info {
      .content-title {
        font-size: 18px;
        font-weight: 600;
        color: var(--text-primary);
        margin-right: 15px;
      }
      
      .content-meta {
        font-size: 14px;
        color: var(--text-secondary);
      }
    }
    
    .content-actions {
      display: flex;
      gap: 10px;
    }
  }
  
  .content-body {
    min-height: 200px;
    padding: 20px;
    background: #fff;
    border-radius: 8px;
    border: 1px solid var(--border-lighter);
    line-height: 1.6;
    
    h1, h2, h3, h4, h5, h6 {
      margin: 20px 0 10px 0;
      color: var(--text-primary);
    }
    
    p {
      margin: 10px 0;
      color: var(--text-regular);
    }
    
    ul, ol {
      margin: 10px 0;
      padding-left: 20px;
    }
    
    li {
      margin: 5px 0;
      color: var(--text-regular);
    }
    
    table {
      width: 100%;
      border-collapse: collapse;
      margin: 15px 0;
      
      th, td {
        border: 1px solid var(--border-lighter);
        padding: 8px 12px;
        text-align: left;
      }
      
      th {
        background: var(--background-lighter);
        font-weight: 600;
      }
    }
  }
}

.documents-list {
  .document-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px;
    border: 1px solid var(--border-lighter);
    border-radius: 8px;
    margin-bottom: 10px;
    
    .document-info {
      display: flex;
      align-items: center;
      gap: 15px;
      flex: 1;
      
      .document-icon {
        font-size: 24px;
      }
      
      .document-details {
        .document-name {
          font-size: 16px;
          color: var(--text-primary);
          margin-bottom: 5px;
        }
        
        .document-meta {
          font-size: 12px;
          color: var(--text-secondary);
          
          span {
            margin-right: 15px;
          }
        }
      }
    }
    
    .document-actions {
      display: flex;
      gap: 8px;
    }
  }
}

// 编辑器相关样式
.editor-container {
  .editor-header {
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid var(--border-lighter);
  }
  
  .editor-body {
    margin-bottom: 20px;
    
    .content-editor {
      font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
      font-size: 14px;
      line-height: 1.5;
    }
  }
  
  .editor-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 15px;
    border-top: 1px solid var(--border-lighter);
    
    .editor-tools {
      display: flex;
      gap: 10px;
    }
  }
}

.preview-container {
  min-height: 400px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid var(--border-lighter);
  line-height: 1.6;
  
  h1, h2, h3, h4, h5, h6 {
    margin: 20px 0 10px 0;
    color: var(--text-primary);
  }
  
  p {
    margin: 10px 0;
    color: var(--text-regular);
  }
  
  ul, ol {
    margin: 10px 0;
    padding-left: 20px;
  }
  
  li {
    margin: 5px 0;
    color: var(--text-regular);
  }
  
  table {
    width: 100%;
    border-collapse: collapse;
    margin: 15px 0;
    
    th, td {
      border: 1px solid var(--border-lighter);
      padding: 8px 12px;
      text-align: left;
    }
    
    th {
      background: var(--background-lighter);
      font-weight: 600;
    }
  }
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: var(--text-secondary);
  
  .el-icon {
    margin-bottom: 15px;
  }
  
  p {
    margin: 10px 0;
    font-size: 14px;
  }
}

// 角色提示样式
.role-tip {
  margin-top: 8px;
  
  .el-text {
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

// WPS编辑器对话框样式
:deep(.wps-editor-dialog) {
  .el-dialog__body {
    padding: 0;
  }
  
  .editor-container {
    height: 80vh;
    display: flex;
    flex-direction: column;
    
    .editor-header {
      padding: 16px 20px;
      background: var(--background-lighter);
      border-bottom: 1px solid var(--border-lighter);
      flex-shrink: 0;
    }
    
    .editor-body {
      flex: 1;
      overflow: hidden;
    }
  }
}
</style>
