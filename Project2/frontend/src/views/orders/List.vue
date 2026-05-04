<template>
  <div class="orders-page">
    <div class="container">
      <h2 class="page-title">我的订单</h2>
      
      <div class="order-tabs">
        <el-radio-group v-model="activeStatus" @change="handleStatusChange">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="pending">待付款</el-radio-button>
          <el-radio-button value="paid">已付款</el-radio-button>
          <el-radio-button value="shipped">已发货</el-radio-button>
          <el-radio-button value="delivered">已完成</el-radio-button>
        </el-radio-group>
      </div>
      
      <div v-if="loading" class="loading-state">
        <el-skeleton :rows="5" animated />
      </div>
      
      <div v-else-if="orders.length > 0" class="order-list">
        <div
          v-for="order in orders"
          :key="order.id"
          class="order-card"
          @click="goToDetail(order.id)"
        >
          <div class="order-header">
            <span class="order-no">订单号：{{ order.order_no }}</span>
            <span class="order-time">{{ formatDate(order.created_at) }}</span>
            <el-tag :type="getStatusType(order.status)" size="small">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>
          
          <div class="order-goods">
            <div
              v-for="item in order.items.slice(0, 3)"
              :key="item.id"
              class="goods-item"
            >
              <div class="goods-image">
                <img :src="item.product_image || '/placeholder.png'" :alt="item.product_name" />
              </div>
            </div>
            <div v-if="order.items.length > 3" class="more-goods">
              +{{ order.items.length - 3 }}
            </div>
          </div>
          
          <div class="order-footer">
            <span class="goods-count">共{{ order.items.length }}件商品</span>
            <span class="order-amount">
              订单金额：<span class="price">¥{{ order.total_amount }}</span>
            </span>
            <div class="order-actions" @click.stop>
              <template v-if="order.status === 'pending'">
                <el-button size="small" type="primary" @click="handlePay(order)">
                  去付款
                </el-button>
                <el-button size="small" text @click="handleCancel(order)">
                  取消订单
                </el-button>
              </template>
              <template v-else-if="order.status === 'shipped'">
                <el-button size="small" type="success" @click="handleConfirm(order)">
                  确认收货
                </el-button>
              </template>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <el-empty description="暂无订单">
          <el-button type="primary" @click="$router.push('/')">
            去逛逛
          </el-button>
        </el-empty>
      </div>
      
      <div v-if="orders.length > 0" class="pagination-section">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.page_size"
          :page-sizes="[10, 20, 40]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchOrders"
          @current-change="fetchOrders"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrders, payOrder, updateOrderStatus } from '@/api/order'

const router = useRouter()

const loading = ref(false)
const orders = ref([])
const activeStatus = ref('')

const pagination = reactive({
  page: 1,
  page_size: 10,
  total: 0
})

const statusMap = {
  pending: { text: '待付款', type: 'warning' },
  paid: { text: '已付款', type: 'primary' },
  shipped: { text: '已发货', type: 'info' },
  delivered: { text: '已完成', type: 'success' },
  cancelled: { text: '已取消', type: 'danger' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.page_size
    }
    
    if (activeStatus.value) {
      params.status = activeStatus.value
    }
    
    const res = await getOrders(params)
    orders.value = res.data.items
    pagination.total = res.data.total
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleStatusChange = () => {
  pagination.page = 1
  fetchOrders()
}

const goToDetail = (id) => {
  router.push({ name: 'OrderDetail', params: { id } })
}

const handlePay = async (order) => {
  try {
    await ElMessageBox.confirm('确定要付款吗？（模拟支付）', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await payOrder(order.id)
    ElMessage.success('支付成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('支付失败:', error)
    }
  }
}

const handleCancel = async (order) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await updateOrderStatus(order.id, 'cancelled')
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
}

const handleConfirm = async (order) => {
  try {
    await ElMessageBox.confirm('确认已收到商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await updateOrderStatus(order.id, 'delivered')
    ElMessage.success('确认收货成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style lang="scss" scoped>
.orders-page {
  padding-bottom: 40px;
}

.page-title {
  font-size: 24px;
  margin: 0 0 20px 0;
  color: #333;
}

.order-tabs {
  margin-bottom: 20px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.order-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
  
  .order-no {
    color: #333;
    font-weight: bold;
  }
  
  .order-time {
    color: #999;
    font-size: 14px;
  }
}

.order-goods {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
}

.goods-item {
  .goods-image {
    width: 60px;
    height: 60px;
    background: #f5f5f5;
    border-radius: 4px;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    
    img {
      max-width: 100%;
      max-height: 100%;
      object-fit: cover;
    }
  }
}

.more-goods {
  color: #999;
  font-size: 14px;
}

.order-footer {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  border-top: 1px solid #f0f0f0;
  
  .goods-count {
    color: #999;
    font-size: 14px;
  }
  
  .order-amount {
    margin-left: auto;
    margin-right: 20px;
    color: #666;
    font-size: 14px;
    
    .price {
      font-size: 18px;
      font-weight: bold;
      color: #ff6b35;
    }
  }
  
  .order-actions {
    display: flex;
    gap: 8px;
  }
}

.loading-state {
  background: white;
  border-radius: 12px;
  padding: 20px;
}

.empty-state {
  background: white;
  border-radius: 12px;
  padding: 60px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
