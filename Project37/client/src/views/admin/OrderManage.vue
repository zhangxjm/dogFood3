<template>
  <div class="order-manage-container">
    <div class="page-header">
      <h2 class="page-title">订单管理</h2>
      <div class="filter-row">
        <el-select v-model="filterStatus" placeholder="订单状态" clearable @change="handleFilter">
          <el-option label="待支付" value="pending" />
          <el-option label="已支付" value="paid" />
          <el-option label="已发货" value="shipped" />
          <el-option label="已送达" value="delivered" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-button type="primary" @click="fetchOrders">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </div>

    <el-table :data="orders" v-loading="loading" style="width: 100%">
      <el-table-column prop="order_no" label="订单号" width="180" />
      <el-table-column prop="username" label="用户" width="100" />
      <el-table-column prop="package_name" label="套餐" />
      <el-table-column prop="total_amount" label="金额" width="100">
        <template #default="{ row }">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ row.total_amount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getOrderStatusType(row.status)">
            {{ getOrderStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="收货地址" show-overflow-tooltip />
      <el-table-column prop="created_at" label="创建时间" width="180" />
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="handleView(row)">
            详情
          </el-button>
          <template v-if="row.status === 'paid'">
            <el-button type="warning" size="small" @click="handleShip(row)">
              发货
            </el-button>
          </template>
          <template v-if="row.status === 'shipped'">
            <el-button type="success" size="small" @click="handleDeliver(row)">
              送达
            </el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pagination"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next"
      @size-change="fetchOrders"
      @current-change="fetchOrders"
    />

    <el-dialog v-model="detailDialogVisible" title="订单详情" width="600px">
      <el-descriptions :column="1" border v-if="currentOrder">
        <el-descriptions-item label="订单号">
          {{ currentOrder.order_no }}
        </el-descriptions-item>
        <el-descriptions-item label="用户">
          {{ currentOrder.username || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="套餐">
          {{ currentOrder.package_name || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="金额">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ currentOrder.total_amount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getOrderStatusType(currentOrder.status)">
            {{ getOrderStatusText(currentOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="收货地址">
          {{ currentOrder.address }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ currentOrder.phone || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注">
          {{ currentOrder.remark || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ currentOrder.created_at }}
        </el-descriptions-item>
        <el-descriptions-item label="更新时间">
          {{ currentOrder.updated_at }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllOrders, adminUpdateOrderStatus } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const filterStatus = ref('')

const detailDialogVisible = ref(false)
const currentOrder = ref(null)

const orderStatusMap = {
  pending: { text: '待支付', type: 'warning' },
  paid: { text: '已支付', type: 'primary' },
  shipped: { text: '已发货', type: 'info' },
  delivered: { text: '已送达', type: 'success' },
  cancelled: { text: '已取消', type: 'danger' }
}

const getOrderStatusType = (status) => orderStatusMap[status]?.type || 'info'
const getOrderStatusText = (status) => orderStatusMap[status]?.text || status

const handleFilter = () => {
  currentPage.value = 1
  fetchOrders()
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    const res = await getAllOrders(params)
    orders.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleView = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const handleShip = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发货吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await adminUpdateOrderStatus(row.id, { status: 'shipped' })
    ElMessage.success('发货成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发货失败:', error)
    }
  }
}

const handleDeliver = async (row) => {
  try {
    await ElMessageBox.confirm('确定已送达吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await adminUpdateOrderStatus(row.id, { status: 'delivered' })
    ElMessage.success('已标记为送达')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order-manage-container {
  padding: 10px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin: 0;
}

.filter-row {
  display: flex;
  gap: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
