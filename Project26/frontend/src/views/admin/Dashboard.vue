<template>
  <div>
    <el-row :gutter="20" class="mb-20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-card-header">
            <span class="stat-card-title">总用户数</span>
            <el-icon :size="24" style="color: #409eff;"><User /></el-icon>
          </div>
          <div class="stat-card-value">{{ stats.total_users || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-card-header">
            <span class="stat-card-title">总订单数</span>
            <el-icon :size="24" style="color: #67c23a;"><Document /></el-icon>
          </div>
          <div class="stat-card-value">{{ stats.total_orders || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-card-header">
            <span class="stat-card-title">总收入</span>
            <el-icon :size="24" style="color: #e6a23c;"><Money /></el-icon>
          </div>
          <div class="stat-card-value">¥{{ stats.total_revenue || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-card-header">
            <span class="stat-card-title">今日订单</span>
            <el-icon :size="24" style="color: #f56c6c;"><ShoppingCart /></el-icon>
          </div>
          <div class="stat-card-value">{{ stats.today_orders || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <h3 style="margin: 0;">营收趋势 (近{{ days }}天)</h3>
          </template>
          <div ref="revenueChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <h3 style="margin: 0;">热门营地 TOP 10</h3>
          </template>
          <el-table :data="topCampsites" border v-if="topCampsites.length > 0">
            <el-table-column label="排名" width="60" align="center">
              <template #default="{ $index }">
                <el-tag v-if="$index < 3" :type="['danger', 'warning', 'success'][$index]">{{ $index + 1 }}</el-tag>
                <span v-else>{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column label="营地名称" prop="name" />
            <el-table-column label="订单数" prop="order_count" align="center" />
            <el-table-column label="评分" prop="rating" align="center" />
          </el-table>
          <el-empty v-else description="暂无数据" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="mt-20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <h3 style="margin: 0;">装备库存统计</h3>
          </template>
          <div ref="equipmentChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import api from '@/api'
import { User, Document, Money, ShoppingCart } from '@element-plus/icons-vue'

const revenueChartRef = ref(null)
const equipmentChartRef = ref(null)
const stats = ref({})
const topCampsites = ref([])
const equipmentStats = ref([])
const days = ref(7)

const fetchStats = async () => {
  try {
    const res = await api.stats.getOverview()
    if (res.success) {
      stats.value = res.data
    }
  } catch (e) {
    stats.value = {}
  }
}

const fetchRevenue = async () => {
  try {
    const res = await api.stats.getRevenue(days.value)
    if (res.success) {
      nextTick(() => {
        renderRevenueChart(res.data)
      })
    }
  } catch (e) {
    console.error('Failed to fetch revenue:', e)
  }
}

const fetchTopCampsites = async () => {
  try {
    const res = await api.stats.getTopCampsites(10)
    if (res.success) {
      topCampsites.value = res.data
    }
  } catch (e) {
    topCampsites.value = []
  }
}

const fetchEquipmentStats = async () => {
  try {
    const res = await api.stats.getEquipmentStats()
    if (res.success) {
      equipmentStats.value = res.data
      nextTick(() => {
        renderEquipmentChart(res.data)
      })
    }
  } catch (e) {
    equipmentStats.value = []
  }
}

const renderRevenueChart = (data) => {
  if (!revenueChartRef.value) return
  
  const chart = echarts.init(revenueChartRef.value)
  
  const dates = data.map(item => item.date)
  const revenues = data.map(item => item.revenue)
  const orders = data.map(item => item.order_count)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['营收', '订单数']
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
    yAxis: [
      {
        type: 'value',
        name: '营收 (元)',
        position: 'left'
      },
      {
        type: 'value',
        name: '订单数',
        position: 'right'
      }
    ],
    series: [
      {
        name: '营收',
        type: 'line',
        smooth: true,
        areaStyle: {
          opacity: 0.3
        },
        data: revenues,
        yAxisIndex: 0,
        itemStyle: {
          color: '#409eff'
        }
      },
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        data: orders,
        yAxisIndex: 1,
        itemStyle: {
          color: '#67c23a'
        }
      }
    ]
  }
  
  chart.setOption(option)
}

const renderEquipmentChart = (data) => {
  if (!equipmentChartRef.value) return
  
  const chart = echarts.init(equipmentChartRef.value)
  
  const categories = data.map(item => item.category)
  const totalStock = data.map(item => item.total_stock)
  const available = data.map(item => item.available)
  const rented = data.map(item => item.rented)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['总库存', '可用', '已租借']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: categories
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '总库存',
        type: 'bar',
        data: totalStock,
        itemStyle: {
          color: '#409eff'
        }
      },
      {
        name: '可用',
        type: 'bar',
        data: available,
        itemStyle: {
          color: '#67c23a'
        }
      },
      {
        name: '已租借',
        type: 'bar',
        data: rented,
        itemStyle: {
          color: '#e6a23c'
        }
      }
    ]
  }
  
  chart.setOption(option)
}

onMounted(() => {
  fetchStats()
  fetchRevenue()
  fetchTopCampsites()
  fetchEquipmentStats()
})
</script>

<style scoped>
.mb-20 {
  margin-bottom: 20px;
}
.mt-20 {
  margin-top: 20px;
}
</style>
