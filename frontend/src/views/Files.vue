<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <h2>文件管理</h2>
        <p>管理项目文件，支持上传下载和格式转换</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" @click="showUploadDialog">
          <el-icon><Upload /></el-icon>
          上传文件
        </el-button>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索文件名"
          :prefix-icon="Search"
          clearable
          @input="handleSearch"
          class="search-input"
        />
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
        <el-select
          v-model="selectedFileType"
          placeholder="选择文件类型"
          clearable
          @change="handleTypeFilter"
          class="type-select"
        >
          <el-option label="Word文档" value="word" />
          <el-option label="图片" value="image" />
          <el-option label="PDF" value="pdf" />
          <el-option label="其他" value="other" />
        </el-select>
        <el-button type="primary" @click="loadFiles">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
      
      <!-- 文件列表 -->
      <div class="files-grid">
        <div
          v-for="file in files"
          :key="file.id"
          class="file-card"
        >
          <div class="file-header">
            <div class="file-icon">
              <el-icon :color="getFileIconColor(file.fileType)" size="32">
                <component :is="getFileIcon(file.fileType)" />
              </el-icon>
            </div>
            <el-dropdown @command="(command) => handleFileAction(command, file)">
              <el-button type="text" @click.stop>
                <el-icon><MoreFilled /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="download">
                    <el-icon><Download /></el-icon>
                    下载
                  </el-dropdown-item>
                  <el-dropdown-item command="pdf" v-if="isWordFile(file.fileType)">
                    <el-icon><Document /></el-icon>
                    转PDF
                  </el-dropdown-item>
                  <el-dropdown-item command="delete" divided>
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
          
          <div class="file-info">
            <h4 class="file-name" :title="file.originalName">
              {{ file.originalName }}
            </h4>
            <div class="file-meta">
              <div class="meta-item">
                <el-icon><Document /></el-icon>
                <span>{{ formatFileSize(file.fileSize) }}</span>
              </div>
              <div class="meta-item">
                <el-icon><Calendar /></el-icon>
                <span>{{ formatDate(file.createdAt) }}</span>
              </div>
              <div class="meta-item">
                <el-icon><User /></el-icon>
                <span>{{ getUploaderName(file.uploaderId, file.uploaderType) }}</span>
              </div>
            </div>
            
            <div class="file-description" v-if="file.description">
              <p>{{ file.description }}</p>
            </div>
          </div>
          
          <div class="file-actions">
            <el-button size="small" @click="downloadFile(file)">
              <el-icon><Download /></el-icon>
              下载
            </el-button>
            <el-button
              size="small"
              type="success"
              @click="downloadAsPdf(file)"
              v-if="isWordFile(file.fileType)"
            >
              <el-icon><Document /></el-icon>
              转PDF
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-if="files.length === 0 && !loading" description="暂无文件数据" />
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="3" animated />
      </div>
    </div>
    
    <!-- 文件上传对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传文件"
      width="600px"
    >
      <el-form label-width="80px">
        <el-form-item label="选择模块">
          <el-select
            v-model="uploadForm.moduleId"
            placeholder="请选择模块"
            style="width: 100%"
          >
            <el-option
              v-for="module in modules"
              :key="module.id"
              :label="module.moduleName"
              :value="module.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="文件描述">
          <el-input
            v-model="uploadForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入文件描述（可选）"
          />
        </el-form-item>
      </el-form>
      
      <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :on-change="handleFileChange"
        :file-list="fileList"
        drag
        multiple
        class="upload-dragger"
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
      
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploadLoading" @click="handleUpload">
          上传
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Upload,
  Search,
  Refresh,
  MoreFilled,
  Download,
  Document,
  Delete,
  Calendar,
  User,
  UploadFilled
} from '@element-plus/icons-vue'
import { getFilesByStudentId, uploadFile, downloadFile as downloadFileApi, downloadAsPdf as downloadAsPdfApi, deleteFile as deleteFileApi } from '@/api/file'
import { getModulesByStudentId } from '@/api/module'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const userStore = useUserStore()

// 响应式数据
const files = ref([])
const modules = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const selectedModule = ref('')
const selectedFileType = ref('')
const uploadDialogVisible = ref(false)
const uploadLoading = ref(false)
const fileList = ref([])

// 表单引用
const uploadRef = ref()

// 上传表单数据
const uploadForm = reactive({
  moduleId: '',
  description: ''
})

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

// 获取上传者姓名
const getUploaderName = (uploaderId, uploaderType) => {
  if (uploaderType === 'student') {
    return '学生'
  } else {
    return '教师'
  }
}

// 加载文件列表
const loadFiles = async () => {
  try {
    loading.value = true
    const response = await getFilesByStudentId(userStore.userId)
    files.value = response.data || []
  } catch (error) {
    ElMessage.error('加载文件列表失败')
  } finally {
    loading.value = false
  }
}

// 加载模块列表
const loadModules = async () => {
  try {
    const response = await getModulesByStudentId(userStore.userId)
    modules.value = response.data || []
  } catch (error) {
    ElMessage.error('加载模块列表失败')
  }
}

// 搜索文件
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    loadFiles()
    return
  }
  
  try {
    loading.value = true
    // 这里应该调用搜索API，暂时使用本地过滤
    const response = await getFilesByStudentId(userStore.userId)
    files.value = (response.data || []).filter(file =>
      file.originalName.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

// 模块筛选
const handleModuleFilter = () => {
  applyFilters()
}

// 文件类型筛选
const handleTypeFilter = () => {
  applyFilters()
}

// 应用筛选
const applyFilters = () => {
  let filteredFiles = [...files.value]
  
  if (selectedModule.value) {
    filteredFiles = filteredFiles.filter(file => file.moduleId === selectedModule.value)
  }
  
  if (selectedFileType.value) {
    filteredFiles = filteredFiles.filter(file => {
      const fileType = file.fileType?.toLowerCase() || ''
      switch (selectedFileType.value) {
        case 'word':
          return fileType.includes('word') || fileType.includes('document')
        case 'image':
          return fileType.includes('image')
        case 'pdf':
          return fileType.includes('pdf')
        case 'other':
          return !fileType.includes('word') && !fileType.includes('image') && !fileType.includes('pdf')
        default:
          return true
      }
    })
  }
  
  files.value = filteredFiles
}

// 显示上传对话框
const showUploadDialog = () => {
  uploadDialogVisible.value = true
  uploadForm.moduleId = ''
  uploadForm.description = ''
  fileList.value = []
}

// 处理文件选择
const handleFileChange = (file, fileList) => {
  // 文件选择处理
}

// 处理文件上传
const handleUpload = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件')
    return
  }
  
  if (!uploadForm.moduleId) {
    ElMessage.warning('请选择模块')
    return
  }
  
  try {
    uploadLoading.value = true
    
    for (const file of fileList.value) {
      const formData = new FormData()
      formData.append('file', file.raw)
      formData.append('moduleId', uploadForm.moduleId)
      formData.append('uploaderId', userStore.userId)
      formData.append('uploaderType', userStore.userType)
      formData.append('description', uploadForm.description)
      
      await uploadFile(formData)
    }
    
    ElMessage.success('文件上传成功')
    uploadDialogVisible.value = false
    loadFiles()
    
    // 重置
    fileList.value = []
    uploadForm.moduleId = ''
    uploadForm.description = ''
  } catch (error) {
    ElMessage.error('文件上传失败')
  } finally {
    uploadLoading.value = false
  }
}

// 下载文件
const downloadFile = async (file) => {
  try {
    const response = await downloadFileApi(file.id)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', file.originalName)
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('文件下载成功')
  } catch (error) {
    ElMessage.error('文件下载失败')
  }
}

// 下载为PDF
const downloadAsPdf = async (file) => {
  try {
    const response = await downloadAsPdfApi(file.id)
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', file.originalName.replace(/\.[^/.]+$/, '.pdf'))
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('PDF转换成功')
  } catch (error) {
    ElMessage.error('PDF转换失败')
  }
}

// 处理文件操作
const handleFileAction = (command, file) => {
  switch (command) {
    case 'download':
      downloadFile(file)
      break
    case 'pdf':
      downloadAsPdf(file)
      break
    case 'delete':
      handleDeleteFile(file)
      break
  }
}

// 删除文件
const handleDeleteFile = async (file) => {
  try {
    await ElMessageBox.confirm('确定要删除该文件吗？删除后无法恢复！', '警告', {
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

// 组件挂载时加载数据
onMounted(() => {
  loadFiles()
  loadModules()
})
</script>

<style lang="scss" scoped>
.files-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.file-card {
  background: var(--background-lighter);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  }
  
  .file-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    .file-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 60px;
      height: 60px;
      background: var(--background-base);
      border-radius: 8px;
    }
  }
  
  .file-info {
    margin-bottom: 15px;
    
    .file-name {
      margin: 0 0 10px 0;
      color: var(--text-primary);
      font-size: 16px;
      font-weight: 600;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .file-meta {
      .meta-item {
        display: flex;
        align-items: center;
        margin-bottom: 5px;
        font-size: 12px;
        color: var(--text-secondary);
        
        .el-icon {
          margin-right: 5px;
          width: 14px;
        }
      }
    }
    
    .file-description {
      margin-top: 10px;
      
      p {
        margin: 0;
        font-size: 12px;
        color: var(--text-regular);
        line-height: 1.4;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }
    }
  }
  
  .file-actions {
    display: flex;
    gap: 8px;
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
  
  .module-select,
  .type-select {
    width: 150px;
  }
}

.upload-dragger {
  width: 100%;
  
  :deep(.el-upload-dragger) {
    width: 100%;
    height: 180px;
  }
}

.loading-container {
  padding: 20px;
}

// 响应式
@media (max-width: 768px) {
  .files-grid {
    grid-template-columns: 1fr;
  }
  
  .search-bar {
    flex-direction: column;
    
    .search-input,
    .module-select,
    .type-select {
      width: 100%;
    }
  }
}
</style>
