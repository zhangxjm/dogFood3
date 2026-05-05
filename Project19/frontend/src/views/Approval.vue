<template>
  <div class="approval-container">
    <el-card>
      <template #header>
        <span>预约审批</span>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.approvalStatus" placeholder="全部状态" clearable>
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="reservationList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="meetingTopic" label="会议主题" min-width="150" />
        <el-table-column prop="roomName" label="会议室" width="120" />
        <el-table-column prop="userName" label="预约人" width="100" />
        <el-table-column prop="attendeeCount" label="参会人数" width="100">
          <template #default="{ row }">{{ row.attendeeCount || '-' }}</template>
        </el-table-column>
        <el-table-column label="预约时间" min-width="250">
          <template #default="{ row }">
            <div>{{ formatDateTime(row.startTime) }}</div>
            <div style="color: #909399;">至 {{ formatDateTime(row.endTime) }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="approvalStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getApprovalStatusType(row.approvalStatus)">{{ getApprovalStatusText(row.approvalStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <template v-if="row.approvalStatus === 0">
              <el-button type="success" link @click="handleApprove(row, 1)">通过</el-button>
              <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>
    
    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="会议主题">{{ currentReservation.meetingTopic }}</el-descriptions-item>
        <el-descriptions-item label="会议室">{{ currentReservation.roomName }}</el-descriptions-item>
        <el-descriptions-item label="预约人">{{ currentReservation.userName }}</el-descriptions-item>
        <el-descriptions-item label="参会人数">{{ currentReservation.attendeeCount || '-' }}人</el-descriptions-item>
        <el-descriptions-item label="会议描述">{{ currentReservation.meetingDescription || '-' }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">
          <div>{{ formatDateTime(currentReservation.startTime) }}</div>
          <div>至 {{ formatDateTime(currentReservation.endTime) }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getApprovalStatusType(currentReservation.approvalStatus)">
            {{ getApprovalStatusText(currentReservation.approvalStatus) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <div v-if="currentReservation.approvalStatus === 0" style="margin-top: 20px;">
        <el-input
          v-model="approvalComment"
          type="textarea"
          :rows="2"
          placeholder="请输入审批意见（可选）"
        />
        <div style="margin-top: 10px;">
          <el-button type="success" @click="submitApprove(1)">通过</el-button>
          <el-button type="danger" @click="submitApprove(2)">拒绝</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getReservations, approveReservation } from '@/api/reservation'

const loading = ref(false)
const detailVisible = ref(false)
const approvalComment = ref('')

const reservationList = ref([])
const currentReservation = ref({})

const searchForm = reactive({
  approvalStatus: 0
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

function getApprovalStatusType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

function getApprovalStatusText(status) {
  const map = { 0: '待审批', 1: '已通过', 2: '已拒绝', 3: '已取消' }
  return map[status] || '未知'
}

function formatDateTime(date) {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.current,
      pageSize: pagination.size,
      approvalStatus: searchForm.approvalStatus
    }
    const res = await getReservations(params)
    reservationList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载预约列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.current = 1
  loadData()
}

function handleReset() {
  searchForm.approvalStatus = 0
  handleSearch()
}

function handleView(row) {
  currentReservation.value = row
  approvalComment.value = ''
  detailVisible.value = true
}

async function handleApprove(row, status) {
  const action = status === 1 ? '通过' : '拒绝'
  await ElMessageBox.confirm(`确定要${action}该预约吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  await approveReservation({
    reservationId: row.id,
    approvalStatus: status
  })
  ElMessage.success(`${action}成功`)
  loadData()
}

async function handleReject(row) {
  await handleApprove(row, 2)
}

async function submitApprove(status) {
  const action = status === 1 ? '通过' : '拒绝'
  await approveReservation({
    reservationId: currentReservation.value.id,
    approvalStatus: status,
    approvalComment: approvalComment.value
  })
  ElMessage.success(`${action}成功`)
  detailVisible.value = false
  loadData()
}

onMounted(() => {
  loadData()
})
</script>
