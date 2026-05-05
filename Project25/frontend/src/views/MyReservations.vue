<template>
  <div class="my-reservations">
    <el-card>
      <template #header>
        <span>我的预约</span>
      </template>
      
      <el-table :data="reservations" style="width: 100%" v-loading="loading">
        <el-table-column prop="seatNumber" label="座位号" width="120" />
        <el-table-column prop="reservationDate" label="预约日期" width="140" />
        <el-table-column prop="slotName" label="时段" width="150" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="notes" label="备注" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 'PENDING' || scope.row.status === 'APPROVED'"
              type="danger"
              size="small"
              @click="handleCancel(scope.row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="!loading && reservations.length === 0" description="暂无预约记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reservationApi } from '@/api/reservation'

const loading = ref(false)
const reservations = ref([])

const getStatusType = (status) => {
  const types = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    PENDING: '待审核',
    APPROVED: '已通过',
    REJECTED: '已拒绝',
    CANCELLED: '已取消'
  }
  return texts[status] || status
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await reservationApi.cancelReservation(row.id)
    if (res.data.code === 200) {
      ElMessage.success('取消成功')
      loadReservations()
    } else {
      ElMessage.error(res.data.message)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

const loadReservations = async () => {
  loading.value = true
  try {
    const res = await reservationApi.getMyReservations()
    if (res.data.code === 200) {
      reservations.value = res.data.data
    }
  } catch (error) {
    console.error('加载预约失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadReservations()
})
</script>

<style lang="scss" scoped>
.my-reservations {
}
</style>
