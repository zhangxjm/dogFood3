<template>
  <div class="subscriptions-container">
    <h2 class="page-title">我的订阅</h2>
    
    <el-table :data="subscriptions" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="package_name" label="套餐名称" />
      <el-table-column prop="total_amount" label="价格" width="120">
        <template #default="{ row }">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ row.total_amount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="start_date" label="开始日期" width="120" />
      <el-table-column prop="end_date" label="结束日期" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="viewOrders(row)">
            查看订单
          </el-button>
          <el-button
            type="warning"
            size="small"
            @click="pauseSubscription(row)"
            v-if="row.status === 'active'"
          >
            暂停
          </el-button>
          <el-button
            type="danger"
            size="small"
            @click="cancelSubscription(row)"
            v-if="row.status === 'active' || row.status === 'paused'"
          >
            取消
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-if="total > 0"
      class="pagination"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next"
      @size-change="fetchSubscriptions"
      @current-change="fetchSubscriptions"
    />

    <el-empty v-if="!loading && subscriptions.length === 0" description="暂无订阅记录">
      <el-button type="primary" @click="goToPackages">去订阅套餐</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMySubscriptions, updateSubscriptionStatus } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const loading = ref(false)
const subscriptions = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const statusMap = {
  active: { text: '活跃', type: 'success' },
  paused: { text: '已暂停', type: 'warning' },
  expired: { text: '已过期', type: 'info' },
  cancelled: { text: '已取消', type: 'danger' }
}

const getStatusType = (status) => statusMap[status]?.type || 'info'
const getStatusText = (status) => statusMap[status]?.text || status

const goToPackages = () => {
  router.push('/packages')
}

const viewOrders = (row) => {
  router.push('/user/orders')
}

const pauseSubscription = async (row) => {
  try {
    await ElMessageBox.confirm('确定要暂停此订阅吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateSubscriptionStatus(row.id, { status: 'paused' })
    ElMessage.success('暂停成功')
    fetchSubscriptions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('暂停订阅失败:', error)
    }
  }
}

const cancelSubscription = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消此订阅吗？取消后无法恢复', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateSubscriptionStatus(row.id, { status: 'cancelled' })
    ElMessage.success('取消成功')
    fetchSubscriptions()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订阅失败:', error)
    }
  }
}

const fetchSubscriptions = async () => {
  loading.value = true
  try {
    const res = await getMySubscriptions({
      page: currentPage.value,
      pageSize: pageSize.value
    })
    subscriptions.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取订阅列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchSubscriptions()
})
</script>

<style scoped>
.subscriptions-container {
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
