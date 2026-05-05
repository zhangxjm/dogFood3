<template>
  <div class="stats-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">课时统计</span>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-card class="stats-card">
            <template #header>
              <div class="stats-header">
                <span class="stats-title">课时概览</span>
              </div>
            </template>
            <el-row :gutter="20">
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-icon total">
                    <el-icon><DataAnalysis /></el-icon>
                  </div>
                  <div class="stat-content">
                    <div class="stat-value">{{ hourStats.total }}</div>
                    <div class="stat-label">总课时</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-icon used">
                    <el-icon><Clock /></el-icon>
                  </div>
                  <div class="stat-content">
                    <div class="stat-value">{{ hourStats.used }}</div>
                    <div class="stat-label">已使用</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-icon remaining">
                    <el-icon><Coin /></el-icon>
                  </div>
                  <div class="stat-content">
                    <div class="stat-value">{{ hourStats.remaining }}</div>
                    <div class="stat-label">剩余课时</div>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-item">
                  <div class="stat-icon rate">
                    <el-icon><TrendCharts /></el-icon>
                  </div>
                  <div class="stat-content">
                    <div class="stat-value">{{ hourStats.rate }}%</div>
                    <div class="stat-label">使用率</div>
                  </div>
                </div>
              </el-col>
            </el-row>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card class="stats-card">
            <template #header>
              <div class="stats-header">
                <span class="stats-title">热门课程排行</span>
              </div>
            </template>
            <el-table :data="popularCourses" stripe v-loading="loading">
              <el-table-column prop="index" label="排名" width="80">
                <template #default="scope">
                  <el-tag :type="scope.$index < 3 ? 'danger' : 'info'">{{ scope.$index + 1 }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="name" label="课程名称" />
              <el-table-column prop="price" label="价格" width="120">
                <template #default="scope">
                  <span>¥{{ scope.row.price }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="booking_count" label="预约次数" width="120">
                <template #default="scope">
                  <el-tag type="primary">{{ scope.row.booking_count }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="stats-card">
            <template #header>
              <div class="stats-header">
                <span class="stats-title">教师绩效统计</span>
              </div>
            </template>
            <el-table :data="teacherPerformance" stripe v-loading="loading">
              <el-table-column prop="name" label="教师姓名" width="120" />
              <el-table-column prop="specialty" label="专业特长" show-overflow-tooltip />
              <el-table-column prop="course_count" label="授课数" width="100">
                <template #default="scope">
                  <span>{{ scope.row.course_count || 0 }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="booking_count" label="预约数" width="100">
                <template #default="scope">
                  <span>{{ scope.row.booking_count || 0 }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="artwork_count" label="指导作品" width="100">
                <template #default="scope">
                  <span>{{ scope.row.artwork_count || 0 }}</span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <el-card class="stats-card">
            <template #header>
              <div class="stats-header">
                <span class="stats-title">学员课时详情</span>
                <el-select v-model="selectedYear" @change="handleYearChange" style="width: 120px;">
                  <el-option v-for="year in years" :key="year" :label="year + '年'" :value="year" />
                </el-select>
              </div>
            </template>
            <el-table :data="studentsList" stripe v-loading="loading">
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="name" label="学员姓名" width="120" />
              <el-table-column prop="phone" label="联系电话" width="150" />
              <el-table-column prop="age" label="年龄" width="80" />
              <el-table-column prop="total_hours" label="总课时" width="100">
                <template #default="scope">
                  <el-tag type="info">{{ scope.row.total_hours }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="used_hours" label="已使用" width="100">
                <template #default="scope">
                  <el-tag type="warning">{{ scope.row.used_hours }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="remaining_hours" label="剩余课时" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.remaining_hours < 5 ? 'danger' : 'success'">
                    {{ scope.row.remaining_hours }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="usage_rate" label="使用率" width="100">
                <template #default="scope">
                  <el-progress 
                    :percentage="calculateUsageRate(scope.row.used_hours, scope.row.total_hours)" 
                    :status="calculateStatus(scope.row.remaining_hours)"
                    :stroke-width="18"
                  />
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { statsApi, studentApi } from '@/api'

const loading = ref(false)
const selectedYear = ref(new Date().getFullYear())
const studentsList = ref([])
const popularCourses = ref([])
const teacherPerformance = ref([])

const years = computed(() => {
  const currentYear = new Date().getFullYear()
  return [currentYear, currentYear - 1, currentYear - 2, currentYear - 3, currentYear - 4]
})

const hourStats = reactive({
  total: 0,
  used: 0,
  remaining: 0,
  rate: 0
})

const fetchData = async () => {
  loading.value = true
  try {
    const [dashboardRes, studentsRes, coursesRes, teachersRes] = await Promise.all([
      statsApi.getDashboard(),
      studentApi.getList(),
      statsApi.getPopularCourses(),
      statsApi.getTeachersPerformance()
    ])

    const totalHours = dashboardRes.data.total_hours || { total: 0, used: 0, remaining: 0 }
    hourStats.total = totalHours.total
    hourStats.used = totalHours.used
    hourStats.remaining = totalHours.remaining
    hourStats.rate = totalHours.total > 0 ? Math.round((totalHours.used / totalHours.total) * 100) : 0

    studentsList.value = studentsRes.data || []
    popularCourses.value = coursesRes.data || []
    teacherPerformance.value = teachersRes.data || []
  } catch (error) {
    console.error('获取数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleYearChange = () => {
  console.log('年份变更:', selectedYear.value)
}

const calculateUsageRate = (used, total) => {
  if (!total) return 0
  return Math.round((used / total) * 100)
}

const calculateStatus = (remaining) => {
  if (remaining < 5) return 'exception'
  if (remaining < 10) return 'warning'
  return ''
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-weight: bold;
  font-size: 16px;
}

.stats-card {
  height: 100%;
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stats-title {
  font-weight: bold;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 15px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.used {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-icon.remaining {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.rate {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-content {
  margin-left: 15px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}
</style>
