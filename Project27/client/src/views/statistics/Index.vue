<template>
  <div class="statistics-page">
    <div class="page-header">
      <h2>营收统计</h2>
      <div class="date-selector">
        <el-radio-group v-model="dateType" @change="fetchData">
          <el-radio-button label="today">今日</el-radio-button>
          <el-radio-button label="week">本周</el-radio-button>
          <el-radio-button label="month">本月</el-radio-button>
          <el-radio-button label="custom">自定义</el-radio-button>
        </el-radio-group>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 280px; margin-left: 10px"
          v-if="dateType === 'custom'"
          @change="fetchData"
        />
      </div>
    </div>

    <div class="stats-cards">
      <el-card class="stats-card">
        <div class="card-content">
          <div class="icon-box" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
            <el-icon><Money /></el-icon>
          </div>
          <div class="info">
            <div class="value">¥{{ statistics.total_revenue?.toFixed(2) || '0.00' }}</div>
            <div class="label">总营收</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="icon-box" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
            <el-icon><Document /></el-icon>
          </div>
          <div class="info">
            <div class="value">{{ statistics.order_count || 0 }}</div>
            <div class="label">订单数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="icon-box" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
            <el-icon><User /></el-icon>
          </div>
          <div class="info">
            <div class="value">{{ statistics.member_count || 0 }}</div>
            <div class="label">会员数</div>
          </div>
        </div>
      </el-card>

      <el-card class="stats-card">
        <div class="card-content">
          <div class="icon-box" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="info">
            <div class="value">¥{{ statistics.avg_order_amount?.toFixed(2) || '0.00' }}</div>
            <div class="label">客单价</div>
          </div>
        </div>
      </el-card>
    </div>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="14">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>营收趋势</span>
            </div>
          </template>
          <div ref="revenueChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <el-col :span="10">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>支付方式分布</span>
            </div>
          </template>
          <div ref="paymentChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>服务项目销售排行</span>
            </div>
          </template>
          <div ref="serviceChartRef" class="chart-container"></div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>技师业绩排行</span>
            </div>
          </template>
          <div ref="technicianChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { statisticsApi } from '@/api'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const statistics = ref({})
const dateType = ref('today')
const dateRange = ref([])

const revenueChartRef = ref(null)
const paymentChartRef = ref(null)
const serviceChartRef = ref(null)
const technicianChartRef = ref(null)

let revenueChart = null
let paymentChart = null
let serviceChart = null
let technicianChart = null

const getDateParams = () => {
  const now = dayjs()
  let startDate, endDate
  
  switch (dateType.value) {
    case 'today':
      startDate = endDate = now.format('YYYY-MM-DD')
      break
    case 'week':
      startDate = now.startOf('week').format('YYYY-MM-DD')
      endDate = now.endOf('week').format('YYYY-MM-DD')
      break
    case 'month':
      startDate = now.startOf('month').format('YYYY-MM-DD')
      endDate = now.endOf('month').format('YYYY-MM-DD')
      break
    case 'custom':
      if (dateRange.value && dateRange.value.length === 2) {
        startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
        endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
      } else {
        startDate = endDate = now.format('YYYY-MM-DD')
      }
      break
    default:
      startDate = endDate = now.format('YYYY-MM-DD')
  }
  
  return { startDate, endDate }
}

const fetchData = async () => {
  const { startDate, endDate } = getDateParams()
  
  try {
    const params = { start_date: startDate, end_date: endDate }
    
    const [summaryRes, revenueRes, paymentRes, serviceRes, techRes] = await Promise.all([
      statisticsApi.getSummary(params),
      statisticsApi.getRevenueTrend(params),
      statisticsApi.getPaymentDistribution(params),
      statisticsApi.getServiceSales(params),
      statisticsApi.getTechnicianPerformance(params)
    ])
    
    statistics.value = summaryRes.data
    
    nextTick(() => {
      initRevenueChart(revenueRes.data)
      initPaymentChart(paymentRes.data)
      initServiceChart(serviceRes.data)
      initTechnicianChart(techRes.data)
    })
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const initRevenueChart = (data) => {
  if (!revenueChartRef.value) return
  
  if (!revenueChart) {
    revenueChart = echarts.init(revenueChartRef.value)
  }
  
  const dates = data?.map(item => item.date) || []
  const amounts = data?.map(item => item.total) || []
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>营收: ¥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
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
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ])
        },
        lineStyle: {
          color: '#667eea',
          width: 3
        },
        itemStyle: {
          color: '#667eea'
        },
        data: amounts
      }
    ]
  }
  
  revenueChart.setOption(option)
}

const initPaymentChart = (data) => {
  if (!paymentChartRef.value) return
  
  if (!paymentChart) {
    paymentChart = echarts.init(paymentChartRef.value)
  }
  
  const nameMap = {
    cash: '现金',
    wechat: '微信',
    alipay: '支付宝',
    member: '会员卡',
    other: '其他'
  }
  
  const chartData = data?.map(item => ({
    name: nameMap[item.payment_method] || item.payment_method,
    value: item.count
  })) || []
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center'
    },
    series: [
      {
        name: '支付方式',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: chartData
      }
    ]
  }
  
  paymentChart.setOption(option)
}

const initServiceChart = (data) => {
  if (!serviceChartRef.value) return
  
  if (!serviceChart) {
    serviceChart = echarts.init(serviceChartRef.value)
  }
  
  const chartData = data || []
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: '{b}<br/>销售额: ¥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    yAxis: {
      type: 'category',
      data: chartData.map(item => item.service_name).reverse()
    },
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: chartData.map(item => item.total).reverse(),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }
    ]
  }
  
  serviceChart.setOption(option)
}

const initTechnicianChart = (data) => {
  if (!technicianChartRef.value) return
  
  if (!technicianChart) {
    technicianChart = echarts.init(technicianChartRef.value)
  }
  
  const chartData = data || []
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: '{b}<br/>业绩: ¥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    yAxis: {
      type: 'category',
      data: chartData.map(item => item.technician_name).reverse()
    },
    series: [
      {
        name: '业绩',
        type: 'bar',
        data: chartData.map(item => item.total).reverse(),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#f093fb' },
            { offset: 1, color: '#f5576c' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }
    ]
  }
  
  technicianChart.setOption(option)
}

const handleResize = () => {
  revenueChart?.resize()
  paymentChart?.resize()
  serviceChart?.resize()
  technicianChart?.resize()
}

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  revenueChart?.dispose()
  paymentChart?.dispose()
  serviceChart?.dispose()
  technicianChart?.dispose()
})
</script>

<style scoped>
.statistics-page {
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.date-selector {
  display: flex;
  align-items: center;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stats-card {
  transition: all 0.3s;
}

.stats-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.card-content {
  display: flex;
  align-items: center;
}

.icon-box {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 28px;
}

.info {
  margin-left: 16px;
}

.value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.chart-card {
  height: 350px;
}

.chart-container {
  width: 100%;
  height: 280px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 500;
}
</style>
