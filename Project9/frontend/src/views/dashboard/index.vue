<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <h3>{{ stats.vehicleCount }}</h3>
              <p>车辆总数</p>
            </div>
            <div class="stat-icon vehicle">
              <el-icon size="36"><Van /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <h3>{{ stats.orderCount }}</h3>
              <p>今日工单</p>
            </div>
            <div class="stat-icon order">
              <el-icon size="36"><Document /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <h3>{{ stats.processingCount }}</h3>
              <p>处理中工单</p>
            </div>
            <div class="stat-icon processing">
              <el-icon size="36"><Loading /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-info">
              <h3>{{ stats.reminderCount }}</h3>
              <p>保养提醒</p>
            </div>
            <div class="stat-icon reminder">
              <el-icon size="36"><Bell /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>近期工单</span>
          </template>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="工单号" width="180" />
            <el-table-column prop="plateNumber" label="车牌号" width="120" />
            <el-table-column prop="ownerName" label="车主" width="100" />
            <el-table-column prop="orderType" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.orderType === 'MAINTAIN' ? 'success' : 'primary'">
                  {{ row.orderType === 'MAINTAIN' ? '保养' : '维修' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="arriveTime" label="到店时间" width="180">
              <template #default="{ row }">
                {{ formatTime(row.arriveTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>保养提醒</span>
          </template>
          <div class="reminder-list">
            <div v-for="item in reminders" :key="item.id" class="reminder-item">
              <div class="reminder-info">
                <p class="reminder-title">{{ item.reminderType === 'TIME' ? '时间提醒' : item.reminderType === 'MILEAGE' ? '里程提醒' : '保险提醒' }}</p>
                <p class="reminder-date">提醒日期: {{ item.remindDate }}</p>
              </div>
              <el-tag type="warning">待处理</el-tag>
            </div>
            <el-empty v-if="reminders.length === 0" description="暂无保养提醒" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted } from 'vue'
import dayjs from 'dayjs'

const stats = reactive({
  vehicleCount: 0,
  orderCount: 0,
  processingCount: 0,
  reminderCount: 0
})

const recentOrders = reactive<any[]>([
  {
    id: 1,
    orderNo: 'WO20260504100001',
    plateNumber: '京A12345',
    ownerName: '张三',
    orderType: 'MAINTAIN',
    status: 'IN_PROGRESS',
    arriveTime: '2026-05-04 10:00:00'
  },
  {
    id: 2,
    orderNo: 'WO20260504093002',
    plateNumber: '京B11111',
    ownerName: '李四',
    orderType: 'REPAIR',
    status: 'PENDING',
    arriveTime: '2026-05-04 09:30:00'
  }
])

const reminders = reactive<any[]>([
  { id: 1, reminderType: 'TIME', remindDate: '2026-05-10' },
  { id: 2, reminderType: 'INSURANCE', remindDate: '2026-05-15' }
])

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    PENDING: 'info',
    ASSIGNED: 'warning',
    IN_PROGRESS: 'primary',
    COMPLETED: 'success',
    SETTLED: 'success',
    CANCELLED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '待处理',
    ASSIGNED: '已派工',
    IN_PROGRESS: '维修中',
    COMPLETED: '已完工',
    SETTLED: '已结算',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const formatTime = (time: string) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

onMounted(() => {
  stats.vehicleCount = 5
  stats.orderCount = 2
  stats.processingCount = 1
  stats.reminderCount = 2
})
</script>

<style scoped>
.dashboard {
  height: 100%;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
  overflow: hidden;
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info h3 {
  margin: 0;
  font-size: 32px;
  color: #333;
  font-weight: 600;
}

.stat-info p {
  margin: 8px 0 0;
  font-size: 14px;
  color: #999;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-icon.vehicle {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.order {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-icon.processing {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.reminder {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.reminder-list {
  max-height: 400px;
  overflow-y: auto;
}

.reminder-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.reminder-item:last-child {
  border-bottom: none;
}

.reminder-title {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.reminder-date {
  margin: 4px 0 0;
  font-size: 12px;
  color: #999;
}
</style>
