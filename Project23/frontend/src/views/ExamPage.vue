<template>
  <div class="exam-page">
    <div v-loading="loading" class="exam-container">
      <el-alert
        v-if="examRecord?.status === 'SUBMITTED' || examRecord?.status === 'GRADED'"
        title="考试已提交"
        type="info"
        :closable="false"
        show-icon
      >
        <template #default>
          <el-button type="primary" link @click="goToResult">
            查看考试结果
          </el-button>
        </template>
      </el-alert>

      <div v-else class="exam-wrapper">
        <div class="exam-header">
          <div class="paper-info">
            <h2 class="paper-name">{{ examRecord?.paperName || examPaper?.paperName }}</h2>
            <div class="paper-stats">
              <span class="stat-item">总分：{{ examPaper?.totalScore || 0 }}分</span>
              <span class="stat-item">及格分：{{ examPaper?.passScore || 0 }}分</span>
              <span class="stat-item">题目数：{{ questions.length }}道</span>
            </div>
          </div>
          <div class="exam-timer">
            <div class="timer-label">剩余时间</div>
            <div class="timer-value" :class="{ 'time-warning': timeLeft < 300 }">
              {{ formatTime(timeLeft) }}
            </div>
            <el-progress 
              :percentage="timePercentage" 
              :color="timeColor"
              :stroke-width="6"
              style="width: 150px; margin-top: 8px;"
            />
          </div>
        </div>

        <el-divider />

        <div class="exam-content">
          <div class="question-nav">
            <div class="nav-header">题目导航</div>
            <div class="nav-grid">
              <div 
                v-for="(q, index) in questions" 
                :key="q.id"
                class="nav-item"
                :class="{
                  'active': currentIndex === index,
                  'answered': userAnswers[q.id],
                  'flagged': flaggedQuestions.includes(q.id)
                }"
                @click="goToQuestion(index)"
              >
                <span class="nav-num">{{ index + 1 }}</span>
                <el-tag v-if="flaggedQuestions.includes(q.id)" class="flag-tag" size="small" type="danger">标</el-tag>
              </div>
            </div>
            <div class="nav-legend">
              <div class="legend-item">
                <span class="legend-dot answered"></span>
                <span>已答</span>
              </div>
              <div class="legend-item">
                <span class="legend-dot unanswered"></span>
                <span>未答</span>
              </div>
              <div class="legend-item">
                <span class="legend-dot flagged"></span>
                <span>标记</span>
              </div>
            </div>
            <div class="nav-stats">
              <span>已答：{{ answeredCount }} / {{ questions.length }}</span>
            </div>
          </div>

          <div class="question-area">
            <div v-if="currentQuestion" class="question-card">
              <div class="question-header">
                <div class="question-type">
                  <el-tag :type="getQuestionTypeTag(currentQuestion.questionType)">
                    {{ getQuestionTypeText(currentQuestion.questionType) }}
                  </el-tag>
                  <span class="question-score">({{ currentQuestion.score }}分)</span>
                </div>
                <div class="question-actions">
                  <el-button 
                    :type="flaggedQuestions.includes(currentQuestion.id) ? 'danger' : ''"
                    text
                    @click="toggleFlag"
                  >
                    <el-icon><Flag /></el-icon>
                    {{ flaggedQuestions.includes(currentQuestion.id) ? '取消标记' : '标记此题' }}
                  </el-button>
                </div>
              </div>

              <div class="question-content">
                <div class="question-index">
                  <span class="index-num">{{ currentIndex + 1 }}.</span>
                </div>
                <div class="question-text">{{ currentQuestion.content }}</div>
              </div>

              <div class="question-options">
                <template v-if="currentQuestion.questionType === 'JUDGE'">
                  <el-radio-group v-model="currentAnswer">
                    <el-radio label="对">对</el-radio>
                    <el-radio label="错">错</el-radio>
                  </el-radio-group>
                </template>
                <template v-else-if="currentQuestion.questionType === 'MULTIPLE'">
                  <el-checkbox-group v-model="currentAnswerArray">
                    <div class="option-item" v-if="currentQuestion.optionA">
                      <el-checkbox label="A">A. {{ currentQuestion.optionA }}</el-checkbox>
                    </div>
                    <div class="option-item" v-if="currentQuestion.optionB">
                      <el-checkbox label="B">B. {{ currentQuestion.optionB }}</el-checkbox>
                    </div>
                    <div class="option-item" v-if="currentQuestion.optionC">
                      <el-checkbox label="C">C. {{ currentQuestion.optionC }}</el-checkbox>
                    </div>
                    <div class="option-item" v-if="currentQuestion.optionD">
                      <el-checkbox label="D">D. {{ currentQuestion.optionD }}</el-checkbox>
                    </div>
                  </el-checkbox-group>
                  <div class="multi-tip">
                    <el-tag size="small" type="info">此题为多选题，请选择所有正确答案</el-tag>
                  </div>
                </template>
                <template v-else>
                  <el-radio-group v-model="currentAnswer">
                    <div class="option-item" v-if="currentQuestion.optionA">
                      <el-radio label="A">A. {{ currentQuestion.optionA }}</el-radio>
                    </div>
                    <div class="option-item" v-if="currentQuestion.optionB">
                      <el-radio label="B">B. {{ currentQuestion.optionB }}</el-radio>
                    </div>
                    <div class="option-item" v-if="currentQuestion.optionC">
                      <el-radio label="C">C. {{ currentQuestion.optionC }}</el-radio>
                    </div>
                    <div class="option-item" v-if="currentQuestion.optionD">
                      <el-radio label="D">D. {{ currentQuestion.optionD }}</el-radio>
                    </div>
                  </el-radio-group>
                </template>
              </div>
            </div>

            <div class="question-footer">
              <el-button 
                :disabled="currentIndex === 0"
                @click="prevQuestion"
              >
                <el-icon><ArrowLeft /></el-icon>
                上一题
              </el-button>
              <el-button 
                type="primary"
                :disabled="currentIndex === questions.length - 1"
                @click="nextQuestion"
              >
                下一题
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </div>
        </div>

        <div class="exam-footer">
          <div class="footer-actions">
            <el-button 
              type="warning"
              size="large"
              @click="handleSaveAnswer"
            >
              <el-icon><Upload /></el-icon>
              保存答案
            </el-button>
            <el-button 
              type="danger"
              size="large"
              @click="handleSubmitExam"
            >
              <el-icon><Check /></el-icon>
              提交试卷
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Flag, ArrowLeft, ArrowRight, Upload, Check } from '@element-plus/icons-vue'
import { getExamRecordById, getExamPaperByIdPublic, saveAnswer, submitExam } from '@/api/exam'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const examRecord = ref(null)
const examPaper = ref(null)
const questions = ref([])
const currentIndex = ref(0)
const userAnswers = ref({})
const flaggedQuestions = ref([])
const timeLeft = ref(0)
const timer = ref(null)

const currentQuestion = computed(() => questions.value[currentIndex.value] || null)

const currentAnswer = computed({
  get: () => {
    const q = currentQuestion.value
    if (!q) return ''
    const answer = userAnswers.value[q.id]
    if (q.questionType === 'MULTIPLE') {
      return answer || ''
    }
    return answer || ''
  },
  set: (val) => {
    const q = currentQuestion.value
    if (q) {
      userAnswers.value[q.id] = val
    }
  }
})

const currentAnswerArray = computed({
  get: () => {
    const q = currentQuestion.value
    if (!q || q.questionType !== 'MULTIPLE') return []
    const answer = userAnswers.value[q.id]
    return answer ? answer.split(',').filter(Boolean) : []
  },
  set: (val) => {
    const q = currentQuestion.value
    if (q && q.questionType === 'MULTIPLE') {
      userAnswers.value[q.id] = val.sort().join(',')
    }
  }
})

const answeredCount = computed(() => {
  return Object.keys(userAnswers.value).filter(key => userAnswers.value[key]).length
})

const timePercentage = computed(() => {
  if (!examPaper.value || !examPaper.value.duration) return 0
  const total = examPaper.value.duration * 60
  return Math.round((timeLeft.value / total) * 100)
})

const timeColor = computed(() => {
  if (timeLeft.value < 300) return '#f56c6c'
  if (timeLeft.value < 600) return '#e6a23c'
  return '#67c23a'
})

const formatTime = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  if (hours > 0) {
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
  }
  return `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const getQuestionTypeTag = (type) => {
  switch (type) {
    case 'SINGLE': return ''
    case 'MULTIPLE': return 'warning'
    case 'JUDGE': return 'info'
    default: return ''
  }
}

const getQuestionTypeText = (type) => {
  switch (type) {
    case 'SINGLE': return '单选题'
    case 'MULTIPLE': return '多选题'
    case 'JUDGE': return '判断题'
    default: return type
  }
}

const getExamData = async () => {
  loading.value = true
  try {
    const recordId = route.params.recordId
    const recordRes = await getExamRecordById(recordId)
    examRecord.value = recordRes.data

    if (examRecord.value.paperId) {
      const paperRes = await getExamPaperByIdPublic(examRecord.value.paperId)
      examPaper.value = paperRes.data

      if (examPaper.value.duration) {
        const startTime = new Date(examRecord.value.startTime).getTime()
        const now = Date.now()
        const elapsed = Math.floor((now - startTime) / 1000)
        const total = examPaper.value.duration * 60
        timeLeft.value = Math.max(0, total - elapsed)
      }
    }
  } catch (error) {
    ElMessage.error('获取考试信息失败')
  } finally {
    loading.value = false
  }
}

const goToQuestion = (index) => {
  currentIndex.value = index
}

const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
  }
}

const nextQuestion = () => {
  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
  }
}

const toggleFlag = () => {
  const q = currentQuestion.value
  if (!q) return
  const idx = flaggedQuestions.value.indexOf(q.id)
  if (idx > -1) {
    flaggedQuestions.value.splice(idx, 1)
  } else {
    flaggedQuestions.value.push(q.id)
  }
}

const handleSaveAnswer = async () => {
  try {
    const recordId = route.params.recordId
    for (const questionId in userAnswers.value) {
      if (userAnswers.value[questionId]) {
        await saveAnswer(recordId, {
          questionId: parseInt(questionId),
          userAnswer: userAnswers.value[questionId]
        })
      }
    }
    ElMessage.success('答案已保存')
  } catch (error) {
    ElMessage.error('保存答案失败')
  }
}

const handleSubmitExam = async () => {
  try {
    const unanswered = questions.value.length - answeredCount.value
    let message = '确定提交试卷吗？'
    if (unanswered > 0) {
      message = `您还有 ${unanswered} 道题未作答，确定提交试卷吗？`
    }

    await ElMessageBox.confirm(message, '提交确认', {
      confirmButtonText: '确定提交',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await handleSaveAnswer()
    const recordId = route.params.recordId
    await submitExam(recordId)
    ElMessage.success('试卷提交成功')
    router.push(`/exam-result/${recordId}`)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('提交失败')
    }
  }
}

const goToResult = () => {
  router.push(`/exam-result/${route.params.recordId}`)
}

const startTimer = () => {
  timer.value = setInterval(() => {
    if (timeLeft.value > 0) {
      timeLeft.value--
      if (timeLeft.value === 0) {
        ElMessage.warning('考试时间到，正在自动提交...')
        handleSubmitExam()
      } else if (timeLeft.value === 300) {
        ElMessage.warning('考试剩余5分钟，请及时完成并提交')
      }
    }
  }, 1000)
}

onMounted(() => {
  getExamData()
  startTimer()
})

onUnmounted(() => {
  if (timer.value) {
    clearInterval(timer.value)
  }
})
</script>

<style scoped lang="scss">
.exam-page {
  padding: 20px;
}

.exam-container {
  min-height: 600px;
}

.exam-wrapper {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;

  .paper-info {
    .paper-name {
      font-size: 20px;
      font-weight: bold;
      margin: 0 0 12px 0;
      color: #303133;
    }

    .paper-stats {
      display: flex;
      gap: 20px;

      .stat-item {
        font-size: 14px;
        color: #606266;
      }
    }
  }

  .exam-timer {
    text-align: right;

    .timer-label {
      font-size: 12px;
      color: #909399;
      margin-bottom: 4px;
    }

    .timer-value {
      font-size: 28px;
      font-weight: bold;
      font-family: 'Courier New', monospace;
      color: #409eff;

      &.time-warning {
        color: #f56c6c;
        animation: pulse 1s infinite;
      }
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.exam-content {
  display: flex;
  gap: 20px;
}

.question-nav {
  width: 220px;
  flex-shrink: 0;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 16px;

  .nav-header {
    font-size: 14px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 12px;
  }

  .nav-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 8px;
  }

  .nav-item {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
    cursor: pointer;
    position: relative;
    font-size: 14px;
    transition: all 0.2s;

    &:hover {
      border-color: #409eff;
      color: #409eff;
    }

    &.active {
      background: #409eff;
      border-color: #409eff;
      color: #fff;
    }

    &.answered {
      background: #67c23a;
      border-color: #67c23a;
      color: #fff;

      &.active {
        background: #409eff;
        border-color: #409eff;
      }
    }

    &.flagged {
      border-color: #f56c6c;
    }

    .flag-tag {
      position: absolute;
      top: -6px;
      right: -6px;
      padding: 0 4px;
    }
  }

  .nav-legend {
    margin-top: 16px;
    display: flex;
    flex-wrap: wrap;
    gap: 12px;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 12px;
      color: #606266;

      .legend-dot {
        width: 14px;
        height: 14px;
        border-radius: 2px;
        border: 1px solid #dcdfe6;

        &.answered {
          background: #67c23a;
          border-color: #67c23a;
        }

        &.flagged {
          background: #f56c6c;
          border-color: #f56c6c;
        }
      }
    }
  }

  .nav-stats {
    margin-top: 12px;
    font-size: 13px;
    color: #909399;
    text-align: center;
  }
}

.question-area {
  flex: 1;
  min-height: 400px;
}

.question-card {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 24px;
  min-height: 350px;

  .question-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    .question-type {
      display: flex;
      align-items: center;
      gap: 8px;

      .question-score {
        font-size: 14px;
        color: #f56c6c;
        font-weight: bold;
      }
    }
  }

  .question-content {
    display: flex;
    gap: 8px;
    margin-bottom: 24px;

    .question-index {
      .index-num {
        font-size: 16px;
        font-weight: bold;
        color: #303133;
      }
    }

    .question-text {
      flex: 1;
      font-size: 16px;
      line-height: 1.8;
      color: #303133;
    }
  }

  .question-options {
    .option-item {
      margin-bottom: 12px;

      :deep(.el-radio),
      :deep(.el-checkbox) {
        font-size: 15px;
        line-height: 1.6;
      }
    }

    .multi-tip {
      margin-top: 16px;
    }
  }
}

.question-footer {
  margin-top: 24px;
  display: flex;
  justify-content: space-between;
}

.exam-footer {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;

  .footer-actions {
    display: flex;
    justify-content: flex-end;
    gap: 16px;
  }
}
</style>
