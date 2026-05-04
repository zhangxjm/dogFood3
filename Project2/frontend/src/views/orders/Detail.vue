<template>
  <div class="order-detail-page">
    <div class="container">
      <div v-if="loading" class="loading-state">
        <el-skeleton :rows="8" animated />
      </div>
      
      <div v-else-if="order" class="order-detail">
        <el-breadcrumb separator="/" class="mb-20">
          <el-breadcrumb-item>
            <router-link to="/">首页</router-link>
          </el-breadcrumb-item>
          <el-breadcrumb-item>
            <router-link to="/orders">我的订单</router-link>
          </el-breadcrumb-item>
          <el-breadcrumb-item>订单详情</el-breadcrumb-item>
        </el-breadcrumb>
        
        <div class="order-status-section">
          <div class="status-info">
            <el-icon :size="48" :color="getStatusColor(order.status)" class="status-icon">
              <component :is="getStatusIcon(order.status)" />
            </el-icon>
            <div class="status-text">
              <h3>{{ getStatusText(order.status) }}</h3>
              <p>订单号：{{ order.order_no }}</p>
            </div>
          </div>
          <div class="status-actions">
            <template v-if="order.status === 'pending'">
              <el-button type="primary" size="large" @click="handlePay">
                去付款
              </el-button>
              <el-button size="large" text @click="handleCancel">
                取消订单
              </el-button>
            </template>
            <template v-else-if="order.status === 'shipped'">
              <el-button type="success" size="large" @click="handleConfirm">
                确认收货
              </el-button>
            </template>
          </div>
        </div>
        
        <div class="order-section">
          <h3 class="section-title">
            <el-icon><Location /></el-icon>
            收货地址
          </h3>
          <div class="address-info">
            <div class="receiver-info">
              <span class="name">{{ order.receiver_name }}</span>
              <span class="phone">{{ order.receiver_phone }}</span>
            </div>
            <div class="address">{{ order.receiver_address }}</div>
          </div>
        </div>
        
        <div class="order-section">
          <h3 class="section-title">
            <el-icon><Goods /></el-icon>
            商品信息
          </h3>
          <div class="goods-list">
            <div
              v-for="item in order.items"
              :key="item.id"
              class="goods-item"
            >
              <div class="goods-image">
                <img :src="item.product_image || '/placeholder.png'" :alt="item.product_name" />
              </div>
              <div class="goods-info">
                <h4 class="goods-name">{{ item.product_name }}</h4>
                <div class="goods-meta">
                  <span class="price">¥{{ item.price }}</span>
                  <span class="quantity">x{{ item.quantity }}</span>
                  <span class="subtotal">小计：¥{{ item.total_price }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="order-section">
          <h3 class="section-title">
            <el-icon><Document /></el-icon>
            订单信息
          </h3>
          <div class="order-info-list">
            <div class="info-row">
              <span class="label">下单时间：</span>
              <span class="value">{{ formatDate(order.created_at) }}</span>
            </div>
            <div v-if="order.remark" class="info-row">
              <span class="label">订单备注：</span>
              <span class="value">{{ order.remark }}</span>
            </div>
            <div class="info-row total-row">
              <span class="label">订单金额：</span>
              <span class="value price">¥{{ order.total_amount }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <el-empty description="订单不存在" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrder, payOrder, updateOrderStatus } from '@/api/order'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const order = ref(null)

const statusMap = {
  pending: { text: '待付款', icon: 'Clock', color: '#e6a23c' },
  paid: { text: '已付款', icon: 'CircleCheck', color: '#409eff' },
  shipped: { text: '已发货', icon: 'Van', color: '#909399' },
  delivered: { text: '已完成', icon: 'SuccessFilled', color: '#67c23a' },
  cancelled: { text: '已取消', icon: 'CircleClose', color: '#f56c6c' }
}

const getStatusText = (status) => statusMap[status]?.text || status
const getStatusIcon = (status) => statusMap[status]?.icon || 'QuestionFilled'
const getStatusColor = (status) => statusMap[status]?.color || '#909399'

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}:${String(d.getSeconds()).padStart(2, '0')}`
}

const fetchOrder = async (id) => {
  loading.value = true
  try {
    const res = await getOrder(id)
    order.value = res.data
  } catch (error) {
    console.error('获取订单详情失败:', error)
    order.value = null
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  try {
    await ElMessageBox.confirm('确定要付款吗？（模拟支付）', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await payOrder(order.value.id)
    ElMessage.success('支付成功')
    fetchOrder(order.value.id)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('支付失败:', error)
    }
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await updateOrderStatus(order.value.id, 'cancelled')
    ElMessage.success('订单已取消')
    fetchOrder(order.value.id)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
}

const handleConfirm = async () => {
  try {
    await ElMessageBox.confirm('确认已收到商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await updateOrderStatus(order.value.id, 'delivered')
    ElMessage.success('确认收货成功')
    fetchOrder(order.value.id)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
    }
  }
}

watch(
  () => route.params.id,
  (id) => {
    if (id) {
      fetchOrder(id)
    }
  },
  { immediate: true }
)
</script>

<style lang="scss" scoped>
.order-detail-page {
  padding-bottom: 40px;
}

.mb-20 {
  margin-bottom: 20px;
}

.order-status-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  color: white;
  
  .status-info {
    display: flex;
    align-items: center;
    gap: 16px;
  }
  
  .status-text {
    h3 {
      margin: 0 0 8px 0;
      font-size: 24px;
    }
    
    p {
      margin: 0;
      opacity: 0.9;
    }
  }
}

.order-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  margin: 0 0 16px 0;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
}

.address-info {
  .receiver-info {
    margin-bottom: 8px;
    
    .name {
      font-weight: bold;
      color: #333;
      margin-right: 12px;
    }
    
    .phone {
      color: #666;
    }
  }
  
  .address {
    color: #666;
    font-size: 14px;
  }
}

.goods-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.goods-item {
  display: flex;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.goods-image {
  width: 80px;
  height: 80px;
  background: #f5f5f5;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  
  img {
    max-width: 100%;
    max-height: 100%;
    object-fit: cover;
  }
}

.goods-info {
  flex: 1;
  
  .goods-name {
    margin: 0 0 8px 0;
    font-size: 14px;
    color: #333;
  }
  
  .goods-meta {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .price {
      color: #ff6b35;
      font-weight: bold;
    }
    
    .quantity {
      color: #999;
    }
    
    .subtotal {
      margin-left: auto;
      color: #333;
      font-weight: bold;
    }
  }
}

.order-info-list {
  .info-row {
    display: flex;
    margin-bottom: 12px;
    
    .label {
      color: #666;
      width: 100px;
    }
    
    .value {
      color: #333;
    }
    
    &.total-row {
      padding-top: 12px;
      border-top: 1px solid #f0f0f0;
      margin-bottom: 0;
      
      .price {
        font-size: 20px;
        font-weight: bold;
        color: #ff6b35;
      }
    }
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
</style>
