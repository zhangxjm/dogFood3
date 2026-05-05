<template>
  <div class="statistics-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF;">
              <el-icon :size="30"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.total || 0 }}</div>
              <div class="stat-label">总预约数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A;">
              <el-icon :size="30"><Check /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.approved || 0 }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C;">
              <el-icon :size="30"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pending || 0 }}</div>
              <div class="stat-label">待审批</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C;">
              <el-icon :size="30"><Close /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.cancelled || 0 }}</div>
              <div class="stat-label">已取消</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>预约统计说明</span>
          </template>
          <div class="stat-info-text">
            <ul>
              <li>• <strong>总预约数</strong>：系统中所有预约记录的总数，包括所有状态</li>
              <li>• <strong>已通过</strong>：审批状态为"已通过"的预约记录数量</li>
              <li>• <strong>待审批</strong>：审批状态为"待审批"的预约记录数量</li>
              <li>• <strong>已取消</strong>：用户主动取消或被管理员拒绝的预约记录数量</li>
            </ul>
            <div style="margin-top: 20px; padding: 15px; background: #fdf6ec; border-radius: 4px;">
              <p style="color: #e6a23c; margin: 0;">
                <el-icon style="margin-right: 5px;"><InfoFilled /></el-icon>
                提示：当前系统配置为自动审批模式，预约提交后自动审批通过。如需开启人工审批流程，请联系技术人员修改系统配置。
              </p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>最近预约记录</span>
              <el-button type="primary" link @click="goToReservations">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentReservations" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="meetingTopic" label="会议主题" min-width="150" />
            <el-table-column prop="roomName" label="会议室" width="120" />
            <el-table-column prop="userName" label="预约人" width="100" />
            <el-table-column label="预约时间" min-width="250">
              <template #default="{ row }">
                <div>{{ formatDateTime(row.startTime) }}</div>
                <div style="color: #909399;">至 {{ formatDateTime(row.endTime) }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="approvalStatus" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getApprovalStatusType(row.approvalStatus)">{{ getApprovalStatusText(row.approvalStatus) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { getStatistics, getReservations } from '@/api/reservation'

const router = useRouter()

const loading = ref(false)
const statistics = ref({})
const recentReservations = ref([])

function getApprovalStatusType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return map[status] || 'info'
}

function getApprovalStatusText(status) {
  const map = { 0: '待审批', 1: '已通过', 2: '已拒绝', 3: '已取消' }
  return map[status] || '未知'
}

function formatDateTime(date) {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

function goToReservations() {
  router.push('/reservations')
}

async function loadStatistics() {
  try {
    const res = await getStatistics()
    statistics.value = res.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

async function loadRecentReservations() {
  loading.value = true
  try {
    const params = {
      pageNum: 1,
      pageSize: 10
    }
    const res = await getReservations(params)
    recentReservations.value = res.data.records
  } catch (error) {
    console.error('加载最近预约失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStatistics()
  loadRecentReservations()
})
</script>

<style scoped>
.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  margin-left: 20px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.stat-info-text ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.stat-info-text li {
  padding: 8px 0;
  color: #606266;
  line-height: 1.6;
}
</style>
