<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-content">
        <el-button @click="goBack" :icon="ArrowLeft" circle />
        <div class="header-text">
          <h2>{{ moduleInfo?.moduleName || '题目模块' }}</h2>
          <p>{{ moduleInfo?.description || '' }}</p>
        </div>
      </div>
    </div>
    
    <div class="page-content">
      <!-- 关卡选择器 -->
      <div class="level-selector">
        <el-card>
          <div class="level-tabs">
            <div 
              v-for="level in levels" 
              :key="level.levelNumber"
              class="level-tab"
              :class="{ 
                'active': currentLevel === level.levelNumber,
                'unlocked': level.isUnlocked,
                'completed': level.isCompleted,
                'locked': !level.isUnlocked
              }"
              @click="selectLevel(level.levelNumber)"
            >
              <div class="level-number">{{ level.levelNumber }}</div>
              <div class="level-status">
                <el-icon v-if="level.isCompleted" class="completed-icon"><Check /></el-icon>
                <el-icon v-else-if="!level.isUnlocked" class="locked-icon"><Lock /></el-icon>
                <span v-else class="unlocked-text">解锁</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 当前关卡信息 -->
      <div class="current-level-info" v-if="currentLevelInfo">
        <el-card>
          <div class="level-header">
            <h3>{{ currentLevelInfo.title }}</h3>
            <p class="level-subtitle">{{ currentLevelInfo.subtitle }}</p>
            <div class="level-progress">
              <span>已完成 {{ completedCount }}/{{ questions.length }} 题</span>
              <el-progress 
                :percentage="questions.length > 0 ? Math.round((completedCount / questions.length) * 100) : 0"
                :stroke-width="6"
              />
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 题目列表 -->
      <div class="questions-container" v-if="questions.length > 0">
        <el-card 
          v-for="(question, index) in questions" 
          :key="question.id"
          class="question-card"
          :class="{ 'answered': question.isAnswered }"
        >
          <div class="question-header">
            <div class="question-number">第 {{ index + 1 }} 题</div>
            <div class="question-status">
              <el-tag 
                :type="question.isAnswered ? 'success' : 'warning'"
                size="small"
              >
                {{ question.isAnswered ? '已答' : '未答' }}
              </el-tag>
              <el-tag 
                v-if="question.isRequired" 
                type="danger" 
                size="small"
              >
                必答
              </el-tag>
            </div>
          </div>
          
          <div class="question-content">
            <h3>{{ question.title }}</h3>
            <p v-if="question.subtitle" class="question-subtitle">{{ question.subtitle }}</p>
            
            <!-- 题目内容 -->
            <div class="question-body" v-html="parsedQuestionContent(question.questionContent)"></div>
            
            <!-- 提示信息 -->
            <div v-if="getQuestionHint(question.questionContent)" class="question-hint">
              <el-alert 
                :title="getQuestionHint(question.questionContent)"
                type="info" 
                :closable="false"
                show-icon
              />
            </div>
            
            <!-- 建议信息 -->
            <div v-if="getQuestionSuggestion(question.questionContent)" class="question-suggestion">
              <el-alert 
                :title="getQuestionSuggestion(question.questionContent)"
                type="success" 
                :closable="false"
                show-icon
              />
            </div>
          </div>
          
          <!-- 答案输入区域 -->
          <div class="answer-section">
            <el-form-item label="你的答案：">
              <!-- 选择题选项 -->
              <div v-if="getQuestionAnswers(question.questionContent)" class="question-options">
                <el-radio-group 
                  v-model="answers[question.id]" 
                  @change="markAsAnswered(question.id)"
                  class="options-group"
                >
                  <div 
                    v-for="(option, key) in getQuestionAnswers(question.questionContent)" 
                    :key="key" 
                    class="option-item"
                    @click="selectOption(question.id, key)"
                  >
                    <el-radio 
                      :label="key"
                      class="option-radio"
                    >
                      <span class="option-key">{{ key }}.</span>
                      <span class="option-text">{{ option }}</span>
                    </el-radio>
                  </div>
                </el-radio-group>
              </div>
              
              <!-- 文本输入框 -->
              <el-input
                v-else
                v-model="answers[question.id]"
                type="textarea"
                :rows="6"
                placeholder="请输入你的答案..."
                @input="markAsAnswered(question.id)"
              />
            </el-form-item>
            
            <div class="answer-actions">
              <el-button 
                type="primary" 
                size="small"
                @click="saveAnswer(question.id)"
                :loading="savingAnswers[question.id]"
              >
                保存答案
              </el-button>
            </div>
          </div>
        </el-card>
      </div>
      
      <!-- 关卡未解锁提示 -->
      <div v-else-if="!isCurrentLevelUnlocked" class="locked-level">
        <el-card>
          <el-empty description="关卡未解锁">
            <template #image>
              <el-icon size="64" color="#c0c4cc"><Lock /></el-icon>
            </template>
            <p>请先完成前面的关卡才能解锁此关卡</p>
          </el-empty>
        </el-card>
      </div>
      
      <!-- 空状态 -->
      <el-empty v-else-if="questions.length === 0 && !loading" description="暂无题目" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Check, Lock } from '@element-plus/icons-vue'
import { 
  getQuestionsByModuleId, 
  getQuestionsByLevel, 
  getStudentLevelProgress,
  isLevelUnlocked,
  submitAnswer 
} from '@/api/question'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 响应式数据
const questions = ref([])
const moduleInfo = ref(null)
const answers = ref({})
const saving = ref(false)
const savingAnswers = ref({})
const loading = ref(false)
const levels = ref([])
const currentLevel = ref(1)
const levelProgress = ref([])

// 计算属性
const completedCount = computed(() => {
  return questions.value.filter(q => answers.value[q.id] && answers.value[q.id].trim()).length
})

const currentLevelInfo = computed(() => {
  if (questions.value.length > 0) {
    return {
      title: `第${currentLevel.value}关`,
      subtitle: questions.value[0].title || '题目关卡'
    }
  }
  return null
})

const isCurrentLevelUnlocked = computed(() => {
  const level = levels.value.find(l => l.levelNumber === currentLevel.value)
  return level ? level.isUnlocked : false
})

// 解析题目内容
const parsedQuestionContent = (content) => {
  try {
    const parsed = JSON.parse(content)
    let questionContent = parsed.question || content
    
    // 去除所有图片标签（包括自闭合标签）
    questionContent = questionContent.replace(/<img[^>]*?\/?>/gi, '')
    // 去除所有img标签，无论是否自闭合
    questionContent = questionContent.replace(/<img[^>]*>/gi, '')
    
    return questionContent
  } catch (e) {
    // 即使解析失败，也要去除图片
    let questionContent = content
    questionContent = questionContent.replace(/<img[^>]*?\/?>/gi, '')
    questionContent = questionContent.replace(/<img[^>]*>/gi, '')
    return questionContent
  }
}

// 获取题目提示
const getQuestionHint = (content) => {
  try {
    const parsed = JSON.parse(content)
    return parsed.hint || ''
  } catch (e) {
    return ''
  }
}

// 获取题目建议
const getQuestionSuggestion = (content) => {
  try {
    const parsed = JSON.parse(content)
    return parsed.suggestion || ''
  } catch (e) {
    return ''
  }
}

// 获取选择题选项
const getQuestionAnswers = (content) => {
  try {
    const parsed = JSON.parse(content)
    return parsed.answer || null
  } catch (e) {
    return null
  }
}

// 加载关卡进度
const loadLevelProgress = async () => {
  try {
    const moduleId = route.params.id
    const response = await getStudentLevelProgress(moduleId, userStore.userId)
    levelProgress.value = response.data || []
    
    // 初始化关卡列表（假设有7个关卡）
    levels.value = []
    for (let i = 1; i <= 7; i++) {
      const progress = levelProgress.value.find(p => p.levelNumber === i)
      levels.value.push({
        levelNumber: i,
        isUnlocked: i === 1 || (progress && progress.isUnlocked),
        isCompleted: progress && progress.isCompleted
      })
    }
  } catch (error) {
    console.error('加载关卡进度失败:', error)
    // 如果失败，至少显示第1关为解锁状态
    levels.value = [{
      levelNumber: 1,
      isUnlocked: true,
      isCompleted: false
    }]
  }
}

// 加载指定关卡的题目
const loadQuestionsByLevel = async (levelNumber) => {
  try {
    loading.value = true
    const moduleId = route.params.id
    const response = await getQuestionsByLevel(moduleId, levelNumber, userStore.userId)
    questions.value = response.data || []
    
    // 初始化答案
    questions.value.forEach(question => {
      if (question.answerContent) {
        answers.value[question.id] = question.answerContent
      } else {
        // 检查是否是选择题，如果是选择题初始化为空字符串，否则为空字符串
        const questionAnswers = getQuestionAnswers(question.questionContent)
        if (questionAnswers) {
          answers.value[question.id] = '' // 选择题初始化为空
        } else {
          answers.value[question.id] = '' // 文本题初始化为空
        }
      }
    })
    
    // 设置模块信息
    if (questions.value.length > 0) {
      moduleInfo.value = {
        moduleName: questions.value[0].moduleName || '题目模块',
        description: '请认真回答以下问题'
      }
    }
  } catch (error) {
    if (error.response && error.response.status === 400) {
      ElMessage.warning('关卡未解锁，请先完成前面的关卡')
      questions.value = []
    } else {
      ElMessage.error('加载题目失败')
    }
  } finally {
    loading.value = false
  }
}

// 选择关卡
const selectLevel = async (levelNumber) => {
  const level = levels.value.find(l => l.levelNumber === levelNumber)
  if (!level || !level.isUnlocked) {
    ElMessage.warning('关卡未解锁')
    return
  }
  
  currentLevel.value = levelNumber
  await loadQuestionsByLevel(levelNumber)
}

// 标记为已答
const markAsAnswered = (questionId) => {
  // 这里可以添加实时保存逻辑
}

// 选择选项
const selectOption = (questionId, optionKey) => {
  answers.value[questionId] = optionKey
  markAsAnswered(questionId)
}

// 保存单个答案
const saveAnswer = async (questionId) => {
  try {
    savingAnswers.value[questionId] = true
    
    // 获取答案内容，确保不为空
    const answerContent = answers.value[questionId] || ''
    
    if (!answerContent.trim()) {
      ElMessage.warning('请先选择或输入答案')
      return
    }
    
    const answerData = {
      studentId: userStore.userId,
      questionId: questionId,
      answerContent: answerContent
    }
    
    await submitAnswer(answerData)
    ElMessage.success('答案保存成功')
    
    // 更新题目状态
    const question = questions.value.find(q => q.id === questionId)
    if (question) {
      question.isAnswered = true
      question.answerContent = answerContent
    }
    
    // 检查关卡是否完成，如果完成则刷新关卡进度
    await checkLevelCompletion()
  } catch (error) {
    ElMessage.error('保存答案失败')
  } finally {
    savingAnswers.value[questionId] = false
  }
}

// 检查关卡完成状态
const checkLevelCompletion = async () => {
  try {
    // 重新加载关卡进度
    await loadLevelProgress()
    
    // 检查当前关卡是否完成
    const currentLevelData = levels.value.find(l => l.levelNumber === currentLevel.value)
    if (currentLevelData && currentLevelData.isCompleted) {
      ElMessage.success(`恭喜！第${currentLevel.value}关已完成！`)
      
      // 自动解锁下一关
      const nextLevel = levels.value.find(l => l.levelNumber === currentLevel.value + 1)
      if (nextLevel && nextLevel.isUnlocked) {
        ElMessage.info(`第${currentLevel.value + 1}关已解锁！`)
      }
    }
  } catch (error) {
    console.error('检查关卡完成状态失败:', error)
  }
}

// 保存所有答案
const saveAllAnswers = async () => {
  try {
    saving.value = true
    
    const savePromises = questions.value.map(async (question) => {
      if (answers.value[question.id] && answers.value[question.id].trim()) {
        const answerData = {
          studentId: userStore.userId,
          questionId: question.id,
          answerContent: answers.value[question.id]
        }
        return submitAnswer(answerData)
      }
    })
    
    await Promise.all(savePromises.filter(p => p))
    ElMessage.success('所有答案保存成功')
    
    // 刷新页面数据
    await loadQuestions()
  } catch (error) {
    ElMessage.error('保存答案失败')
  } finally {
    saving.value = false
  }
}

// 返回上一页
const goBack = () => {
  router.push('/questions')
}

// 组件挂载时加载数据
onMounted(async () => {
  await loadLevelProgress()
  await loadQuestionsByLevel(currentLevel.value)
})
</script>

<style lang="scss" scoped>
.page-header {
  .header-content {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .header-text {
      h2 {
        margin: 0 0 4px 0;
        color: #303133;
      }
      
      p {
        margin: 0;
        color: #606266;
        font-size: 14px;
      }
    }
  }
}

.level-selector {
  margin-bottom: 24px;
  
  .level-tabs {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
    
    .level-tab {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 16px 20px;
      border: 2px solid #e4e7ed;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s ease;
      min-width: 80px;
      
      &:hover {
        border-color: #409eff;
      }
      
      &.active {
        border-color: #409eff;
        background-color: #f0f9ff;
      }
      
      &.completed {
        border-color: #67c23a;
        background-color: #f0f9ff;
        
        .level-number {
          color: #67c23a;
        }
      }
      
      &.locked {
        opacity: 0.5;
        cursor: not-allowed;
        
        &:hover {
          border-color: #e4e7ed;
        }
      }
      
      .level-number {
        font-size: 24px;
        font-weight: bold;
        color: #409eff;
        margin-bottom: 8px;
      }
      
      .level-status {
        font-size: 12px;
        
        .completed-icon {
          color: #67c23a;
        }
        
        .locked-icon {
          color: #c0c4cc;
        }
        
        .unlocked-text {
          color: #606266;
        }
      }
    }
  }
}

.current-level-info {
  margin-bottom: 24px;
  
  .level-header {
    h3 {
      margin: 0 0 5px 0;
      color: #303133;
    }
    
    .level-subtitle {
      margin: 0 0 15px 0;
      color: #606266;
      font-size: 14px;
    }
    
    .level-progress {
      display: flex;
      align-items: center;
      gap: 16px;
      
      span {
        font-size: 14px;
        color: #606266;
        white-space: nowrap;
      }
    }
  }
}

.module-progress {
  margin-bottom: 24px;
  
  .progress-info {
    display: flex;
    align-items: center;
    gap: 16px;
    
    span {
      font-size: 14px;
      color: #606266;
      white-space: nowrap;
    }
  }
}

.questions-container {
  .question-card {
    margin-bottom: 24px;
    transition: all 0.3s ease;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }
    
    &.answered {
      border-left: 4px solid #67c23a;
    }
    
    .question-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      .question-number {
        font-weight: bold;
        color: #409eff;
        font-size: 16px;
      }
      
      .question-status {
        display: flex;
        gap: 8px;
      }
    }
    
    .question-content {
      margin-bottom: 20px;
      
      h3 {
        margin: 0 0 8px 0;
        color: #303133;
        font-size: 18px;
      }
      
      .question-subtitle {
        margin: 0 0 16px 0;
        color: #606266;
        font-size: 14px;
        font-style: italic;
      }
      
      .question-body {
        margin-bottom: 16px;
        line-height: 1.6;
        color: #303133;
        
        :deep(p) {
          margin: 0 0 12px 0;
        }
      }
      
      .question-hint,
      .question-suggestion {
        margin-bottom: 16px;
      }
    }
    
    .answer-section {
      .question-options {
        .options-group {
          display: flex;
          flex-direction: column;
          gap: 12px;
          align-items: stretch;
          
          .option-item {
            margin: 0;
            padding: 12px 16px;
            border: 1px solid #e4e7ed;
            border-radius: 8px;
            transition: all 0.3s;
            cursor: pointer;
            width: 100%;
            box-sizing: border-box;
            
            &:hover {
              border-color: #409eff;
              background-color: #f0f9ff;
            }
            
            .option-radio {
              width: 100%;
              margin: 0;
              
              :deep(.el-radio__label) {
                display: flex;
                align-items: flex-start;
                width: 100%;
                padding-left: 8px;
                margin-left: 0;
              }
              
              :deep(.el-radio__input) {
                margin-top: 2px;
                margin-right: 0;
              }
            }
            
            .option-key {
              font-weight: bold;
              color: #409eff;
              margin-right: 12px;
              min-width: 20px;
              flex-shrink: 0;
            }
            
            .option-text {
              color: #303133;
              flex: 1;
              line-height: 1.5;
            }
          }
        }
      }
      
      .answer-actions {
        display: flex;
        justify-content: flex-end;
        margin-top: 12px;
      }
    }
  }
}

.locked-level {
  margin-bottom: 24px;
  
  .el-empty {
    padding: 40px 0;
    
    p {
      margin-top: 16px;
      color: #909399;
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    
    .header-actions {
      width: 100%;
      
      .el-button {
        width: 100%;
      }
    }
  }
  
  .module-progress .progress-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .level-selector .level-tabs {
    justify-content: center;
    
    .level-tab {
      min-width: 60px;
      padding: 12px 16px;
      
      .level-number {
        font-size: 20px;
      }
    }
  }
  
  .current-level-info .level-header .level-progress {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}
</style>
