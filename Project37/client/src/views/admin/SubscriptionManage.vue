<template>
  <div class="subscription-manage-container">
    <div class="page-header">
      <h2 class="page-title">订阅管理</h2>
      <div class="filter-row">
        <el-select v-model="filterStatus" placeholder="订阅状态" clearable @change="handleFilter">
          <el-option label="活跃" value="active" />
          <el-option label="已暂停" value="paused" />
          <el-option label="已过期" value="expired" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-button type="primary" @click="fetchSubscriptions">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>
    </div>

    <el-table :data="subscriptions" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户" width="100" />
      <el-table-column prop="package_name" label="套餐" />
      <el-table-column prop="total_amount" label="金额" width="100">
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
      <el-table-column prop="created_at" label="创建时间" width="180" />
    </el-table>

    <el-pagination
      class="pagination"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next"
      @size-change="fetchSubscriptions"
      @current-change="fetchSubscriptions"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllSubscriptions } from '@/api'

const loading = ref(false)
const subscriptions = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const filterStatus = ref('')

const statusMap = {
  active: { text: '活跃', type: 'success' },
  paused: { text: '已暂停', type: 'warning' },
  expired: { text: '已过期', type: 'info' },
  cancelled: { text: '已取消', type: 'danger' }
}

const getStatusType = (status) => statusMap[status]?.type || 'info'
const getStatusText = (status) => statusMap[status]?.text || status

const handleFilter = () => {
  currentPage.value = 1
  fetchSubscriptions()
}

const fetchSubscriptions = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (filterStatus.value) {
      params.status = filterStatus.value
    }
    const res = await getAllSubscriptions(params)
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
.subscription-manage-container {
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
