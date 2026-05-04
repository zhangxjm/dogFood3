<template>
  <div class="fill-survey-container">
    <el-card v-loading="loading" class="survey-card">
      <template v-if="survey" #header>
        <div class="survey-header">
          <h2 class="survey-title">{{ survey.title }}</h2>
          <p v-if="survey.description" class="survey-desc">{{ survey.description }}</p>
        </div>
      </template>

      <el-empty v-else-if="!loading && error" :description="error" />

      <div v-else-if="survey && questions" class="question-form">
        <el-form :model="answerForm" label-position="top">
          <div
            v-for="(question, index) in questions"
            :key="question.order"
            class="question-item"
          >
            <div class="question-header">
              <span class="question-number">第{{ question.order }}题</span>
              <span class="required-star" v-if="question.required">*</span>
              <el-tag :type="getQuestionType(question.type).type" size="small">
                {{ getQuestionType(question.type).label }}
              </el-tag>
            </div>
            
            <div class="question-title">{{ question.title }}</div>

            <div class="question-content">
              <div v-if="question.type === 'single'" class="options-group">
                <el-radio-group v-model="answerForm.answers[question.order]">
                  <el-radio
                    v-for="option in question.options"
                    :key="option.label"
                    :label="option.label"
                    class="option-radio"
                  >
                    <span class="option-label">{{ option.label }}.</span>
                    <span class="option-content">{{ option.content }}</span>
                  </el-radio>
                </el-radio-group>
              </div>

              <div v-else-if="question.type === 'multiple'" class="options-group">
                <el-checkbox-group v-model="answerForm.answers[question.order]">
                  <el-checkbox
                    v-for="option in question.options"
                    :key="option.label"
                    :label="option.label"
                    class="option-checkbox"
                  >
                    <span class="option-label">{{ option.label }}.</span>
                    <span class="option-content">{{ option.content }}</span>
                  </el-checkbox>
                </el-checkbox-group>
              </div>

              <div v-else-if="question.type === 'fill'" class="fill-group">
                <el-input
                  v-model="answerForm.answers[question.order]"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入您的回答..."
                  maxlength="500"
                  show-word-limit
                />
              </div>
            </div>
          </div>
        </el-form>

        <div class="form-actions">
          <el-button type="primary" size="large" @click="handleSubmit" :loading="submitting">
            提交问卷
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPublicSurvey, submitAnswer } from '@/api/survey'

const route = useRoute()

const loading = ref(false)
const submitting = ref(false)
const survey = ref(null)
const questions = ref([])
const error = ref('')

const answerForm = reactive({
  surveyId: null,
  respondentName: '',
  answers: {}
})

const getQuestionType = (type) => {
  const types = {
    single: { label: '单选题', type: 'primary' },
    multiple: { label: '多选题', type: 'success' },
    fill: { label: '填空题', type: 'warning' }
  }
  return types[type] || { label: '未知', type: 'info' }
}

const loadSurvey = async () => {
  loading.value = true
  error.value = ''
  try {
    const surveyId = route.params.id
    answerForm.surveyId = surveyId
    
    const res = await getPublicSurvey(surveyId)
    survey.value = res.data
    
    if (res.data.questions) {
      questions.value = JSON.parse(res.data.questions)
      questions.value.sort((a, b) => a.order - b.order)
      
      questions.value.forEach(q => {
        if (q.type === 'multiple') {
          answerForm.answers[q.order] = []
        } else {
          answerForm.answers[q.order] = ''
        }
      })
    }
  } catch (error) {
    console.error(error)
    error.value = '问卷不存在或已关闭'
  } finally {
    loading.value = false
  }
}

const validateAnswers = () => {
  for (const question of questions.value) {
    if (!question.required) continue
    
    const answer = answerForm.answers[question.order]
    
    if (answer === undefined || answer === null || answer === '') {
      ElMessage.warning(`第${question.order}题为必填项`)
      return false
    }
    
    if (Array.isArray(answer) && answer.length === 0) {
      ElMessage.warning(`第${question.order}题为必填项`)
      return false
    }
  }
  return true
}

const handleSubmit = async () => {
  if (!validateAnswers()) return
  
  await ElMessageBox.confirm('确定要提交问卷吗？提交后无法修改。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).catch(() => {
    throw new Error('取消提交')
  })
  
  submitting.value = true
  try {
    await submitAnswer(answerForm)
    ElMessage.success('提交成功！感谢您的参与。')
    
    questions.value.forEach(q => {
      if (q.type === 'multiple') {
        answerForm.answers[q.order] = []
      } else {
        answerForm.answers[q.order] = ''
      }
    })
  } catch (error) {
    console.error(error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadSurvey()
})
</script>

<style scoped>
.fill-survey-container {
  min-height: 100vh;
  padding: 40px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  justify-content: center;
}

.survey-card {
  max-width: 800px;
  width: 100%;
}

.survey-header {
  text-align: center;
}

.survey-title {
  margin: 0 0 10px 0;
  color: #303133;
}

.survey-desc {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.question-form {
  margin-top: 20px;
}

.question-item {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.question-number {
  font-weight: bold;
  color: #409eff;
}

.required-star {
  color: #f56c6c;
  font-weight: bold;
}

.question-title {
  font-size: 16px;
  color: #303133;
  margin-bottom: 16px;
  font-weight: 500;
}

.question-content {
  margin-left: 10px;
}

.options-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-radio,
.option-checkbox {
  margin: 0;
  padding: 8px 12px;
  background: #fff;
  border-radius: 4px;
  transition: all 0.3s;
}

.option-radio:hover,
.option-checkbox:hover {
  background: #ecf5ff;
}

.option-label {
  color: #409eff;
  font-weight: bold;
  margin-right: 5px;
}

.option-content {
  color: #303133;
}

.fill-group {
  max-width: 600px;
}

.form-actions {
  margin-top: 30px;
  text-align: center;
}
</style>
