<template>
  <div>
    <div class="flex flex-between mb-20">
      <h2 style="margin: 0;">订单管理</h2>
    </div>
    
    <div class="search-bar">
      <el-input v-model="orderNo" placeholder="搜索订单号" clearable @keyup.enter="search" style="width: 200px;" />
      <el-select v-model="status" placeholder="订单状态" clearable @change="search">
        <el-option label="待支付" value="pending" />
        <el-option label="已支付" value="paid" />
        <el-option label="已完成" value="completed" />
        <el-option label="已取消" value="cancelled" />
        <el-option label="已退款" value="refunded" />
      </el-select>
      <el-button type="primary" @click="search">搜索</el-button>
    </div>
    
    <el-table :data="orders" border v-loading="loading">
      <el-table-column prop="order_no" label="订单号" width="180" />
      <el-table-column prop="user_name" label="用户" width="100" />
      <el-table-column prop="contact_name" label="联系人" width="100" />
      <el-table-column prop="contact_phone" label="联系电话" width="120" />
      <el-table-column prop="total_amount" label="订单金额" width="100">
        <template #default="{ row }">
          ¥{{ row.total_amount }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="created_at" label="创建时间" width="180">
        <template #default="{ row }">
          {{ row.created_at }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="handleView(row)">查看</el-button>
          <el-dropdown @command="(status) => handleStatusChange(status, row.id)" trigger="click">
            <el-button size="small" type="primary">
              更新状态
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="pending">待支付</el-dropdown-item>
                <el-dropdown-item command="paid">已支付</el-dropdown-item>
                <el-dropdown-item command="completed">已完成</el-dropdown-item>
                <el-dropdown-item command="cancelled">已取消</el-dropdown-item>
                <el-dropdown-item command="refunded">已退款</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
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
    
    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.order_no }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ currentOrder.user_name }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentOrder.contact_name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.contact_phone }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder.total_amount }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)">
            {{ getStatusText(currentOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ currentOrder.payment_method || '-' }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ currentOrder.paid_at || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ currentOrder.created_at }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <div class="order-items" v-if="currentOrder?.items">
        <h4 style="margin: 20px 0 10px;">订单项</h4>
        <el-table :data="currentOrder.items" border size="small">
          <el-table-column prop="item_type" label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="row.item_type === 'session' ? 'primary' : 'success'">
                {{ row.item_type === 'session' ? '场地' : '装备' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="名称" min-width="200">
            <template #default="{ row }">
              {{ row.session_info?.campsite_name || row.equipment_info?.name }}
            </template>
          </el-table-column>
          <el-table-column label="时段/租期" width="180">
            <template #default="{ row }">
              {{ row.session_info?.time_slot || (row.rental_days ? row.rental_days + '天' : '-') }}
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="price" label="单价" width="100">
            <template #default="{ row }">
              ¥{{ row.price }}
            </template>
          </el-table-column>
          <el-table-column prop="subtotal" label="小计" width="100">
            <template #default="{ row }">
              ¥{{ row.subtotal }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import api from '@/api'

const orders = ref([])
const orderNo = ref('')
const status = ref('')
const page = ref(1)
const perPage = ref(10)
const total = ref(0)
const loading = ref(false)

const detailVisible = ref(false)
const currentOrder = ref(null)

const getStatusType = (status) => {
  const map = {
    pending: 'warning',
    paid: 'primary',
    completed: 'success',
    cancelled: 'info',
    refunded: 'danger'
  }
  return map[status] || 'info'
}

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
    if (orderNo.value) params.order_no = orderNo.value
    if (status.value) params.status = status.value
    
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

const handleView = async (row) => {
  try {
    const res = await api.orders.getDetail(row.id)
    if (res.success) {
      currentOrder.value = res.data
      detailVisible.value = true
    }
  } catch (e) {
    ElMessage.error('获取订单详情失败')
  }
}

const handleStatusChange = async (newStatus, orderId) => {
  if (!orderId) return
  
  try {
    await ElMessageBox.confirm(`确认将订单状态更新为"${getStatusText(newStatus)}"？`, '更新确认', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.orders.updateStatus(orderId, { status: newStatus })
    if (res.success) {
      ElMessage.success('状态更新成功')
      fetchOrders()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '更新失败')
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.mb-20 {
  margin-bottom: 20px;
}
.order-items {
  margin-top: 20px;
}
</style>
