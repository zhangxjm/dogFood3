<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
        <template #header>
          <div class="card-header">
            <span>我的预约</span>
            <el-icon :size="24" color="#409eff"><Tickets /></el-icon>
          </div>
        </template>
        <div class="stat-content">
          <span class="stat-value">{{ stats.myReservations }}</span>
          <span class="stat-label">条记录</span>
        </div>
      </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
        <template #header>
          <div class="card-header">
            <span>待审核</span>
            <el-icon :size="24" color="#e6a23c"><Promotion /></el-icon>
          </div>
        </template>
        <div class="stat-content">
          <span class="stat-value pending">{{ stats.pending }}</span>
          <span class="stat-label">待审核</span>
        </div>
      </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
        <template #header>
          <div class="card-header">
            <span>已通过</span>
            <el-icon :size="24" color="#67c23a"><CircleCheck /></el-icon>
          </div>
        </template>
        <div class="stat-content">
          <span class="stat-value approved">{{ stats.approved }}</span>
          <span class="stat-label">已通过</span>
        </div>
      </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
        <template #header>
          <div class="card-header">
            <span>可用座位</span>
            <el-icon :size="24" color="#f56c6c"><Chair /></el-icon>
          </div>
        </template>
        <div class="stat-content">
          <span class="stat-value">{{ stats.availableSeats }}</span>
          <span class="stat-label">个座位</span>
        </div>
      </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快速操作</span>
          </template>
          <div class="quick-actions">
            <router-link to="/reservation">
              <el-button type="primary" size="large">
                <el-icon><Plus /></el-icon>
                预约座位
              </el-button>
            </router-link>
            <router-link to="/my-reservations">
              <el-button size="large">
                <el-icon><List /></el-icon>
                查看预约
              </el-button>
            </router-link>
            <router-link to="/profile">
              <el-button size="large">
                <el-icon><User /></el-icon>
                个人中心
              </el-button>
            </router-link>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最新预约</span>
          </template>
          <el-table :data="recentReservations" style="width: 100%" max-height="300">
            <el-table-column prop="seatNumber" label="座位号" width="100" />
            <el-table-column prop="slotName" label="时段" width="120" />
            <el-table-column prop="reservationDate" label="日期" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { reservationApi } from '@/api/reservation'
import { seatApi } from '@/api/seat'
import {
  Tickets, Promotion, CircleCheck, Chair,
  Plus, List, User
} from '@element-plus/icons-vue'

const stats = ref({
  myReservations: 0,
  pending: 0,
  approved: 0,
  availableSeats: 0
})

const recentReservations = ref([])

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

const loadData = async () => {
  try {
    const [reservationRes, seatRes] = await Promise.all([
      reservationApi.getMyReservations(),
      seatApi.getAllSeats()
    ])
    
    if (reservationRes.data.code === 200) {
      const reservations = reservationRes.data.data
      stats.value.myReservations = reservations.length
      stats.value.pending = reservations.filter(r => r.status === 'PENDING').length
      stats.value.approved = reservations.filter(r => r.status === 'APPROVED').length
      recentReservations.value = reservations.slice(0, 5)
    }
    
    if (seatRes.data.code === 200) {
      stats.value.availableSeats = seatRes.data.data.filter(s => s.status === 1).length
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.stat-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .stat-content {
    display: flex;
    align-items: baseline;
    
    .stat-value {
      font-size: 32px;
      font-weight: bold;
      color: #303133;
      
      &.pending {
        color: #e6a23c;
      }
      &.approved {
        color: #67c23a;
      }
    }
    
    .stat-label {
      margin-left: 8px;
      color: #909399;
      font-size: 14px;
    }
  }
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  
  a {
    text-decoration: none;
  }
  
  .el-button {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}
</style>
