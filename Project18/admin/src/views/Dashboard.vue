<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon users">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.total_users || 0 }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon products">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.total_products || 0 }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon pending">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pending_products || 0 }}</div>
              <div class="stat-label">待审核商品</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon transactions">
              <el-icon><List /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.total_transactions || 0 }}</div>
              <div class="stat-label">交易总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最新商品</span>
              <el-button type="primary" link @click="goToProducts">查看全部</el-button>
            </div>
          </template>
          <el-table :data="latestProducts" style="width: 100%">
            <el-table-column prop="title" label="商品标题" min-width="200">
              <template #default="{ row }">
                <div class="product-cell">
                  <el-image 
                    :src="row.cover_image || '/static/default-product.png'" 
                    :preview-src-list="[row.cover_image]"
                    fit="cover"
                    class="product-thumb"
                  />
                  <span class="product-title">{{ row.title }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="价格" width="100">
              <template #default="{ row }">
                <span class="price">¥{{ row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最新用户</span>
              <el-button type="primary" link @click="goToUsers">查看全部</el-button>
            </div>
          </template>
          <el-table :data="latestUsers" style="width: 100%">
            <el-table-column prop="username" label="用户名" width="120">
              <template #default="{ row }">
                <div class="user-cell">
                  <el-avatar :size="32" icon="UserFilled" />
                  <span class="username">{{ row.nickname || row.username }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="手机号" width="120">
              <template #default="{ row }">
                {{ row.phone || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="city" label="城市" width="80">
              <template #default="{ row }">
                {{ row.city || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="created_at" label="注册时间" width="150">
              <template #default="{ row }">
                {{ formatDate(row.created_at) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="content-row" v-if="stats.pending_products > 0">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="warning-title">⚠️ 待审核商品 ({{ stats.pending_products }})</span>
              <el-button type="primary" @click="goToPendingProducts">立即审核</el-button>
            </div>
          </template>
          <el-alert
            title="有新的商品等待审核"
            type="warning"
            :closable="false"
            show-icon
            class="pending-alert"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getDashboardStats, getProducts, getUsers } from '@/api'

const router = useRouter()

const stats = ref({})
const latestProducts = ref([])
const latestUsers = ref([])

const loadData = async () => {
  try {
    const statsRes = await getDashboardStats()
    stats.value = statsRes.stats || {}
    
    const productsRes = await getProducts({ page: 1, page_size: 5 })
    latestProducts.value = productsRes.products || []
    
    const usersRes = await getUsers({ page: 1, page_size: 5 })
    latestUsers.value = usersRes.users || []
  } catch (e) {
    console.error('加载数据失败', e)
  }
}

const getStatusText = (status) => {
  const map = {
    'pending': '待审核',
    'approved': '已上架',
    'rejected': '已拒绝',
    'offline': '已下架'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger',
    'offline': 'info'
  }
  return map[status] || 'info'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const goToProducts = () => {
  router.push('/products')
}

const goToPendingProducts = () => {
  router.push('/products/pending')
}

const goToUsers = () => {
  router.push('/users')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard-container {
  .content-row {
    margin-top: 20px;
  }
}

.stat-card {
  .stat-content {
    display: flex;
    align-items: center;
    padding: 10px 0;
  }
  
  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 30px;
    color: #fff;
    
    &.users {
      background: linear-gradient(135deg, #409eff, #67c23a);
    }
    
    &.products {
      background: linear-gradient(135deg, #e6a23c, #f56c6c);
    }
    
    &.pending {
      background: linear-gradient(135deg, #909399, #606266);
    }
    
    &.transactions {
      background: linear-gradient(135deg, #67c23a, #409eff);
    }
  }
  
  .stat-info {
    margin-left: 20px;
    
    .stat-value {
      font-size: 28px;
      font-weight: bold;
      color: #333;
    }
    
    .stat-label {
      font-size: 14px;
      color: #999;
      margin-top: 4px;
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .warning-title {
    color: #e6a23c;
    font-weight: bold;
  }
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .product-thumb {
    width: 50px;
    height: 50px;
    border-radius: 4px;
  }
  
  .product-title {
    font-size: 14px;
    color: #333;
  }
}

.price {
  color: #f56c6c;
  font-weight: bold;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .username {
    font-size: 14px;
    color: #333;
  }
}

.pending-alert {
  margin-top: 10px;
}
</style>
