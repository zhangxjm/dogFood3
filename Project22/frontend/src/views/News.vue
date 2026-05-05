<template>
  <div class="news">
    <el-card shadow="hover" style="margin-bottom: 20px;">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <h3 style="margin: 0;">动漫资讯</h3>
          <el-radio-group v-model="selectedCategory" @change="filterNews">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button v-for="cat in infoCategories" :key="cat.id" :value="String(cat.id)">{{ cat.name }}</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="12" v-for="news in filteredNews" :key="news.id" @click="$router.push(`/news/${news.id}`)" style="cursor: pointer; margin-bottom: 20px;">
          <el-card shadow="hover" style="height: 100%;">
            <div style="display: flex;">
              <div style="width: 200px; height: 150px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 8px; flex-shrink: 0;"></div>
              <div style="margin-left: 15px; flex: 1;">
                <h4 style="margin: 0 0 10px 0; font-size: 18px; line-height: 1.4;">{{ news.title }}</h4>
                <p style="margin: 0 0 15px 0; font-size: 14px; color: #606266; display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;">{{ news.content }}</p>
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: #909399;">
                  <span>{{ new Date(news.created_at).toLocaleString() }}</span>
                  <span><el-icon><View /></el-icon> {{ news.views }} 阅读</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-empty v-if="filteredNews.length === 0" description="暂无资讯数据" />
    </el-card>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

export default {
  name: 'News',
  setup() {
    const selectedCategory = ref('all')
    const newsList = ref([])
    const infoCategories = ref([])
    
    const filteredNews = computed(() => {
      if (selectedCategory.value === 'all') {
        return newsList.value
      }
      return newsList.value.filter(n => n.category_id === parseInt(selectedCategory.value))
    })
    
    const filterNews = () => {
      // 触发 computed 更新
    }
    
    onMounted(async () => {
      try {
        const [newsRes, catRes] = await Promise.all([
          axios.get('/api/news'),
          axios.get('/api/categories?type=info')
        ])
        newsList.value = newsRes.data
        infoCategories.value = catRes.data
      } catch (err) {
        console.error('加载数据失败:', err)
      }
    })
    
    return {
      selectedCategory,
      newsList,
      infoCategories,
      filteredNews,
      filterNews
    }
  }
}
</script>

<style scoped>
.news :deep(.el-card__body) {
  padding: 20px;
}
</style>
