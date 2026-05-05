<template>
  <div class="page-container">
    <h2 class="page-title">错题收藏</h2>
    
    <el-table :data="favorites" style="width: 100%" v-loading="loading" empty-text="暂无收藏的题目">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="question_text" label="题目内容" min-width="300" />
      <el-table-column prop="question_type" label="题型" width="100">
        <template #default="scope">
          <el-tag :type="getTagType(scope.row.question_type)">{{ getQuestionTypeLabel(scope.row.question_type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="category_name" label="分类" width="120" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button type="primary" link @click="viewQuestion(scope.row)">
            查看
          </el-button>
          <el-button type="danger" link @click="removeFavorite(scope.row)">
            移除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="dialogVisible" title="题目详情" width="600px">
      <div v-if="currentQuestion">
        <div style="margin-bottom: 16px;">
          <el-tag :type="getTagType(currentQuestion.question_type)">{{ getQuestionTypeLabel(currentQuestion.question_type) }}</el-tag>
          <el-tag v-if="currentQuestion.category_name" type="info" style="margin-left: 8px;">{{ currentQuestion.category_name }}</el-tag>
        </div>
        <div style="font-size: 16px; margin-bottom: 16px;">{{ currentQuestion.question_text }}</div>
        <div v-if="currentQuestion.options && currentQuestion.options.length > 0" style="margin-bottom: 16px;">
          <div v-for="(option, index) in currentQuestion.options" :key="index" style="margin: 8px 0; padding: 8px; background: #f5f7fa; border-radius: 4px;">
            {{ String.fromCharCode(65 + index) }}. {{ option }}
          </div>
        </div>
        <div style="margin-top: 16px; padding: 16px; background: #f0f9eb; border-radius: 4px;">
          <div style="font-weight: bold; margin-bottom: 8px;">正确答案：{{ currentQuestion.correct_answer }}</div>
          <div v-if="currentQuestion.explanation" style="color: #606266;">解析：{{ currentQuestion.explanation }}</div>
        </div>
      </div>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const favorites = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentQuestion = ref(null)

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

const loadFavorites = async () => {
  if (!userId.value) return
  loading.value = true
  try {
    const res = await axios.get('/api/favorites', { params: { user_id: userId.value } })
    favorites.value = res.data
  } catch (err) {
    console.error('加载收藏失败:', err)
  } finally {
    loading.value = false
  }
}

const viewQuestion = (row) => {
  currentQuestion.value = row
  dialogVisible.value = true
}

const removeFavorite = async (row) => {
  try {
    await ElMessageBox.confirm('确定要移除这个收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await axios.delete('/api/favorites', {
      data: {
        user_id: userId.value,
        question_id: row.id
      }
    })
    
    ElMessage.success('已移除收藏')
    loadFavorites()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('移除失败')
    }
  }
}

onMounted(() => {
  loadFavorites()
})
</script>
