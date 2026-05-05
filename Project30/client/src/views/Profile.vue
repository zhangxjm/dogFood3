<template>
  <Layout>
    <div class="profile-container">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card class="user-info-card">
            <div class="user-header">
              <el-avatar :size="80" icon="UserFilled" class="user-avatar" />
              <div class="user-basic">
                <h2>{{ userStore.user?.username }}</h2>
                <el-tag :type="getRoleTagType(userStore.user?.role)">
                  {{ getRoleText(userStore.user?.role) }}
                </el-tag>
              </div>
            </div>
            
            <el-divider />
            
            <el-descriptions :column="1" border>
              <el-descriptions-item label="邮箱">{{ userStore.user?.email || '-' }}</el-descriptions-item>
              <el-descriptions-item label="手机号">{{ userStore.user?.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="真实姓名">{{ userStore.user?.real_name || '-' }}</el-descriptions-item>
              <el-descriptions-item label="学号">{{ userStore.user?.student_id || '-' }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="userStore.user?.status === 'active' ? 'success' : 'danger'">
                  {{ userStore.user?.status === 'active' ? '正常' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="平均评分">
                <el-rate 
                  :model-value="userStore.user?.average_rating || 0" 
                  disabled 
                  show-score
                  text-color="#ff9900"
                />
              </el-descriptions-item>
              <el-descriptions-item label="评价数量">{{ userStore.user?.review_count || 0 }}</el-descriptions-item>
              <el-descriptions-item label="注册时间">
                {{ formatDate(userStore.user?.created_at) }}
              </el-descriptions-item>
            </el-descriptions>
            
            <el-divider />
            
            <div class="action-buttons">
              <el-button type="primary" @click="showEditDialog = true">
                <el-icon><Edit /></el-icon>
                编辑资料
              </el-button>
              <el-button @click="handleLogout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-button>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="16">
          <el-card class="stats-card">
            <template #header>
              <span>订单统计</span>
            </template>
            
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-icon published">
                    <el-icon><Document /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.published }}</div>
                    <div class="stat-label">待接订单</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-icon accepted">
                    <el-icon><Loading /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.accepted }}</div>
                    <div class="stat-label">进行中</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-icon completed">
                    <el-icon><CircleCheck /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.completed }}</div>
                    <div class="stat-label">已完成</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-icon cancelled">
                    <el-icon><Close /></el-icon>
                  </div>
                  <div class="stat-info">
                    <div class="stat-value">{{ stats.cancelled }}</div>
                    <div class="stat-label">已取消</div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </el-card>
          
          <el-card class="reviews-card" v-if="reviews.length > 0">
            <template #header>
              <span>最近评价</span>
            </template>
            
            <div class="review-list">
              <div v-for="review in reviews" :key="review.id" class="review-item">
                <div class="review-header">
                  <el-avatar :size="32" icon="User" />
                  <span class="reviewer">{{ review.reviewer_name }}</span>
                  <el-rate :model-value="review.rating" disabled size="small" />
                  <span class="review-time">{{ formatDate(review.created_at) }}</span>
                </div>
                <div class="review-content">{{ review.comment || '暂无评价内容' }}</div>
                <div class="review-order">
                  订单：{{ review.order_title }}
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-dialog v-model="showEditDialog" title="编辑资料" width="500px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="editForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="学号" prop="studentId">
          <el-input v-model="editForm.studentId" placeholder="请输入学号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </Layout>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import Layout from '@/components/Layout.vue'
import { getOrders } from '@/api/orders'
import { getUserReviews } from '@/api/reviews'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const showEditDialog = ref(false)
const editFormRef = ref(null)
const submitting = ref(false)
const reviews = ref([])

const stats = reactive({
  published: 0,
  accepted: 0,
  completed: 0,
  cancelled: 0
})

const editForm = reactive({
  email: '',
  phone: '',
  realName: '',
  studentId: ''
})

const editRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
  ]
}

const getRoleTagType = (role) => {
  const types = {
    user: 'info',
    runner: 'success',
    admin: 'danger'
  }
  return types[role] || 'info'
}

const getRoleText = (role) => {
  const texts = {
    user: '普通用户',
    runner: '跑腿用户',
    admin: '管理员'
  }
  return texts[role] || role
}

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('退出失败:', error)
    }
  }
}

const fetchStats = async () => {
  try {
    const res = await getOrders({ limit: 100 })
    const allOrders = res.orders || []
    
    const statusMap = {}
    allOrders.forEach(order => {
      if (order.publisher_id === userStore.user?.id || order.runner_id === userStore.user?.id) {
        statusMap[order.status] = (statusMap[order.status] || 0) + 1
      }
    })
    
    stats.published = statusMap.published || 0
    stats.accepted = statusMap.accepted || 0
    stats.completed = (statusMap.completed || 0) + (statusMap.confirmed || 0)
    stats.cancelled = statusMap.cancelled || 0
  } catch (error) {
    console.error('获取统计失败:', error)
  }
}

const fetchReviews = async () => {
  try {
    const res = await getUserReviews(userStore.user?.id)
    reviews.value = res.recentReviews || []
  } catch (error) {
    console.error('获取评价失败:', error)
  }
}

const openEditDialog = () => {
  editForm.email = userStore.user?.email || ''
  editForm.phone = userStore.user?.phone || ''
  editForm.realName = userStore.user?.real_name || ''
  editForm.studentId = userStore.user?.student_id || ''
  showEditDialog.value = true
}

const submitEdit = async () => {
  const valid = await editFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    await userStore.updateProfile({
      email: editForm.email,
      phone: editForm.phone || undefined,
      realName: editForm.realName || undefined,
      studentId: editForm.studentId || undefined
    })
    
    ElMessage.success('资料更新成功')
    showEditDialog.value = false
    userStore.getProfile()
  } catch (error) {
    console.error('更新失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchStats()
  if (userStore.user?.id) {
    fetchReviews()
  }
})
</script>

<style scoped>
.profile-container {
  max-width: 1400px;
  margin: 0 auto;
}

.user-info-card {
  margin-bottom: 20px;
}

.user-header {
  display: flex;
  align-items: center;
}

.user-avatar {
  margin-right: 20px;
}

.user-basic h2 {
  margin: 0 0 8px 0;
  color: #303133;
}

.action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.stats-card,
.reviews-card {
  margin-bottom: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  margin-right: 12px;
}

.stat-icon.published {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.stat-icon.accepted {
  background-color: #ecf5ff;
  color: #409eff;
}

.stat-icon.completed {
  background-color: #f0f9eb;
  color: #67c23a;
}

.stat-icon.cancelled {
  background-color: #fef0f0;
  color: #f56c6c;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.review-list {
  max-height: 400px;
  overflow-y: auto;
}

.review-item {
  padding: 16px 0;
  border-bottom: 1px solid #ebeef5;
}

.review-item:last-child {
  border-bottom: none;
}

.review-header {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.reviewer {
  margin-left: 8px;
  font-weight: bold;
  color: #303133;
}

.review-time {
  margin-left: auto;
  font-size: 12px;
  color: #909399;
}

.review-content {
  margin-left: 40px;
  color: #606266;
  margin-bottom: 8px;
}

.review-order {
  margin-left: 40px;
  font-size: 12px;
  color: #909399;
}
</style>
