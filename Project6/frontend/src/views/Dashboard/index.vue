<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stats-row mb-20">
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.total_errors || 0 }}</div>
              <div class="stat-label">总错题数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon :size="28"><Plus /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.today_errors || 0 }}</div>
              <div class="stat-label">今日新增</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon :size="28"><AlarmClock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.need_review || 0 }}</div>
              <div class="stat-label">待复习</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon :size="28"><Star /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.favorite_count || 0 }}</div>
              <div class="stat-label">收藏数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>学习趋势（近7天）</span>
            </div>
          </template>
          <div class="chart-container" ref="trendChartRef">
            <Bar v-if="trendChartData" :data="trendChartData" :options="trendChartOptions" />
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>学科分布</span>
              <el-button type="primary" link @click="goToErrorBooks">
                查看全部 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div class="subject-list">
            <div v-if="subjectStats.length === 0" class="empty-tip">
              暂无数据
            </div>
            <div v-for="item in subjectStats" :key="item.subject__id" class="subject-item" @click="goToSubject(item.subject__id)">
              <div class="subject-color" :style="{ background: item.subject__color || '#409eff' }"></div>
              <div class="subject-info">
                <div class="subject-name">{{ item.subject__name || '未分类' }}</div>
                <div class="subject-progress">
                  <el-progress :percentage="Math.min((item.count / stats.total_errors) * 100, 100)" :show-text="false" :stroke-width="8" />
                </div>
              </div>
              <div class="subject-count">{{ item.count }}题</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>薄弱知识点 TOP 10</span>
              <el-button type="primary" link @click="goToStatistics">
                查看分析 <el-icon><ArrowRight /></el-icon>
              </el-button>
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
                  <span>{{ item.subject_name }}</span>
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
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>快速操作</span>
            </div>
          </template>
          <el-row :gutter="15">
            <el-col :span="8">
              <div class="quick-action" @click="goToAddError">
                <el-icon :size="32" class="action-icon" style="color: #409eff;"><Plus /></el-icon>
                <div class="action-text">添加错题</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="quick-action" @click="goToPractice">
                <el-icon :size="32" class="action-icon" style="color: #67c23a;"><Edit /></el-icon>
                <div class="action-text">错题重做</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="quick-action" @click="goToFavorites">
                <el-icon :size="32" class="action-icon" style="color: #e6a23c;"><Star /></el-icon>
                <div class="action-text">收藏夹</div>
              </div>
            </el-col>
            <el-col :span="8" class="mt-15">
              <div class="quick-action" @click="goToErrorBooks">
                <el-icon :size="32" class="action-icon" style="color: #f56c6c;"><Document /></el-icon>
                <div class="action-text">错题列表</div>
              </div>
            </el-col>
            <el-col :span="8" class="mt-15">
              <div class="quick-action" @click="goToStatistics">
                <el-icon :size="32" class="action-icon" style="color: #909399;"><DataAnalysis /></el-icon>
                <div class="action-text">学习统计</div>
              </div>
            </el-col>
            <el-col :span="8" class="mt-15">
              <div class="quick-action" @click="goToTags">
                <el-icon :size="32" class="action-icon" style="color: #409eff;"><PriceTag /></el-icon>
                <div class="action-text">标签管理</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend
} from 'chart.js'
import { Bar } from 'vue-chartjs'
import { getDashboardStats, getStudyTrend, getWeakKnowledgePoints } from '@/api/statistics'

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend
)

const router = useRouter()

const stats = reactive({
  total_errors: 0,
  today_errors: 0,
  need_review: 0,
  favorite_count: 0
})

const subjectStats = ref([])
const weakPoints = ref([])
const trendChartRef = ref(null)
const trendChartData = ref(null)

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

const fetchData = async () => {
  try {
    const [dashboardRes, trendRes, weakRes] = await Promise.all([
      getDashboardStats(),
      getStudyTrend(7),
      getWeakKnowledgePoints(10)
    ])

    if (dashboardRes.code === 200) {
      Object.assign(stats, dashboardRes.data)
      subjectStats.value = dashboardRes.data.subject_stats || []
    }

    if (trendRes.code === 200 && trendRes.data.trend) {
      const trend = trendRes.data.trend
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

    if (weakRes.code === 200) {
      weakPoints.value = weakRes.data || []
    }
  } catch (error) {
    console.error('获取数据失败:', error)
  }
}

const goToAddError = () => router.push('/error-books/add')
const goToPractice = () => router.push('/practice')
const goToFavorites = () => router.push('/favorites')
const goToErrorBooks = () => router.push('/error-books')
const goToStatistics = () => router.push('/statistics')
const goToTags = () => router.push('/tags')
const goToSubject = (subjectId) => {
  if (subjectId) {
    router.push(`/error-books?subject_id=${subjectId}`)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stats-row {
    .stat-card {
      height: 100px;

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

      .stat-info {
        margin-left: 15px;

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
      }
    }
  }

  .chart-card {
    height: 100%;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: 600;
    }

    .chart-container {
      height: 300px;
    }

    .subject-list {
      max-height: 300px;
      overflow-y: auto;

      .empty-tip {
        text-align: center;
        padding: 40px 0;
        color: #909399;
      }

      .subject-item {
        display: flex;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #f0f0f0;
        cursor: pointer;

        &:last-child {
          border-bottom: none;
        }

        &:hover {
          background-color: #f5f7fa;
          margin: 0 -10px;
          padding-left: 10px;
          padding-right: 10px;
        }

        .subject-color {
          width: 12px;
          height: 12px;
          border-radius: 50%;
        }

        .subject-info {
          flex: 1;
          margin: 0 15px;

          .subject-name {
            font-size: 14px;
            color: #303133;
            margin-bottom: 5px;
          }

          .subject-progress {
            width: 100%;
          }
        }

        .subject-count {
          font-size: 14px;
          color: #409eff;
          font-weight: 600;
        }
      }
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
        padding: 10px 0;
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

    .quick-action {
      text-align: center;
      padding: 20px 0;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        background-color: #f5f7fa;
      }

      .action-icon {
        margin-bottom: 8px;
      }

      .action-text {
        font-size: 14px;
        color: #606266;
      }
    }
  }

  .mt-15 {
    margin-top: 15px;
  }
}
</style>
