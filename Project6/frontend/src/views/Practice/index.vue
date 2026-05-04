<template>
  <div class="practice-page">
    <el-card v-if="!currentError && !finished">
      <template #header>
        <div class="card-header flex-between">
          <span>错题重做</span>
          <el-button type="primary" link @click="goBack">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
        </div>
      </template>

      <div class="practice-config">
        <el-form :inline="true" :model="config">
          <el-form-item label="选择学科">
            <el-select v-model="config.subject_id" placeholder="全部学科" clearable>
              <el-option v-for="s in subjects" :key="s.id" :label="s.name" :value="s.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="练习范围">
            <el-radio-group v-model="config.scope">
              <el-radio value="all">全部错题</el-radio>
              <el-radio value="need_review">待复习</el-radio>
              <el-radio value="weak">薄弱知识点</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="startPractice" :loading="loading">
              开始练习
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <el-card v-if="currentError && !finished">
      <template #header>
        <div class="card-header flex-between">
          <span>错题练习 ({{ currentIndex + 1 }}/{{ totalCount }})</span>
          <div class="header-actions">
            <el-button type="primary" link @click="toggleShowAnswer">
              <el-icon><View /></el-icon>
              {{ showAnswer ? '隐藏答案' : '显示答案' }}
            </el-button>
            <el-button type="primary" link @click="goBack">
              <el-icon><ArrowLeft /></el-icon> 退出
            </el-button>
          </div>
        </div>
      </template>

      <div class="practice-content">
        <div class="question-header flex-between mb-20">
          <div class="question-tags">
            <el-tag v-if="currentError.subject_name" :color="currentError.subject_color || '#409eff'" size="small" effect="light">
              {{ currentError.subject_name }}
            </el-tag>
            <el-tag :type="getDifficultyType(currentError.difficulty)" size="small">
              {{ getDifficultyText(currentError.difficulty) }}
            </el-tag>
          </div>
          <div class="mastery-info">
            掌握度:
            <el-rate
              v-model="currentError.master_level"
              :max="10"
              disabled
              show-score
              text-color="#409eff"
              score-template="{value}/10"
              :size="14"
            />
          </div>
        </div>

        <div class="question-title mb-15">
          <h3>{{ currentError.title }}</h3>
        </div>

        <div class="question-section mb-20">
          <div class="section-label">题目内容</div>
          <div class="section-content">
            <p class="content-text">{{ currentError.question_content }}</p>
          </div>
        </div>

        <el-collapse-transition>
          <div v-show="showAnswer">
            <div class="answer-section mb-20">
              <div class="section-label">正确答案</div>
              <div class="section-content answer-content">
                <p class="content-text">{{ currentError.answer_content }}</p>
              </div>
            </div>

            <div class="analysis-section mb-20" v-if="currentError.analysis_content">
              <div class="section-label">答案解析</div>
              <div class="section-content">
                <p class="content-text">{{ currentError.analysis_content }}</p>
              </div>
            </div>
          </div>
        </el-collapse-transition>

        <div class="submit-section" v-if="showAnswer">
          <el-divider />
          <div class="submit-actions flex-center">
            <el-button type="success" size="large" @click="submitAnswer('correct')">
              <el-icon><Check /></el-icon> 答对了
            </el-button>
            <el-button type="danger" size="large" @click="submitAnswer('wrong')">
              <el-icon><Close /></el-icon> 答错了
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <el-card v-if="finished">
      <template #header>
        <div class="card-header flex-center">
          <span>练习完成</span>
        </div>
      </template>

      <div class="finished-content text-center p-20">
        <el-icon class="success-icon" :size="80"><CircleCheckFilled /></el-icon>
        <h2 class="mb-20">练习完成！</h2>

        <el-row :gutter="30" class="mb-30">
          <el-col :span="8">
            <div class="stat-item">
              <div class="stat-value text-primary">{{ practiceResults.total }}</div>
              <div class="stat-label">总题数</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-item">
              <div class="stat-value text-success">{{ practiceResults.correct }}</div>
              <div class="stat-label">答对</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="stat-item">
              <div class="stat-value text-danger">{{ practiceResults.wrong }}</div>
              <div class="stat-label">答错</div>
            </div>
          </el-col>
        </el-row>

        <div class="accuracy mb-30">
          <span class="text-secondary">正确率: </span>
          <span class="accuracy-value text-primary">
            {{ practiceResults.total > 0 ? Math.round((practiceResults.correct / practiceResults.total) * 100) : 0 }}%
          </span>
        </div>

        <div class="finished-actions">
          <el-button type="primary" size="large" @click="restartPractice">
            <el-icon><Refresh /></el-icon> 重新练习
          </el-button>
          <el-button size="large" @click="goBack">
            <el-icon><ArrowLeft /></el-icon> 返回
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSubjects, getErrorBooks, getErrorBookDetail, submitReview } from '@/api/error'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const subjects = ref([])
const currentError = ref(null)
const currentIndex = ref(0)
const totalCount = ref(0)
const showAnswer = ref(false)
const finished = ref(false)

const config = reactive({
  subject_id: null,
  scope: 'all'
})

const practiceResults = reactive({
  total: 0,
  correct: 0,
  wrong: 0
})

const practiceQueue = ref([])

const fetchSubjects = async () => {
  try {
    const res = await getSubjects()
    if (res.code === 200) {
      subjects.value = res.data || []
    }
  } catch (error) {
    console.error('获取学科失败:', error)
  }
}

const startPractice = async () => {
  loading.value = true
  try {
    const params = {
      page: 1,
      page_size: 1000
    }
    
    if (config.subject_id) {
      params.subject_id = config.subject_id
    }
    
    if (config.scope === 'need_review') {
      params.need_review = true
    }
    
    const res = await getErrorBooks(params)
    if (res.code === 200) {
      practiceQueue.value = res.data.results || []
      totalCount.value = practiceQueue.value.length
      practiceResults.total = totalCount.value
      
      if (totalCount.value === 0) {
        ElMessage.warning('暂无错题可练习')
        return
      }
      
      if (route.query.id) {
        const specificError = practiceQueue.value.find(item => item.id == route.query.id)
        if (specificError) {
          practiceQueue.value = [specificError]
          totalCount.value = 1
          practiceResults.total = 1
        }
      }
      
      currentIndex.value = 0
      await loadCurrentError()
    }
  } catch (error) {
    console.error('开始练习失败:', error)
  } finally {
    loading.value = false
  }
}

const loadCurrentError = async () => {
  if (currentIndex.value < practiceQueue.value.length) {
    const errorId = practiceQueue.value[currentIndex.value].id
    try {
      const res = await getErrorBookDetail(errorId)
      if (res.code === 200) {
        currentError.value = res.data
        showAnswer.value = false
      }
    } catch (error) {
      console.error('加载错题失败:', error)
    }
  }
}

const toggleShowAnswer = () => {
  showAnswer.value = !showAnswer.value
}

const submitAnswer = async (result) => {
  if (!currentError.value) return
  
  try {
    const res = await submitReview(currentError.value.id, { result })
    if (res.code === 200) {
      if (result === 'correct') {
        practiceResults.correct++
        ElMessage.success('太棒了！继续加油！')
      } else {
        practiceResults.wrong++
        ElMessage.warning('没关系，多练习几次就会了！')
      }
      
      if (currentIndex.value < practiceQueue.value.length - 1) {
        currentIndex.value++
        await loadCurrentError()
      } else {
        finished.value = true
      }
    }
  } catch (error) {
    console.error('提交答案失败:', error)
  }
}

const restartPractice = () => {
  currentIndex.value = 0
  practiceResults.correct = 0
  practiceResults.wrong = 0
  finished.value = false
  showAnswer.value = false
  currentError.value = null
  practiceQueue.value = []
}

const getDifficultyType = (difficulty) => {
  const types = {
    easy: 'success',
    medium: 'warning',
    hard: 'danger'
  }
  return types[difficulty] || 'info'
}

const getDifficultyText = (difficulty) => {
  const texts = {
    easy: '简单',
    medium: '中等',
    hard: '困难'
  }
  return texts[difficulty] || '未知'
}

const goBack = () => {
  router.push('/error-books')
}

onMounted(() => {
  fetchSubjects()
  
  if (route.query.id) {
    startPractice()
  }
})
</script>

<style lang="scss" scoped>
.practice-page {
  .card-header {
    font-weight: 600;
    font-size: 16px;

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .practice-config {
    .el-form {
      flex-wrap: wrap;
    }
  }

  .practice-content {
    .question-header {
      .question-tags {
        display: flex;
        gap: 10px;
      }

      .mastery-info {
        display: flex;
        align-items: center;
        gap: 5px;
        font-size: 14px;
      }
    }

    .question-title {
      h3 {
        font-size: 18px;
        color: #303133;
        margin: 0;
      }
    }

    .section-label {
      font-size: 14px;
      font-weight: 600;
      color: #606266;
      margin-bottom: 10px;
    }

    .section-content {
      padding: 15px;
      background: #fafafa;
      border-radius: 8px;
      border-left: 4px solid #409eff;

      &.answer-content {
        border-left-color: #67c23a;
      }

      .content-text {
        white-space: pre-wrap;
        line-height: 1.8;
        color: #303133;
        margin: 0;
      }
    }

    .submit-actions {
      gap: 20px;
      padding-top: 10px;
    }
  }

  .finished-content {
    .success-icon {
      color: #67c23a;
    }

    h2 {
      font-size: 24px;
      color: #303133;
    }

    .stat-item {
      padding: 20px;
      background: #f5f7fa;
      border-radius: 8px;

      .stat-value {
        font-size: 32px;
        font-weight: 600;
      }

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 5px;
      }
    }

    .accuracy {
      font-size: 16px;

      .accuracy-value {
        font-size: 32px;
        font-weight: 600;
      }
    }

    .finished-actions {
      display: flex;
      justify-content: center;
      gap: 15px;
    }
  }

  .mb-15 {
    margin-bottom: 15px;
  }

  .mb-20 {
    margin-bottom: 20px;
  }

  .mb-30 {
    margin-bottom: 30px;
  }

  .p-20 {
    padding: 20px;
  }
}
</style>
