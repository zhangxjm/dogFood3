<template>
  <div class="my-bookings" style="padding: 20px; max-width: 1200px; margin: 0 auto">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">我的预约</span>
      </template>
      
      <el-table :data="bookings" v-loading="loading" style="width: 100%">
        <el-table-column prop="booking_no" label="预约编号" width="180" />
        <el-table-column label="剧本">
          <template #default="scope">
            {{ scope.row.script?.title || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="场次时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.session?.start_time) }}
          </template>
        </el-table-column>
        <el-table-column prop="player_count" label="人数" width="80" />
        <el-table-column label="总金额" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.total_price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="支付金额" width="100">
          <template #default="scope">
            <span style="color: #67c23a; font-weight: bold">¥{{ scope.row.paid_amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="text" @click="viewDetail(scope.row.id)">详情</el-button>
            <el-button 
              type="primary" 
              size="small" 
              v-if="scope.row.status === 'pending'"
              @click="payBooking(scope.row)"
            >
              支付
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              v-if="['pending', 'confirmed'].includes(scope.row.status)"
              @click="cancelBooking(scope.row)"
            >
              取消
            </el-button>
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
        @size-change="fetchBookings"
        @current-change="fetchBookings"
      />
      
      <el-empty v-if="bookings.length === 0 && !loading" description="暂无预约记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBookingList } from '@/api/bookings'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const bookings = ref([])

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getStatusType = (status) => {
  const types = {
    pending: 'warning',
    confirmed: 'primary',
    paid: 'success',
    completed: 'success',
    cancelled: 'info',
    refunded: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    pending: '待确认',
    confirmed: '已确认',
    paid: '已支付',
    completed: '已完成',
    cancelled: '已取消',
    refunded: '已退款'
  }
  return texts[status] || '未知'
}

const viewDetail = (id) => {
  router.push({ path: '/my-bookings', query: { id } })
}

const payBooking = async (booking) => {
  try {
    await ElMessageBox.confirm(`确认支付 ¥${booking.total_price} 吗？`, '支付确认', {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('支付成功！')
    fetchBookings()
  } catch {
    // 用户取消
  }
}

const cancelBooking = async (booking) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    ElMessage.success('已取消预约')
    fetchBookings()
  } catch {
    // 用户取消
  }
}

const fetchBookings = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      page_size: pagination.value.pageSize
    }
    const res = await getBookingList(params)
    if (res) {
      bookings.value = res.results || []
      pagination.value.total = res.count || 0
    }
  } catch (error) {
    ElMessage.error('获取预约列表失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchBookings()
})
</script>
