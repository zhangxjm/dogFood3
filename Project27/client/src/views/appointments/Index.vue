<template>
  <div class="appointments-page">
    <div class="page-header">
      <h2>预约管理</h2>
      <el-button type="primary" @click="$router.push('/appointments/create')">
        <el-icon><Plus /></el-icon>
        新建预约
      </el-button>
    </div>

    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="待确认" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
            <el-option label="未到店" value="no_show" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input 
            v-model="searchForm.keyword" 
            placeholder="客户姓名/电话" 
            clearable 
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchAppointments">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-card>
      <el-table :data="appointments" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="客户信息" width="180">
          <template #default="{ row }">
            <div>
              <div style="font-weight: 500">{{ row.customer_name }}</div>
              <div style="font-size: 12px; color: #909399">{{ row.customer_phone }}</div>
              <el-tag v-if="row.member_name" type="success" size="small" style="margin-top: 4px">
                会员: {{ row.member_name }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="服务项目" min-width="150">
          <template #default="{ row }">
            <div>
              <div>{{ row.service_name }}</div>
              <div style="font-size: 12px; color: #909399">
                ¥{{ row.service_price }} / {{ row.service_duration }}分钟
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="technician_name" label="技师" width="100" />
        <el-table-column label="预约时间" width="160">
          <template #default="{ row }">
            {{ row.appointment_date }} {{ row.appointment_time }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small" class="status-tag">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-dropdown trigger="click">
              <el-button type="primary" link size="small">
                操作
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="row.status === 'pending'" @click="handleConfirm(row)">
                    确认预约
                  </el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'confirmed'" @click="handleComplete(row)">
                    完成服务
                  </el-dropdown-item>
                  <el-dropdown-item v-if="['pending', 'confirmed'].includes(row.status)" @click="handleCancel(row)">
                    取消预约
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleView(row)">
                    查看详情
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog 
      v-model="detailDialogVisible" 
      title="预约详情" 
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentAppointment">
        <el-descriptions-item label="客户姓名">{{ currentAppointment.customer_name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentAppointment.customer_phone }}</el-descriptions-item>
        <el-descriptions-item label="会员信息">
          <el-tag v-if="currentAppointment.member_name" type="success">
            {{ currentAppointment.member_name }} ({{ currentAppointment.member_level }})
          </el-tag>
          <span v-else>非会员</span>
        </el-descriptions-item>
        <el-descriptions-item label="预约状态">
          <el-tag :type="getStatusType(currentAppointment.status)">
            {{ getStatusText(currentAppointment.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="服务项目" :span="2">
          {{ currentAppointment.service_name }}
          <span style="color: #909399; margin-left: 10px">
            ¥{{ currentAppointment.service_price }} / {{ currentAppointment.service_duration }}分钟
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="服务技师">{{ currentAppointment.technician_name }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">
          {{ currentAppointment.appointment_date }} {{ currentAppointment.appointment_time }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentAppointment.notes || '无' }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { appointmentApi, consumptionApi } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'

const router = useRouter()
const loading = ref(false)
const appointments = ref([])
const detailDialogVisible = ref(false)
const currentAppointment = ref(null)

const searchForm = reactive({
  status: '',
  dateRange: [],
  keyword: ''
})

const getStatusText = (status) => {
  const map = {
    pending: '待确认',
    confirmed: '已确认',
    completed: '已完成',
    cancelled: '已取消',
    no_show: '未到店'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    pending: 'warning',
    confirmed: 'primary',
    completed: 'success',
    cancelled: 'info',
    no_show: 'danger'
  }
  return map[status] || 'info'
}

const fetchAppointments = async () => {
  loading.value = true
  try {
    const params = {}
    if (searchForm.status) params.status = searchForm.status
    if (searchForm.keyword) params.keyword = searchForm.keyword
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.start_date = dayjs(searchForm.dateRange[0]).format('YYYY-MM-DD')
      params.end_date = dayjs(searchForm.dateRange[1]).format('YYYY-MM-DD')
    }
    
    const res = await appointmentApi.getAll(params)
    appointments.value = res.data
  } catch (error) {
    console.error('获取预约列表失败:', error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.status = ''
  searchForm.dateRange = []
  searchForm.keyword = ''
  fetchAppointments()
}

const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm('确定要确认该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await appointmentApi.updateStatus(row.id, { status: 'confirmed' })
    ElMessage.success('预约已确认')
    fetchAppointments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认预约失败:', error)
    }
  }
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要完成该服务吗？完成后将生成消费记录。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await consumptionApi.create({
      appointment_id: row.id,
      member_id: row.member_id || null,
      customer_name: row.customer_name,
      customer_phone: row.customer_phone,
      service_id: row.service_id,
      technician_id: row.technician_id,
      service_name: row.service_name,
      price: row.service_price,
      actual_amount: row.service_price,
      payment_method: 'cash'
    })
    
    ElMessage.success('服务已完成，消费记录已生成')
    fetchAppointments()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('完成服务失败:', error)
    }
  }
}

const handleCancel = async (row) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入取消原因（可选）', '取消预约', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.*/,
      inputErrorMessage: '请输入取消原因'
    }).catch(() => ({ value: '' }))
    
    if (reason !== undefined) {
      await appointmentApi.cancel(row.id, { reason })
      ElMessage.success('预约已取消')
      fetchAppointments()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预约失败:', error)
    }
  }
}

const handleView = async (row) => {
  try {
    const res = await appointmentApi.getById(row.id)
    currentAppointment.value = res.data
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取预约详情失败:', error)
  }
}

onMounted(() => {
  fetchAppointments()
})
</script>

<style scoped>
.appointments-page {
  width: 100%;
}
</style>
