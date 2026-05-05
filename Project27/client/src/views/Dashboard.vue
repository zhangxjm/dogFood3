<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="(item, index) in statsCards" :key="index">
        <el-card class="stats-card" :body-style="{ padding: '20px' }">
          <div class="stats-header">
            <div class="stats-icon" :style="{ background: item.bgColor }">
              <el-icon :size="28" :color="item.iconColor">
                <component :is="item.icon" />
              </el-icon>
            </div>
            <div class="stats-info">
              <p class="stats-title">{{ item.title }}</p>
              <p class="stats-value" :style="{ color: item.valueColor }">
                <template v-if="item.isCurrency">¥</template>
                {{ item.value }}
              </p>
            </div>
          </div>
          <div class="stats-footer">
            <span :class="item.trend >= 0 ? 'trend-up' : 'trend-down'">
              <el-icon v-if="item.trend >= 0"><ArrowUp /></el-icon>
              <el-icon v-else><ArrowDown /></el-icon>
              {{ Math.abs(item.trend) }}%
            </span>
            <span class="trend-text">较昨日</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
            <span>营收趋势</span>
            <el-radio-group v-model="revenuePeriod" size="small" @change="fetchRevenueStats">
              <el-radio-button label="day">近7天</el-radio-button>
              <el-radio-button label="month">近12月</el-radio-button>
            </el-radio-group>
          </div>
          </template>
          <div ref="revenueChart" style="height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>服务分类占比</span>
          </template>
          <div ref="serviceChart" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
            <span>今日待处理预约</span>
            <el-button type="primary" link @click="$router.push('/appointments')">查看全部</el-button>
          </div>
          </template>
          <el-table :data="pendingAppointments" style="width: 100%">
            <el-table-column prop="customer_name" label="客户" width="100" />
            <el-table-column prop="service_name" label="服务项目" />
            <el-table-column prop="appointment_date" label="日期" width="100" />
            <el-table-column prop="appointment_time" label="时间" width="80" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
            <span>技师业绩</span>
            <el-button type="primary" link @click="$router.push('/statistics')">查看详情</el-button>
          </div>
          </template>
          <el-table :data="technicianStats" style="width: 100%">
            <el-table-column prop="name" label="技师" width="100" />
            <el-table-column prop="total_count" label="服务次数" width="100" />
            <el-table-column prop="total_revenue" label="业绩金额">
              <template #default="{ row }">
                ¥{{ row.total_revenue }}
              </template>
            </el-table-column>
            <el-table-column prop="avg_amount" label="平均客单价">
              <template #default="{ row }">
                ¥{{ row.avg_amount.toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { statisticsApi, appointmentApi } from '@/api'
import dayjs from 'dayjs'

const revenueChart = ref(null)
const serviceChart = ref(null)
const revenuePeriod = ref('month')

const dashboardData = reactive({
  today_revenue: 0,
  today_appointments: 0,
  month_revenue: 0,
  month_appointments: 0,
  total_members: 0,
  pending_appointments: 0
})

const statsCards = computed(() => [
  {
    title: '今日营收',
    value: dashboardData.today_revenue,
    icon: 'Money',
    bgColor: 'rgba(64, 158, 255, 0.1)',
    iconColor: '#409EFF',
    valueColor: '#409EFF',
    trend: 12.5,
    isCurrency: true
  },
  {
    title: '今日服务',
    value: dashboardData.today_appointments,
    icon: 'Document',
    bgColor: 'rgba(103, 194, 58, 0.1)',
    iconColor: '#67C23A',
    valueColor: '#67C23A',
    trend: 8.2,
    isCurrency: false
  },
  {
    title: '本月营收',
    value: dashboardData.month_revenue,
    icon: 'DataLine',
    bgColor: 'rgba(245, 108, 108, 0.1)',
    iconColor: '#F56C6C',
    valueColor: '#F56C6C',
    trend: 15.3,
    isCurrency: true
  },
  {
    title: '会员总数',
    value: dashboardData.total_members,
    icon: 'UserFilled',
    bgColor: 'rgba(230, 162, 60, 0.1)',
    iconColor: '#E6A23C',
    valueColor: '#E6A23C',
    trend: 5.8,
    isCurrency: false
  }
])

const pendingAppointments = ref([])
const technicianStats = ref([])
const revenueData = ref([])
const serviceStats = ref([])

const fetchDashboardStats = async () => {
  try {
    const res = await statisticsApi.getDashboard()
    Object.assign(dashboardData, res.data)
  } catch (error) {
    console.error('获取仪表板数据失败:', error)
  }
}

const fetchRevenueStats = async () => {
  try {
    const res = await statisticsApi.getRevenue({ period: revenuePeriod.value })
    revenueData.value = res.data.revenue_data
    await nextTick()
    renderRevenueChart()
  } catch (error) {
    console.error('获取营收统计失败:', error)
  }
}

const fetchServiceStats = async () => {
  try {
    const res = await statisticsApi.getServices()
    serviceStats.value = res.data.category_stats
    await nextTick()
    renderServiceChart()
  } catch (error) {
    console.error('获取服务统计失败:', error)
  }
}

const fetchPendingAppointments = async () => {
  try {
    const res = await appointmentApi.getAll({ status: 'pending' })
    pendingAppointments.value = res.data.slice(0, 5)
  } catch (error) {
    console.error('获取待处理预约失败:', error)
  }
}

const fetchTechnicianStats = async () => {
  try {
    const res = await statisticsApi.getTechnicians()
    technicianStats.value = res.data.technician_stats.slice(0, 5)
  } catch (error) {
    console.error('获取技师统计失败:', error)
  }
}

const getStatusText = (status) => {
  const map = {
    pending: '待确认',
    confirmed: '已确认',
    completed: '已完成',
    cancelled: '已取消',
    no_show: '未到店'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    pending: 'warning',
    confirmed: 'primary',
    completed: 'success',
    cancelled: 'info',
    no_show: 'danger'
  }
  return map[status] || 'info'
}

const renderRevenueChart = () => {
  if (!revenueChart.value) return
  
  const chart = echarts.init(revenueChart.value)
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        return `${params[0].axisValue}<br/>营收: ¥${params[0].value}`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: revenueData.value.map(item => item.period),
      axisTick: {
        alignWithLabel: true
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [
      {
        name: '营收',
        type: 'line',
        smooth: true,
        data: revenueData.value.map(item => item.total_revenue),
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ])
        },
        lineStyle: {
          color: '#409EFF',
          width: 2
        },
        itemStyle: {
          color: '#409EFF'
        }
      }
    ]
  }
  chart.setOption(option)
}

const renderServiceChart = () => {
  if (!serviceChart.value) return
  
  const chart = echarts.init(serviceChart.value)
  const categoryNames = {
    nail: '美甲',
    eyelash: '美睫',
    both: '综合'
  }
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}元 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}\n{d}%'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: serviceStats.value.map(item => ({
          name: categoryNames[item.category] || item.category,
          value: item.total_revenue,
          itemStyle: {
            color: item.category === 'nail' ? '#409EFF' : item.category === 'eyelash' ? '#E6A23C' : '#67C23A'
          }
        }))
      }
    ]
  }
  chart.setOption(option)
}

onMounted(() => {
  fetchDashboardStats()
  fetchRevenueStats()
  fetchServiceStats()
  fetchPendingAppointments()
  fetchTechnicianStats()
})
</script>

<style scoped>
.dashboard {
  width: 100%;
}

.stats-card {
  transition: transform 0.3s, box-shadow 0.3s;
}

.stats-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.stats-header {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stats-info {
  flex: 1;
}

.stats-title {
  color: #909399;
  font-size: 14px;
  margin-bottom: 5px;
}

.stats-value {
  font-size: 28px;
  font-weight: bold;
}

.stats-footer {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.trend-up {
  color: #67C23A;
  display: flex;
  align-items: center;
  gap: 5px;
}

.trend-down {
  color: #F56C6C;
  display: flex;
  align-items: center;
  gap: 5px;
}

.trend-text {
  color: #909399;
  font-size: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
