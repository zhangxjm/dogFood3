<template>
  <div>
    <Header />
    
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">我的订单</h1>
      </div>
      
      <div class="search-bar">
        <el-select v-model="status" placeholder="订单状态" clearable @change="fetchOrders">
          <el-option label="全部" value="" />
          <el-option label="待支付" value="pending" />
          <el-option label="已支付" value="paid" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-input v-model="orderNo" placeholder="订单号搜索" clearable @keyup.enter="search" style="width: 250px;" />
        <el-button type="primary" @click="search">搜索</el-button>
      </div>
      
      <div v-if="orders.length === 0 && !loading" class="empty-state">
        <el-icon :size="60"><Document /></el-icon>
        <p>暂无订单</p>
        <router-link to="/campsites">
          <el-button type="primary" class="mt-20">去预订</el-button>
        </router-link>
      </div>
      
      <div v-else>
        <el-card v-for="order in orders" :key="order.id" class="mb-20">
          <template #header>
            <div class="flex flex-between">
              <span>订单号: {{ order.order_no }}</span>
              <span class="order-status" :class="order.status">{{ getStatusText(order.status) }}</span>
            </div>
          </template>
          
          <div v-for="item in order.items" :key="item.id" class="flex gap-20 mb-10" style="padding: 10px 0; border-bottom: 1px solid #f0f0f0;">
            <div v-if="item.item_type === 'session'" class="flex gap-15">
              <div style="width: 100px; height: 80px; background: #f5f7fa; border-radius: 4px; display: flex; align-items: center; justify-content: center;">
                <el-icon :size="32"><OfficeBuilding /></el-icon>
              </div>
              <div>
                <h4 style="margin-bottom: 5px;">{{ item.session_info?.campsite_name }}</h4>
                <p style="color: #909399; font-size: 13px; margin-bottom: 5px;">
                  {{ item.session_info?.date }} {{ item.session_info?.time_slot }}
                </p>
                <p style="color: #f56c6c;">¥{{ item.price }} × {{ item.quantity }} = ¥{{ item.subtotal }}</p>
              </div>
            </div>
            
            <div v-if="item.item_type === 'equipment'" class="flex gap-15">
              <div style="width: 100px; height: 80px; background: #f5f7fa; border-radius: 4px; display: flex; align-items: center; justify-content: center;">
                <el-icon :size="32"><Box /></el-icon>
              </div>
              <div>
                <h4 style="margin-bottom: 5px;">{{ item.equipment_info?.name }}</h4>
                <p style="color: #909399; font-size: 13px; margin-bottom: 5px;">
                  租赁 {{ item.rental_days }} 天
                </p>
                <p style="color: #f56c6c;">¥{{ item.price }}/天 × {{ item.quantity }} × {{ item.rental_days }}天 = ¥{{ item.subtotal }}</p>
              </div>
            </div>
          </div>
          
          <div class="flex flex-between mt-15">
            <div style="color: #909399; font-size: 13px;">
              下单时间: {{ order.created_at }}
            </div>
            <div class="flex gap-10">
              <div style="margin-right: 20px;">
                订单金额: <span style="font-size: 18px; color: #f56c6c; font-weight: 600;">¥{{ order.total_amount }}</span>
              </div>
              <el-button size="small" @click="$router.push(`/orders/${order.id}`)">查看详情</el-button>
              <el-button v-if="order.status === 'pending'" size="small" type="primary" @click="handlePay(order)">去支付</el-button>
              <el-button v-if="order.status === 'pending'" size="small" @click="handleCancel(order)">取消订单</el-button>
            </div>
          </div>
        </el-card>
      </div>
      
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="perPage"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchOrders"
          @current-change="fetchOrders"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'
import Header from '@/components/Header.vue'
import { Document, OfficeBuilding, Box } from '@element-plus/icons-vue'

const orders = ref([])
const status = ref('')
const orderNo = ref('')
const page = ref(1)
const perPage = ref(10)
const total = ref(0)
const loading = ref(false)

const getStatusText = (status) => {
  const map = {
    pending: '待支付',
    paid: '已支付',
    completed: '已完成',
    cancelled: '已取消',
    refunded: '已退款'
  }
  return map[status] || status
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: page.value,
      per_page: perPage.value
    }
    if (status.value) params.status = status.value
    if (orderNo.value) params.order_no = orderNo.value
    
    const res = await api.orders.getList(params)
    if (res.success) {
      orders.value = res.data.items
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const search = () => {
  page.value = 1
  fetchOrders()
}

const handlePay = async (order) => {
  try {
    await ElMessageBox.confirm(`确认支付订单 ${order.order_no}，金额 ¥${order.total_amount}？`, '支付确认', {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const res = await api.orders.pay(order.id, 'online')
    if (res.success) {
      ElMessage.success('支付成功')
      fetchOrders()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '支付失败')
    }
  }
}

const handleCancel = async (order) => {
  try {
    await ElMessageBox.confirm('确认取消该订单？', '取消确认', {
      confirmButtonText: '确认取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    
    const res = await api.orders.cancel(order.id)
    if (res.success) {
      ElMessage.success('订单已取消')
      fetchOrders()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '取消失败')
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>
