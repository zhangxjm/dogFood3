<template>
  <Layout>
    <div class="home-container">
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon published">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.published || 0 }}</div>
                <div class="stat-label">待接订单</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon accepted">
                <el-icon><Loading /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.accepted || 0 }}</div>
                <div class="stat-label">进行中</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon completed">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.completed || 0 }}</div>
                <div class="stat-label">已完成</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon users">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.users || 0 }}</div>
                <div class="stat-label">平台用户</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="16">
          <el-card class="orders-card">
            <template #header>
              <div class="card-header">
                <span>最新订单</span>
                <el-button type="primary" link @click="router.push('/orders')">查看全部</el-button>
              </div>
            </template>
            
            <el-table :data="recentOrders" v-loading="loading" stripe>
              <el-table-column prop="title" label="订单标题" min-width="200" />
              <el-table-column prop="category_name" label="分类" width="100" />
              <el-table-column prop="reward" label="报酬" width="100">
                <template #default="{ row }">
                  <span class="reward-text">¥{{ row.reward }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button type="primary" link @click="viewOrder(row.id)">查看</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card class="categories-card">
            <template #header>
              <span>订单分类</span>
            </template>
            
            <el-avatar
              v-for="category in categories"
              :key="category.id"
              :size="60"
              class="category-item"
              @click="goToCategory(category.id)"
            >
              <div class="category-content">
                <el-icon class="category-icon"><Promotion /></el-icon>
                <span class="category-name">{{ category.name }}</span>
                <span class="category-count">{{ category.order_count }}单</span>
              </div>
            </el-avatar>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </Layout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import Layout from '@/components/Layout.vue'
import { getOrders } from '@/api/orders'
import { getCategories } from '@/api/categories'

const router = useRouter()

const loading = ref(false)
const recentOrders = ref([])
const categories = ref([])
const stats = ref({
  published: 0,
  accepted: 0,
  completed: 0,
  users: 0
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

const viewOrder = (id) => {
  router.push(`/order/${id}`)
}

const goToCategory = (categoryId) => {
  router.push('/orders')
}

const fetchData = async () => {
  loading.value = true
  try {
    const [ordersRes, categoriesRes] = await Promise.all([
      getOrders({ limit: 10 }),
      getCategories()
    ])
    
    recentOrders.value = ordersRes.orders || []
    categories.value = categoriesRes.categories || []
    
    const statusMap = {}
    recentOrders.value.forEach(order => {
      statusMap[order.status] = (statusMap[order.status] || 0) + 1
    })
    
    stats.value = {
      published: statusMap.published || 0,
      accepted: statusMap.accepted || 0,
      completed: (statusMap.completed || 0) + (statusMap.confirmed || 0),
      users: 0
    }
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
.home-container {
  max-width: 1400px;
  margin: 0 auto;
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

.stat-icon.users {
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

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.orders-card {
  margin-bottom: 20px;
}

.reward-text {
  color: #f56c6c;
  font-weight: bold;
}

.categories-card {
  min-height: 300px;
}

.category-item {
  margin: 10px;
  cursor: pointer;
  transition: all 0.3s;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.category-item:hover {
  transform: scale(1.1);
}

.category-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  width: 100%;
  height: 100%;
}

.category-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.category-name {
  font-size: 12px;
  font-weight: bold;
}

.category-count {
  font-size: 10px;
  opacity: 0.8;
}
</style>
