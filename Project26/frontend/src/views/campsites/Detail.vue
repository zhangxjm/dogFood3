<template>
  <div>
    <Header />
    
    <div class="container">
      <div class="page-header">
        <el-button link @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回列表
        </el-button>
      </div>
      
      <el-empty v-if="loading" description="加载中..." />
      
      <div v-else>
        <el-row :gutter="20">
          <el-col :span="16">
            <el-card>
              <template #header>
                <div class="flex flex-between">
                  <h2 class="page-title" style="margin: 0;">{{ campsite.name }}</h2>
                  <el-tag v-if="campsite.status === 'available'" type="success">可预订</el-tag>
                  <el-tag v-else type="warning">维护中</el-tag>
                </div>
              </template>
              
              <div class="campsite-detail-image mb-20">
                <el-carousel v-if="campsite.images && campsite.images.length > 0" :height="400">
                  <el-carousel-item v-for="(img, index) in campsite.images" :key="index">
                    <img :src="img" :alt="`图片${index + 1}`" style="width: 100%; height: 100%; object-fit: cover;" />
                  </el-carousel-item>
                </el-carousel>
                <div v-else class="flex flex-center" style="height: 400px; background: #f0f0f0;">
                  <el-icon :size="80"><Picture /></el-icon>
                </div>
              </div>
              
              <div class="mb-20">
                <h3>营地介绍</h3>
                <p>{{ campsite.description || '暂无介绍' }}</p>
              </div>
              
              <div class="mb-20">
                <h3>设施服务</h3>
                <div class="flex flex-wrap gap-10">
                  <el-tag v-for="(amenity, index) in campsite.amenities" :key="index">{{ amenity }}</el-tag>
                  <el-tag v-if="(!campsite.amenities || campsite.amenities.length === 0)" type="info">暂无设施信息</el-tag>
                </div>
              </div>
              
              <div>
                <h3>用户评价 ({{ reviewTotal }})</h3>
                <div v-if="reviews.length === 0" class="empty-state" style="padding: 40px 0;">
                  <el-icon :size="48"><ChatLineSquare /></el-icon>
                  <p>暂无评价</p>
                </div>
                <div v-else>
                  <div v-for="review in reviews" :key="review.id" class="review-item" style="padding: 15px 0; border-bottom: 1px solid #eee;">
                    <div class="flex gap-10 mb-10">
                      <el-avatar :size="40">
                        <img v-if="review.user_avatar" :src="review.user_avatar" />
                        <el-icon v-else><User /></el-icon>
                      </el-avatar>
                      <div>
                        <div class="font-bold">{{ review.user_name }}</div>
                        <div class="flex gap-10">
                          <el-rate v-model="review.rating" disabled size="small" />
                          <span class="text-gray">{{ review.created_at }}</span>
                        </div>
                      </div>
                    </div>
                    <p style="margin-left: 50px;">{{ review.content }}</p>
                    <div v-if="review.images && review.images.length > 0" class="flex gap-10 mt-10" style="margin-left: 50px;">
                      <el-image v-for="(img, index) in review.images" :key="index" :src="img" :preview-src-list="review.images" fit="cover" style="width: 80px; height: 80px; border-radius: 4px;" />
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="8">
            <el-card>
              <template #header>
                <h3 style="margin: 0;">预订信息</h3>
              </template>
              
              <div class="mb-20">
                <div class="flex flex-between mb-10">
                  <span class="text-gray">位置</span>
                  <span>{{ campsite.location }}</span>
                </div>
                <div class="flex flex-between mb-10">
                  <span class="text-gray">容纳人数</span>
                  <span>{{ campsite.capacity }} 人</span>
                </div>
                <div class="flex flex-between mb-10">
                  <span class="text-gray">评分</span>
                  <span class="rating">
                    <el-rate v-model="campsite.rating" disabled size="small" />
                    {{ campsite.rating }}
                  </span>
                </div>
                <div class="flex flex-between">
                  <span class="text-gray">价格</span>
                  <span class="campsite-price">¥{{ campsite.price_per_session }}<span>/场</span></span>
                </div>
              </div>
              
              <el-divider />
              
              <div class="mb-20">
                <h4 class="mb-10">选择日期</h4>
                <el-date-picker
                  v-model="selectedDate"
                  type="date"
                  placeholder="选择日期"
                  :disabled-date="disabledDate"
                  style="width: 100%;"
                  @change="fetchSessions"
                />
              </div>
              
              <div v-if="selectedDate" class="mb-20">
                <h4 class="mb-10">选择时段</h4>
                <div class="flex flex-wrap gap-10">
                  <el-tag
                    v-for="session in sessions"
                    :key="session.id"
                    :type="session.available_slots > 0 ? (selectedSession?.id === session.id ? 'primary' : '') : 'info'"
                    :disabled="session.available_slots === 0"
                    style="cursor: pointer; padding: 8px 16px;"
                    @click="selectSession(session)"
                  >
                    {{ session.time_slot }}
                    <br />
                    <span style="font-size: 12px;">
                      剩余{{ session.available_slots }}名额 - ¥{{ session.price }}
                    </span>
                  </el-tag>
                </div>
                <el-empty v-if="sessions.length === 0" description="该日期暂无可用场次" :image-size="60" />
              </div>
              
              <div v-if="selectedSession" class="mb-20">
                <h4 class="mb-10">预订数量</h4>
                <el-input-number v-model="quantity" :min="1" :max="selectedSession.available_slots" style="width: 100%;" />
              </div>
              
              <el-divider />
              
              <div class="mb-20">
                <div class="flex flex-between">
                  <span>小计</span>
                  <span class="campsite-price">¥{{ totalPrice }}</span>
                </div>
              </div>
              
              <el-button
                type="primary"
                size="large"
                :disabled="!selectedSession"
                style="width: 100%;"
                @click="handleBook"
              >
                立即预订
              </el-button>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/api'
import { useUserStore } from '@/stores/user'
import Header from '@/components/Header.vue'
import { ArrowLeft, Picture, ChatLineSquare, User } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const campsiteId = computed(() => parseInt(route.params.id))
const campsite = ref({})
const sessions = ref([])
const reviews = ref([])
const reviewTotal = ref(0)
const loading = ref(true)

const selectedDate = ref(null)
const selectedSession = ref(null)
const quantity = ref(1)

const totalPrice = computed(() => {
  if (!selectedSession.value) return 0
  return selectedSession.value.price * quantity.value
})

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const fetchCampsite = async () => {
  loading.value = true
  try {
    const res = await api.campsites.getDetail(campsiteId.value)
    if (res.success) {
      campsite.value = res.data
    }
  } finally {
    loading.value = false
  }
}

const fetchSessions = async () => {
  if (!selectedDate.value) return
  
  try {
    const res = await api.sessions.getList({
      campsite_id: campsiteId.value,
      date: dayjs(selectedDate.value).format('YYYY-MM-DD'),
      status: 'available'
    })
    if (res.success) {
      sessions.value = res.data.items
    }
  } catch (e) {
    sessions.value = []
  }
}

const fetchReviews = async () => {
  try {
    const res = await api.reviews.getList({
      campsite_id: campsiteId.value,
      per_page: 5
    })
    if (res.success) {
      reviews.value = res.data.items
      reviewTotal.value = res.data.total
    }
  } catch (e) {
    reviews.value = []
  }
}

const selectSession = (session) => {
  if (session.available_slots > 0) {
    selectedSession.value = session
    quantity.value = 1
  }
}

const handleBook = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({
      path: '/login',
      query: { redirect: `/campsites/${campsiteId.value}` }
    })
    return
  }
  
  if (!selectedSession.value) {
    ElMessage.warning('请选择预订时段')
    return
  }
  
  const bookingData = {
    campsite: campsite.value,
    session: selectedSession.value,
    quantity: quantity.value,
    totalPrice: totalPrice.value
  }
  
  sessionStorage.setItem('bookingData', JSON.stringify(bookingData))
  router.push('/booking')
}

onMounted(() => {
  fetchCampsite()
  fetchReviews()
})
</script>

<style scoped>
.text-gray {
  color: #909399;
}
.font-bold {
  font-weight: bold;
}
</style>
