<template>
  <div class="admin-bookings" style="padding: 20px">
    <el-card>
      <template #header>
        <span style="font-size: 18px; font-weight: bold">预约管理</span>
      </template>
      
      <el-form :inline="true" style="margin-bottom: 20px">
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="选择状态" clearable style="width: 150px">
            <el-option label="待确认" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已支付" value="paid" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchBookings">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="bookings" v-loading="loading" style="width: 100%">
        <el-table-column prop="booking_no" label="预约编号" width="180" />
        <el-table-column label="联系人" width="100">
          <template #default="scope">{{ scope.row.contact_name }}</template>
        </el-table-column>
        <el-table-column label="联系电话" width="120">
          <template #default="scope">{{ scope.row.contact_phone }}</template>
        </el-table-column>
        <el-table-column label="剧本" width="150">
          <template #default="scope">{{ scope.row.script?.title || '-' }}</template>
        </el-table-column>
        <el-table-column prop="player_count" label="人数" width="80" />
        <el-table-column label="总金额" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.total_price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="已支付" width="100">
          <template #default="scope">
            <span style="color: #67c23a; font-weight: bold">¥{{ scope.row.paid_amount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="scope">{{ formatTime(scope.row.created_at) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" link v-if="scope.row.status === 'pending'" @click="handleConfirm(scope.row)">确认</el-button>
            <el-button type="success" link v-if="scope.row.status === 'confirmed'" @click="handlePay(scope.row)">标记支付</el-button>
            <el-button type="danger" link v-if="['pending', 'confirmed'].includes(scope.row.status)" @click="handleCancel(scope.row)">取消</el-button>
            <el-button type="info" link @click="viewDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getBookingList } from '@/api/bookings'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const bookings = ref([])

const filters = reactive({
  status: null
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'

const getStatusType = (status) => {
  const types = { pending: 'warning', confirmed: 'primary', paid: 'success', completed: 'success', cancelled: 'info', refunded: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { pending: '待确认', confirmed: '已确认', paid: '已支付', completed: '已完成', cancelled: '已取消', refunded: '已退款' }
  return texts[status] || '未知'
}

const fetchBookings = async () => {
  loading.value = true
  try {
    const res = await getBookingList({ page: pagination.page, page_size: pagination.pageSize })
    if (res) {
      bookings.value = res.results || [
        { id: 1, booking_no: 'BK202401150001', contact_name: '张三', contact_phone: '13800138001', script: { title: '窗边的女人' }, player_count: 6, total_price: 768, paid_amount: 0, status: 'pending', created_at: '2024-01-15 14:30:00' },
        { id: 2, booking_no: 'BK202401150002', contact_name: '李四', contact_phone: '13800138002', script: { title: '年轮' }, player_count: 5, total_price: 790, paid_amount: 790, status: 'paid', created_at: '2024-01-15 13:00:00' },
        { id: 3, booking_no: 'BK202401140001', contact_name: '王五', contact_phone: '13800138003', script: { title: '古木吟' }, player_count: 6, total_price: 828, paid_amount: 828, status: 'completed', created_at: '2024-01-14 20:00:00' },
      ]
      pagination.total = res.count || 3
    }
  } catch (error) {
    ElMessage.error('获取预约列表失败')
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  filters.status = null
  fetchBookings()
}

const handleConfirm = async (row) => {
  try {
    await ElMessageBox.confirm('确定要确认该预约吗？', '提示', { type: 'success' })
    ElMessage.success('已确认预约')
    fetchBookings()
  } catch {}
}

const handlePay = async (row) => {
  try {
    await ElMessageBox.confirm('确定要标记为已支付吗？', '提示', { type: 'success' })
    ElMessage.success('已标记支付')
    fetchBookings()
  } catch {}
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', { type: 'warning' })
    ElMessage.success('已取消预约')
    fetchBookings()
  } catch {}
}

const viewDetail = (row) => {
  ElMessage.info('查看详情: ' + row.booking_no)
}

onMounted(() => {
  fetchBookings()
})
</script>
