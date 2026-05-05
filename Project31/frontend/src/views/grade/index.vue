<template>
  <div class="grade-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>成绩管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            录入成绩
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="学员">
          <el-select v-model="searchForm.studentId" placeholder="请选择学员" clearable filterable>
            <el-option
              v-for="item in studentList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="searchForm.courseId" placeholder="请选择课程" clearable filterable>
            <el-option
              v-for="item in courseList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="考试类型">
          <el-select v-model="searchForm.examType" placeholder="请选择考试类型" clearable>
            <el-option label="平时测验" :value="1" />
            <el-option label="中期考试" :value="2" />
            <el-option label="结业考试" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="studentName" label="学员姓名" width="120" />
        <el-table-column prop="courseName" label="所属课程" width="180" />
        <el-table-column prop="examName" label="考试名称" width="180" />
        <el-table-column prop="examType" label="考试类型" width="120">
          <template #default="{ row }">
            <span>{{ getExamTypeText(row.examType) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="分数" width="100">
          <template #default="{ row }">
            <el-tag :type="getScoreType(row.score, row.totalScore)">
              {{ row.score }} / {{ row.totalScore }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rank" label="排名" width="80">
          <template #default="{ row }">
            <span v-if="row.rank">第{{ row.rank }}名</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="examDate" label="考试日期" width="120" />
        <el-table-column prop="comment" label="评语" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学员" prop="studentId">
          <el-select v-model="form.studentId" placeholder="请选择学员" style="width: 100%;" filterable>
            <el-option
              v-for="item in studentList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%;" filterable>
            <el-option
              v-for="item in courseList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="考试名称" prop="examName">
          <el-input v-model="form.examName" placeholder="请输入考试名称" />
        </el-form-item>
        <el-form-item label="考试类型" prop="examType">
          <el-select v-model="form.examType" placeholder="请选择考试类型" style="width: 100%;">
            <el-option label="平时测验" :value="1" />
            <el-option label="中期考试" :value="2" />
            <el-option label="结业考试" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="分数" prop="score">
          <el-row :gutter="10">
            <el-col :span="10">
              <el-input-number v-model="form.score" :min="0" :max="form.totalScore" :precision="2" style="width: 100%;" />
            </el-col>
            <el-col :span="4" style="display: flex; align-items: center; justify-content: center;">
              <span>/</span>
            </el-col>
            <el-col :span="10">
              <el-input-number v-model="form.totalScore" :min="1" :precision="2" style="width: 100%;" />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="排名" prop="rank">
          <el-input-number v-model="form.rank" :min="1" placeholder="请输入排名（可选）" />
        </el-form-item>
        <el-form-item label="考试日期" prop="examDate">
          <el-date-picker
            v-model="form.examDate"
            type="date"
            placeholder="请选择考试日期"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="评语" prop="comment">
          <el-input v-model="form.comment" type="textarea" placeholder="请输入评语" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('录入成绩')
const formRef = ref(null)

const searchForm = reactive({
  studentId: null,
  courseId: null,
  examType: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref([])
const studentList = ref([
  { id: 1, name: '张三' },
  { id: 2, name: '李四' }
])
const courseList = ref([
  { id: 1, name: '硬笔书法基础班' },
  { id: 2, name: '软笔书法进阶班' }
])

const form = reactive({
  id: null,
  studentId: null,
  courseId: null,
  examName: '',
  examType: 1,
  score: 0,
  totalScore: 100,
  rank: null,
  examDate: '',
  comment: ''
})

const rules = reactive({
  studentId: [{ required: true, message: '请选择学员', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  examName: [{ required: true, message: '请输入考试名称', trigger: 'blur' }],
  examType: [{ required: true, message: '请选择考试类型', trigger: 'change' }],
  score: [{ required: true, message: '请输入分数', trigger: 'blur' }]
})

const getExamTypeText = (type) => {
  const textMap = { 1: '平时测验', 2: '中期考试', 3: '结业考试' }
  return textMap[type] || '未知'
}

const getScoreType = (score, totalScore) => {
  const percentage = score / totalScore
  if (percentage >= 0.9) return 'success'
  if (percentage >= 0.8) return 'primary'
  if (percentage >= 0.6) return 'warning'
  return 'danger'
}

const handleSearch = () => {
  pagination.current = 1
  getList()
}

const handleReset = () => {
  searchForm.studentId = null
  searchForm.courseId = null
  searchForm.examType = null
  handleSearch()
}

const getList = () => {
  loading.value = true
  setTimeout(() => {
    tableData.value = [
      { id: 1, studentName: '张三', courseName: '硬笔书法基础班', examName: '楷书基本功测试', examType: 1, score: 92, totalScore: 100, rank: 1, examDate: '2024-01-10', comment: '书写规范，结构合理' },
      { id: 2, studentName: '李四', courseName: '软笔书法进阶班', examName: '行书临摹考试', examType: 2, score: 85, totalScore: 100, rank: 3, examDate: '2024-01-12', comment: '笔法流畅，需加强结构' }
    ]
    pagination.total = 2
    loading.value = false
  }, 500)
}

const handleSizeChange = (val) => {
  pagination.size = val
  getList()
}

const handleCurrentChange = (val) => {
  pagination.current = val
  getList()
}

const handleAdd = () => {
  dialogTitle.value = '录入成绩'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑成绩'
  resetForm()
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该成绩吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    getList()
  }).catch(() => {})
}

const resetForm = () => {
  form.id = null
  form.studentId = null
  form.courseId = null
  form.examName = ''
  form.examType = 1
  form.score = 0
  form.totalScore = 100
  form.rank = null
  form.examDate = ''
  form.comment = ''
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await new Promise(resolve => setTimeout(resolve, 500))
        ElMessage.success(form.id ? '编辑成功' : '录入成功')
        dialogVisible.value = false
        getList()
      } finally {
        submitLoading.value = false
      }
    }
  })
}

getList()
</script>

<style lang="scss" scoped>
.grade-container {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .search-form {
    margin-bottom: 20px;
  }
  
  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>