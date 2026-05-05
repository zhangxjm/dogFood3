<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>寄养预约</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增预约
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" style="margin-bottom: 20px">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 150px" @change="fetchBookings">
            <el-option label="待确认" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已入住" value="checkin" />
            <el-option label="已退房" value="checkout" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchBookings">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-form-item>
      </el-form>

      <el-table :data="bookings" v-loading="loading" stripe>
        <el-table-column prop="bookingNo" label="预约单号" width="200" />
        <el-table-column label="用户">
          <template #default="scope">
            {{ scope.row.user?.realName || scope.row.user?.username }}
          </template>
        </el-table-column>
        <el-table-column label="宠物">
          <template #default="scope">
            {{ scope.row.pet?.name }}
            <el-tag size="small" style="margin-left: 5px">
              {{ petTypeMap[scope.row.pet?.type] || scope.row.pet?.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="房间">
          <template #default="scope">
            {{ scope.row.room?.roomNumber }} - {{ scope.row.room?.name }}
          </template>
        </el-table-column>
        <el-table-column label="入住日期">
          <template #default="scope">
            {{ formatDate(scope.row.checkInDate) }}
          </template>
        </el-table-column>
        <el-table-column label="离店日期">
          <template #default="scope">
            {{ formatDate(scope.row.checkOutDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="天数" />
        <el-table-column prop="totalAmount" label="金额">
          <template #default="scope">
            ¥{{ scope.row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="bookingStatusTagMap[scope.row.status]">
              {{ bookingStatusMap[scope.row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleView(scope.row)">详情</el-button>
            <template v-if="userStore.isStaff">
              <template v-if="scope.row.status === 'pending'">
                <el-button type="success" link @click="handleUpdateStatus(scope.row, 'confirmed')">确认</el-button>
              </template>
              <template v-if="scope.row.status === 'confirmed'">
                <el-button type="success" link @click="handleUpdateStatus(scope.row, 'checkin')">入住</el-button>
              </template>
              <template v-if="scope.row.status === 'checkin'">
                <el-button type="warning" link @click="handleUpdateStatus(scope.row, 'checkout')">退房</el-button>
              </template>
            </template>
            <template v-else>
              <template v-if="['pending', 'confirmed'].includes(scope.row.status)">
                <el-button type="danger" link @click="handleCancel(scope.row)">取消</el-button>
              </template>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchBookings"
        @current-change="fetchBookings"
        style="justify-content: flex-end; margin-top: 20px"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isAdd ? '新增预约' : '预约详情'"
      width="700px"
      @close="resetForm"
    >
      <template v-if="isAdd">
        <el-form
          :model="bookingForm"
          :rules="rules"
          ref="bookingFormRef"
          label-width="100px"
        >
          <el-form-item label="选择宠物" prop="petId">
            <el-select v-model="bookingForm.petId" placeholder="请选择宠物" style="width: 100%">
              <el-option
                v-for="pet in myPets"
                :key="pet.id"
                :label="`${pet.name} (${petTypeMap[pet.type]})`"
                :value="pet.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="选择房间" prop="roomId">
            <el-select v-model="bookingForm.roomId" placeholder="请选择房间" style="width: 100%">
              <el-option
                v-for="room in availableRooms"
                :key="room.id"
                :label="`${room.roomNumber} - ${room.name} (¥${room.pricePerDay}/天)`"
                :value="room.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="入住日期" prop="checkInDate">
            <el-date-picker
              v-model="bookingForm.checkInDate"
              type="date"
              placeholder="请选择入住日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="离店日期" prop="checkOutDate">
            <el-date-picker
              v-model="bookingForm.checkOutDate"
              type="date"
              placeholder="请选择离店日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="特殊要求" prop="specialRequests">
            <el-input
              v-model="bookingForm.specialRequests"
              type="textarea"
              :rows="3"
              placeholder="请输入特殊要求（选填）"
            />
          </el-form-item>
        </el-form>
      </template>
      <template v-else>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预约单号">{{ currentBooking.bookingNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="bookingStatusTagMap[currentBooking.status]">
              {{ bookingStatusMap[currentBooking.status] }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用户">{{ currentBooking.user?.realName || currentBooking.user?.username }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentBooking.user?.phone }}</el-descriptions-item>
          <el-descriptions-item label="宠物">{{ currentBooking.pet?.name }}</el-descriptions-item>
          <el-descriptions-item label="宠物类型">{{ petTypeMap[currentBooking.pet?.type] }}</el-descriptions-item>
          <el-descriptions-item label="房间">{{ currentBooking.room?.roomNumber }} - {{ currentBooking.room?.name }}</el-descriptions-item>
          <el-descriptions-item label="房间类型">{{ roomTypeMap[currentBooking.room?.type] }}</el-descriptions-item>
          <el-descriptions-item label="入住日期">{{ formatDate(currentBooking.checkInDate) }}</el-descriptions-item>
          <el-descriptions-item label="离店日期">{{ formatDate(currentBooking.checkOutDate) }}</el-descriptions-item>
          <el-descriptions-item label="寄养天数">{{ currentBooking.duration }} 天</el-descriptions-item>
          <el-descriptions-item label="总金额">¥{{ currentBooking.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="特殊要求" :span="2">{{ currentBooking.specialRequests || '无' }}</el-descriptions-item>
        </el-descriptions>

        <div style="margin-top: 20px">
          <h4 style="margin-bottom: 10px">喂养/护理记录</h4>
          <el-table :data="feedingRecords" v-loading="recordsLoading" stripe size="small">
            <el-table-column prop="recordTime" label="时间" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.recordTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="100">
              <template #default="scope">
                {{ feedingTypeMap[scope.row.type] }}
              </template>
            </el-table-column>
            <el-table-column prop="content" label="内容" />
            <el-table-column prop="amount" label="数量" width="100" />
            <el-table-column prop="operator.realName" label="操作人" width="100" />
          </el-table>

          <template v-if="userStore.isStaff">
            <el-divider />
            <h4 style="margin-bottom: 10px">添加记录</h4>
            <el-form :model="recordForm" :inline="true">
              <el-form-item label="类型">
                <el-select v-model="recordForm.type" placeholder="请选择类型" style="width: 150px">
                  <el-option v-for="(label, value) in feedingTypeMap" :key="value" :label="label" :value="value" />
                </el-select>
              </el-form-item>
              <el-form-item label="内容">
                <el-input v-model="recordForm.content" placeholder="请输入内容" style="width: 300px" />
              </el-form-item>
              <el-form-item label="数量">
                <el-input v-model="recordForm.amount" placeholder="数量" style="width: 100px" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="addRecord">添加</el-button>
              </el-form-item>
            </el-form>
          </template>
        </div>
      </template>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button v-if="isAdd" type="primary" :loading="submitLoading" @click="handleSubmit">
          提交预约
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { bookingApi, petApi, roomApi, feedingRecordApi } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const loading = ref(false)
const recordsLoading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isAdd = ref(false)
const bookings = ref([])
const myPets = ref([])
const availableRooms = ref([])
const feedingRecords = ref([])
const currentBooking = ref({})
const bookingFormRef = ref(null)

const searchForm = reactive({
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const bookingForm = reactive({
  petId: null,
  roomId: null,
  checkInDate: '',
  checkOutDate: '',
  specialRequests: ''
})

const recordForm = reactive({
  type: 'feed',
  content: '',
  amount: ''
})

const petTypeMap = {
  dog: '狗',
  cat: '猫',
  other: '其他'
}

const roomTypeMap = {
  standard: '标准间',
  premium: '高级间',
  luxury: '豪华间'
}

const bookingStatusMap = {
  pending: '待确认',
  confirmed: '已确认',
  checkin: '已入住',
  checkout: '已退房',
  completed: '已完成',
  cancelled: '已取消'
}

const bookingStatusTagMap = {
  pending: 'warning',
  confirmed: 'primary',
  checkin: 'success',
  checkout: 'info',
  completed: 'info',
  cancelled: 'danger'
}

const feedingTypeMap = {
  feed: '喂食',
  water: '喂水',
  exercise: '运动',
  medication: '用药',
  grooming: '美容',
  health: '健康检查',
  other: '其他'
}

const rules = {
  petId: [{ required: true, message: '请选择宠物', trigger: 'change' }],
  roomId: [{ required: true, message: '请选择房间', trigger: 'change' }],
  checkInDate: [{ required: true, message: '请选择入住日期', trigger: 'change' }],
  checkOutDate: [{ required: true, message: '请选择离店日期', trigger: 'change' }]
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : ''
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : ''
}

const fetchBookings = async () => {
  loading.value = true
  try {
    let res
    if (userStore.isStaff) {
      res = await bookingApi.getList({
        status: searchForm.status || undefined,
        page: pagination.page,
        pageSize: pagination.pageSize
      })
      bookings.value = res.data.list
      pagination.total = res.data.total
    } else {
      res = await bookingApi.getMyBookings({
        status: searchForm.status || undefined,
        page: pagination.page,
        pageSize: pagination.pageSize
      })
      bookings.value = res.data.list
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('Fetch bookings error:', error)
  } finally {
    loading.value = false
  }
}

const fetchMyPets = async () => {
  try {
    const res = await petApi.getMyPets()
    myPets.value = res.data
  } catch (error) {
    console.error('Fetch my pets error:', error)
  }
}

const fetchAvailableRooms = async () => {
  try {
    const res = await roomApi.getAvailable()
    availableRooms.value = res.data
  } catch (error) {
    console.error('Fetch available rooms error:', error)
  }
}

const fetchFeedingRecords = async (bookingId) => {
  recordsLoading.value = true
  try {
    const res = await feedingRecordApi.getByBooking(bookingId)
    feedingRecords.value = res.data
  } catch (error) {
    console.error('Fetch feeding records error:', error)
  } finally {
    recordsLoading.value = false
  }
}

const handleAdd = () => {
  isAdd.value = true
  resetForm()
  fetchMyPets()
  fetchAvailableRooms()
  dialogVisible.value = true
}

const handleView = (row) => {
  isAdd.value = false
  currentBooking.value = row
  fetchFeedingRecords(row.id)
  dialogVisible.value = true
}

const handleUpdateStatus = async (row, status) => {
  const statusText = {
    confirmed: '确认',
    checkin: '入住',
    checkout: '退房'
  }
  ElMessageBox.confirm(`确定要${statusText[status]}该预约吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await bookingApi.updateStatus(row.id, { status })
      ElMessage.success('操作成功')
      fetchBookings()
    } catch (error) {
      console.error('Update status error:', error)
    }
  }).catch(() => {})
}

const handleCancel = async (row) => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await bookingApi.cancel(row.id)
      ElMessage.success('取消成功')
      fetchBookings()
    } catch (error) {
      console.error('Cancel booking error:', error)
    }
  }).catch(() => {})
}

const addRecord = async () => {
  if (!recordForm.content) {
    ElMessage.warning('请输入记录内容')
    return
  }
  try {
    await feedingRecordApi.create({
      bookingId: currentBooking.value.id,
      type: recordForm.type,
      content: recordForm.content,
      amount: recordForm.amount
    })
    ElMessage.success('添加成功')
    recordForm.content = ''
    recordForm.amount = ''
    fetchFeedingRecords(currentBooking.value.id)
  } catch (error) {
    console.error('Add record error:', error)
  }
}

const resetForm = () => {
  Object.assign(bookingForm, {
    petId: null,
    roomId: null,
    checkInDate: '',
    checkOutDate: '',
    specialRequests: ''
  })
  Object.assign(recordForm, {
    type: 'feed',
    content: '',
    amount: ''
  })
  feedingRecords.value = []
  if (bookingFormRef.value) {
    bookingFormRef.value.resetFields()
  }
}

const handleSubmit = async () => {
  if (!bookingFormRef.value) return
  await bookingFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await bookingApi.create(bookingForm)
        ElMessage.success('预约成功')
        dialogVisible.value = false
        fetchBookings()
      } catch (error) {
        console.error('Submit booking error:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchBookings()
})
</script>
