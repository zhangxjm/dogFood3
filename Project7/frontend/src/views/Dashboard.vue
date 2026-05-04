<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon student">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.students }}</div>
            <div class="stat-label">学员总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon teacher">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.teachers }}</div>
            <div class="stat-label">教师总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon course">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.courses }}</div>
            <div class="stat-label">课程总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon class">
            <el-icon><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.classes }}</div>
            <div class="stat-label">班级总数</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近课时记录</span>
          </template>
          <el-table :data="recentLessons" style="width: 100%">
            <el-table-column prop="lessonDate" label="日期" width="120" />
            <el-table-column prop="content" label="内容" />
            <el-table-column prop="progress" label="进度" width="150" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="scope">
                <el-tag type="success">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近缴费记录</span>
          </template>
          <el-table :data="recentPayments" style="width: 100%">
            <el-table-column prop="paymentDate" label="日期" width="120" />
            <el-table-column prop="paidAmount" label="金额" width="100">
              <template #default="scope">
                ¥{{ scope.row.paidAmount }}
              </template>
            </el-table-column>
            <el-table-column prop="paymentMethod" label="支付方式" width="100" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="scope">
                <el-tag :type="scope.row.status === '已支付' ? 'success' : 'warning'">
                  {{ scope.row.status }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>本周课表</span>
          </template>
          <el-table :data="scheduleList" style="width: 100%">
            <el-table-column prop="dayOfWeek" label="星期" width="100" />
            <el-table-column prop="startTime" label="开始时间" width="100" />
            <el-table-column prop="endTime" label="结束时间" width="100" />
            <el-table-column prop="classroom" label="教室" width="100" />
            <el-table-column prop="status" label="状态" width="80">
              <template #default="scope">
                <el-tag type="primary">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { studentApi, teacherApi, courseApi, classApi, lessonApi, paymentApi, scheduleApi } from '@/api'

const stats = ref({
  students: 0,
  teachers: 0,
  courses: 0,
  classes: 0
})

const recentLessons = ref([])
const recentPayments = ref([])
const scheduleList = ref([])

const loadStats = async () => {
  try {
    const [studentsRes, teachersRes, coursesRes, classesRes] = await Promise.all([
      studentApi.list(),
      teacherApi.list(),
      courseApi.list(),
      classApi.list()
    ])
    stats.value.students = studentsRes.data?.length || 0
    stats.value.teachers = teachersRes.data?.length || 0
    stats.value.courses = coursesRes.data?.length || 0
    stats.value.classes = classesRes.data?.length || 0
  } catch (e) {
    console.error(e)
  }
}

const loadRecentLessons = async () => {
  try {
    const res = await lessonApi.page({ current: 1, size: 5 })
    recentLessons.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const loadRecentPayments = async () => {
  try {
    const res = await paymentApi.page({ current: 1, size: 5 })
    recentPayments.value = res.data?.records || []
  } catch (e) {
    console.error(e)
  }
}

const loadSchedule = async () => {
  try {
    const res = await scheduleApi.list()
    scheduleList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadStats()
  loadRecentLessons()
  loadRecentPayments()
  loadSchedule()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .stat-card {
    display: flex;
    align-items: center;
    padding: 10px;
    
    .stat-icon {
      width: 60px;
      height: 60px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      color: #fff;
      
      &.student {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      &.teacher {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      &.course {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
      &.class {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
    }
    
    .stat-info {
      margin-left: 15px;
      
      .stat-value {
        font-size: 28px;
        font-weight: bold;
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
</style>
