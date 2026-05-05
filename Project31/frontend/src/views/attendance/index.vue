<template>
  <div class="attendance-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>上课打卡</span>
          <el-button type="primary" @click="handleCheckIn">
            <el-icon><Plus /></el-icon>
            打卡登记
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
        <el-form-item label="日期">
          <el-date-picker
            v-model="searchForm.attendanceDate"
            type="date"
            placeholder="请选择日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="studentName" label="学员姓名" width="120" />
        <el-table-column prop="courseName" label="课程名称" width="180" />
        <el-table-column prop="attendanceDate" label="上课日期" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="100" />
        <el-table-column prop="endTime" label="结束时间" width="100" />
        <el-table-column prop="hours" label="扣课时" width="80" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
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
      title="打卡登记"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学员" prop="studentId">
          <el-select v-model="form.studentId" placeholder="请选择学员" style="width: 100%;" filterable @change="handleStudentChange">
            <el-option
              v-for="item in studentList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%;" filterable @change="handleCourseChange">
            <el-option
              v-for="item in studentCourseList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="剩余课时">
          <el-input :value="remainingHours" disabled>
            <template #append>课时</template>
          </el-input>
        </el-form-item>
        <el-form-item label="上课日期" prop="attendanceDate">
          <el-date-picker
            v-model="form.attendanceDate"
            type="date"
            placeholder="请选择上课日期"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker
            v-model="form.startTime"
            placeholder="请选择开始时间"
            value-format="HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker
            v-model="form.endTime"
            placeholder="请选择结束时间"
            value-format="HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="扣课时" prop="hours">
          <el-input-number v-model="form.hours" :min="1" :max="remainingHours" />
        </el-form-item>
        <el-form-item label="打卡状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">已签到</el-radio>
            <el-radio :value="2">迟到</el-radio>
            <el-radio :value="3">早退</el-radio>
            <el-radio :value="4">缺席</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确认打卡
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  studentId: null,
  courseId: null,
  attendanceDate: ''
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
const studentCourseList = ref([])
const remainingHours = ref(0)

const form = reactive({
  studentId: null,
  courseId: null,
  attendanceDate: '',
  startTime: '',
  endTime: '',
  hours: 1,
  status: 1,
  remark: ''
})

const rules = reactive({
  studentId: [{ required: true, message: '请选择学员', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  attendanceDate: [{ required: true, message: '请选择上课日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  hours: [{ required: true, message: '请输入扣课时数', trigger: 'blur' }]
})

const getStatusType = (status) => {
  const typeMap = { 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = { 1: '已签到', 2: '迟到', 3: '早退', 4: '缺席' }
  return textMap[status] || '未知'
}

const handleSearch = () => {
  pagination.current = 1
  getList()
}

const handleReset = () => {
  searchForm.studentId = null
  searchForm.courseId = null
  searchForm.attendanceDate = ''
  handleSearch()
}

const getList = () => {
  loading.value = true
  setTimeout(() => {
    tableData.value = [
      { id: 1, studentName: '张三', courseName: '硬笔书法基础班', attendanceDate: '2024-01-15', startTime: '09:00:00', endTime: '10:30:00', hours: 1, status: 1, remark: '表现良好' },
      { id: 2, studentName: '李四', courseName: '软笔书法进阶班', attendanceDate: '2024-01-15', startTime: '14:00:00', endTime: '15:30:00', hours: 1, status: 2, remark: '迟到15分钟' }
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

const handleCheckIn = () => {
  resetForm()
  dialogVisible.value = true
}

const handleStudentChange = (studentId) => {
  studentCourseList.value = [
    { id: 1, name: '硬笔书法基础班', remainingHours: 18 },
    { id: 2, name: '软笔书法进阶班', remainingHours: 25 }
  ]
  form.courseId = null
  remainingHours.value = 0
}

const handleCourseChange = (courseId) => {
  const course = studentCourseList.value.find(item => item.id === courseId)
  if (course) {
    remainingHours.value = course.remainingHours
  } else {
    remainingHours.value = 0
  }
}

const handleView = (row) => {
  ElMessage.info('查看详情功能')
}

const resetForm = () => {
  form.studentId = null
  form.courseId = null
  form.attendanceDate = ''
  form.startTime = ''
  form.endTime = ''
  form.hours = 1
  form.status = 1
  form.remark = ''
  studentCourseList.value = []
  remainingHours.value = 0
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
        ElMessage.success('打卡成功，已自动扣减课时')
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
.attendance-container {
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