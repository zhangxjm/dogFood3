<template>
  <Layout>
    <div class="order-detail-container" v-loading="loading">
      <el-card class="order-card">
        <template #header>
          <div class="card-header">
            <span>订单详情</span>
            <el-tag :type="getStatusType(order.status)" size="large">{{ getStatusText(order.status) }}</el-tag>
          </div>
        </template>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ order.id }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ order.category_name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单标题" :span="2">{{ order.title }}</el-descriptions-item>
          <el-descriptions-item label="订单描述" :span="2">{{ order.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="报酬">
            <span class="reward-text">¥{{ order.reward }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="截止时间">
            {{ order.deadline ? formatDate(order.deadline) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="取件地点">{{ order.location_pickup || '-' }}</el-descriptions-item>
          <el-descriptions-item label="送达地点">{{ order.location_dropoff || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ order.contact_name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ order.contact_phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发布者">{{ order.publisher_name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="接单者">{{ order.runner_name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发布时间">{{ formatDate(order.created_at) }}</el-descriptions-item>
          <el-descriptions-item label="接单时间">
            {{ order.accepted_at ? formatDate(order.accepted_at) : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="status-card">
            <template #header>
              <span>订单状态流转</span>
            </template>
            
            <el-timeline>
              <el-timeline-item
                v-for="log in statusLogs"
                :key="log.id"
                :timestamp="formatDate(log.created_at)"
                placement="top"
              >
                <el-card>
                  <h4>{{ getStatusText(log.status) }}</h4>
                  <p>{{ log.description }}</p>
                  <p class="operator">操作人：{{ log.operator_name }}</p>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card class="progress-card">
            <template #header>
              <span>进度更新</span>
            </template>
            
            <div v-if="order.status === 'accepted' && order.runner_id === userStore.user?.id" class="progress-input">
              <el-input
                v-model="progressText"
                type="textarea"
                :rows="3"
                placeholder="请输入进度更新内容..."
              />
              <el-button type="primary" class="submit-btn" @click="submitProgress" :loading="submitting">
                提交进度
              </el-button>
            </div>
            
            <el-empty v-if="progressLogs.length === 0" description="暂无进度更新" />
            
            <div v-else class="progress-list">
              <div v-for="log in progressLogs" :key="log.id" class="progress-item">
                <div class="progress-header">
                  <el-avatar :size="24" icon="User" />
                  <span class="progress-operator">{{ log.operator_name }}</span>
                  <span class="progress-time">{{ formatDate(log.created_at) }}</span>
                </div>
                <div class="progress-content">{{ log.description }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <div class="action-buttons">
        <el-button v-if="canTakeOrder" type="success" @click="handleTakeOrder" :loading="loadingAction">
          <el-icon><Check /></el-icon>
          接单
        </el-button>
        <el-button v-if="canComplete" type="primary" @click="handleComplete" :loading="loadingAction">
          <el-icon><CircleCheck /></el-icon>
          标记完成
        </el-button>
        <el-button v-if="canConfirm" type="success" @click="handleConfirm" :loading="loadingAction">
          <el-icon><CircleCheckFilled /></el-icon>
          确认完成
        </el-button>
        <el-button v-if="canCancel" type="danger" @click="handleCancel" :loading="loadingAction">
          <el-icon><Close /></el-icon>
          取消订单
        </el-button>
        <el-button v-if="canReview" type="warning" @click="showReviewDialog = true">
          <el-icon><Star /></el-icon>
          发表评价
        </el-button>
        <el-button @click="router.push('/orders')">
          <el-icon><Back /></el-icon>
          返回列表
        </el-button>
      </div>
    </div>

    <el-dialog v-model="showReviewDialog" title="发表评价" width="500px">
      <el-form :model="reviewForm" :rules="reviewRules" ref="reviewFormRef" label-width="80px">
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="reviewForm.rating" :max="5" show-text />
        </el-form-item>
        <el-form-item label="评价内容" prop="comment">
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入评价内容..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="submittingReview">提交评价</el-button>
      </template>
    </el-dialog>
  </Layout>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import Layout from '@/components/Layout.vue'
import { getOrderById, takeOrder, completeOrder, confirmOrder, cancelOrder, updateOrderProgress } from '@/api/orders'
import { createReview } from '@/api/reviews'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const loadingAction = ref(false)
const submitting = ref(false)
const submittingReview = ref(false)
const showReviewDialog = ref(false)
const reviewFormRef = ref(null)

const order = ref({})
const statusLogs = ref([])
const progressLogs = ref([])
const progressText = ref('')

const reviewForm = reactive({
  rating: 5,
  comment: ''
})

const reviewRules = {
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ]
}

const canTakeOrder = computed(() => {
  return order.value.status === 'published' && 
         userStore.user?.id !== order.value.publisher_id
})

const canComplete = computed(() => {
  return order.value.status === 'accepted' && 
         (userStore.user?.id === order.value.runner_id || userStore.isAdmin)
})

const canConfirm = computed(() => {
  return order.value.status === 'completed' && 
         (userStore.user?.id === order.value.publisher_id || userStore.isAdmin)
})

const canCancel = computed(() => {
  return ['published', 'accepted'].includes(order.value.status) && 
         (userStore.user?.id === order.value.publisher_id || 
          userStore.user?.id === order.value.runner_id || 
          userStore.isAdmin)
})

const canReview = computed(() => {
  return order.value.status === 'confirmed'
})

const getStatusType = (status) => {
  const types = {
    published: 'warning',
    accepted: 'primary',
    completed: 'success',
    confirmed: 'success',
    cancelled: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    published: '待接单',
    accepted: '进行中',
    completed: '待确认',
    confirmed: '已完成',
    cancelled: '已取消'
  }
  return texts[status] || status
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const fetchOrderDetail = async () => {
  loading.value = true
  try {
    const orderId = route.params.id
    const res = await getOrderById(orderId)
    order.value = res.order || {}
    statusLogs.value = res.statusLogs || []
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

const handleTakeOrder = async () => {
  try {
    await ElMessageBox.confirm(`确定要接这个订单吗？`, '确认接单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    loadingAction.value = true
    await takeOrder(order.value.id)
    ElMessage.success('接单成功')
    fetchOrderDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('接单失败:', error)
    }
  } finally {
    loadingAction.value = false
  }
}

const handleComplete = async () => {
  try {
    await ElMessageBox.confirm(`确定要标记订单为完成吗？`, '确认完成', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    loadingAction.value = true
    await completeOrder(order.value.id)
    ElMessage.success('订单已完成，请等待发布者确认')
    fetchOrderDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('标记完成失败:', error)
    }
  } finally {
    loadingAction.value = false
  }
}

const handleConfirm = async () => {
  try {
    await ElMessageBox.confirm(`确定要确认订单完成吗？确认后将结算订单。`, '确认结算', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    loadingAction.value = true
    await confirmOrder(order.value.id)
    ElMessage.success('订单已确认，结算完成')
    fetchOrderDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认失败:', error)
    }
  } finally {
    loadingAction.value = false
  }
}

const handleCancel = async () => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入取消原因', '取消订单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPlaceholder: '请输入取消原因（选填）'
    })
    
    loadingAction.value = true
    await cancelOrder(order.value.id, reason)
    ElMessage.success('订单已取消')
    fetchOrderDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消失败:', error)
    }
  } finally {
    loadingAction.value = false
  }
}

const submitProgress = async () => {
  if (!progressText.value.trim()) {
    ElMessage.warning('请输入进度内容')
    return
  }
  
  submitting.value = true
  try {
    await updateOrderProgress(order.value.id, progressText.value)
    ElMessage.success('进度更新成功')
    progressText.value = ''
    fetchOrderDetail()
  } catch (error) {
    console.error('更新进度失败:', error)
  } finally {
    submitting.value = false
  }
}

const submitReview = async () => {
  const valid = await reviewFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  submittingReview.value = true
  try {
    await createReview({
      order_id: order.value.id,
      rating: reviewForm.rating,
      comment: reviewForm.comment
    })
    ElMessage.success('评价成功')
    showReviewDialog.value = false
  } catch (error) {
    console.error('评价失败:', error)
  } finally {
    submittingReview.value = false
  }
}

onMounted(() => {
  fetchOrderDetail()
})
</script>

<style scoped>
.order-detail-container {
  max-width: 1400px;
  margin: 0 auto;
}

.order-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.reward-text {
  color: #f56c6c;
  font-weight: bold;
  font-size: 18px;
}

.status-card,
.progress-card {
  margin-bottom: 20px;
  min-height: 400px;
}

.progress-input {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.submit-btn {
  margin-top: 10px;
}

.progress-list {
  max-height: 500px;
  overflow-y: auto;
}

.progress-item {
  padding: 12px 0;
  border-bottom: 1px solid #f5f7fa;
}

.progress-item:last-child {
  border-bottom: none;
}

.progress-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.progress-operator {
  margin-left: 8px;
  font-weight: bold;
  color: #303133;
}

.progress-time {
  margin-left: auto;
  font-size: 12px;
  color: #909399;
}

.progress-content {
  margin-left: 32px;
  color: #606266;
}

.operator {
  font-size: 12px;
  color: #909399;
  margin: 4px 0 0 0;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
