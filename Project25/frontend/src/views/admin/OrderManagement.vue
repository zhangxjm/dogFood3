<template>
  <div class="order-management">
    <el-card>
      <template #header>
        <span>订单管理</span>
      </template>
      
      <el-table :data="orders" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNumber" label="订单号" width="200" />
        <el-table-column prop="username" label="用户名" width="100" />
        <el-table-column prop="seatNumber" label="座位号" width="100" />
        <el-table-column prop="reservationDate" label="预约日期" width="140" />
        <el-table-column prop="slotName" label="时段" width="120" />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderApi } from '@/api/order'

const loading = ref(false)
const orders = ref([])

const getStatusType = (status) => {
  const types = {
    PENDING: 'warning',
    PAID: 'success',
    CANCELLED: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    PENDING: '待支付',
    PAID: '已支付',
    CANCELLED: '已取消'
  }
  return texts[status] || status
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.getAllOrders()
    if (res.data.code === 200) {
      orders.value = res.data.data
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style lang="scss" scoped>
.order-management {
}
</style>
