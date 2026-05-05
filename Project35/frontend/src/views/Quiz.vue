<template>
  <div class="page-container">
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
      <h2 class="page-title">在线刷题</h2>
      <el-button type="primary" @click="initData" :loading="initLoading">
        初始化数据
      </el-button>
    </div>
    
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-select v-model="selectedCategory" placeholder="选择分类" style="width: 100%" @change="loadQuestions">
          <el-option label="全部" :value="null" />
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
      </el-col>
      <el-col :span="6">
        <el-button type="primary" @click="startQuiz" :disabled="questions.length === 0">
          开始刷题
        </el-button>
      </el-col>
    </el-row>
    
    <div v-if="!isQuizMode" style="text-align: center; padding: 60px 0;">
      <el-empty description="选择分类后点击开始刷题" />
    </div>
    
    <div v-else-if="currentQuestion">
      <div class="question-card">
        <div class="question-number">第 {{ currentIndex + 1 }} 题 / 共 {{ filteredQuestions.length }} 题</div>
        
        <span class="question-tag" :class="`tag-${currentQuestion.question_type}`">
          {{ getQuestionTypeLabel(currentQuestion.question_type) }}
        </span>
        <span v-if="currentQuestion.category_name" class="question-tag" style="background: #f4f4f5; color: #909399;">
          {{ currentQuestion.category_name }}
        </span>
        
        <div class="question-text">{{ currentQuestion.question_text }}</div>
        
        <div v-if="currentQuestion.options && currentQuestion.options.length > 0">
          <div
            v-for="(option, index) in currentQuestion.options"
            :key="index"
            class="option-item"
            :class="getOptionClass(index)"
            @click="selectOption(index)"
          >
            <span class="option-label">{{ String.fromCharCode(65 + index) }}</span>
            <span>{{ option }}</span>
          </div>
        </div>
        
        <div v-if="currentQuestion.question_type === 'judge'">
          <div
            class="option-item"
            :class="getJudgeClass('对')"
            @click="selectJudge('对')"
          >
            <span class="option-label">✓</span>
            <span>对</span>
          </div>
          <div
            class="option-item"
            :class="getJudgeClass('错')"
            @click="selectJudge('错')"
          >
            <span class="option-label">✗</span>
            <span>错</span>
          </div>
        </div>
        
        <div v-if="currentQuestion.question_type === 'blank'" style="margin-top: 16px;">
          <el-input
            v-model="userAnswer"
            placeholder="请输入答案"
            size="large"
            :disabled="showResult"
          />
        </div>
        
        <div v-if="showResult" class="result-info" :class="isCorrect ? 'result-correct' : 'result-wrong'">
          <el-text :type="isCorrect ? 'success' : 'danger'" style="font-size: 16px; font-weight: bold;">
            {{ isCorrect ? '✓ 回答正确！' : '✗ 回答错误！' }}
          </el-text>
          <div style="margin-top: 12px;">
            <el-text type="info">正确答案：</el-text>
            <el-text style="font-weight: bold;">{{ currentQuestion.correct_answer }}</el-text>
          </div>
          <div v-if="currentQuestion.explanation" class="explanation">
            <el-text type="info">解析：{{ currentQuestion.explanation }}</el-text>
          </div>
          <div style="margin-top: 16px;">
            <el-button v-if="!isCorrect" type="warning" @click="addToFavorite">
              添加到错题收藏
            </el-button>
          </div>
        </div>
        
        <div style="margin-top: 24px; display: flex; justify-content: space-between;">
          <el-button @click="prevQuestion" :disabled="currentIndex === 0">
            上一题
          </el-button>
          <div>
            <el-button v-if="!showResult" type="primary" @click="submitAnswer" :disabled="!userAnswer">
              提交答案
            </el-button>
            <el-button v-else type="primary" @click="nextQuestion">
              {{ currentIndex === filteredQuestions.length - 1 ? '完成' : '下一题' }}
            </el-button>
          </div>
        </div>
      </div>
      
      <el-card style="margin-top: 20px;">
        <template #header>
          <span>答题进度</span>
        </template>
        <el-progress
          :percentage="Math.round(((currentIndex + (showResult ? 1 : 0)) / filteredQuestions.length) * 100)"
          :stroke-width="20"
          :text-inside="true"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const categories = ref([])
const questions = ref([])
const selectedCategory = ref(null)
const isQuizMode = ref(false)
const currentIndex = ref(0)
const userAnswer = ref('')
const showResult = ref(false)
const isCorrect = ref(false)
const initLoading = ref(false)

const userId = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user).user_id : null
})

const filteredQuestions = computed(() => {
  if (!selectedCategory.value) return questions.value
  return questions.value.filter(q => q.category_id === selectedCategory.value)
})

const currentQuestion = computed(() => {
  return filteredQuestions.value[currentIndex.value] || null
})

const getQuestionTypeLabel = (type) => {
  const labels = {
    choice: '单选题',
    multiple: '多选题',
    judge: '判断题',
    blank: '填空题'
  }
  return labels[type] || type
}

const loadCategories = async () => {
  try {
    const res = await axios.get('/api/categories')
    categories.value = res.data
  } catch (err) {
    console.error('加载分类失败:', err)
  }
}

const loadQuestions = async () => {
  try {
    const params = selectedCategory.value ? { category_id: selectedCategory.value } : {}
    const res = await axios.get('/api/questions', { params })
    questions.value = res.data
  } catch (err) {
    console.error('加载题目失败:', err)
  }
}

const initData = async () => {
  initLoading.value = true
  try {
    const res = await axios.get('/api/init')
    ElMessage.success(res.data.message)
    await loadCategories()
    await loadQuestions()
  } catch (err) {
    ElMessage.error('初始化失败')
  } finally {
    initLoading.value = false
  }
}

const startQuiz = () => {
  if (filteredQuestions.value.length === 0) {
    ElMessage.warning('没有可刷题的题目')
    return
  }
  isQuizMode.value = true
  currentIndex.value = 0
  userAnswer.value = ''
  showResult.value = false
}

const selectOption = (index) => {
  if (showResult.value) return
  const option = String.fromCharCode(65 + index)
  if (currentQuestion.value.question_type === 'multiple') {
    if (!userAnswer.value) userAnswer.value = []
    const idx = userAnswer.value.indexOf(option)
    if (idx > -1) {
      userAnswer.value.splice(idx, 1)
    } else {
      userAnswer.value.push(option)
    }
  } else {
    userAnswer.value = option
  }
}

const selectJudge = (value) => {
  if (showResult.value) return
  userAnswer.value = value
}

const getOptionClass = (index) => {
  const option = String.fromCharCode(65 + index)
  if (!showResult.value) {
    if (currentQuestion.value.question_type === 'multiple') {
      return userAnswer.value?.includes(option) ? 'selected' : ''
    }
    return userAnswer.value === option ? 'selected' : ''
  }
  
  const correctAnswer = currentQuestion.value.correct_answer
  if (currentQuestion.value.question_type === 'multiple') {
    const correctAnswers = JSON.parse(correctAnswer)
    if (correctAnswers.includes(option)) return 'correct'
    if (userAnswer.value?.includes(option) && !correctAnswers.includes(option)) return 'wrong'
  } else {
    if (option === correctAnswer) return 'correct'
    if (option === userAnswer.value && option !== correctAnswer) return 'wrong'
  }
  return ''
}

const getJudgeClass = (value) => {
  if (!showResult.value) {
    return userAnswer.value === value ? 'selected' : ''
  }
  const correctAnswer = currentQuestion.value.correct_answer
  if (value === correctAnswer) return 'correct'
  if (value === userAnswer.value && value !== correctAnswer) return 'wrong'
  return ''
}

const submitAnswer = async () => {
  if (!userAnswer.value) {
    ElMessage.warning('请先选择或输入答案')
    return
  }
  
  try {
    let answerToSubmit = userAnswer.value
    if (currentQuestion.value.question_type === 'multiple') {
      answerToSubmit = JSON.stringify(userAnswer.value)
    }
    
    const res = await axios.post('/api/quiz/submit', {
      user_id: userId.value,
      question_id: currentQuestion.value.id,
      user_answer: answerToSubmit
    })
    
    isCorrect.value = res.data.is_correct
    showResult.value = true
  } catch (err) {
    ElMessage.error('提交答案失败')
  }
}

const addToFavorite = async () => {
  try {
    await axios.post('/api/favorites', {
      user_id: userId.value,
      question_id: currentQuestion.value.id
    })
    ElMessage.success('已添加到错题收藏')
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '添加失败')
  }
}

const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
    userAnswer.value = ''
    showResult.value = false
  }
}

const nextQuestion = () => {
  if (currentIndex.value < filteredQuestions.value.length - 1) {
    currentIndex.value++
    userAnswer.value = ''
    showResult.value = false
  } else {
    ElMessage.success('恭喜完成本次刷题！')
    isQuizMode.value = false
  }
}

onMounted(() => {
  loadCategories()
  loadQuestions()
})
</script>
