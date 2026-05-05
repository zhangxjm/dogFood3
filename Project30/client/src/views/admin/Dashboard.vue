<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon users">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userStats?.total_users || 0 }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon orders">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.orderStats?.total_orders || 0 }}</div>
              <div class="stat-label">总订单数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon revenue">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ stats.orderStats?.total_reward || 0 }}</div>
              <div class="stat-label">总交易金额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon reviews">
              <el-icon><Star /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.reviewStats?.total_reviews || 0 }}</div>
              <div class="stat-label">总评价数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="data-card">
          <template #header>
            <span>用户统计</span>
          </template>
          <div class="data-list">
            <div class="data-item">
              <span class="data-label">普通用户</span>
              <span class="data-value">{{ stats.userStats?.regular_users || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">跑腿用户</span>
              <span class="data-value">{{ stats.userStats?.runners || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">管理员</span>
              <span class="data-value">{{ stats.userStats?.admins || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">活跃用户</span>
              <span class="data-value">{{ stats.userStats?.active_users || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">禁用用户</span>
              <span class="data-value">{{ stats.userStats?.banned_users || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="data-card">
          <template #header>
            <span>订单统计</span>
          </template>
          <div class="data-list">
            <div class="data-item">
              <span class="data-label">待接单</span>
              <span class="data-value">{{ stats.orderStats?.published_orders || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">进行中</span>
              <span class="data-value">{{ stats.orderStats?.accepted_orders || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">已完成</span>
              <span class="data-value">{{ stats.orderStats?.completed_orders || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">已确认</span>
              <span class="data-value">{{ stats.orderStats?.confirmed_orders || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">已取消</span>
              <span class="data-value">{{ stats.orderStats?.cancelled_orders || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="data-card">
          <template #header>
            <span>评价统计</span>
          </template>
          <div class="data-list">
            <div class="data-item">
              <span class="data-label">总评价数</span>
              <span class="data-value">{{ stats.reviewStats?.total_reviews || 0 }}</span>
            </div>
            <div class="data-item">
              <span class="data-label">平均评分</span>
              <span class="data-value">
                <el-rate 
                  :model-value="stats.reviewStats?.average_rating || 0" 
                  disabled 
                  show-score
                  text-color="#ff9900"
                />
              </span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <span>最近订单</span>
              <el-button type="primary" link @click="router.push('/admin/orders')">查看全部</el-button>
            </div>
          </template>
          
          <el-table :data="recentOrders" v-loading="loading" stripe style="width: 100%">
            <el-table-column prop="id" label="订单号" width="80" />
            <el-table-column prop="title" label="订单标题" min-width="200" show-overflow-tooltip />
            <el-table-column prop="publisher_name" label="发布者" width="100" />
            <el-table-column prop="reward" label="报酬" width="80">
              <template #default="{ row }">
                <span class="reward-text">¥{{ row.reward }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <span>最近用户</span>
              <el-button type="primary" link @click="router.push('/admin/users')">查看全部</el-button>
            </div>
          </template>
          
          <el-table :data="recentUsers" v-loading="loading" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip />
            <el-table-column prop="role" label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="getRoleTagType(row.role)">{{ getRoleText(row.role) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
                  {{ row.status === 'active' ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getDashboard } from '@/api/admin'

const router = useRouter()

const loading = ref(false)
const stats = reactive({
  userStats: {},
  orderStats: {},
  reviewStats: {}
})
const recentOrders = ref([])
const recentUsers = ref([])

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

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDashboard()
    stats.userStats = res.userStats || {}
    stats.orderStats = res.orderStats || {}
    stats.reviewStats = res.reviewStats || {}
    recentOrders.value = res.recentOrders || []
    recentUsers.value = res.recentUsers || []
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.dashboard-container {
  max-width: 100%;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  margin-right: 16px;
}

.stat-icon.users {
  background-color: #ecf5ff;
  color: #409eff;
}

.stat-icon.orders {
  background-color: #fdf6ec;
  color: #e6a23c;
}

.stat-icon.revenue {
  background-color: #f0f9eb;
  color: #67c23a;
}

.stat-icon.reviews {
  background-color: #fef0f0;
  color: #f56c6c;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.data-card,
.list-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.data-list {
  padding: 10px 0;
}

.data-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f5f7fa;
}

.data-item:last-child {
  border-bottom: none;
}

.data-label {
  color: #606266;
}

.data-value {
  font-weight: bold;
  color: #303133;
}

.reward-text {
  color: #f56c6c;
  font-weight: bold;
}
</style>
