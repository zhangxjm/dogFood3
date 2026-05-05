<template>
  <div class="record-container">
    <el-card>
      <template #header>
        <span>消费记录</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="会员ID">
          <el-input v-model="searchForm.memberId" placeholder="请输入会员ID" clearable />
        </el-form-item>
        <el-form-item label="球桌ID">
          <el-input v-model="searchForm.tableId" placeholder="请输入球桌ID" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>

      <el-table :data="recordList" v-loading="loading" style="width: 100%">
        <el-table-column prop="recordNo" label="记录编号" width="200" />
        <el-table-column prop="orderId" label="订单ID" width="100" />
        <el-table-column prop="memberId" label="会员ID" width="100">
          <template #default="{ row }">
            {{ row.memberId || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="tableId" label="球桌ID" width="100" />
        <el-table-column prop="consumeType" label="消费类型" width="100">
          <template #default="{ row }">
            {{ getConsumeTypeText(row.consumeType) }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="100">
          <template #default="{ row }">
            {{ row.duration ? row.duration + '分钟' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="消费金额" width="120">
          <template #default="{ row }">
            <span class="amount">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="actualAmount" label="实际金额" width="120">
          <template #default="{ row }">
            <span class="actual">¥{{ row.actualAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="120">
          <template #default="{ row }">
            {{ getPaymentMethodText(row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getRecordList } from '@/api/record'
import dayjs from 'dayjs'

const loading = ref(false)
const recordList = ref([])

const searchForm = reactive({
  memberId: null,
  tableId: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : ''
}

const getConsumeTypeText = (type) => {
  const map = {
    TABLE: '球桌消费'
  }
  return map[type] || type
}

const getPaymentMethodText = (method) => {
  const map = {
    CASH: '现金',
    WECHAT: '微信支付',
    ALIPAY: '支付宝',
    MEMBER: '会员余额'
  }
  return map[method] || method
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      memberId: searchForm.memberId ? Number(searchForm.memberId) : null,
      tableId: searchForm.tableId ? Number(searchForm.tableId) : null
    }
    const res = await getRecordList(params)
    if (res.code === 200) {
      recordList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取消费记录失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const handleReset = () => {
  searchForm.memberId = null
  searchForm.tableId = null
  handleSearch()
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.record-container {
  .amount {
    color: #909399;
    text-decoration: line-through;
  }
  .actual {
    color: #F56C6C;
    font-weight: bold;
  }
}
</style>
