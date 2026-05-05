<template>
  <div class="page-container">
    <h2 class="page-title">成绩统计</h2>
    
    <el-row :gutter="20" style="margin-bottom: 30px;">
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-number">{{ stats.total }}</div>
          <div class="stats-label">总答题数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-number" style="color: #67c23a;">{{ stats.correct }}</div>
          <div class="stats-label">正确数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-number" style="color: #f56c6c;">{{ stats.wrong }}</div>
          <div class="stats-label">错误数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-number" style="color: #e6a23c;">{{ stats.accuracy }}%</div>
          <div class="stats-label">正确率</div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card style="margin-top: 20px;">
      <template #header>
        <span style="font-size: 16px; font-weight: bold;">各分类答题情况</span>
      </template>
      <el-table :data="stats.category_stats" style="width: 100%" v-loading="loading" empty-text="暂无数据">
        <el-table-column prop="category_name" label="分类" width="150" />
        <el-table-column prop="total" label="答题数" width="100" />
        <el-table-column prop="correct" label="正确数" width="100" />
        <el-table-column label="正确率" width="200">
          <template #default="scope">
            <el-progress
              :percentage="scope.row.accuracy"
              :color="getProgressColor(scope.row.accuracy)"
              :stroke-width="20"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const stats = ref({
  total: 0,
  correct: 0,
  wrong: 0,
  accuracy: 0,
  category_stats: []
})
const loading = ref(false)

const userId = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user).user_id : null
})

const getProgressColor = (percentage) => {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
}

const loadStats = async () => {
  if (!userId.value) return
  loading.value = true
  try {
    const res = await axios.get(`/api/stats/${userId.value}`)
    stats.value = res.data
  } catch (err) {
    console.error('加载统计数据失败:', err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStats()
})
</script>
