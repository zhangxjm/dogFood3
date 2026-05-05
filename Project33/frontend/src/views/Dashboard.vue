<template>
  <div>
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #409EFF">
              <el-icon :size="30"><Tickets /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalOrders || 0 }}</div>
              <div class="stat-label">总订单数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #67C23A">
              <el-icon :size="30"><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ statistics.totalRevenue || 0 }}</div>
              <div class="stat-label">总收入</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #E6A23C">
              <el-icon :size="30"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pendingBookings || 0 }}</div>
              <div class="stat-label">待处理预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #F56C6C">
              <el-icon :size="30"><House /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.occupiedRooms || 0 }} / {{ (statistics.occupiedRooms || 0) + (statistics.availableRooms || 0) }}</div>
              <div class="stat-label">使用中/总房间</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="quick-action" @click="goTo('/pets')">
                <el-icon :size="40" color="#409EFF"><Dog /></el-icon>
                <div>宠物档案</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="quick-action" @click="goTo('/bookings')">
                <el-icon :size="40" color="#67C23A"><Calendar /></el-icon>
                <div>寄养预约</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="quick-action" @click="goTo('/orders')">
                <el-icon :size="40" color="#E6A23C"><Tickets /></el-icon>
                <div>订单查询</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>当前状态</span>
          </template>
          <el-table :data="statusData" style="width: 100%">
            <el-table-column prop="name" label="状态" />
            <el-table-column prop="value" label="数量">
              <template #default="scope">
                <el-tag :type="scope.row.type">{{ scope.row.value }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { orderApi, bookingApi, roomApi } from '../api'

const router = useRouter()
const userStore = useUserStore()

const statistics = reactive({
  totalOrders: 0,
  totalRevenue: 0,
  pendingBookings: 0,
  checkinBookings: 0,
  availableRooms: 0,
  occupiedRooms: 0
})

const statusData = computed(() => [
  { name: '待确认预约', value: statistics.pendingBookings || 0, type: 'warning' },
  { name: '已入住', value: statistics.checkinBookings || 0, type: 'success' },
  { name: '可用房间', value: statistics.availableRooms || 0, type: 'primary' },
  { name: '使用中房间', value: statistics.occupiedRooms || 0, type: 'danger' }
])

const fetchStatistics = async () => {
  try {
    const res = await orderApi.getStatistics()
    Object.assign(statistics, res.data)
  } catch (error) {
    console.error('Fetch statistics error:', error)
  }
}

const goTo = (path) => {
  router.push(path)
}

onMounted(() => {
  if (userStore.isStaff) {
    fetchStatistics()
  }
})
</script>

<style scoped>
.stat-card {
  margin-bottom: 0;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 15px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.quick-action {
  text-align: center;
  padding: 20px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}

.quick-action:hover {
  background-color: #f5f7fa;
}

.quick-action div {
  margin-top: 10px;
  color: #606266;
}
</style>
