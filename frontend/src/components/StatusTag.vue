<template>
  <el-tag
    :type="tagType"
    :size="size"
    :effect="effect"
    class="status-tag"
  >
    <el-icon v-if="showIcon" class="tag-icon">
      <component :is="statusIcon" />
    </el-icon>
    {{ statusText }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'
import { Check, Clock, Warning, Close } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  status: {
    type: String,
    required: true
  },
  size: {
    type: String,
    default: 'default'
  },
  effect: {
    type: String,
    default: 'light'
  },
  showIcon: {
    type: Boolean,
    default: true
  }
})

// 计算属性
const tagType = computed(() => {
  switch (props.status) {
    case 'completed':
    case 'success':
    case 'active':
      return 'success'
    case 'pending':
    case 'waiting':
      return 'warning'
    case 'failed':
    case 'error':
    case 'cancelled':
      return 'danger'
    case 'in_progress':
    case 'processing':
      return 'primary'
    default:
      return 'info'
  }
})

const statusText = computed(() => {
  switch (props.status) {
    case 'completed':
      return '已完成'
    case 'success':
      return '成功'
    case 'active':
      return '活跃'
    case 'pending':
      return '待处理'
    case 'waiting':
      return '等待中'
    case 'failed':
      return '失败'
    case 'error':
      return '错误'
    case 'cancelled':
      return '已取消'
    case 'in_progress':
      return '进行中'
    case 'processing':
      return '处理中'
    default:
      return props.status
  }
})

const statusIcon = computed(() => {
  switch (props.status) {
    case 'completed':
    case 'success':
      return 'Check'
    case 'pending':
    case 'waiting':
      return 'Clock'
    case 'failed':
    case 'error':
      return 'Warning'
    case 'cancelled':
      return 'Close'
    case 'in_progress':
    case 'processing':
      return 'Clock'
    default:
      return 'Clock'
  }
})
</script>

<style lang="scss" scoped>
.status-tag {
  .tag-icon {
    margin-right: 4px;
  }
}
</style>
