<template>
  <div class="transactions-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="订单号/买家/卖家"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="待付款" value="pending" />
            <el-option label="待发货" value="paid" />
            <el-option label="待收货" value="shipped" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
            <el-option label="已退款" value="refunded" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card shadow="never" class="stats-card">
      <el-row :gutter="20">
        <el-col :span="4">
          <div class="stat-item">
            <div class="stat-value">{{ stats.total || 0 }}</div>
            <div class="stat-label">总订单数</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item">
            <div class="stat-value">¥{{ stats.total_amount || 0 }}</div>
            <div class="stat-label">总交易额</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item">
            <div class="stat-value">{{ stats.pending || 0 }}</div>
            <div class="stat-label">待付款</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item">
            <div class="stat-value">{{ stats.paid || 0 }}</div>
            <div class="stat-label">待发货</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item">
            <div class="stat-value">{{ stats.shipped || 0 }}</div>
            <div class="stat-label">待收货</div>
          </div>
        </el-col>
        <el-col :span="4">
          <div class="stat-item">
            <div class="stat-value">{{ stats.completed || 0 }}</div>
            <div class="stat-label">已完成</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
    
    <el-card shadow="never" class="table-card">
      <el-table
        v-loading="loading"
        :data="transactions"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="order_no" label="订单号" width="200" />
        
        <el-table-column prop="product" label="商品" min-width="200">
          <template #default="{ row }">
            <div class="product-cell">
              <el-image
                :src="row.product_cover || '/static/default-product.png'"
                :preview-src-list="[row.product_cover]"
                fit="cover"
                class="product-thumb"
              />
              <span class="product-title">{{ row.product_title }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="amount" label="金额" width="100">
          <template #default="{ row }">
            <span class="price">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="buyer" label="买家" width="120">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="24" :src="row.buyer_avatar">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ row.buyer_nickname || row.buyer_username }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="seller" label="卖家" width="120">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="24" :src="row.seller_avatar">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ row.seller_nickname || row.seller_username }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="created_at" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.created_at) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="detailVisible"
      title="订单详情"
      width="700px"
    >
      <el-descriptions v-if="currentTransaction" :column="2" border>
        <el-descriptions-item label="订单号" :span="2">
          {{ currentTransaction.order_no }}
        </el-descriptions-item>
        <el-descriptions-item label="交易金额">
          <span class="price">¥{{ currentTransaction.amount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentTransaction.status)" size="small">
            {{ getStatusText(currentTransaction.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="买家">
          {{ currentTransaction.buyer_nickname || currentTransaction.buyer_username }}
        </el-descriptions-item>
        <el-descriptions-item label="卖家">
          {{ currentTransaction.seller_nickname || currentTransaction.seller_username }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDate(currentTransaction.created_at) }}
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">
          {{ currentTransaction.paid_at ? formatDate(currentTransaction.paid_at) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="发货时间">
          {{ currentTransaction.shipped_at ? formatDate(currentTransaction.shipped_at) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="完成时间">
          {{ currentTransaction.completed_at ? formatDate(currentTransaction.completed_at) : '-' }}
        </el-descriptions-item>
      </el-descriptions>
      
      <div class="order-product" v-if="currentTransaction">
        <h4>商品信息</h4>
        <div class="product-info">
          <el-image
            :src="currentTransaction.product_cover || '/static/default-product.png'"
            fit="cover"
            class="product-image"
          />
          <div class="product-detail">
            <div class="product-title">{{ currentTransaction.product_title }}</div>
            <div class="product-price">¥{{ currentTransaction.amount }}</div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTransactions, getDashboardStats } from '@/api'

const loading = ref(false)
const transactions = ref([])
const stats = ref({})
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

const detailVisible = ref(false)
const currentTransaction = ref(null)

const searchForm = reactive({
  keyword: '',
  status: '',
  dateRange: []
})

const loadTransactions = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
      ...searchForm
    }
    
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.start_date = searchForm.dateRange[0]
      params.end_date = searchForm.dateRange[1]
    }
    
    const res = await getTransactions(params)
    transactions.value = res.transactions || []
    total.value = res.total || 0
  } catch (e) {
    console.error('加载交易记录失败', e)
  } finally {
    loading.value = false
  }
}

const loadStats = async () => {
  try {
    const res = await getDashboardStats()
    stats.value = {
      total: res.stats.total_transactions || 0,
      total_amount: res.stats.total_amount || 0,
      pending: 0,
      paid: 0,
      shipped: 0,
      completed: 0
    }
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadTransactions()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.status = ''
  searchForm.dateRange = []
  currentPage.value = 1
  loadTransactions()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadTransactions()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadTransactions()
}

const getStatusText = (status) => {
  const map = {
    'pending': '待付款',
    'paid': '待发货',
    'shipped': '待收货',
    'completed': '已完成',
    'cancelled': '已取消',
    'refunded': '已退款'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'pending': 'warning',
    'paid': 'primary',
    'shipped': 'info',
    'completed': 'success',
    'cancelled': 'info',
    'refunded': 'danger'
  }
  return map[status] || 'info'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const viewDetail = (row) => {
  currentTransaction.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadTransactions()
  loadStats()
})
</script>

<style scoped>
.transactions-container {
  .search-card {
    margin-bottom: 20px;
  }
  
  .stats-card {
    margin-bottom: 20px;
    
    .stat-item {
      text-align: center;
      padding: 10px 0;
      
      .stat-value {
        font-size: 24px;
        font-weight: bold;
        color: #409eff;
      }
      
      .stat-label {
        font-size: 14px;
        color: #999;
        margin-top: 4px;
      }
    }
  }
  
  .table-card {
    .el-table {
      margin-top: 10px;
    }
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
    flex-shrink: 0;
  }
  
  .product-title {
    font-size: 14px;
    color: #333;
    line-height: 1.4;
  }
}

.price {
  font-size: 14px;
  color: #f56c6c;
  font-weight: bold;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  
  .username {
    font-size: 14px;
    color: #333;
  }
}

.order-product {
  margin-top: 20px;
  
  h4 {
    margin-bottom: 10px;
    color: #333;
  }
  
  .product-info {
    display: flex;
    gap: 15px;
    padding: 15px;
    background: #f5f7fa;
    border-radius: 8px;
  }
  
  .product-image {
    width: 100px;
    height: 100px;
    border-radius: 4px;
    flex-shrink: 0;
  }
  
  .product-detail {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
    gap: 10px;
  }
  
  .product-title {
    font-size: 16px;
    color: #333;
    font-weight: 500;
  }
  
  .product-price {
    font-size: 20px;
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>
