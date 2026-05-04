<template>
  <div class="statistics-page">
    <el-card class="mb-20">
      <template #header>
        <div class="card-header">
          <span>学习统计概览</span>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :xs="12" :sm="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon :size="24"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardStats.total_errors || 0 }}</div>
              <div class="stat-label">总错题数</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon :size="24"><Edit /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ reviewPerformance.total_reviews || 0 }}</div>
              <div class="stat-label">总复习次数</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon :size="24"><Check /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ reviewPerformance.accuracy || 0 }}%</div>
              <div class="stat-label">正确率</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="stat-card">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon :size="24"><Star /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardStats.favorite_count || 0 }}</div>
              <div class="stat-label">收藏数</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-row :gutter="20" class="mb-20">
      <el-col :xs="24" :lg="16">
        <el-card>
          <template #header>
            <div class="card-header flex-between">
              <span>学习趋势</span>
              <el-select v-model="trendDays" @change="fetchStudyTrend" style="width: 120px;">
                <el-option :value="7" label="近7天" />
                <el-option :value="14" label="近14天" />
                <el-option :value="30" label="近30天" />
              </el-select>
            </div>
          </template>
          <div class="chart-container" ref="trendChartRef">
            <Bar v-if="trendChartData" :data="trendChartData" :options="trendChartOptions" />
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>学科分布</span>
            </div>
          </template>
          <div class="chart-container">
            <Doughnut v-if="subjectChartData" :data="subjectChartData" :options="chartOptions" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>
            <div class="card-header flex-between">
              <span>薄弱知识点 TOP 10</span>
            </div>
          </template>
          <div class="weak-points-list">
            <div v-if="weakPoints.length === 0" class="empty-tip">
              暂无数据
            </div>
            <div v-for="(item, index) in weakPoints" :key="item.id" class="weak-point-item">
              <div class="rank" :class="`rank-${index + 1}`">{{ index + 1 }}</div>
              <div class="point-info">
                <div class="point-name">{{ item.name }}</div>
                <div class="point-meta">
                  <span>{{ item.subject_name || '未分类' }}</span>
                  <span class="text-danger">错题 {{ item.error_count }} 道</span>
                </div>
              </div>
              <div class="mastery-level">
                <el-progress type="dashboard" :percentage="item.avg_mastery * 10" :width="60">
                  <template #default="{ percentage }">
                    <span class="percentage-value">{{ Math.round(percentage / 10) }}</span>
                    <span class="percentage-label">掌握度</span>
                  </template>
                </el-progress>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>
            <div class="card-header flex-between">
              <span>掌握程度分布</span>
            </div>
          </template>
          <div class="chart-container">
            <Bar v-if="masteryChartData" :data="masteryChartData" :options="barChartOptions" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  ArcElement,
  Title,
  Tooltip,
  Legend
} from 'chart.js'
import { Bar, Doughnut } from 'vue-chartjs'
import { getDashboardStats, getStudyTrend, getWeakKnowledgePoints, getReviewPerformance } from '@/api/statistics'

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  ArcElement,
  Title,
  Tooltip,
  Legend
)

const loading = ref(false)
const trendDays = ref(7)
const dashboardStats = ref({})
const reviewPerformance = ref({})
const weakPoints = ref([])
const trendChartRef = ref(null)
const trendChartData = ref(null)
const subjectChartData = ref(null)
const masteryChartData = ref(null)

const colors = [
  '#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399',
  '#00d4ff', '#00ff9d', '#ffcc00', '#ff6b6b', '#c56cf0'
]

const trendChartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      position: 'top'
    }
  },
  scales: {
    y: {
      beginAtZero: true
    }
  }
}

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      position: 'bottom'
    }
  }
}

const barChartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      display: false
    }
  },
  scales: {
    y: {
      beginAtZero: true
    }
  }
}

const fetchDashboardStats = async () => {
  try {
    const res = await getDashboardStats()
    if (res.code === 200) {
      dashboardStats.value = res.data
      
      if (res.data.subject_stats && res.data.subject_stats.length > 0) {
        subjectChartData.value = {
          labels: res.data.subject_stats.map(s => s.subject__name || '未分类'),
          datasets: [{
            data: res.data.subject_stats.map(s => s.count),
            backgroundColor: colors.slice(0, res.data.subject_stats.length),
            borderWidth: 0
          }]
        }
      }
      
      if (res.data.mastery_distribution) {
        const masteryData = res.data.mastery_distribution
        const labels = []
        const data = []
        
        for (let i = 0; i <= 10; i++) {
          labels.push(`掌握度 ${i}`)
          const item = masteryData.find(m => m.master_level === i)
          data.push(item ? item.count : 0)
        }
        
        masteryChartData.value = {
          labels,
          datasets: [{
            data,
            backgroundColor: labels.map((_, i) => {
              if (i <= 3) return '#f56c6c'
              if (i <= 6) return '#e6a23c'
              return '#67c23a'
            })
          }]
        }
      }
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const fetchStudyTrend = async () => {
  try {
    const res = await getStudyTrend(trendDays.value)
    if (res.code === 200 && res.data.trend) {
      const trend = res.data.trend
      trendChartData.value = {
        labels: trend.map(t => t.date.slice(5)),
        datasets: [
          {
            label: '新增错题',
            data: trend.map(t => t.error_count),
            backgroundColor: '#409eff'
          },
          {
            label: '做对',
            data: trend.map(t => t.review_correct),
            backgroundColor: '#67c23a'
          },
          {
            label: '做错',
            data: trend.map(t => t.review_wrong),
            backgroundColor: '#f56c6c'
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取学习趋势失败:', error)
  }
}

const fetchWeakPoints = async () => {
  try {
    const res = await getWeakKnowledgePoints(10)
    if (res.code === 200) {
      weakPoints.value = res.data || []
    }
  } catch (error) {
    console.error('获取薄弱知识点失败:', error)
  }
}

const fetchReviewPerformance = async () => {
  try {
    const res = await getReviewPerformance(30)
    if (res.code === 200) {
      reviewPerformance.value = res.data
    }
  } catch (error) {
    console.error('获取复习表现失败:', error)
  }
}

onMounted(() => {
  fetchDashboardStats()
  fetchStudyTrend()
  fetchWeakPoints()
  fetchReviewPerformance()
})
</script>

<style lang="scss" scoped>
.statistics-page {
  .card-header {
    font-weight: 600;
    font-size: 16px;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .stat-card {
    display: flex;
    align-items: center;
    padding: 15px;

    .stat-icon {
      width: 50px;
      height: 50px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
    }

    .stat-info {
      margin-left: 15px;

      .stat-value {
        font-size: 24px;
        font-weight: 600;
        color: #303133;
      }

      .stat-label {
        font-size: 13px;
        color: #909399;
        margin-top: 3px;
      }
    }
  }

  .chart-container {
    height: 300px;
  }

  .weak-points-list {
    max-height: 300px;
    overflow-y: auto;

    .empty-tip {
      text-align: center;
      padding: 40px 0;
      color: #909399;
    }

    .weak-point-item {
      display: flex;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;

      &:last-child {
        border-bottom: none;
      }

      .rank {
        width: 24px;
        height: 24px;
        border-radius: 50%;
        background: #f0f0f0;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        color: #909399;
        margin-right: 12px;

        &.rank-1 {
          background: #ffd700;
          color: #fff;
        }

        &.rank-2 {
          background: #c0c0c0;
          color: #fff;
        }

        &.rank-3 {
          background: #cd7f32;
          color: #fff;
        }
      }

      .point-info {
        flex: 1;

        .point-name {
          font-size: 14px;
          color: #303133;
          margin-bottom: 3px;
        }

        .point-meta {
          font-size: 12px;
          color: #909399;

          span {
            margin-right: 10px;
          }
        }
      }

      .mastery-level {
        .percentage-value {
          font-size: 16px;
          font-weight: 600;
        }

        .percentage-label {
          font-size: 10px;
          color: #909399;
        }
      }
    }
  }

  .mb-20 {
    margin-bottom: 20px;
  }
}
</style>
