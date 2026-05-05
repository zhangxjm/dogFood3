<template>
  <div class="reservations-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新建预约
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="会议室">
          <el-select v-model="searchForm.roomId" placeholder="全部会议室" clearable filterable>
            <el-option v-for="room in roomOptions" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.approvalStatus" placeholder="全部状态" clearable>
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="会议主题/会议室" clearable @keyup.enter="handleSearch" />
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
    
    <el-dialog v-model="dialogVisible" title="新建预约" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="会议室" prop="roomId">
          <el-select v-model="form.roomId" placeholder="请选择会议室" style="width: 100%;" filterable @change="handleRoomChange">
            <el-option v-for="room in availableRooms" :key="room.id" :label="room.roomName" :value="room.id">
              <span>{{ room.roomName }}</span>
              <span style="color: #909399; font-size: 12px;">({{ room.location }}, 容纳{{ room.capacity }}人)</span>
            </el-option>
          </el-select>
          <div v-if="selectedRoom" class="room-info">
            <el-tag type="info">位置: {{ selectedRoom.location }}</el-tag>
            <el-tag type="info">容量: {{ selectedRoom.capacity }}人</el-tag>
            <el-tag v-for="(item, index) in selectedRoom.equipmentList" :key="index" type="success" style="margin-top: 5px;">
              {{ item }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="会议主题" prop="meetingTopic">
          <el-input v-model="form.meetingTopic" placeholder="请输入会议主题" />
        </el-form-item>
        <el-form-item label="会议描述" prop="meetingDescription">
          <el-input v-model="form.meetingDescription" type="textarea" :rows="3" placeholder="请输入会议描述" />
        </el-form-item>
        <el-form-item label="参会人数" prop="attendeeCount">
          <el-input-number v-model="form.attendeeCount" :min="1" :max="selectedRoom?.capacity || 1000" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            :disabled-date="disabledDate"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            :disabled-date="disabledDate"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleCheckConflict">
          检查冲突
        </el-button>
        <el-button type="success" :loading="submitLoading" @click="handleSubmit">
          提交预约
        </el-button>
      </template>
    </el-dialog>
    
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
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getReservations, createReservation, cancelReservation, checkConflict } from '@/api/reservation'
import { getAvailableRooms } from '@/api/room'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)

const reservationList = ref([])
const currentReservation = ref({})
const availableRooms = ref([])
const roomOptions = ref([])
const selectedRoom = ref(null)

const searchForm = reactive({
  roomId: null,
  approvalStatus: null,
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  roomId: null,
  meetingTopic: '',
  meetingDescription: '',
  attendeeCount: 1,
  startTime: '',
  endTime: ''
})

const rules = {
  roomId: [{ required: true, message: '请选择会议室', trigger: 'change' }],
  meetingTopic: [{ required: true, message: '请输入会议主题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

function disabledDate(time) {
  return time.getTime() < Date.now() - 8.64e7
}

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

function handleRoomChange(roomId) {
  selectedRoom.value = availableRooms.value.find(r => r.id === roomId) || null
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.current,
      pageSize: pagination.size,
      roomId: searchForm.roomId || undefined,
      approvalStatus: searchForm.approvalStatus,
      keyword: searchForm.keyword || undefined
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

async function loadRooms() {
  try {
    const res = await getAvailableRooms()
    availableRooms.value = res.data
    roomOptions.value = res.data
  } catch (error) {
    console.error('加载会议室列表失败:', error)
  }
}

function handleSearch() {
  pagination.current = 1
  loadData()
}

function handleReset() {
  searchForm.roomId = null
  searchForm.approvalStatus = null
  searchForm.keyword = ''
  handleSearch()
}

function handleAdd() {
  form.roomId = null
  form.meetingTopic = ''
  form.meetingDescription = ''
  form.attendeeCount = 1
  form.startTime = ''
  form.endTime = ''
  selectedRoom.value = null
  dialogVisible.value = true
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

async function handleCheckConflict() {
  if (!form.roomId || !form.startTime || !form.endTime) {
    ElMessage.warning('请先选择会议室和时间')
    return
  }
  
  try {
    const res = await checkConflict({
      roomId: form.roomId,
      startTime: form.startTime,
      endTime: form.endTime
    })
    if (res.data.hasConflict) {
      ElMessage.warning(res.data.message)
    } else {
      ElMessage.success(res.data.message)
    }
  } catch (error) {
    console.error('检查冲突失败:', error)
  }
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await createReservation(form)
    ElMessage.success('预约成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交预约失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadData()
  loadRooms()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.room-info {
  margin-top: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.room-info .el-tag {
  margin-right: 5px;
}
</style>
