<template>
  <div class="progress-card">
    <div class="card-header">
      <h3>{{ title }}</h3>
      <div class="progress-percentage">{{ percentage }}%</div>
    </div>
    
    <div class="progress-bar">
      <el-progress
        :percentage="percentage"
        :color="progressColor"
        :stroke-width="strokeWidth"
        :show-text="false"
      />
    </div>
    
    <div class="progress-stats" v-if="stats">
      <div class="stat-item">
        <div class="stat-number">{{ stats.total }}</div>
        <div class="stat-label">总计</div>
      </div>
      <div class="stat-item">
        <div class="stat-number">{{ stats.completed }}</div>
        <div class="stat-label">已完成</div>
      </div>
      <div class="stat-item">
        <div class="stat-number">{{ stats.pending }}</div>
        <div class="stat-label">待完成</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

// Props
const props = defineProps({
  title: {
    type: String,
    required: true
  },
  percentage: {
    type: Number,
    default: 0
  },
  strokeWidth: {
    type: Number,
    default: 8
  },
  stats: {
    type: Object,
    default: null
  }
})

// 计算属性
const progressColor = computed(() => {
  if (props.percentage < 30) return '#f56c6c'
  if (props.percentage < 70) return '#e6a23c'
  return '#67c23a'
})
</script>

<style lang="scss" scoped>
.progress-card {
  background: var(--background-lighter);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    h3 {
      margin: 0;
      color: var(--text-primary);
      font-size: 16px;
      font-weight: 600;
    }
    
    .progress-percentage {
      font-size: 18px;
      font-weight: bold;
      color: var(--primary-color);
    }
  }
  
  .progress-bar {
    margin-bottom: 20px;
  }
  
  .progress-stats {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 15px;
    
    .stat-item {
      text-align: center;
      
      .stat-number {
        font-size: 20px;
        font-weight: bold;
        color: var(--text-primary);
        margin-bottom: 5px;
      }
      
      .stat-label {
        font-size: 12px;
        color: var(--text-secondary);
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .progress-stats {
    grid-template-columns: 1fr;
    gap: 10px;
  }
}
</style>
