<template>
  <div class="consumption-records" style="padding: 20px; max-width: 1200px; margin: 0 auto">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">消费记录</span>
      </template>
      
      <el-table :data="records" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="记录ID" width="80" />
        <el-table-column label="类型">
          <template #default="scope">
            <el-tag :type="getTypeTag(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="关联场次">
          <template #default="scope">
            {{ scope.row.session?.id ? `场次 #${scope.row.session.id}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="剧本">
          <template #default="scope">
            {{ scope.row.script?.title || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="金额" width="120">
          <template #default="scope">
            <span :style="{ color: scope.row.amount > 0 ? '#f56c6c' : '#67c23a', fontWeight: 'bold' }">
              {{ scope.row.amount > 0 ? '+' : '' }}¥{{ scope.row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="支付方式">
          <template #default="scope">
            {{ scope.row.payment_method || '余额支付' }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" />
        <el-table-column label="时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.created_at) }}
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="fetchRecords"
        @current-change="fetchRecords"
      />
      
      <el-empty v-if="records.length === 0 && !loading" description="暂无消费记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const records = ref([])

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getTypeTag = (type) => {
  const types = { payment: 'danger', refund: 'success', recharge: 'success' }
  return types[type] || 'info'
}

const getTypeText = (type) => {
  const texts = { payment: '消费', refund: '退款', recharge: '充值' }
  return texts[type] || '未知'
}

const fetchRecords = async () => {
  loading.value = true
  try {
    records.value = [
      { id: 1, type: 'payment', amount: 128, script: { title: '窗边的女人' }, description: '预约场次消费', payment_method: '微信支付', created_at: '2024-01-15 14:30:00' },
      { id: 2, type: 'payment', amount: 158, script: { title: '年轮' }, description: '预约场次消费', payment_method: '支付宝', created_at: '2024-01-10 19:00:00' },
      { id: 3, type: 'refund', amount: -128, script: { title: '古木吟' }, description: '取消预约退款', payment_method: '原路退回', created_at: '2024-01-08 16:00:00' },
    ]
    pagination.value.total = 3
  } catch (error) {
    ElMessage.error('获取消费记录失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchRecords()
})
</script>
