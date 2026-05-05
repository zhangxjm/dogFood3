<template>
  <div class="schedules-page">
    <div class="page-header">
      <h2>排班管理</h2>
      <el-button type="primary" @click="handleBatchCreate">
        <el-icon><Calendar /></el-icon>
        批量排班
      </el-button>
    </div>

    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="技师">
          <el-select v-model="searchForm.technician_id" placeholder="全部" clearable style="width: 150px" filterable>
            <el-option 
              v-for="tech in technicians" 
              :key="tech.id" 
              :label="tech.name" 
              :value="tech.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="searchForm.date"
            type="date"
            placeholder="选择日期"
            style="width: 150px"
            :clearable="true"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="可用" value="available" />
            <el-option label="已约" value="booked" />
            <el-option label="休息" value="off" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchSchedules">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-card>
      <el-table :data="schedules" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="technician_name" label="技师" width="120" />
        <el-table-column prop="date" label="日期" width="120" />
        <el-table-column label="时间" width="180">
          <template #default="{ row }">
            {{ row.start_time }} - {{ row.end_time }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small" class="status-tag">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 'available'"
              type="primary" 
              link 
              size="small" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-if="row.status === 'available'"
              type="danger" 
              link 
              size="small" 
              @click="handleDelete(row)"
            >
              删除
            </el-button>
            <span v-else style="color: #909399; font-size: 12px">已预约，不可操作</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog 
      v-model="batchDialogVisible" 
      title="批量排班" 
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form 
        :model="batchForm" 
        :rules="batchRules" 
        ref="batchFormRef" 
        label-width="100px"
      >
        <el-form-item label="技师" prop="technician_id">
          <el-select 
            v-model="batchForm.technician_id" 
            placeholder="请选择技师" 
            style="width: 100%"
            filterable
          >
            <el-option 
              v-for="tech in technicians" 
              :key="tech.id" 
              :label="tech.name" 
              :value="tech.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围" prop="dateRange">
          <el-date-picker
            v-model="batchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 100%"
            :shortcuts="shortcuts"
          />
        </el-form-item>
        <el-form-item label="时间段" prop="timeSlots">
          <div style="display: flex; flex-wrap: wrap; gap: 10px">
            <el-checkbox 
              v-for="slot in timeSlots" 
              :key="slot.value" 
              v-model="batchForm.selectedSlots" 
              :label="slot.value"
            >
              {{ slot.label }}
            </el-checkbox>
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="batchForm.status">
            <el-radio value="available">可用</el-radio>
            <el-radio value="off">休息</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchSubmitLoading" @click="handleBatchSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { scheduleApi, technicianApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const batchSubmitLoading = ref(false)
const batchDialogVisible = ref(false)
const batchFormRef = ref(null)
const schedules = ref([])
const technicians = ref([])

const searchForm = reactive({
  technician_id: '',
  date: null,
  status: ''
})

const batchForm = reactive({
  technician_id: null,
  dateRange: [],
  selectedSlots: [],
  status: 'available'
})

const timeSlots = [
  { label: '09:00-10:00', value: { start_time: '09:00:00', end_time: '10:00:00' } },
  { label: '10:00-11:00', value: { start_time: '10:00:00', end_time: '11:00:00' } },
  { label: '11:00-12:00', value: { start_time: '11:00:00', end_time: '12:00:00' } },
  { label: '14:00-15:00', value: { start_time: '14:00:00', end_time: '15:00:00' } },
  { label: '15:00-16:00', value: { start_time: '15:00:00', end_time: '16:00:00' } },
  { label: '16:00-17:00', value: { start_time: '16:00:00', end_time: '17:00:00' } },
  { label: '17:00-18:00', value: { start_time: '17:00:00', end_time: '18:00:00' } },
  { label: '18:00-19:00', value: { start_time: '18:00:00', end_time: '19:00:00' } }
]

const shortcuts = [
  {
    text: '本周',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 7)
      return [start, end]
    }
  },
  {
    text: '下周',
    value: () => {
      const start = new Date()
      const end = new Date()
      start.setTime(start.getTime() + 3600 * 1000 * 24)
      end.setTime(end.getTime() + 3600 * 1000 * 24 * 7)
      return [start, end]
    }
  },
  {
    text: '本月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 30)
      return [start, end]
    }
  }
]

const batchRules = {
  technician_id: [{ required: true, message: '请选择技师', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择日期范围', trigger: 'change' }],
  selectedSlots: [{ 
    required: true, 
    message: '请选择时间段', 
    trigger: 'change',
    validator: (rule, value, callback) => {
      if (value && value.length > 0) {
        callback()
      } else {
        callback(new Error('请选择时间段'))
      }
    }
  }]
}

const getStatusText = (status) => {
  const map = {
    available: '可用',
    booked: '已约',
    off: '休息'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    available: 'success',
    booked: 'warning',
    off: 'info'
  }
  return map[status] || 'info'
}

const fetchTechnicians = async () => {
  try {
    const res = await technicianApi.getAll({ status: 'active' })
    technicians.value = res.data
  } catch (error) {
    console.error('获取技师列表失败:', error)
  }
}

const fetchSchedules = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.technician_id) params.technician_id = searchForm.technician_id
    if (searchForm.date) params.date = dayjs(searchForm.date).format('YYYY-MM-DD')
    if (searchForm.status) params.status = searchForm.status
    
    const res = await scheduleApi.getAll(params)
    schedules.value = res.data
  } catch (error) {
    console.error('获取排班列表失败:', error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.technician_id = ''
  searchForm.date = null
  searchForm.status = ''
  fetchSchedules()
}

const handleBatchCreate = () => {
  Object.assign(batchForm, {
    technician_id: null,
    dateRange: [],
    selectedSlots: [],
    status: 'available'
  })
  batchDialogVisible.value = true
}

const handleEdit = (row) => {
  ElMessage.info('编辑功能开发中')
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该排班吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await scheduleApi.delete(row.id)
    ElMessage.success('删除成功')
    fetchSchedules()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleBatchSubmit = async () => {
  const valid = await batchFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  batchSubmitLoading.value = true
  try {
    const time_slots = batchForm.selectedSlots.map(slot => ({
      start_time: slot.start_time,
      end_time: slot.end_time
    }))
    
    await scheduleApi.batchCreate({
      technician_id: batchForm.technician_id,
      start_date: dayjs(batchForm.dateRange[0]).format('YYYY-MM-DD'),
      end_date: dayjs(batchForm.dateRange[1]).format('YYYY-MM-DD'),
      time_slots,
      status: batchForm.status
    })
    
    ElMessage.success('批量排班成功')
    batchDialogVisible.value = false
    fetchSchedules()
  } catch (error) {
    console.error('批量排班失败:', error)
  } finally {
    batchSubmitLoading.value = false
  }
}

onMounted(() => {
  fetchTechnicians()
  fetchSchedules()
})
</script>

<style scoped>
.schedules-page {
  width: 100%;
}
</style>
