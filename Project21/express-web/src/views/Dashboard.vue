<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="box-card" shadow="hover">
          <div class="card-header">
            <span class="card-title">今日入库</span>
            <el-icon class="card-icon"><Box /></el-icon>
          </div>
          <div class="card-value">{{ statistics.todayInCount || 0 }}</div>
          <div class="card-footer">件</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card" shadow="hover">
          <div class="card-header">
            <span class="card-title">今日出库</span>
            <el-icon class="card-icon"><DocumentRemove /></el-icon>
          </div>
          <div class="card-value">{{ statistics.todayOutCount || 0 }}</div>
          <div class="card-footer">件</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card" shadow="hover">
          <div class="card-header">
            <span class="card-title">当前库存</span>
            <el-icon class="card-icon"><DataLine /></el-icon>
          </div>
          <div class="card-value">{{ statistics.inStorageCount || 0 }}</div>
          <div class="card-footer">件</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card" shadow="hover">
          <div class="card-header">
            <span class="card-title">今日过期</span>
            <el-icon class="card-icon"><Warning /></el-icon>
          </div>
          <div class="card-value" style="color: #f56c6c">{{ statistics.expiredCount || 0 }}</div>
          <div class="card-footer">件</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>库存状态分布</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="status-box pending">
                <div class="status-count">{{ dashboard.pendingCount || 0 }}</div>
                <div class="status-label">待入库</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="status-box in-storage">
                <div class="status-count">{{ dashboard.inStorageCount || 0 }}</div>
                <div class="status-label">在库中</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="status-box picked">
                <div class="status-count">{{ dashboard.totalOutCount || 0 }}</div>
                <div class="status-label">已取件</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="12" style="margin-bottom: 15px">
              <el-button type="primary" size="large" style="width: 100%; height: 60px" @click="goTo('/package-in')">
                <el-icon style="font-size: 20px; margin-right: 10px"><Plus /></el-icon>
                快递入库
              </el-button>
            </el-col>
            <el-col :span="12" style="margin-bottom: 15px">
              <el-button type="success" size="large" style="width: 100%; height: 60px" @click="goTo('/pickup')">
                <el-icon style="font-size: 20px; margin-right: 10px"><Check /></el-icon>
                取件出库
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button type="warning" size="large" style="width: 100%; height: 60px" @click="goTo('/retention')">
                <el-icon style="font-size: 20px; margin-right: 10px"><Warning /></el-icon>
                滞留管理
              </el-button>
            </el-col>
            <el-col :span="12">
              <el-button type="info" size="large" style="width: 100%; height: 60px" @click="goTo('/package-list')">
                <el-icon style="font-size: 20px; margin-right: 10px"><Search /></el-icon>
                库存查询
              </el-button>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { getTodayStatistics, getDashboardStats } from '../api'

const router = useRouter()
const statistics = reactive({})
const dashboard = reactive({})

const loadData = async () => {
  try {
    const [statsRes, dashboardRes] = await Promise.all([
      getTodayStatistics(),
      getDashboardStats()
    ])
    Object.assign(statistics, statsRes.data)
    Object.assign(dashboard, dashboardRes.data)
  } catch (error) {
    console.error(error)
  }
}

const goTo = (path) => {
  router.push(path)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.box-card {
  background: linear-gradient(135deg, #409EFF 0%, #66b1ff 100%);
  border: none;
  color: #fff;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  opacity: 0.9;
}

.card-icon {
  font-size: 24px;
  opacity: 0.8;
}

.card-value {
  font-size: 36px;
  font-weight: bold;
  margin: 15px 0;
}

.card-footer {
  font-size: 14px;
  opacity: 0.8;
}

.status-box {
  text-align: center;
  padding: 20px;
  border-radius: 8px;
}

.status-box.pending {
  background: #fdf6ec;
}

.status-box.in-storage {
  background: #f0f9eb;
}

.status-box.picked {
  background: #ecf5ff;
}

.status-count {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 10px;
}

.status-box.pending .status-count {
  color: #e6a23c;
}

.status-box.in-storage .status-count {
  color: #67c23a;
}

.status-box.picked .status-count {
  color: #409EFF;
}

.status-label {
  font-size: 14px;
  color: #909399;
}
</style>
