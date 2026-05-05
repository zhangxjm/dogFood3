<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.student_count || 0 }}</div>
              <div class="stat-label">学员总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);">
              <el-icon :size="28"><UserFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.teacher_count || 0 }}</div>
              <div class="stat-label">教师总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon :size="28"><List /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.course_count || 0 }}</div>
              <div class="stat-label">课程总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon :size="28"><PictureFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dashboardData.artwork_count || 0 }}</div>
              <div class="stat-label">作品总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="hours-card">
          <template #header>
            <span class="card-title">课时统计</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="hour-item">
                <div class="hour-value" style="color: #667eea;">{{ dashboardData.total_hours?.total || 0 }}</div>
                <div class="hour-label">总课时</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="hour-item">
                <div class="hour-value" style="color: #11998e;">{{ dashboardData.total_hours?.used || 0 }}</div>
                <div class="hour-label">已使用</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="hour-item">
                <div class="hour-value" style="color: #f093fb;">{{ dashboardData.total_hours?.remaining || 0 }}</div>
                <div class="hour-label">剩余</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="today-card">
          <template #header>
            <span class="card-title">今日数据</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="today-item">
                <div class="today-icon" style="background: #e6f7ff;">
                  <el-icon :size="24" style="color: #1890ff;"><Calendar /></el-icon>
                </div>
                <div class="today-info">
                  <div class="today-value">{{ dashboardData.booking_today_count || 0 }}</div>
                  <div class="today-label">今日预约</div>
                </div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="today-item">
                <div class="today-icon" style="background: #f6ffed;">
                  <el-icon :size="24" style="color: #52c41a;"><Clock /></el-icon>
                </div>
                <div class="today-info">
                  <div class="today-value">{{ dashboardData.checkin_today_count || 0 }}</div>
                  <div class="today-label">今日打卡</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span class="card-title">最近预约</span>
            <el-button type="primary" link size="small" style="float: right;" @click="$router.push('/bookings')">查看全部</el-button>
          </template>
          <el-table :data="dashboardData.recent_bookings || []" style="width: 100%">
            <el-table-column prop="student_name" label="学员" />
            <el-table-column prop="course_name" label="课程" />
            <el-table-column prop="booking_date" label="日期" width="120" />
            <el-table-column prop="start_time" label="时间" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span class="card-title">最近作品</span>
            <el-button type="primary" link size="small" style="float: right;" @click="$router.push('/artworks')">查看全部</el-button>
          </template>
          <div class="artwork-list">
            <el-row :gutter="20">
              <el-col :span="8" v-for="item in dashboardData.recent_artworks || []" :key="item.id">
                <div class="artwork-item">
                  <div class="artwork-image">
                    <el-icon v-if="!item.image_url" :size="40"><Picture /></el-icon>
                    <img v-else :src="item.image_url" alt="" />
                  </div>
                  <div class="artwork-title">{{ item.title }}</div>
                  <div class="artwork-author">{{ item.student_name }}</div>
                </div>
              </el-col>
            </el-row>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { statsApi } from '@/api'

const dashboardData = ref({})

const getStatusType = (status) => {
  const types = {
    '待确认': 'warning',
    '已确认': 'primary',
    '已完成': 'success',
    '已取消': 'info'
  }
  return types[status] || 'info'
}

const fetchData = async () => {
  try {
    const res = await statsApi.getDashboard()
    dashboardData.value = res.data
  } catch (error) {
    console.error('获取仪表盘数据失败:', error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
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
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.card-title {
  font-weight: bold;
  font-size: 16px;
}

.hours-card, .today-card {
  height: 100%;
}

.hour-item {
  text-align: center;
  padding: 20px 0;
}

.hour-value {
  font-size: 36px;
  font-weight: bold;
}

.hour-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.today-item {
  display: flex;
  align-items: center;
  padding: 15px 0;
}

.today-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.today-info {
  margin-left: 15px;
}

.today-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.today-label {
  font-size: 14px;
  color: #909399;
}

.artwork-list {
  padding: 10px 0;
}

.artwork-item {
  text-align: center;
}

.artwork-image {
  width: 100%;
  height: 120px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.artwork-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.artwork-title {
  font-size: 14px;
  font-weight: bold;
  margin-top: 10px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.artwork-author {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>
