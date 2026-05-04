<template>
  <div class="home-page">
    <div class="hero-section">
      <div class="hero-content">
        <h1>制作精美贺卡，传递真挚祝福</h1>
        <p>选择心仪模板，在线编辑文字，一键分享给亲朋好友</p>
        <el-button type="primary" size="large" @click="goToTemplates">
          开始制作贺卡
          <el-icon class="ml-2"><ArrowRight /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="featured-section">
      <div class="section-header">
        <h2>精选模板</h2>
        <p>为您推荐最受欢迎的贺卡模板</p>
      </div>
      
      <el-carousel :interval="4000" height="300px" class="template-carousel">
        <el-carousel-item v-for="group in groupedTemplates" :key="group.id">
          <div class="carousel-row">
            <div 
              v-for="template in group.templates" 
              :key="template.id"
              class="template-card"
              @click="goToEditor(template.id)"
            >
              <div class="template-preview" :style="{ backgroundColor: template.background_color }">
                <el-image 
                  v-if="template.thumbnail_url"
                  :src="template.thumbnail_url" 
                  fit="cover"
                  :lazy="true"
                />
                <div v-else class="placeholder-preview">
                  <el-icon size="48"><Picture /></el-icon>
                </div>
              </div>
              <div class="template-info">
                <h4>{{ template.name }}</h4>
                <div class="template-stats">
                  <span><el-icon><View /></el-icon> {{ template.view_count }}</span>
                  <span><el-icon><Plus /></el-icon> {{ template.use_count }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
      
      <div class="view-more">
        <el-button type="primary" @click="goToTemplates">查看更多模板</el-button>
      </div>
    </div>

    <div class="categories-section">
      <div class="section-header">
        <h2>节日分类</h2>
        <p>按节日选择适合的贺卡模板</p>
      </div>
      
      <div class="categories-grid">
        <div 
          v-for="category in categories" 
          :key="category.id"
          class="category-card"
          @click="filterByCategory(category.id)"
        >
          <div class="category-icon">{{ category.icon }}</div>
          <h3>{{ category.name }}</h3>
          <p>{{ category.description }}</p>
        </div>
      </div>
    </div>

    <div class="features-section">
      <div class="section-header">
        <h2>为什么选择我们</h2>
        <p>简单易用，功能强大</p>
      </div>
      
      <div class="features-grid">
        <div class="feature-item">
          <el-icon size="48" color="#667eea"><Edit /></el-icon>
          <h3>在线编辑</h3>
          <p>无需安装任何软件，直接在浏览器中编辑贺卡内容</p>
        </div>
        <div class="feature-item">
          <el-icon size="48" color="#764ba2"><Share /></el-icon>
          <h3>一键分享</h3>
          <p>生成专属分享链接，一键发送给亲朋好友</p>
        </div>
        <div class="feature-item">
          <el-icon size="48" color="#f093fb"><Collection /></el-icon>
          <h3>丰富模板</h3>
          <p>海量精美模板，覆盖各类节日和场合</p>
        </div>
        <div class="feature-item">
          <el-icon size="48" color="#f5576c"><Star /></el-icon>
          <h3>收藏管理</h3>
          <p>收藏喜欢的模板，随时取用</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { 
  ArrowRight, Picture, View, Plus, 
  Edit, Share, Collection, Star 
} from '@element-plus/icons-vue'
import api from '@/api'

const router = useRouter()

const featuredTemplates = ref([])
const categories = ref([])
const loading = ref(false)

const groupedTemplates = computed(() => {
  const groups = []
  const chunkSize = 3
  for (let i = 0; i < featuredTemplates.value.length; i += chunkSize) {
    groups.push({
      id: i,
      templates: featuredTemplates.value.slice(i, i + chunkSize)
    })
  }
  return groups
})

const fetchFeaturedTemplates = async () => {
  try {
    const response = await api.get('/templates', {
      params: { is_featured: true, limit: 12 }
    })
    featuredTemplates.value = response.data
  } catch (error) {
    console.error('获取精选模板失败:', error)
  }
}

const fetchCategories = async () => {
  try {
    const response = await api.get('/categories', {
      params: { is_featured: true }
    })
    categories.value = response.data
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const goToTemplates = () => {
  router.push('/templates')
}

const goToEditor = (templateId) => {
  router.push(`/editor/${templateId}`)
}

const filterByCategory = (categoryId) => {
  router.push({ path: '/templates', query: { category: categoryId } })
}

onMounted(() => {
  fetchFeaturedTemplates()
  fetchCategories()
})
</script>

<style scoped>
.home-page {
  max-width: 1400px;
  margin: 0 auto;
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 60px 40px;
  margin-bottom: 40px;
  color: #fff;
  text-align: center;
}

.hero-content h1 {
  font-size: 42px;
  margin-bottom: 20px;
  font-weight: 700;
}

.hero-content p {
  font-size: 18px;
  margin-bottom: 30px;
  opacity: 0.9;
}

.section-header {
  text-align: center;
  margin-bottom: 40px;
}

.section-header h2 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
}

.section-header p {
  color: #909399;
  font-size: 16px;
}

.featured-section,
.categories-section,
.features-section {
  margin-bottom: 60px;
}

.template-carousel {
  border-radius: 12px;
  overflow: hidden;
}

.carousel-row {
  display: flex;
  justify-content: center;
  gap: 30px;
  padding: 20px;
  height: 100%;
}

.template-card {
  width: 280px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.template-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
}

.template-preview {
  height: 180px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.template-preview .el-image {
  width: 100%;
  height: 100%;
}

.placeholder-preview {
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.5);
}

.template-info {
  padding: 16px;
}

.template-info h4 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 8px;
}

.template-stats {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 14px;
}

.template-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.view-more {
  text-align: center;
  margin-top: 30px;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.category-card {
  background: #fff;
  padding: 30px 20px;
  border-radius: 12px;
  text-align: center;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.category-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.category-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.category-card h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 8px;
}

.category-card p {
  color: #909399;
  font-size: 14px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 30px;
}

.feature-item {
  text-align: center;
  padding: 30px;
}

.feature-item h3 {
  font-size: 20px;
  color: #303133;
  margin: 20px 0 10px;
}

.feature-item p {
  color: #909399;
  font-size: 14px;
  line-height: 1.6;
}

.ml-2 {
  margin-left: 8px;
}
</style>
