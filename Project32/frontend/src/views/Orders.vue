<template>
  <div class="orders-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <h2 class="page-title">我的订单</h2>
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="全部" name="" />
          <el-tab-pane label="待支付" name="0" />
          <el-tab-pane label="待发货" name="1" />
          <el-tab-pane label="待收货" name="2" />
          <el-tab-pane label="已完成" name="3" />
        </el-tabs>

        <div class="order-list">
          <el-card v-for="order in orders" :key="order.id" class="order-card">
            <div class="order-header">
              <div class="order-info">
                <span class="order-no">订单号：{{ order.order_no }}</span>
                <span class="order-time">{{ new Date(order.created_at).toLocaleString() }}</span>
              </div>
              <el-tag :type="getOrderStatusTagType(order.status)" size="large">
                {{ order.status_display }}
              </el-tag>
            </div>
            <div class="order-body">
              <div class="order-items">
                <div
                  v-for="item in order.items"
                  :key="item.id"
                  class="order-item"
                  @click="goProduct(item.product?.id)"
                >
                  <img
                    :src="item.product_image || 'https://picsum.photos/80/80'"
                    :alt="item.product_name"
                    class="item-image"
                  />
                  <div class="item-info">
                    <div class="item-name">{{ item.product_name }}</div>
                    <div class="item-price">¥{{ item.price }} x {{ item.quantity }}</div>
                    <div class="item-subtotal">小计：¥{{ item.subtotal }}</div>
                  </div>
                </div>
              </div>
              <div class="order-summary">
                <div class="total-amount">
                  订单金额：<span class="amount">¥{{ order.total_amount }}</span>
                </div>
                <div class="order-actions">
                  <el-button
                    v-if="order.status === 0"
                    type="primary"
                    size="small"
                    @click="handlePay(order)"
                  >
                    去支付
                  </el-button>
                  <el-button
                    v-if="order.status === 0"
                    size="small"
                    @click="handleCancel(order)"
                  >
                    取消订单
                  </el-button>
                  <el-button
                    v-if="order.status === 2"
                    type="primary"
                    size="small"
                    @click="handleConfirm(order)"
                  >
                    确认收货
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>

          <el-empty v-if="orders.length === 0 && !loading" description="暂无订单" />
        </div>

        <div class="pagination-container" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchOrders"
            @current-change="fetchOrders"
          />
        </div>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { getOrders, payOrder, cancelOrder, confirmOrder } from '@/api/order'

const router = useRouter()

const activeTab = ref('')
const orders = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const statusTagMap = {
  0: 'warning',
  1: 'primary',
  2: 'info',
  3: 'success',
  4: 'danger',
  5: 'danger'
}

function getOrderStatusTagType(status) {
  return statusTagMap[status] || 'info'
}

async function fetchOrders() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value
    }
    if (activeTab.value !== '') {
      params.status = activeTab.value
    }
    const result = await getOrders(params)
    if (Array.isArray(result)) {
      orders.value = result
      total.value = result.length
    } else {
      orders.value = result.results || []
      total.value = result.count || 0
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  currentPage.value = 1
  fetchOrders()
}

async function handlePay(order) {
  try {
    await ElMessageBox.confirm('确定要支付该订单吗？', '提示', {
      confirmButtonText: '确定支付',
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

async function handleCancel(order) {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    await cancelOrder(order.id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
}

async function handleConfirm(order) {
  try {
    await ElMessageBox.confirm('确认已收到货物吗？', '提示', {
      confirmButtonText: '确认收货',
      cancelButtonText: '取消',
      type: 'info'
    })
    await confirmOrder(order.id)
    ElMessage.success('确认收货成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('确认收货失败:', error)
    }
  }
}

function goProduct(productId) {
  if (productId) {
    router.push(`/products/${productId}`)
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
}

.order-card {
  margin-bottom: 20px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 15px;
  margin-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.order-info {
  display: flex;
  gap: 20px;
  color: #666;
  font-size: 14px;
}

.order-body {
  display: flex;
  justify-content: space-between;
}

.order-items {
  flex: 1;
}

.order-item {
  display: flex;
  gap: 15px;
  padding: 10px 0;
  cursor: pointer;
}

.order-item:not(:last-child) {
  border-bottom: 1px solid #f5f5f5;
}

.item-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.item-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.item-price {
  font-size: 12px;
  color: #666;
  margin-bottom: 4px;
}

.item-subtotal {
  font-size: 12px;
  color: #ff6b6b;
  font-weight: bold;
}

.order-summary {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: flex-end;
  padding-left: 30px;
  border-left: 1px solid #eee;
}

.total-amount {
  font-size: 14px;
  color: #666;
}

.amount {
  font-size: 20px;
  color: #ff6b6b;
  font-weight: bold;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
