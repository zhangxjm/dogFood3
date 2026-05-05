<template>
  <div class="recharge-container">
    <el-card>
      <template #header>
        <span>充值记录</span>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="会员ID">
          <el-input v-model="searchForm.memberId" placeholder="请输入会员ID" clearable />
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

      <el-table :data="rechargeList" v-loading="loading" style="width: 100%">
        <el-table-column prop="rechargeNo" label="充值单号" width="200" />
        <el-table-column prop="memberId" label="会员ID" width="100" />
        <el-table-column prop="rechargeAmount" label="充值金额" width="120">
          <template #default="{ row }">
            <span class="amount">¥{{ row.rechargeAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="giftAmount" label="赠送金额" width="120">
          <template #default="{ row }">
            ¥{{ row.giftAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="到账金额" width="120">
          <template #default="{ row }">
            <span class="total">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="120">
          <template #default="{ row }">
            {{ getPaymentMethodText(row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="充值时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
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
import { getRechargeList } from '@/api/recharge'
import dayjs from 'dayjs'

const loading = ref(false)
const rechargeList = ref([])

const searchForm = reactive({
  memberId: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : ''
}

const getPaymentMethodText = (method) => {
  const map = {
    CASH: '现金',
    WECHAT: '微信支付',
    ALIPAY: '支付宝'
  }
  return map[method] || method
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      memberId: searchForm.memberId ? Number(searchForm.memberId) : null
    }
    const res = await getRechargeList(params)
    if (res.code === 200) {
      rechargeList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (error) {
    console.error('获取充值记录失败:', error)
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
  handleSearch()
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.recharge-container {
  .amount {
    color: #67C23A;
    font-weight: bold;
  }
  .total {
    color: #409EFF;
    font-weight: bold;
  }
}
</style>
