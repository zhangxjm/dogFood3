<template>
  <div class="news-detail">
    <el-card shadow="hover">
      <template #header>
        <div>
          <h2 style="margin: 0 0 15px 0; font-size: 24px;">{{ news.title }}</h2>
          <div style="display: flex; gap: 20px; font-size: 14px; color: #909399;">
            <span><el-icon><View /></el-icon> {{ news.views }} 阅读</span>
            <span><el-icon><Timer /></el-icon> {{ formatDate(news.created_at) }}</span>
          </div>
        </div>
      </template>
      
      <div v-if="news.cover" style="text-align: center; margin-bottom: 20px;">
        <div style="width: 100%; max-height: 400px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 8px;"></div>
      </div>
      
      <div class="content" style="font-size: 16px; line-height: 1.8; color: #303133;">
        {{ news.content }}
      </div>
    </el-card>
    
    <div style="margin-top: 20px;">
      <el-button @click="$router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回列表
      </el-button>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

export default {
  name: 'NewsDetail',
  setup() {
    const route = useRoute()
    const news = ref({})
    
    const formatDate = (date) => {
      return new Date(date).toLocaleString()
    }
    
    onMounted(async () => {
      try {
        const res = await axios.get(`/api/news/${route.params.id}`)
        news.value = res.data
      } catch (err) {
        console.error('加载资讯失败:', err)
      }
    })
    
    return {
      news,
      formatDate
    }
  }
}
</script>

<style scoped>
.content {
  white-space: pre-wrap;
}
</style>
