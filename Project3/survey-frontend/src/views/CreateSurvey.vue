<template>
  <div class="create-survey-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑问卷' : '创建问卷' }}</span>
        </div>
      </template>
      
      <el-form :model="form" label-width="100px">
        <el-form-item label="问卷标题" required>
          <el-input v-model="form.title" placeholder="请输入问卷标题" maxlength="200" />
        </el-form-item>
        <el-form-item label="问卷描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入问卷描述（可选）"
            maxlength="500"
          />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>问题列表</span>
          <div class="question-actions">
            <el-button type="primary" @click="addQuestion('single')">
              <el-icon><CirclePlus /></el-icon> 添加单选题
            </el-button>
            <el-button type="success" @click="addQuestion('multiple')">
              <el-icon><CirclePlus /></el-icon> 添加多选题
            </el-button>
            <el-button type="warning" @click="addQuestion('fill')">
              <el-icon><CirclePlus /></el-icon> 添加填空题
            </el-button>
          </div>
        </div>
      </template>

      <div v-if="form.questions.length === 0" class="empty-tip">
        暂无问题，请点击上方按钮添加问题
      </div>

      <div v-else class="question-list">
        <div v-for="(question, index) in form.questions" :key="question.order" class="question-item">
          <div class="question-header">
            <span class="question-number">第{{ question.order }}题</span>
            <el-tag :type="getQuestionType(question.type).type" size="small">
              {{ getQuestionType(question.type).label }}
            </el-tag>
            <div class="question-opts">
              <el-button type="text" size="small" @click="moveQuestion(index, -1)" :disabled="index === 0">
                <el-icon><Top /></el-icon> 上移
              </el-button>
              <el-button type="text" size="small" @click="moveQuestion(index, 1)" :disabled="index === form.questions.length - 1">
                <el-icon><Bottom /></el-icon> 下移
              </el-button>
              <el-button type="text" size="small" style="color: #f56c6c;" @click="deleteQuestion(index)">
                <el-icon><Delete /></el-icon> 删除
              </el-button>
            </div>
          </div>
          
          <div class="question-content">
            <el-input
              v-model="question.title"
              placeholder="请输入问题标题"
              class="question-title-input"
            >
              <template #prefix>
                <span class="required-star" v-if="question.required">*</span>
              </template>
            </el-input>
            <el-checkbox v-model="question.required">必填</el-checkbox>
          </div>

          <div v-if="question.type !== 'fill'" class="options-section">
            <div class="options-header">
              <span>选项设置</span>
              <el-button type="primary" size="small" link @click="addOption(question)">
                <el-icon><Plus /></el-icon> 添加选项
              </el-button>
            </div>
            <div class="option-list">
              <div
                v-for="(option, optIndex) in question.options"
                :key="option.label"
                class="option-item"
              >
                <span class="option-label">{{ option.label }}.</span>
                <el-input v-model="option.content" placeholder="选项内容" class="option-input" />
                <el-button
                  type="text"
                  style="color: #f56c6c;"
                  @click="deleteOption(question, optIndex)"
                  v-if="question.options.length > 2"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <div class="bottom-actions">
      <el-button size="large" @click="handleCancel">取消</el-button>
      <el-button size="large" type="primary" @click="handleSave" :loading="saving">
        保存草稿
      </el-button>
      <el-button size="large" type="success" @click="handleSaveAndPublish" :loading="publishing">
        保存并发布
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CirclePlus, Plus, Delete, Top, Bottom } from '@element-plus/icons-vue'
import { saveSurvey, getSurveyDetail, publishSurvey } from '@/api/survey'

const route = useRoute()
const router = useRouter()

const isEdit = ref(false)
const surveyId = ref(null)
const saving = ref(false)
const publishing = ref(false)

const form = reactive({
  id: null,
  title: '',
  description: '',
  questions: []
})

const getQuestionType = (type) => {
  const types = {
    single: { label: '单选题', type: 'primary' },
    multiple: { label: '多选题', type: 'success' },
    fill: { label: '填空题', type: 'warning' }
  }
  return types[type] || { label: '未知', type: 'info' }
}

const getNextLabel = (options) => {
  const labels = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'
  const usedLabels = options.map(o => o.label)
  for (let i = 0; i < labels.length; i++) {
    if (!usedLabels.includes(labels[i])) {
      return labels[i]
    }
  }
  return `选项${options.length + 1}`
}

const addQuestion = (type) => {
  const order = form.questions.length + 1
  const question = {
    order,
    type,
    title: '',
    required: false,
    options: type !== 'fill' ? [
      { label: 'A', content: '' },
      { label: 'B', content: '' }
    ] : null
  }
  form.questions.push(question)
}

const deleteQuestion = (index) => {
  ElMessageBox.confirm('确定要删除此问题吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    form.questions.splice(index, 1)
    form.questions.forEach((q, i) => {
      q.order = i + 1
    })
  }).catch(() => {})
}

const moveQuestion = (index, direction) => {
  const newIndex = index + direction
  if (newIndex < 0 || newIndex >= form.questions.length) return
  
  const temp = form.questions[index]
  form.questions[index] = form.questions[newIndex]
  form.questions[newIndex] = temp
  
  form.questions.forEach((q, i) => {
    q.order = i + 1
  })
}

const addOption = (question) => {
  if (question.options.length >= 26) {
    ElMessage.warning('最多只能添加26个选项')
    return
  }
  const label = getNextLabel(question.options)
  question.options.push({ label, content: '' })
}

const deleteOption = (question, index) => {
  question.options.splice(index, 1)
  const labels = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'
  question.options.forEach((opt, i) => {
    opt.label = labels[i]
  })
}

const validateForm = () => {
  if (!form.title.trim()) {
    ElMessage.warning('请输入问卷标题')
    return false
  }
  
  if (form.questions.length === 0) {
    ElMessage.warning('请至少添加一个问题')
    return false
  }
  
  for (let i = 0; i < form.questions.length; i++) {
    const q = form.questions[i]
    if (!q.title.trim()) {
      ElMessage.warning(`第${q.order}题的问题标题不能为空`)
      return false
    }
    if (q.type !== 'fill') {
      if (q.options.length < 2) {
        ElMessage.warning(`第${q.order}题至少需要2个选项`)
        return false
      }
      for (let j = 0; j < q.options.length; j++) {
        if (!q.options[j].content.trim()) {
          ElMessage.warning(`第${q.order}题的选项${q.options[j].label}不能为空`)
          return false
        }
      }
    }
  }
  
  return true
}

const doSave = async () => {
  if (!validateForm()) return
  
  const data = {
    id: form.id,
    title: form.title,
    description: form.description,
    questions: form.questions
  }
  
  const res = await saveSurvey(data)
  return res.data
}

const handleSave = async () => {
  saving.value = true
  try {
    const id = await doSave()
    ElMessage.success('保存成功')
    router.push('/my')
  } catch (error) {
    console.error(error)
  } finally {
    saving.value = false
  }
}

const handleSaveAndPublish = async () => {
  publishing.value = true
  try {
    const id = await doSave()
    await publishSurvey(id)
    ElMessage.success('发布成功')
    router.push('/my')
  } catch (error) {
    console.error(error)
  } finally {
    publishing.value = false
  }
}

const handleCancel = () => {
  router.back()
}

const loadSurvey = async () => {
  if (route.params.id) {
    isEdit.value = true
    surveyId.value = route.params.id
    
    try {
      const res = await getSurveyDetail(surveyId.value)
      const survey = res.data
      form.id = survey.id
      form.title = survey.title
      form.description = survey.description || ''
      form.questions = survey.questions ? JSON.parse(survey.questions) : []
    } catch (error) {
      console.error(error)
      router.push('/my')
    }
  }
}

onMounted(() => {
  loadSurvey()
})
</script>

<style scoped>
.create-survey-container {
  max-width: 900px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-actions {
  display: flex;
  gap: 10px;
}

.empty-tip {
  text-align: center;
  color: #909399;
  padding: 40px 0;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-item {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 16px;
  background: #fafafa;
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

.question-opts {
  margin-left: auto;
  display: flex;
  gap: 5px;
}

.question-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.question-title-input {
  flex: 1;
}

.required-star {
  color: #f56c6c;
  font-weight: bold;
}

.options-section {
  margin-top: 12px;
  padding: 12px;
  background: #fff;
  border-radius: 4px;
}

.options-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-weight: 500;
  color: #606266;
}

.option-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.option-label {
  width: 24px;
  text-align: center;
  color: #909399;
  font-weight: bold;
}

.option-input {
  flex: 1;
}

.bottom-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
