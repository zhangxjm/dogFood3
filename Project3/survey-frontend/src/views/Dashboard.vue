<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ mySurveyCount }}</div>
              <div class="stat-label">我的问卷</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon size="32"><Checked /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ answeredCount }}</div>
              <div class="stat-label">已填问卷</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon size="32"><View /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ totalVisits }}</div>
              <div class="stat-label">总访问量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon size="32"><ChatDotRound /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ totalAnswers }}</div>
              <div class="stat-label">总回答数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <router-link to="/create">
              <el-button type="primary" size="large" :icon="Edit">创建问卷</el-button>
            </router-link>
            <router-link to="/my">
              <el-button type="success" size="large" :icon="Document">我的问卷</el-button>
            </router-link>
            <router-link to="/answered">
              <el-button type="warning" size="large" :icon="Checked">已填问卷</el-button>
            </router-link>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近创建的问卷</span>
          </template>
          <div v-if="recentSurveys.length === 0" class="empty-tip">
            暂无问卷，快去创建一个吧！
          </div>
          <div v-else class="survey-list">
            <div v-for="survey in recentSurveys" :key="survey.id" class="survey-item">
              <div class="survey-title">{{ survey.title }}</div>
              <div class="survey-meta">
                <span>状态: 
                  <el-tag :type="getStatusType(survey.status)" size="small">
                    {{ getStatusText(survey.status) }}
                  </el-tag>
                </span>
                <span>访问: {{ survey.visitCount }}</span>
                <span>回答: {{ survey.answerCount }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Document, Checked, View, ChatDotRound, Edit } from '@element-plus/icons-vue'
import { getMySurveys, getAnsweredSurveys } from '@/api/survey'

const mySurveyCount = ref(0)
const answeredCount = ref(0)
const totalVisits = ref(0)
const totalAnswers = ref(0)
const recentSurveys = ref([])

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

const loadData = async () => {
  try {
    // 加载我的问卷
    const myRes = await getMySurveys({ pageNum: 1, pageSize: 100 })
    mySurveyCount.value = myRes.data.total
    recentSurveys.value = myRes.data.records.slice(0, 3)
    
    // 统计总访问量和总回答数
    totalVisits.value = myRes.data.records.reduce((sum, s) => sum + (s.visitCount || 0), 0)
    totalAnswers.value = myRes.data.records.reduce((sum, s) => sum + (s.answerCount || 0), 0)
    
    // 加载已填问卷
    const answeredRes = await getAnsweredSurveys({ pageNum: 1, pageSize: 1 })
    answeredCount.value = answeredRes.data.total
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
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
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.quick-actions {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.empty-tip {
  text-align: center;
  color: #909399;
  padding: 20px 0;
}

.survey-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.survey-item {
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.survey-title {
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}

.survey-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #909399;
}
</style>
