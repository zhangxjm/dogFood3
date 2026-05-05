<template>
  <div class="statistics-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>营业统计</span>
          <el-button type="primary" @click="fetchData">
            <el-icon><Refresh /></el-icon> 刷新
          </el-button>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-title">今日统计</div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="订单数">
                <span class="highlight">{{ statisticsData.today?.orderCount || 0 }}</span> 单
              </el-descriptions-item>
              <el-descriptions-item label="营收">
                <span class="highlight money">¥{{ statisticsData.today?.totalRevenue || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="进行中订单">
                <span class="highlight">{{ statisticsData.today?.activeOrderCount || 0 }}</span> 单
              </el-descriptions-item>
              <el-descriptions-item label="充值金额">
                <span class="highlight money">¥{{ statisticsData.today?.totalRecharge || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="新增会员">
                <span class="highlight">{{ statisticsData.today?.newMemberCount || 0 }}</span> 人
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-title">本周统计</div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="订单数">
                <span class="highlight">{{ statisticsData.thisWeek?.orderCount || 0 }}</span> 单
              </el-descriptions-item>
              <el-descriptions-item label="营收">
                <span class="highlight money">¥{{ statisticsData.thisWeek?.totalRevenue || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="充值金额">
                <span class="highlight money">¥{{ statisticsData.thisWeek?.totalRecharge || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="新增会员">
                <span class="highlight">{{ statisticsData.thisWeek?.newMemberCount || 0 }}</span> 人
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-title">本月统计</div>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="订单数">
                <span class="highlight">{{ statisticsData.thisMonth?.orderCount || 0 }}</span> 单
              </el-descriptions-item>
              <el-descriptions-item label="营收">
                <span class="highlight money">¥{{ statisticsData.thisMonth?.totalRevenue || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="充值金额">
                <span class="highlight money">¥{{ statisticsData.thisMonth?.totalRecharge || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="新增会员">
                <span class="highlight">{{ statisticsData.thisMonth?.newMemberCount || 0 }}</span> 人
              </el-descriptions-item>
            </el-descriptions>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="24">
          <el-card>
            <template #header>
              <span>最近订单</span>
            </template>
            <el-table :data="recentOrders" v-loading="loading" style="width: 100%">
              <el-table-column prop="orderNo" label="订单号" width="200" />
              <el-table-column prop="tableId" label="球桌ID" width="100" />
              <el-table-column prop="startTime" label="开台时间" width="180">
                <template #default="{ row }">
                  {{ formatTime(row.startTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="endTime" label="结束时间" width="180">
                <template #default="{ row }">
                  {{ formatTime(row.endTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="actualAmount" label="实际金额" width="150">
                <template #default="{ row }">
                  <span class="amount">¥{{ row.actualAmount || '-' }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'warning'">
                    {{ row.status === 1 ? '已结算' : '进行中' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="recentOrders.length === 0" description="暂无订单数据" />
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getDashboardStatistics } from '@/api/statistics'
import dayjs from 'dayjs'

const loading = ref(false)
const statisticsData = reactive({
  today: {},
  thisWeek: {},
  thisMonth: {}
})
const recentOrders = ref([])

const formatTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : ''
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDashboardStatistics()
    if (res.code === 200) {
      statisticsData.today = res.data.today || {}
      statisticsData.thisWeek = res.data.thisWeek || {}
      statisticsData.thisMonth = res.data.thisMonth || {}
      recentOrders.value = res.data.recentOrders || []
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.statistics-container {
  .stat-card {
    .stat-title {
      font-size: 16px;
      font-weight: bold;
      color: #303133;
      margin-bottom: 15px;
      padding-bottom: 10px;
      border-bottom: 1px solid #EBEEF5;
    }
    
    .highlight {
      font-size: 20px;
      font-weight: bold;
      color: #409EFF;
      
      &.money {
        color: #F56C6C;
      }
    }
  }
  
  .amount {
    color: #F56C6C;
    font-weight: bold;
  }
}
</style>
