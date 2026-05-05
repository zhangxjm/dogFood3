<template>
  <div class="host-bookings">
    <div class="page-header">
      <h1>订单管理</h1>
      <el-radio-group v-model="statusFilter" @change="fetchBookings">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="pending">待确认</el-radio-button>
        <el-radio-button label="confirmed">已确认</el-radio-button>
        <el-radio-button label="checked_in">已入住</el-radio-button>
        <el-radio-button label="completed">已完成</el-radio-button>
        <el-radio-button label="cancelled">已取消</el-radio-button>
      </el-radio-group>
    </div>
    
    <div class="bookings-list" v-loading="loading">
      <div
        v-for="booking in bookings"
        :key="booking.id"
        class="booking-card"
      >
        <div class="booking-header">
          <div class="booking-info">
            <span class="booking-id">订单编号: {{ booking.id }}</span>
            <el-tag :type="getStatusType(booking.status)" size="large">
              {{ getStatusText(booking.status) }}
            </el-tag>
          </div>
          <span class="booking-date">{{ formatDate(booking.created_at) }}</span>
        </div>
        
        <div class="booking-content">
          <div class="property-info" @click="goToProperty(booking.property_id)">
            <img
              :src="booking.property?.main_image || 'https://picsum.photos/200/150'"
              class="property-image"
            />
            <div class="property-details">
              <h3 class="property-title">{{ booking.property?.title }}</h3>
              <div class="property-location">
                <el-icon><Location /></el-icon>
                {{ booking.property?.city }} · {{ booking.property?.location }}
              </div>
            </div>
          </div>
          
          <div class="booking-details">
            <div class="detail-row">
              <span class="label">房客</span>
              <span class="value">{{ booking.guest?.username }}</span>
            </div>
            <div class="detail-row">
              <span class="label">入住日期</span>
              <span class="value">{{ booking.check_in }}</span>
            </div>
            <div class="detail-row">
              <span class="label">离店日期</span>
              <span class="value">{{ booking.check_out }}</span>
            </div>
            <div class="detail-row">
              <span class="label">入住人数</span>
              <span class="value">{{ booking.guests }} 人</span>
            </div>
            <div class="detail-row total">
              <span class="label">订单总额</span>
              <span class="value price">¥{{ booking.total_price }}</span>
            </div>
          </div>
        </div>
        
        <div class="booking-actions">
          <template v-if="booking.status === 'pending'">
            <el-button type="danger" @click="cancelBooking(booking)">
              取消订单
            </el-button>
            <el-button type="primary" @click="confirmBooking(booking)">
              确认订单
            </el-button>
          </template>
          
          <template v-if="booking.status === 'confirmed'">
            <el-button type="danger" @click="cancelBooking(booking)">
              取消订单
            </el-button>
            <el-button type="success" @click="checkinBooking(booking)">
              办理入住
            </el-button>
          </template>
          
          <template v-if="booking.status === 'checked_in'">
            <el-button type="primary" @click="checkoutBooking(booking)">
              办理退房
            </el-button>
          </template>
        </div>
      </div>
      
      <el-empty v-if="!loading && bookings.length === 0" description="暂无订单记录" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Location } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import hostApi from '../../api/host'

const router = useRouter()

const loading = ref(false)
const bookings = ref([])
const statusFilter = ref('')

const statusMap = {
  pending: { text: '待确认', type: 'warning' },
  confirmed: { text: '已确认', type: 'primary' },
  checked_in: { text: '已入住', type: 'success' },
  completed: { text: '已完成', type: '' },
  cancelled: { text: '已取消', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || ''
const formatDate = (dateStr) => dayjs(dateStr).format('YYYY-MM-DD HH:mm')

const fetchBookings = async () => {
  loading.value = true
  try {
    const response = await hostApi.getBookings(statusFilter.value || null)
    bookings.value = response.data.bookings
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const goToProperty = (id) => {
  router.push(`/properties/${id}`)
}

const confirmBooking = async (booking) => {
  try {
    await ElMessageBox.confirm(
      '确定要确认该订单吗？',
      '确认订单',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    await hostApi.confirmBooking(booking.id)
    ElMessage.success('订单已确认')
    fetchBookings()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认订单失败:', error)
    }
  }
}

const checkinBooking = async (booking) => {
  try {
    await ElMessageBox.confirm(
      '确定要为该订单办理入住吗？',
      '办理入住',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    await hostApi.checkinBooking(booking.id)
    ElMessage.success('入住办理成功')
    fetchBookings()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('办理入住失败:', error)
    }
  }
}

const checkoutBooking = async (booking) => {
  try {
    await ElMessageBox.confirm(
      '确定要为该订单办理退房吗？',
      '办理退房',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    await hostApi.checkoutBooking(booking.id)
    ElMessage.success('退房办理成功')
    fetchBookings()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('办理退房失败:', error)
    }
  }
}

const cancelBooking = async (booking) => {
  try {
    await ElMessageBox.confirm(
      '确定要取消该订单吗？',
      '取消订单',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await hostApi.cancelBooking(booking.id)
    ElMessage.success('订单已取消')
    fetchBookings()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
}

onMounted(() => {
  fetchBookings()
})
</script>

<style scoped>
.host-bookings {
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

.bookings-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.booking-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.booking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.booking-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.booking-id {
  color: #909399;
  font-size: 13px;
}

.booking-date {
  color: #909399;
  font-size: 13px;
}

.booking-content {
  display: grid;
  grid-template-columns: 1fr 240px;
  gap: 24px;
}

.property-info {
  display: flex;
  gap: 16px;
  cursor: pointer;
}

.property-image {
  width: 160px;
  height: 120px;
  border-radius: 8px;
  object-fit: cover;
}

.property-details {
  flex: 1;
}

.property-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.property-location {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.booking-details {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  &.total {
    padding-top: 12px;
    margin-top: 12px;
    border-top: 1px solid #ebeef5;
    
    .label {
      font-weight: 500;
      color: #303133;
    }
    
    .value {
      font-weight: 600;
    }
  }
}

.detail-row .label {
  color: #909399;
}

.detail-row .value {
  color: #303133;
}

.detail-row .price {
  color: #409eff;
  font-size: 18px;
}

.booking-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}
</style>
