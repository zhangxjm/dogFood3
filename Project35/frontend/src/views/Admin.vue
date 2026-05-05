<template>
  <div class="page-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="题目管理" name="questions">
        <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
          <div>
            <el-select v-model="filterCategory" placeholder="选择分类" style="width: 200px; margin-right: 12px;" @change="loadQuestions">
              <el-option label="全部" :value="null" />
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
          </div>
          <el-button type="primary" @click="openQuestionDialog">
            添加题目
          </el-button>
        </div>
        
        <el-table :data="questions" style="width: 100%" v-loading="loading" empty-text="暂无题目">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="question_text" label="题目内容" min-width="300" show-overflow-tooltip />
          <el-table-column prop="question_type" label="题型" width="100">
            <template #default="scope">
              <el-tag :type="getTagType(scope.row.question_type)">{{ getQuestionTypeLabel(scope.row.question_type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="category_name" label="分类" width="120" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button type="primary" link @click="editQuestion(scope.row)">
                编辑
              </el-button>
              <el-button type="danger" link @click="deleteQuestion(scope.row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      
      <el-tab-pane label="分类管理" name="categories">
        <div style="margin-bottom: 20px; display: flex; justify-content: flex-end;">
          <el-button type="primary" @click="openCategoryDialog">
            添加分类
          </el-button>
        </div>
        
        <el-table :data="categories" style="width: 100%" v-loading="categoryLoading" empty-text="暂无分类">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="分类名称" width="200" />
          <el-table-column prop="description" label="描述" min-width="300" />
          <el-table-column prop="question_count" label="题目数量" width="120" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button type="primary" link @click="editCategory(scope.row)">
                编辑
              </el-button>
              <el-button type="danger" link @click="deleteCategory(scope.row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="questionDialogVisible" :title="isEditQuestion ? '编辑题目' : '添加题目'" width="700px">
      <el-form :model="questionForm" :rules="questionRules" ref="questionRef" label-width="100px">
        <el-form-item label="题目类型" prop="question_type">
          <el-select v-model="questionForm.question_type" style="width: 100%">
            <el-option label="单选题" value="choice" />
            <el-option label="多选题" value="multiple" />
            <el-option label="判断题" value="judge" />
            <el-option label="填空题" value="blank" />
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容" prop="question_text">
          <el-input v-model="questionForm.question_text" type="textarea" :rows="3" placeholder="请输入题目内容" />
        </el-form-item>
        <el-form-item label="所属分类" prop="category_id">
          <el-select v-model="questionForm.category_id" placeholder="请选择分类" style="width: 100%" clearable>
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="['choice', 'multiple'].includes(questionForm.question_type)" label="选项">
          <div v-for="(opt, index) in questionForm.options" :key="index" style="margin-bottom: 12px; display: flex; gap: 12px;">
            <el-tag>{{ String.fromCharCode(65 + index) }}</el-tag>
            <el-input v-model="questionForm.options[index]" placeholder="选项内容" style="flex: 1;" />
          </div>
        </el-form-item>
        <el-form-item label="正确答案" prop="correct_answer">
          <el-select v-if="questionForm.question_type === 'choice'" v-model="questionForm.correct_answer" placeholder="请选择正确答案" style="width: 100%">
            <el-option v-for="(opt, index) in questionForm.options" :key="index" :label="String.fromCharCode(65 + index)" :value="String.fromCharCode(65 + index)" />
          </el-select>
          <el-select v-else-if="questionForm.question_type === 'multiple'" v-model="questionForm.correct_answer" multiple placeholder="请选择正确答案" style="width: 100%">
            <el-option v-for="(opt, index) in questionForm.options" :key="index" :label="String.fromCharCode(65 + index)" :value="String.fromCharCode(65 + index)" />
          </el-select>
          <el-select v-else-if="questionForm.question_type === 'judge'" v-model="questionForm.correct_answer" placeholder="请选择正确答案" style="width: 100%">
            <el-option label="对" value="对" />
            <el-option label="错" value="错" />
          </el-select>
          <el-input v-else v-model="questionForm.correct_answer" placeholder="请输入正确答案" />
        </el-form-item>
        <el-form-item label="解析" prop="explanation">
          <el-input v-model="questionForm.explanation" type="textarea" :rows="2" placeholder="请输入答案解析" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="questionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveQuestion" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="categoryDialogVisible" :title="isEditCategory ? '编辑分类' : '添加分类'" width="500px">
      <el-form :model="categoryForm" :rules="categoryRules" ref="categoryRef" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="categoryForm.description" type="textarea" :rows="3" placeholder="请输入分类描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategory" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const activeTab = ref('questions')
const questions = ref([])
const categories = ref([])
const filterCategory = ref(null)
const loading = ref(false)
const categoryLoading = ref(false)
const saving = ref(false)

const questionDialogVisible = ref(false)
const categoryDialogVisible = ref(false)
const isEditQuestion = ref(false)
const isEditCategory = ref(false)
const editQuestionId = ref(null)
const editCategoryId = ref(null)

const questionRef = ref(null)
const categoryRef = ref(null)

const questionForm = reactive({
  question_type: 'choice',
  question_text: '',
  category_id: null,
  options: ['', '', '', ''],
  correct_answer: '',
  explanation: ''
})

const categoryForm = reactive({
  name: '',
  description: ''
})

const questionRules = {
  question_type: [{ required: true, message: '请选择题型', trigger: 'change' }],
  question_text: [{ required: true, message: '请输入题目内容', trigger: 'blur' }],
  correct_answer: [{ required: true, message: '请输入正确答案', trigger: 'blur' }]
}

const categoryRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const getQuestionTypeLabel = (type) => {
  const labels = {
    choice: '单选题',
    multiple: '多选题',
    judge: '判断题',
    blank: '填空题'
  }
  return labels[type] || type
}

const getTagType = (type) => {
  const types = {
    choice: 'primary',
    multiple: 'warning',
    judge: 'success',
    blank: ''
  }
  return types[type] || ''
}

const loadCategories = async () => {
  categoryLoading.value = true
  try {
    const res = await axios.get('/api/categories')
    categories.value = res.data
  } catch (err) {
    console.error('加载分类失败:', err)
  } finally {
    categoryLoading.value = false
  }
}

const loadQuestions = async () => {
  loading.value = true
  try {
    const params = filterCategory.value ? { category_id: filterCategory.value } : {}
    const res = await axios.get('/api/questions', { params })
    questions.value = res.data
  } catch (err) {
    console.error('加载题目失败:', err)
  } finally {
    loading.value = false
  }
}

const resetQuestionForm = () => {
  questionForm.question_type = 'choice'
  questionForm.question_text = ''
  questionForm.category_id = null
  questionForm.options = ['', '', '', '']
  questionForm.correct_answer = ''
  questionForm.explanation = ''
}

const openQuestionDialog = (isEdit = false, row = null) => {
  isEditQuestion.value = isEdit
  editQuestionId.value = isEdit ? row.id : null
  resetQuestionForm()
  
  if (isEdit && row) {
    questionForm.question_type = row.question_type
    questionForm.question_text = row.question_text
    questionForm.category_id = row.category_id
    questionForm.options = row.options && row.options.length > 0 ? [...row.options] : ['', '', '', '']
    questionForm.correct_answer = row.correct_answer
    questionForm.explanation = row.explanation || ''
  }
  
  questionDialogVisible.value = true
}

const editQuestion = (row) => {
  openQuestionDialog(true, row)
}

const saveQuestion = async () => {
  await questionRef.value.validate()
  saving.value = true
  
  try {
    const data = {
      question_text: questionForm.question_text,
      question_type: questionForm.question_type,
      category_id: questionForm.category_id,
      options: ['choice', 'multiple'].includes(questionForm.question_type) ? questionForm.options : null,
      correct_answer: questionForm.question_type === 'multiple' ? JSON.stringify(questionForm.correct_answer) : questionForm.correct_answer,
      explanation: questionForm.explanation
    }
    
    if (isEditQuestion.value) {
      await axios.put(`/api/questions/${editQuestionId.value}`, data)
      ElMessage.success('更新成功')
    } else {
      await axios.post('/api/questions', data)
      ElMessage.success('添加成功')
    }
    
    questionDialogVisible.value = false
    loadQuestions()
    loadCategories()
  } catch (err) {
    ElMessage.error(isEditQuestion.value ? '更新失败' : '添加失败')
  } finally {
    saving.value = false
  }
}

const deleteQuestion = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个题目吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`/api/questions/${row.id}`)
    ElMessage.success('删除成功')
    loadQuestions()
    loadCategories()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetCategoryForm = () => {
  categoryForm.name = ''
  categoryForm.description = ''
}

const openCategoryDialog = (isEdit = false, row = null) => {
  isEditCategory.value = isEdit
  editCategoryId.value = isEdit ? row.id : null
  resetCategoryForm()
  
  if (isEdit && row) {
    categoryForm.name = row.name
    categoryForm.description = row.description || ''
  }
  
  categoryDialogVisible.value = true
}

const editCategory = (row) => {
  openCategoryDialog(true, row)
}

const saveCategory = async () => {
  await categoryRef.value.validate()
  saving.value = true
  
  try {
    const data = {
      name: categoryForm.name,
      description: categoryForm.description
    }
    
    if (isEditCategory.value) {
      await axios.put(`/api/categories/${editCategoryId.value}`, data)
      ElMessage.success('更新成功')
    } else {
      await axios.post('/api/categories', data)
      ElMessage.success('添加成功')
    }
    
    categoryDialogVisible.value = false
    loadCategories()
  } catch (err) {
    ElMessage.error(isEditCategory.value ? '更新失败' : '添加失败')
  } finally {
    saving.value = false
  }
}

const deleteCategory = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete(`/api/categories/${row.id}`)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

watch(
  () => questionForm.question_type,
  () => {
    questionForm.correct_answer = ''
    if (!['choice', 'multiple'].includes(questionForm.question_type)) {
      questionForm.options = ['', '', '', '']
    }
  }
)

onMounted(() => {
  loadCategories()
  loadQuestions()
})
</script>
