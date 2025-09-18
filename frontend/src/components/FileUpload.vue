<template>
  <div class="file-upload">
    <el-upload
      ref="uploadRef"
      :auto-upload="false"
      :on-change="handleFileChange"
      :on-remove="handleFileRemove"
      :file-list="fileList"
      :limit="limit"
      :accept="accept"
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
          {{ tip }}
        </div>
      </template>
    </el-upload>
    
    <!-- 文件列表 -->
    <div v-if="fileList.length > 0" class="file-list">
      <div
        v-for="(file, index) in fileList"
        :key="index"
        class="file-item"
      >
        <div class="file-info">
          <el-icon class="file-icon" :color="getFileIconColor(file.raw?.type)">
            <component :is="getFileIcon(file.raw?.type)" />
          </el-icon>
          <div class="file-details">
            <div class="file-name">{{ file.name }}</div>
            <div class="file-size">{{ formatFileSize(file.size) }}</div>
          </div>
        </div>
        <el-button
          type="danger"
          size="small"
          @click="removeFile(index)"
        >
          <el-icon><Delete /></el-icon>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { UploadFilled, Delete, Document, Picture } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  modelValue: {
    type: Array,
    default: () => []
  },
  limit: {
    type: Number,
    default: 10
  },
  accept: {
    type: String,
    default: '.doc,.docx,.pdf,.jpg,.jpeg,.png,.gif'
  },
  tip: {
    type: String,
    default: '支持Word文档、图片等格式，单个文件不超过100MB'
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'change'])

// 响应式数据
const uploadRef = ref()
const fileList = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 格式化文件大小
const formatFileSize = (size) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
  return (size / (1024 * 1024)).toFixed(1) + ' MB'
}

// 获取文件图标
const getFileIcon = (fileType) => {
  if (fileType?.includes('image')) return 'Picture'
  return 'Document'
}

// 获取文件图标颜色
const getFileIconColor = (fileType) => {
  if (fileType?.includes('image')) return '#4caf50'
  if (fileType?.includes('word')) return '#2b579a'
  if (fileType?.includes('pdf')) return '#f44336'
  return '#666'
}

// 处理文件选择
const handleFileChange = (file, files) => {
  fileList.value = files
  emit('change', files)
}

// 处理文件移除
const handleFileRemove = (file, files) => {
  fileList.value = files
  emit('change', files)
}

// 移除文件
const removeFile = (index) => {
  const files = [...fileList.value]
  files.splice(index, 1)
  fileList.value = files
  emit('change', files)
}

// 清空文件列表
const clearFiles = () => {
  fileList.value = []
  emit('change', [])
}

// 暴露方法
defineExpose({
  clearFiles
})
</script>

<style lang="scss" scoped>
.file-upload {
  .upload-dragger {
    width: 100%;
    
    :deep(.el-upload-dragger) {
      width: 100%;
      height: 180px;
    }
  }
  
  .file-list {
    margin-top: 20px;
    
    .file-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px;
      border: 1px solid var(--border-lighter);
      border-radius: 6px;
      margin-bottom: 10px;
      
      .file-info {
        display: flex;
        align-items: center;
        gap: 10px;
        flex: 1;
        
        .file-icon {
          font-size: 20px;
        }
        
        .file-details {
          .file-name {
            font-size: 14px;
            color: var(--text-primary);
            margin-bottom: 2px;
          }
          
          .file-size {
            font-size: 12px;
            color: var(--text-secondary);
          }
        }
      }
    }
  }
}
</style>
