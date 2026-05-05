<template>
  <div class="checkins-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">学员打卡</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            打卡登记
          </el-button>
        </div>
      </template>
      
      <div class="search-form">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="学员">
            <el-select v-model="searchForm.student_id" placeholder="请选择学员" clearable filterable>
              <el-option v-for="item in students" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="日期">
            <el-date-picker
              v-model="searchForm.date"
              type="date"
              placeholder="选择日期"
              value-format="YYYY-MM-DD"
              clearable
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchData">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="tableData" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="student_name" label="学员" width="120" />
        <el-table-column prop="course_name" label="课程" width="150" />
        <el-table-column prop="check_in_time" label="打卡时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.check_in_time) }}
          </template>
        </el-table-column>
        <el-table-column prop="check_out_time" label="签退时间" width="180">
          <template #default="scope">
            {{ scope.row.check_out_time ? formatDateTime(scope.row.check_out_time) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="hours_counted" label="计入课时" width="100">
          <template #default="scope">
            <span>{{ scope.row.hours_counted || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === '已签退' ? 'success' : 'warning'">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <template v-if="scope.row.status === '已打卡'">
              <el-button type="success" link size="small" @click="handleCheckout(scope.row)">签退</el-button>
            </template>
            <el-button type="danger" link size="small" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="打卡登记" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="学员" prop="student_id">
          <el-select v-model="form.student_id" placeholder="请选择学员" style="width: 100%" filterable>
            <el-option v-for="item in students" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联预约">
          <el-select v-model="form.booking_id" placeholder="请选择关联预约(可选)" style="width: 100%" clearable>
            <el-option v-for="item in bookings" :key="item.id" :label="`${item.course_name} - ${item.booking_date}`" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitLoading">确认打卡</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { checkInApi, studentApi, bookingApi } from '@/api'
import dayjs from 'dayjs'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const students = ref([])
const bookings = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  student_id: null,
  date: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  student_id: null,
  booking_id: null
})

const rules = {
  student_id: [{ required: true, message: '请选择学员', trigger: 'change' }]
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.student_id) params.student_id = searchForm.student_id
    if (searchForm.date) params.date = searchForm.date
    
    const res = await checkInApi.getList(params)
    tableData.value = res.data || []
    pagination.total = res.data?.length || 0
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStudents = async () => {
  try {
    const res = await studentApi.getList()
    students.value = res.data || []
  } catch (error) {
    console.error('获取学员列表失败:', error)
  }
}

const fetchBookings = async () => {
  try {
    const res = await bookingApi.getList({ status: '已确认' })
    bookings.value = res.data || []
  } catch (error) {
    console.error('获取预约列表失败:', error)
  }
}

const resetSearch = () => {
  searchForm.student_id = null
  searchForm.date = ''
  fetchData()
}

const handleAdd = () => {
  Object.assign(form, {
    student_id: null,
    booking_id: null
  })
  dialogVisible.value = true
}

const handleCheckout = (row) => {
  ElMessageBox.confirm('确定要签退吗？签退后将计算消耗的课时。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      const res = await checkInApi.checkout(row.id)
      ElMessage.success(`签退成功，计入 ${res.data.hours_counted} 课时`)
      fetchData()
    } catch (error) {
      console.error('签退失败:', error)
    }
  }).catch(() => {})
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await checkInApi.create(form)
        ElMessage.success('打卡成功')
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该打卡记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await checkInApi.delete(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error('删除失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchData()
  fetchStudents()
  fetchBookings()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-weight: bold;
  font-size: 16px;
}
</style>
