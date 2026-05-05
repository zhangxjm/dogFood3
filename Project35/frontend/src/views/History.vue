<template>
  <div class="page-container">
    <h2 class="page-title">答题记录</h2>
    
    <el-table :data="history" style="width: 100%" v-loading="loading" empty-text="暂无答题记录">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="question_text" label="题目内容" min-width="300" />
      <el-table-column prop="question_type" label="题型" width="100">
        <template #default="scope">
          <el-tag :type="getTagType(scope.row.question_type)">{{ getQuestionTypeLabel(scope.row.question_type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="user_answer" label="你的答案" width="120">
        <template #default="scope">
          <span :style="{ color: scope.row.is_correct ? '#67c23a' : '#f56c6c' }">
            {{ scope.row.user_answer }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="correct_answer" label="正确答案" width="120">
        <template #default="scope">
          <span style="color: #67c23a;">{{ scope.row.correct_answer }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="is_correct" label="结果" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.is_correct ? 'success' : 'danger'">
            {{ scope.row.is_correct ? '正确' : '错误' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="created_at" label="答题时间" width="180" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const history = ref([])
const loading = ref(false)

const userId = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user).user_id : null
})

const getQuestionTypeLabel = (type) => {
  const labels = {
    choice: '单选题',
    multiple: '多选题',
    judge: '判断题',
    blank: '填空题'
  }
  return labels[type] || type
}

const getTagType = (type) => {
  const types = {
    choice: 'primary',
    multiple: 'warning',
    judge: 'success',
    blank: ''
  }
  return types[type] || ''
}

const loadHistory = async () => {
  if (!userId.value) return
  loading.value = true
  try {
    const res = await axios.get(`/api/quiz/history/${userId.value}`)
    history.value = res.data
  } catch (err) {
    console.error('加载答题记录失败:', err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadHistory()
})
</script>
