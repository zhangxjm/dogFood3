<template>
  <div class="statistics-container">
    <el-card v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>{{ surveyInfo?.title || '问卷统计' }}</span>
        </div>
      </template>

      <el-row :gutter="20" v-if="surveyInfo">
        <el-col :span="6">
          <el-statistic title="总访问量" :value="surveyInfo.visitCount" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="总回答数" :value="surveyInfo.answerCount" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="创建者" :value="surveyInfo.creatorName" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="状态">
            <template #default>
              <el-tag :type="getStatusType(surveyInfo.status)" size="large">
                {{ getStatusText(surveyInfo.status) }}
              </el-tag>
            </template>
          </el-statistic>
        </el-col>
      </el-row>
    </el-card>

    <div v-if="statistics && statistics.questionStats" class="question-stats">
      <div
        v-for="(stat, index) in statistics.questionStats"
        :key="index"
        class="stat-item"
      >
        <el-card>
          <template #header>
            <div class="question-header">
              <span class="question-title">
                第{{ stat.order }}题：{{ stat.title }}
              </span>
              <el-tag :type="getQuestionType(stat.type).type" size="small">
                {{ getQuestionType(stat.type).label }}
              </el-tag>
            </div>
          </template>

          <div v-if="stat.type === 'fill'" class="fill-answers">
            <div v-if="stat.answers && stat.answers.length > 0" class="answer-list">
              <div
                v-for="(answer, i) in stat.answers"
                :key="i"
                class="answer-item"
              >
                <span class="answer-index">{{ i + 1 }}.</span>
                <span class="answer-content">{{ answer }}</span>
              </div>
            </div>
            <el-empty v-else description="暂无回答" :image-size="80" />
          </div>

          <div v-else class="chart-section">
            <el-row :gutter="20">
              <el-col :span="12">
                <div :ref="el => setChartRef(el, index, 'pie')" class="chart" />
              </el-col>
              <el-col :span="12">
                <div :ref="el => setChartRef(el, index, 'bar')" class="chart" />
              </el-col>
            </el-row>
            
            <div class="stats-table">
              <el-table :data="getOptionStats(stat)" border size="small">
                <el-table-column prop="label" label="选项" width="100" />
                <el-table-column prop="content" label="选项内容" min-width="150" />
                <el-table-column prop="count" label="选择次数" width="100" />
                <el-table-column prop="percent" label="占比">
                  <template #default="{ row }">
                    <el-progress
                      :percentage="row.percent"
                      :stroke-width="16"
                      :text-inside="true"
                    />
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <el-empty v-if="!loading && (!statistics || !statistics.questionStats || statistics.questionStats.length === 0)" 
      description="暂无统计数据" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import * as echarts from 'echarts'
import { getSurveyDetail, getStatistics } from '@/api/survey'

const route = useRoute()

const loading = ref(false)
const surveyInfo = ref(null)
const statistics = ref(null)
const chartInstances = ref(new Map())

const getStatusType = (status) => {
  switch (status) {
    case 'draft': return 'info'
    case 'published': return 'success'
    case 'closed': return 'warning'
    default: return 'info'
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'draft': return '草稿'
    case 'published': return '已发布'
    case 'closed': return '已关闭'
    default: return '未知'
  }
}

const getQuestionType = (type) => {
  const types = {
    single: { label: '单选题', type: 'primary' },
    multiple: { label: '多选题', type: 'success' },
    fill: { label: '填空题', type: 'warning' }
  }
  return types[type] || { label: '未知', type: 'info' }
}

const getOptionStats = (stat) => {
  if (!stat.optionCount || !stat.optionPercent) return []
  const questions = JSON.parse(surveyInfo.value.questions || '[]')
  const question = questions.find(q => q.order === stat.order)
  
  return Object.entries(stat.optionCount).map(([label, count]) => {
    const option = question?.options?.find(o => o.label === label)
    return {
      label,
      content: option?.content || label,
      count,
      percent: stat.optionPercent[label] || 0
    }
  })
}

const setChartRef = (el, index, type) => {
  if (!el) return
  
  const key = `${index}-${type}`
  let chart = chartInstances.value.get(key)
  
  if (chart) {
    chart.dispose()
  }
  
  chart = echarts.init(el)
  chartInstances.value.set(key, chart)
  
  const stat = statistics.value.questionStats[index]
  renderChart(chart, stat, type)
}

const renderChart = (chart, stat, type) => {
  if (!stat.optionCount || !stat.optionPercent) return
  
  const questions = JSON.parse(surveyInfo.value.questions || '[]')
  const question = questions.find(q => q.order === stat.order)
  
  const labels = Object.keys(stat.optionCount)
  const values = Object.values(stat.optionCount)
  const percents = Object.values(stat.optionPercent)
  
  const optionContents = labels.map(label => {
    const option = question?.options?.find(o => o.label === label)
    return `${label}. ${option?.content || label}`
  })
  
  if (type === 'pie') {
    const pieData = labels.map((label, i) => ({
      name: optionContents[i],
      value: values[i]
    }))
    
    chart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [{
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
        data: pieData
      }]
    })
  } else if (type === 'bar') {
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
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
        data: optionContents,
        axisLabel: {
          rotate: 30
        }
      },
      yAxis: {
        type: 'value',
        name: '选择次数'
      },
      series: [{
        type: 'bar',
        data: values,
        itemStyle: {
          color: function(params) {
            const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc']
            return colors[params.dataIndex % colors.length]
          }
        },
        label: {
          show: true,
          position: 'top',
          formatter: function(params) {
            return `${percents[params.dataIndex]}%`
          }
        }
      }]
    })
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const surveyId = route.params.id
    const [surveyRes, statsRes] = await Promise.all([
      getSurveyDetail(surveyId),
      getStatistics(surveyId)
    ])
    surveyInfo.value = surveyRes.data
    statistics.value = statsRes.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleResize = () => {
  chartInstances.value.forEach(chart => {
    chart.resize()
  })
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.value.forEach(chart => {
    chart.dispose()
  })
})
</script>

<style scoped>
.statistics-container {
  max-width: 1200px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.question-stats {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.question-title {
  font-weight: 500;
  color: #303133;
}

.chart-section {
  margin-top: 10px;
}

.chart {
  height: 300px;
}

.stats-table {
  margin-top: 20px;
}

.fill-answers {
  margin-top: 10px;
}

.answer-list {
  max-height: 300px;
  overflow-y: auto;
}

.answer-item {
  display: flex;
  padding: 10px;
  border-bottom: 1px solid #ebeef5;
  gap: 10px;
}

.answer-index {
  color: #909399;
  font-weight: bold;
  min-width: 30px;
}

.answer-content {
  flex: 1;
  color: #303133;
  word-break: break-all;
}
</style>
