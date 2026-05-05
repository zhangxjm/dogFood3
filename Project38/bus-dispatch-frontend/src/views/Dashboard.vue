<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon vehicle-icon">
              <el-icon :size="30"><Van /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.vehicleCount }}</div>
              <div class="stat-label">车辆总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon usage-icon">
              <el-icon :size="30"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingCount }}</div>
              <div class="stat-label">待审批</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon fuel-icon">
              <el-icon :size="30"><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.approvedCount }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon user-icon">
              <el-icon :size="30"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>车辆状态分布</span>
          </template>
          <div class="chart-placeholder">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="空闲车辆">
                <el-tag type="success">{{ stats.freeVehicles }} 辆</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="使用中">
                <el-tag type="warning">{{ stats.usingVehicles }} 辆</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="维修中">
                <el-tag type="danger">{{ stats.maintenanceVehicles }} 辆</el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" size="large" @click="goTo('/dispatch/my')">
              <el-icon><Plus /></el-icon>
              申请用车
            </el-button>
            <el-button type="success" size="large" @click="goTo('/fuel/register')">
              <el-icon><Edit /></el-icon>
              油耗登记
            </el-button>
            <el-button type="warning" size="large" @click="goTo('/vehicle/list')">
              <el-icon><Search /></el-icon>
              查看车辆
            </el-button>
            <el-button type="info" size="large" @click="goTo('/usage/list')">
              <el-icon><List /></el-icon>
              使用记录
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Van, Document, Coin, User, Plus, Edit, Search, List } from '@element-plus/icons-vue'
import { getVehicleList, getVehiclePage } from '@/api'

const router = useRouter()

const stats = ref({
  vehicleCount: 0,
  pendingCount: 0,
  approvedCount: 0,
  userCount: 3,
  freeVehicles: 0,
  usingVehicles: 0,
  maintenanceVehicles: 0
})

const loadStats = async () => {
  try {
    const res = await getVehicleList()
    const vehicles = res.data
    stats.value.vehicleCount = vehicles.length
    stats.value.freeVehicles = vehicles.filter(v => v.status === 1).length
    stats.value.usingVehicles = vehicles.filter(v => v.status === 2).length
    stats.value.maintenanceVehicles = vehicles.filter(v => v.status === 0).length
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const goTo = (path) => {
  router.push(path)
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  border: none;
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.vehicle-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.usage-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.fuel-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.user-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  margin-left: 15px;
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

.chart-placeholder {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  padding: 10px 0;
}

.quick-actions .el-button {
  width: 100%;
  height: 50px;
}
</style>
