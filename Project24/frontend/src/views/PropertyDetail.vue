<template>
  <div class="property-detail" v-loading="loading">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item @click="router.push('/')">首页</el-breadcrumb-item>
      <el-breadcrumb-item @click="router.push('/properties')">房源列表</el-breadcrumb-item>
      <el-breadcrumb-item>{{ property?.title }}</el-breadcrumb-item>
    </el-breadcrumb>
    
    <div v-if="property" class="detail-content">
      <div class="gallery-section">
        <el-image
          :src="property.main_image || 'https://picsum.photos/800/500'"
          :preview-src-list="property.images?.length ? property.images : ['https://picsum.photos/800/500']"
          class="main-image"
          fit="cover"
          preview-teleported
        />
      </div>
      
      <div class="info-section">
        <div class="info-header">
          <div class="title-row">
            <h1 class="title">{{ property.title }}</h1>
            <el-button
              :type="isFavorite ? 'danger' : 'default'"
              @click="toggleFavorite"
              :disabled="!userStore.isLoggedIn"
            >
              <el-icon><Heart :fill="isFavorite ? 'currentColor' : 'none'" /></el-icon>
              {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
          </div>
          <div class="meta-row">
            <span class="location">
              <el-icon><Location /></el-icon>
              {{ property.city }} · {{ property.location }}
            </span>
            <span class="rating" v-if="property.avg_rating > 0">
              <el-icon><Star /></el-icon>
              {{ property.avg_rating }} 分 ({{ property.review_count }} 条评价)
            </span>
          </div>
        </div>
        
        <el-tabs v-model="activeTab" class="detail-tabs">
          <el-tab-pane label="房源详情" name="detail">
            <div class="tab-content">
              <h3>房型介绍</h3>
              <p class="description">{{ property.description }}</p>
              
              <div class="property-stats">
                <div class="stat-item">
                  <el-icon :size="24"><House /></el-icon>
                  <span>{{ property.rooms }} 室</span>
                </div>
                <div class="stat-item">
                  <el-icon :size="24"><Coffee /></el-icon>
                  <span>{{ property.bathrooms }} 卫</span>
                </div>
                <div class="stat-item">
                  <el-icon :size="24"><User /></el-icon>
                  <span>可住 {{ property.max_guests }} 人</span>
                </div>
                <div class="stat-item">
                  <el-icon :size="24"><OfficeBuilding /></el-icon>
                  <span>{{ property.property_type }}</span>
                </div>
              </div>
              
              <h3 v-if="property.amenities?.length">房源设施</h3>
              <div class="amenities-list" v-if="property.amenities?.length">
                <div v-for="(amenity, index) in property.amenities" :key="index" class="amenity-item">
                  <el-icon><Check /></el-icon>
                  {{ amenity }}
                </div>
              </div>
            </div>
          </el-tab-pane>
          
          <el-tab-pane label="评价" name="reviews">
            <div class="tab-content">
              <div v-if="reviews.length" class="reviews-list">
                <div v-for="review in reviews" :key="review.id" class="review-item">
                  <div class="review-header">
                    <el-avatar :size="40" class="review-avatar">
                      {{ review.author?.username?.charAt(0)?.toUpperCase() }}
                    </el-avatar>
                    <div class="review-meta">
                      <div class="review-author">{{ review.author?.username }}</div>
                      <div class="review-date">{{ formatDate(review.created_at) }}</div>
                    </div>
                    <el-rate v-model="review.rating" disabled show-score text-color="#ff9900" />
                  </div>
                  <p class="review-content" v-if="review.content">{{ review.content }}</p>
                </div>
              </div>
              <el-empty v-else description="暂无评价" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      
      <div class="booking-sidebar">
        <div class="booking-card">
          <div class="price-row">
            <span class="price">¥{{ property.price_per_night }}</span>
            <span class="unit">/晚</span>
          </div>
          
          <el-divider />
          
          <el-form :model="bookingForm" :rules="bookingRules" ref="bookingFormRef">
            <el-form-item prop="check_in">
              <label class="form-label">入住日期</label>
              <el-date-picker
                v-model="bookingForm.check_in"
                type="date"
                placeholder="选择入住日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                :disabled-date="disabledDateBeforeToday"
                style="width: 100%"
                @change="checkAvailability"
              />
            </el-form-item>
            
            <el-form-item prop="check_out">
              <label class="form-label">离店日期</label>
              <el-date-picker
                v-model="bookingForm.check_out"
                type="date"
                placeholder="选择离店日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                :disabled-date="disabledDateBeforeToday"
                style="width: 100%"
                @change="checkAvailability"
              />
            </el-form-item>
            
            <el-form-item prop="guests">
              <label class="form-label">入住人数</label>
              <el-select v-model="bookingForm.guests" style="width: 100%">
                <el-option
                  v-for="n in property.max_guests"
                  :key="n"
                  :label="`${n} 人`"
                  :value="n"
                />
              </el-select>
            </el-form-item>
          </el-form>
          
          <div class="price-summary" v-if="availabilityInfo">
            <div class="summary-row">
              <span>¥{{ property.price_per_night }} × {{ availabilityInfo.nights }} 晚</span>
              <span>¥{{ property.price_per_night * availabilityInfo.nights }}</span>
            </div>
            <div class="summary-row">
              <span>清洁费</span>
              <span>¥{{ property.cleaning_fee }}</span>
            </div>
            <el-divider />
            <div class="summary-row total">
              <span>总计</span>
              <span>¥{{ availabilityInfo.total_price }}</span>
            </div>
          </div>
          
          <el-button
            type="primary"
            size="large"
            class="book-btn"
            :loading="bookingLoading"
            :disabled="!userStore.isLoggedIn || !availabilityInfo?.available"
            @click="handleBooking"
          >
            {{ !userStore.isLoggedIn ? '请先登录' : (availabilityInfo?.available ? '立即预订' : '该日期不可用') }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { Location, Star, Heart, House, Coffee, User, OfficeBuilding, Check } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import propertiesApi from '../api/properties'
import bookingsApi from '../api/bookings'
import favoritesApi from '../api/favorites'
import reviewsApi from '../api/reviews'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const bookingLoading = ref(false)
const property = ref(null)
const activeTab = ref('detail')
const reviews = ref([])
const isFavorite = ref(false)
const availabilityInfo = ref(null)

const bookingFormRef = ref(null)
const bookingForm = reactive({
  check_in: '',
  check_out: '',
  guests: 1
})

const bookingRules = {
  check_in: [{ required: true, message: '请选择入住日期', trigger: 'change' }],
  check_out: [{ required: true, message: '请选择离店日期', trigger: 'change' }],
  guests: [{ required: true, message: '请选择入住人数', trigger: 'change' }]
}

const disabledDateBeforeToday = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const fetchProperty = async () => {
  loading.value = true
  try {
    const id = route.params.id
    const response = await propertiesApi.getProperty(id)
    property.value = response.data
    bookingForm.guests = Math.min(1, property.value.max_guests)
    
    if (userStore.isLoggedIn) {
      checkFavoriteStatus()
    }
  } catch (error) {
    console.error('获取房源详情失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchReviews = async () => {
  try {
    const response = await reviewsApi.getPropertyReviews(route.params.id, { per_page: 20 })
    reviews.value = response.data.reviews
  } catch (error) {
    console.error('获取评价失败:', error)
  }
}

const checkFavoriteStatus = async () => {
  try {
    const response = await favoritesApi.checkFavorite(route.params.id)
    isFavorite.value = response.data.is_favorite
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    const response = await favoritesApi.toggleFavorite(route.params.id)
    isFavorite.value = response.data.is_favorite
    ElMessage.success(isFavorite.value ? '收藏成功' : '已取消收藏')
  } catch (error) {
    console.error('收藏操作失败:', error)
  }
}

const checkAvailability = async () => {
  if (!bookingForm.check_in || !bookingForm.check_out) {
    availabilityInfo.value = null
    return
  }
  
  try {
    const response = await propertiesApi.checkAvailability(route.params.id, {
      check_in: bookingForm.check_in,
      check_out: bookingForm.check_out
    })
    availabilityInfo.value = response.data
    
    if (!response.data.available) {
      ElMessage.warning(response.data.message)
    }
  } catch (error) {
    console.error('检查可用性失败:', error)
    availabilityInfo.value = null
  }
}

const handleBooking = async () => {
  if (!bookingFormRef.value) return
  
  await bookingFormRef.value.validate(async (valid) => {
    if (valid) {
      if (!availabilityInfo.value?.available) {
        ElMessage.warning('该日期不可用')
        return
      }
      
      try {
        await ElMessageBox.confirm(
          `确认预订 ${property.value.title}？\n入住: ${bookingForm.check_in}\n离店: ${bookingForm.check_out}\n总计: ¥${availabilityInfo.value.total_price}`,
          '确认预订',
          {
            confirmButtonText: '确认',
            cancelButtonText: '取消',
            type: 'info'
          }
        )
        
        bookingLoading.value = true
        await bookingsApi.createBooking({
          property_id: property.value.id,
          check_in: bookingForm.check_in,
          check_out: bookingForm.check_out,
          guests: bookingForm.guests
        })
        
        ElMessage.success('预订成功！')
        router.push('/bookings/my')
      } catch (error) {
        if (error !== 'cancel') {
          console.error('预订失败:', error)
        }
      } finally {
        bookingLoading.value = false
      }
    }
  })
}

const formatDate = (dateStr) => {
  return dayjs(dateStr).format('YYYY-MM-DD')
}

onMounted(() => {
  fetchProperty()
  fetchReviews()
})
</script>

<style scoped>
.property-detail {
  max-width: 1400px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.detail-content {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 24px;
}

.gallery-section {
  grid-column: 1 / -1;
  margin-bottom: 8px;
}

.main-image {
  width: 100%;
  height: 400px;
  border-radius: 12px;
}

.info-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
}

.info-header {
  margin-bottom: 24px;
}

.title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 12px;
}

.title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  flex: 1;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 24px;
  font-size: 14px;
}

.location {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #606266;
}

.rating {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #e6a23c;
  font-weight: 500;
}

.detail-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }
}

.tab-content {
  h3 {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
    margin-top: 24px;
    
    &:first-child {
      margin-top: 0;
    }
  }
}

.description {
  color: #606266;
  line-height: 1.8;
  margin-bottom: 16px;
}

.property-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  color: #606266;
}

.amenities-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.amenity-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-item {
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
  
  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }
}

.review-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.review-avatar {
  background: linear-gradient(135deg, #409eff, #67c23a);
  color: white;
}

.review-meta {
  flex: 1;
}

.review-author {
  font-weight: 500;
  color: #303133;
}

.review-date {
  font-size: 12px;
  color: #909399;
}

.review-content {
  color: #606266;
  line-height: 1.6;
  margin: 0;
}

.booking-sidebar {
  position: sticky;
  top: 84px;
  height: fit-content;
}

.booking-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.price {
  font-size: 28px;
  font-weight: 600;
  color: #409eff;
}

.unit {
  color: #909399;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}

.price-summary {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  color: #606266;
  margin-bottom: 12px;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  &.total {
    font-weight: 600;
    color: #303133;
    font-size: 16px;
  }
}

.book-btn {
  width: 100%;
}
</style>
