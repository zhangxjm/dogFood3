<template>
  <div class="my-bookings">
    <div class="page-header">
      <h1>我的预订</h1>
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
          <span class="booking-id">预订编号: {{ booking.id }}</span>
          <el-tag :type="getStatusType(booking.status)" size="large">
            {{ getStatusText(booking.status) }}
          </el-tag>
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
              <div class="property-meta">
                <span>{{ booking.property?.rooms }}室 · {{ booking.property?.bathrooms }}卫</span>
              </div>
            </div>
          </div>
          
          <div class="booking-details">
            <div class="detail-item">
              <span class="label">入住日期</span>
              <span class="value">{{ booking.check_in }}</span>
            </div>
            <div class="detail-item">
              <span class="label">离店日期</span>
              <span class="value">{{ booking.check_out }}</span>
            </div>
            <div class="detail-item">
              <span class="label">入住人数</span>
              <span class="value">{{ booking.guests }} 人</span>
            </div>
            <div class="detail-item total">
              <span class="label">订单总额</span>
              <span class="value price">¥{{ booking.total_price }}</span>
            </div>
          </div>
        </div>
        
        <div class="booking-actions">
          <template v-if="booking.status === 'pending' || booking.status === 'confirmed'">
            <el-button type="danger" @click="cancelBooking(booking)">
              取消预订
            </el-button>
          </template>
          
          <template v-if="booking.status === 'completed' && !booking.has_review">
            <el-button type="primary" @click="showReviewDialog(booking)">
              发表评价
            </el-button>
          </template>
          
          <template v-else-if="booking.status === 'completed' && booking.has_review">
            <el-tag type="success">已评价</el-tag>
          </template>
        </div>
      </div>
      
      <el-empty v-if="!loading && bookings.length === 0" description="暂无预订记录" />
    </div>
    
    <el-dialog
      v-model="reviewDialogVisible"
      title="发表评价"
      width="500px"
    >
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" show-score text-color="#ff9900" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            placeholder="请分享您的入住体验..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="reviewLoading">
          提交评价
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Location } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import bookingsApi from '../api/bookings'
import reviewsApi from '../api/reviews'

const router = useRouter()

const loading = ref(false)
const bookings = ref([])
const statusFilter = ref('')

const reviewDialogVisible = ref(false)
const reviewLoading = ref(false)
const currentBooking = ref(null)
const reviewForm = reactive({
  rating: 5,
  content: ''
})

const statusMap = {
  pending: { text: '待确认', type: 'warning' },
  confirmed: { text: '已确认', type: 'primary' },
  checked_in: { text: '已入住', type: 'success' },
  completed: { text: '已完成', type: '' },
  cancelled: { text: '已取消', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || ''

const fetchBookings = async () => {
  loading.value = true
  try {
    const response = await bookingsApi.getMyBookings(statusFilter.value || null)
    bookings.value = response.data.bookings
  } catch (error) {
    console.error('获取预订列表失败:', error)
  } finally {
    loading.value = false
  }
}

const goToProperty = (id) => {
  router.push(`/properties/${id}`)
}

const cancelBooking = async (booking) => {
  try {
    await ElMessageBox.confirm(
      '确定要取消该预订吗？',
      '取消预订',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await bookingsApi.cancelBooking(booking.id)
    ElMessage.success('预订已取消')
    fetchBookings()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预订失败:', error)
    }
  }
}

const showReviewDialog = (booking) => {
  currentBooking.value = booking
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewDialogVisible.value = true
}

const submitReview = async () => {
  if (!currentBooking.value) return
  
  reviewLoading.value = true
  try {
    await reviewsApi.createReview({
      booking_id: currentBooking.value.id,
      rating: reviewForm.rating,
      content: reviewForm.content
    })
    
    ElMessage.success('评价提交成功')
    reviewDialogVisible.value = false
    fetchBookings()
  } catch (error) {
    console.error('提交评价失败:', error)
  } finally {
    reviewLoading.value = false
  }
}

onMounted(() => {
  fetchBookings()
})
</script>

<style scoped>
.my-bookings {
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

.booking-id {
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
  margin-bottom: 8px;
}

.property-meta {
  font-size: 13px;
  color: #606266;
}

.booking-details {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
}

.detail-item {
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

.detail-item .label {
  color: #909399;
}

.detail-item .value {
  color: #303133;
}

.detail-item .price {
  color: #409eff;
  font-size: 18px;
}

.booking-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}
</style>
