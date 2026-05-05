<template>
  <div class="exam-result">
    <div v-loading="loading" class="result-container">
      <el-card shadow="never" class="result-card">
        <div class="result-header">
          <div class="result-icon" :class="isPassed ? 'pass' : 'fail'">
            <el-icon v-if="isPassed"><CircleCheckFilled /></el-icon>
            <el-icon v-else><CircleCloseFilled /></el-icon>
          </div>
          <div class="result-info">
            <h2 class="paper-name">{{ examRecord?.paperName }}</h2>
            <div class="result-status">
              <el-tag :type="isPassed ? 'success' : 'danger'" size="large">
                {{ isPassed ? '恭喜，考试通过！' : '很遗憾，考试未通过' }}
              </el-tag>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="score-section">
          <div class="score-main">
            <div class="score-label">您的得分</div>
            <div class="score-value" :class="isPassed ? 'pass' : 'fail'">
              {{ examRecord?.totalScore || 0 }}
            </div>
            <div class="score-unit">分</div>
          </div>
          <div class="score-info">
            <div class="info-row">
              <span class="info-label">总分：</span>
              <span class="info-value">{{ examRecord?.passScore ? (examRecord.totalScore * 100 / (examRecord.isPassed ? examRecord.passScore * 1.67 : 1)) : 100 }}分</span>
            </div>
            <div class="info-row">
              <span class="info-label">及格分：</span>
              <span class="info-value highlight">{{ examRecord?.passScore || 60 }}分</span>
            </div>
            <div class="info-row">
              <span class="info-label">用时：</span>
              <span class="info-value">{{ examRecord?.duration || 0 }}分钟</span>
            </div>
            <div class="info-row">
              <span class="info-label">提交时间：</span>
              <span class="info-value">{{ formatTime(examRecord?.submitTime) }}</span>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="stats-section">
          <el-row :gutter="24">
            <el-col :span="6">
              <el-statistic title="答对题数" :value="correctCount">
                <template #suffix>题</template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="答错题数" :value="wrongCount">
                <template #suffix>题</template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="正确率" :value="accuracy" :precision="1">
                <template #suffix>%</template>
              </el-statistic>
            </el-col>
            <el-col :span="6">
              <el-statistic title="总题数" :value="totalQuestions">
                <template #suffix>题</template>
              </el-statistic>
            </el-col>
          </el-row>
        </div>

        <el-divider />

        <div class="actions-section">
          <el-button type="primary" size="large" @click="goToExamList">
            <el-icon><List /></el-icon>
            考试列表
          </el-button>
          <el-button size="large" @click="goToMyExams">
            <el-icon><Document /></el-icon>
            我的考试
          </el-button>
          <el-button size="large" @click="goHome">
            <el-icon><HomeFilled /></el-icon>
            返回首页
          </el-button>
        </div>
      </el-card>

      <el-card shadow="never" class="detail-card">
        <template #header>
          <span class="card-header-title">答题详情</span>
        </template>

        <el-tabs v-model="activeTab">
          <el-tab-pane label="全部" name="all">
            <render-answer-list :list="userAnswers" />
          </el-tab-pane>
          <el-tab-pane label="答对" name="correct">
            <render-answer-list :list="correctAnswers" />
          </el-tab-pane>
          <el-tab-pane label="答错" name="wrong">
            <render-answer-list :list="wrongAnswers" />
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, defineComponent, h } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElTag, ElCard, ElEmpty } from 'element-plus'
import { CircleCheckFilled, CircleCloseFilled, List, Document, HomeFilled } from '@element-plus/icons-vue'
import { getExamRecordById, getExamRecordDetail } from '@/api/exam'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const examRecord = ref(null)
const userAnswers = ref([])
const activeTab = ref('all')

const isPassed = computed(() => examRecord.value?.isPassed === 1)

const correctAnswers = computed(() => {
  return userAnswers.value.filter(item => item.isCorrect === 1)
})

const wrongAnswers = computed(() => {
  return userAnswers.value.filter(item => item.isCorrect !== 1)
})

const correctCount = computed(() => correctAnswers.value.length)
const wrongCount = computed(() => wrongAnswers.value.length)
const totalQuestions = computed(() => userAnswers.value.length)

const accuracy = computed(() => {
  if (totalQuestions.value === 0) return 0
  return (correctCount.value / totalQuestions.value) * 100
})

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm:ss')
}

const getResultData = async () => {
  loading.value = true
  try {
    const id = route.params.recordId
    const recordRes = await getExamRecordById(id)
    examRecord.value = recordRes.data

    try {
      const detailRes = await getExamRecordDetail(id)
      userAnswers.value = detailRes.data?.userAnswers || detailRes.data || []
    } catch (e) {
      console.error('获取答题详情失败:', e)
    }
  } catch (error) {
    ElMessage.error('获取考试结果失败')
  } finally {
    loading.value = false
  }
}

const goToExamList = () => {
  router.push('/exams')
}

const goToMyExams = () => {
  router.push('/my-exams')
}

const goHome = () => {
  router.push('/courses')
}

const getQuestionTypeText = (type) => {
  switch (type) {
    case 'SINGLE': return '单选'
    case 'MULTIPLE': return '多选'
    case 'JUDGE': return '判断'
    default: return type
  }
}

const RenderAnswerList = defineComponent({
  props: {
    list: { type: Array, default: () => [] }
  },
  setup(props) {
    if (props.list.length === 0) {
      return () => h(ElEmpty, { description: '暂无答题数据' })
    }

    return () => h('div', { class: 'answer-list' }, [
      ...props.list.map((item, index) => h(ElCard, {
        key: item.id || index,
        class: 'answer-item-card',
        shadow: 'never'
      }, {
        default: () => h('div', { class: 'answer-item' }, [
          h('div', { class: 'answer-header' }, [
            h('div', { class: 'answer-title' }, [
              h(ElTag, { 
                type: item.isCorrect === 1 ? 'success' : 'danger',
                size: 'small'
              }, item.isCorrect === 1 ? '答对' : '答错'),
              h('span', { class: 'question-index' }, `${index + 1}. `),
              h(ElTag, { type: 'info', size: 'small' }, getQuestionTypeText(item.questionType)),
              h('span', { class: 'score-info' }, `(${item.score}分)`)
            ]),
            h('div', { class: 'answer-score' }, [
              h('span', { 
                class: ['score-label', item.isCorrect === 1 ? 'correct' : 'wrong'] 
              }, item.isCorrect === 1 ? `+${item.score}` : '+0')
            ])
          ]),
          h('div', { class: 'answer-content' }, [
            h('div', { class: 'question-text' }, item.content),
            item.optionA ? h('div', { class: 'option-row' }, `A. ${item.optionA}`) : null,
            item.optionB ? h('div', { class: 'option-row' }, `B. ${item.optionB}`) : null,
            item.optionC ? h('div', { class: 'option-row' }, `C. ${item.optionC}`) : null,
            item.optionD ? h('div', { class: 'option-row' }, `D. ${item.optionD}`) : null
          ]),
          h('div', { class: 'answer-result' }, [
            h('div', { class: 'result-row' }, [
              h('span', { class: 'result-label' }, '您的答案：'),
              h('span', { 
                class: ['result-value', item.isCorrect !== 1 ? 'wrong' : ''] 
              }, item.userAnswer || '未作答')
            ]),
            h('div', { class: 'result-row' }, [
              h('span', { class: 'result-label' }, '正确答案：'),
              h('span', { class: 'result-value correct' }, item.correctAnswer)
            ])
          ])
        ])
      }))
    ])
  }
})

onMounted(() => {
  getResultData()
})
</script>

<style scoped lang="scss">
.exam-result {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.result-container {
  max-width: 900px;
  margin: 0 auto;
}

.result-card {
  margin-bottom: 20px;

  .result-header {
    display: flex;
    align-items: center;
    gap: 24px;

    .result-icon {
      width: 80px;
      height: 80px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 48px;
      flex-shrink: 0;

      &.pass {
        background: #f0f9eb;
        color: #67c23a;
      }

      &.fail {
        background: #fef0f0;
        color: #f56c6c;
      }
    }

    .result-info {
      .paper-name {
        font-size: 20px;
        font-weight: bold;
        margin: 0 0 12px 0;
        color: #303133;
      }
    }
  }

  .score-section {
    display: flex;
    gap: 40px;
    align-items: flex-start;

    .score-main {
      text-align: center;
      min-width: 150px;

      .score-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 8px;
      }

      .score-value {
        font-size: 48px;
        font-weight: bold;
        display: inline-block;

        &.pass {
          color: #67c23a;
        }

        &.fail {
          color: #f56c6c;
        }
      }

      .score-unit {
        font-size: 16px;
        color: #909399;
      }
    }

    .score-info {
      flex: 1;

      .info-row {
        margin-bottom: 12px;
        font-size: 14px;

        .info-label {
          color: #909399;
        }

        .info-value {
          color: #606266;

          &.highlight {
            color: #409eff;
            font-weight: bold;
          }
        }
      }
    }
  }

  .actions-section {
    display: flex;
    gap: 12px;
    justify-content: center;
  }
}

.detail-card {
  .card-header-title {
    font-weight: bold;
    color: #303133;
  }

  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }

  .answer-list {
    .answer-item-card {
      margin-bottom: 16px;
      border: 1px solid #ebeef5;

      :deep(.el-card__body) {
        padding: 16px;
      }
    }

    .answer-item {
      .answer-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;

        .answer-title {
          display: flex;
          align-items: center;
          gap: 8px;

          .question-index {
            font-size: 15px;
            font-weight: bold;
            color: #303133;
          }

          .score-info {
            font-size: 13px;
            color: #909399;
          }
        }

        .answer-score {
          .score-label {
            font-size: 16px;
            font-weight: bold;

            &.correct {
              color: #67c23a;
            }

            &.wrong {
              color: #f56c6c;
            }
          }
        }
      }

      .answer-content {
        margin-bottom: 12px;
        padding: 12px;
        background: #f5f7fa;
        border-radius: 4px;

        .question-text {
          font-size: 14px;
          color: #303133;
          margin-bottom: 12px;
          line-height: 1.6;
        }

        .option-row {
          font-size: 13px;
          color: #606266;
          margin-bottom: 6px;
          padding-left: 8px;
        }
      }

      .answer-result {
        padding: 12px;
        background: #fffbe6;
        border-radius: 4px;

        .result-row {
          display: flex;
          margin-bottom: 8px;

          &:last-child {
            margin-bottom: 0;
          }

          .result-label {
            font-size: 14px;
            color: #909399;
            min-width: 80px;
          }

          .result-value {
            font-size: 14px;
            font-weight: bold;

            &.correct {
              color: #67c23a;
            }

            &.wrong {
              color: #f56c6c;
            }
          }
        }
      }
    }
  }
}
</style>
