<template>
  <div class="my-reservations-container">
    <el-card>
      <template #header>
        <span>我的预约</span>
      </template>
      
      <el-table :data="reservationList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="meetingTopic" label="会议主题" min-width="150" />
        <el-table-column prop="roomName" label="会议室" width="120" />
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
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button type="danger" link v-if="canCancel(row)" @click="handleCancel(row)">取消</el-button>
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
        <el-descriptions-item label="审批人" v-if="currentReservation.approverName">
          {{ currentReservation.approverName }}
        </el-descriptions-item>
        <el-descriptions-item label="审批意见" v-if="currentReservation.approvalComment">
          {{ currentReservation.approvalComment }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getReservations, cancelReservation } from '@/api/reservation'

const loading = ref(false)
const detailVisible = ref(false)

const reservationList = ref([])
const currentReservation = ref({})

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

function canCancel(row) {
  return row.approvalStatus !== 3 && row.approvalStatus !== 2 && dayjs(row.startTime).isAfter(dayjs())
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.current,
      pageSize: pagination.size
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

function handleView(row) {
  currentReservation.value = row
  detailVisible.value = true
}

async function handleCancel(row) {
  await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await cancelReservation(row.id)
  ElMessage.success('取消成功')
  loadData()
}

onMounted(() => {
  loadData()
})
</script>
