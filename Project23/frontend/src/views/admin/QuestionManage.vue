<template>
  <div class="question-manage">
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="queryParams" size="default">
        <el-form-item label="题目类型">
          <el-select v-model="queryParams.questionType" placeholder="请选择类型" clearable>
            <el-option label="单选题" value="SINGLE" />
            <el-option label="多选题" value="MULTIPLE" />
            <el-option label="判断题" value="JUDGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="queryParams.difficulty" placeholder="请选择难度" clearable>
            <el-option label="简单" value="EASY" />
            <el-option label="中等" value="MEDIUM" />
            <el-option label="困难" value="HARD" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增题目
          </el-button>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span class="header-title">题库列表 (共 {{ total }} 道题)</span>
      </template>

      <div v-loading="loading" class="table-container">
        <el-table 
          :data="questionList" 
          border 
          stripe
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="questionType" label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getQuestionTypeTag(row.questionType)">
                {{ getQuestionTypeText(row.questionType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="content" label="题目内容" min-width="300" show-overflow-tooltip />
          <el-table-column prop="correctAnswer" label="正确答案" width="120">
            <template #default="{ row }">
              <el-tag type="success" size="small">
                {{ row.correctAnswer }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="score" label="分值" width="80" />
          <el-table-column prop="difficulty" label="难度" width="100">
            <template #default="{ row }">
              <el-tag :type="getDifficultyTag(row.difficulty)" size="small">
                {{ getDifficultyText(row.difficulty) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleView(row)">
                查看
              </el-button>
              <el-button type="primary" link size="small" @click="handleEdit(row)">
                编辑
              </el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          class="pagination"
          background
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 30, 50]"
          :page-size="queryParams.pageSize"
          :current-page="queryParams.pageNum"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog 
      :title="dialogTitle" 
      v-model="dialogVisible" 
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef" 
        :model="form" 
        :rules="rules" 
        label-width="100px"
        label-position="right"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="题目类型" prop="questionType">
              <el-select v-model="form.questionType" placeholder="请选择题目类型" style="width: 100%;">
                <el-option label="单选题" value="SINGLE" />
                <el-option label="多选题" value="MULTIPLE" />
                <el-option label="判断题" value="JUDGE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="难度" prop="difficulty">
              <el-select v-model="form.difficulty" placeholder="请选择难度" style="width: 100%;">
                <el-option label="简单" value="EASY" />
                <el-option label="中等" value="MEDIUM" />
                <el-option label="困难" value="HARD" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分值" prop="score">
              <el-input-number v-model="form.score" :min="0" :max="100" :precision="2" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="题目内容" prop="content">
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入题目内容" 
          />
        </el-form-item>

        <template v-if="form.questionType !== 'JUDGE'">
          <el-form-item label="选项A" prop="optionA">
            <el-input v-model="form.optionA" placeholder="请输入选项A内容" />
          </el-form-item>
          <el-form-item label="选项B" prop="optionB">
            <el-input v-model="form.optionB" placeholder="请输入选项B内容" />
          </el-form-item>
          <el-form-item label="选项C" prop="optionC">
            <el-input v-model="form.optionC" placeholder="请输入选项C内容（可选）" />
          </el-form-item>
          <el-form-item label="选项D" prop="optionD">
            <el-input v-model="form.optionD" placeholder="请输入选项D内容（可选）" />
          </el-form-item>
        </template>

        <el-form-item label="正确答案" prop="correctAnswer">
          <template v-if="form.questionType === 'JUDGE'">
            <el-radio-group v-model="form.correctAnswer">
              <el-radio label="对">对</el-radio>
              <el-radio label="错">错</el-radio>
            </el-radio-group>
          </template>
          <template v-else-if="form.questionType === 'MULTIPLE'">
            <el-checkbox-group v-model="correctAnswerArray">
              <el-checkbox label="A">A</el-checkbox>
              <el-checkbox label="B">B</el-checkbox>
              <el-checkbox label="C">C</el-checkbox>
              <el-checkbox label="D">D</el-checkbox>
            </el-checkbox-group>
            <el-text type="info" size="small">多选题，请选择所有正确答案</el-text>
          </template>
          <template v-else>
            <el-radio-group v-model="form.correctAnswer">
              <el-radio label="A">A</el-radio>
              <el-radio label="B">B</el-radio>
              <el-radio label="C">C</el-radio>
              <el-radio label="D">D</el-radio>
            </el-radio-group>
          </template>
        </el-form-item>
        <el-form-item label="答案解析" prop="analysis">
          <el-input 
            v-model="form.analysis" 
            type="textarea" 
            :rows="2" 
            placeholder="请输入答案解析（可选）" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="题目详情" v-model="viewDialogVisible" width="700px">
      <el-descriptions :column="2" border v-if="viewData">
        <el-descriptions-item label="ID">{{ viewData.id }}</el-descriptions-item>
        <el-descriptions-item label="题目类型">
          <el-tag :type="getQuestionTypeTag(viewData.questionType)">
            {{ getQuestionTypeText(viewData.questionType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="分值">{{ viewData.score }}分</el-descriptions-item>
        <el-descriptions-item label="难度">
          <el-tag :type="getDifficultyTag(viewData.difficulty)">
            {{ getDifficultyText(viewData.difficulty) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="题目内容" :span="2">{{ viewData.content }}</el-descriptions-item>
        <template v-if="viewData.questionType !== 'JUDGE'">
          <el-descriptions-item v-if="viewData.optionA" label="选项A" :span="2">{{ viewData.optionA }}</el-descriptions-item>
          <el-descriptions-item v-if="viewData.optionB" label="选项B" :span="2">{{ viewData.optionB }}</el-descriptions-item>
          <el-descriptions-item v-if="viewData.optionC" label="选项C" :span="2">{{ viewData.optionC }}</el-descriptions-item>
          <el-descriptions-item v-if="viewData.optionD" label="选项D" :span="2">{{ viewData.optionD }}</el-descriptions-item>
        </template>
        <el-descriptions-item label="正确答案">
          <el-tag type="success">{{ viewData.correctAnswer }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="viewData.status === 1 ? 'success' : 'danger'">
            {{ viewData.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="答案解析" :span="2">
          {{ viewData.analysis || '暂无解析' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus, Delete } from '@element-plus/icons-vue'
import { getQuestionList, getQuestionById, createQuestion, updateQuestion, deleteQuestion, deleteQuestionBatch } from '@/api/question'
import dayjs from 'dayjs'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('新增题目')
const questionList = ref([])
const total = ref(0)
const selectedIds = ref([])
const formRef = ref<FormInstance>()
const viewData = ref(null)

const isEdit = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  questionType: undefined,
  difficulty: undefined,
  status: undefined
})

const form = reactive({
  id: undefined,
  questionType: 'SINGLE',
  content: '',
  optionA: '',
  optionB: '',
  optionC: '',
  optionD: '',
  correctAnswer: '',
  score: 5,
  difficulty: 'MEDIUM',
  analysis: '',
  status: 1
})

const correctAnswerArray = computed({
  get: () => {
    if (!form.correctAnswer) return []
    return form.correctAnswer.split(',').filter(Boolean)
  },
  set: (val) => {
    form.correctAnswer = val.sort().join(',')
  }
})

const rules: FormRules = {
  questionType: [
    { required: true, message: '请选择题目类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入题目内容', trigger: 'blur' }
  ],
  correctAnswer: [
    { required: true, message: '请选择正确答案', trigger: 'change' }
  ],
  score: [
    { required: true, message: '请输入分值', trigger: 'blur' }
  ]
}

const formatTime = (time) => {
  if (!time) return '-'
  return dayjs(time).format('YYYY-MM-DD HH:mm')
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

const getDifficultyTag = (difficulty) => {
  switch (difficulty) {
    case 'EASY': return 'success'
    case 'MEDIUM': return 'warning'
    case 'HARD': return 'danger'
    default: return 'info'
  }
}

const getDifficultyText = (difficulty) => {
  switch (difficulty) {
    case 'EASY': return '简单'
    case 'MEDIUM': return '中等'
    case 'HARD': return '困难'
    default: return '未知'
  }
}

const getQuestionListData = async () => {
  loading.value = true
  try {
    const params = { ...queryParams }
    if (!params.questionType) delete params.questionType
    if (!params.difficulty) delete params.difficulty
    if (params.status === undefined) delete params.status

    const res = await getQuestionList(params)
    questionList.value = res.data?.list || res.data?.records || []
    total.value = res.data?.total || 0
  } catch (error) {
    ElMessage.error('获取题目列表失败')
  } finally {
    loading.value = false
  }
}

const handleSelectionChange = (selection) => {
  selectedIds.value = selection.map(item => item.id)
}

const resetForm = () => {
  form.id = undefined
  form.questionType = 'SINGLE'
  form.content = ''
  form.optionA = ''
  form.optionB = ''
  form.optionC = ''
  form.optionD = ''
  form.correctAnswer = ''
  form.score = 5
  form.difficulty = 'MEDIUM'
  form.analysis = ''
  form.status = 1
  isEdit.value = false
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getQuestionListData()
}

const handleReset = () => {
  queryParams.questionType = undefined
  queryParams.difficulty = undefined
  queryParams.status = undefined
  handleSearch()
}

const handleSizeChange = (size) => {
  queryParams.pageSize = size
  getQuestionListData()
}

const handleCurrentChange = (page) => {
  queryParams.pageNum = page
  getQuestionListData()
}

const handleAdd = () => {
  resetForm()
  dialogTitle.value = '新增题目'
  dialogVisible.value = true
}

const handleView = (row) => {
  viewData.value = row
  viewDialogVisible.value = true
}

const handleEdit = async (row) => {
  resetForm()
  try {
    const res = await getQuestionById(row.id)
    const data = res.data || {}
    form.id = data.id
    form.questionType = data.questionType
    form.content = data.content
    form.optionA = data.optionA
    form.optionB = data.optionB
    form.optionC = data.optionC
    form.optionD = data.optionD
    form.correctAnswer = data.correctAnswer
    form.score = data.score
    form.difficulty = data.difficulty
    form.analysis = data.analysis
    form.status = data.status
    isEdit.value = true
    dialogTitle.value = '编辑题目'
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('获取题目详情失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该题目吗？', '删除确认', {
      type: 'warning'
    })
    await deleteQuestion(row.id)
    ElMessage.success('删除成功')
    getQuestionListData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 道题目吗？`, '删除确认', {
      type: 'warning'
    })
    await deleteQuestionBatch(selectedIds.value)
    ElMessage.success('批量删除成功')
    getQuestionListData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const data = { ...form }
        if (isEdit.value) {
          await updateQuestion(data.id, data)
          ElMessage.success('更新成功')
        } else {
          await createQuestion(data)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        getQuestionListData()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  getQuestionListData()
})
</script>

<style scoped lang="scss">
.question-manage {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.header-title {
  font-weight: bold;
  font-size: 16px;
}

.table-container {
  min-height: 400px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
