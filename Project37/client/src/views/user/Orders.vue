<template>
  <div class="orders-container">
    <h2 class="page-title">我的订单</h2>
    
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="全部" name="">
        <el-table :data="orders" v-loading="loading" style="width: 100%">
          <el-table-column prop="order_no" label="订单号" width="180" />
          <el-table-column prop="package_name" label="套餐" />
          <el-table-column prop="total_amount" label="金额" width="120">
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
          <el-table-column prop="created_at" label="创建时间" width="180" />
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="viewOrder(row)">
                查看详情
              </el-button>
              <el-button
                type="success"
                size="small"
                @click="payOrder(row)"
                v-if="row.status === 'pending'"
              >
                支付
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="cancelOrder(row)"
                v-if="row.status === 'pending'"
              >
                取消
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-pagination
      v-if="total > 0"
      class="pagination"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next"
      @size-change="fetchOrders"
      @current-change="fetchOrders"
    />

    <el-empty v-if="!loading && orders.length === 0" description="暂无订单记录">
      <el-button type="primary" @click="goToPackages">去订阅套餐</el-button>
    </el-empty>

    <el-dialog v-model="detailDialogVisible" title="订单详情" width="600px">
      <el-descriptions :column="1" border v-if="currentOrder">
        <el-descriptions-item label="订单号">
          {{ currentOrder.order_no }}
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
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyOrders, updateMyOrderStatus } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const orders = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const activeTab = ref('')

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

const goToPackages = () => {
  router.push('/packages')
}

const handleTabChange = () => {
  currentPage.value = 1
  fetchOrders()
}

const viewOrder = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const payOrder = async (row) => {
  try {
    await ElMessageBox.confirm('确认支付该订单？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    await updateMyOrderStatus(row.id, { status: 'paid' })
    ElMessage.success('支付成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('支付失败:', error)
    }
  }
}

const cancelOrder = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateMyOrderStatus(row.id, { status: 'cancelled' })
    ElMessage.success('取消成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getMyOrders({
      page: currentPage.value,
      pageSize: pageSize.value
    })
    orders.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.orders-container {
  padding: 10px;
}

.page-title {
  font-size: 20px;
  margin-bottom: 20px;
  color: #303133;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
