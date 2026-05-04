<template>
  <div class="templates-page">
    <div class="page-header">
      <h1>模板广场</h1>
      <p>选择心仪的贺卡模板开始创作</p>
    </div>

    <div class="filter-section">
      <div class="category-filter">
        <span class="filter-label">分类：</span>
        <el-radio-group v-model="selectedCategory" @change="handleCategoryChange">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button 
            v-for="category in categories" 
            :key="category.id" 
            :label="String(category.id)"
          >
            {{ category.name }}
          </el-radio-button>
        </el-radio-group>
      </div>
      
      <div class="search-box">
        <el-input 
          v-model="searchKeyword" 
          placeholder="搜索模板..." 
          style="width: 300px"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>

    <div class="templates-grid">
      <div 
        v-for="template in templates" 
        :key="template.id"
        class="template-card"
      >
        <div class="template-preview" :style="{ backgroundColor: template.background_color }">
          <el-image 
            v-if="template.thumbnail_url"
            :src="template.thumbnail_url" 
            fit="cover"
            :lazy="true"
            class="preview-image"
          />
          <div v-else class="placeholder-preview">
            <el-icon size="48"><Picture /></el-icon>
          </div>
          
          <div class="template-overlay">
            <div class="overlay-actions">
              <el-button type="primary" size="small" @click="goToEditor(template.id)">
                开始制作
              </el-button>
              <el-button 
                :type="isFavorited(template.id) ? 'danger' : 'default'" 
                size="small"
                @click.stop="toggleFavorite(template)"
              >
                <el-icon><StarFilled v-if="isFavorited(template.id)" /><Star v-else /></el-icon>
                收藏
              </el-button>
            </div>
          </div>
        </div>
        
        <div class="template-info">
          <h4>{{ template.name }}</h4>
          <p class="template-desc" v-if="template.description">{{ template.description }}</p>
          <div class="template-meta">
            <span class="category-tag">
              {{ getCategoryName(template.category_id) }}
            </span>
            <span class="template-stats">
              <el-icon><View /></el-icon> {{ template.view_count }}
            </span>
            <span class="template-stats">
              <el-icon><Plus /></el-icon> {{ template.use_count }}
            </span>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="templates.length === 0 && !loading">
      <el-icon size="64" color="#c0c4cc"><Search /></el-icon>
      <p>没有找到相关模板</p>
    </div>

    <el-pagination
      v-if="total > 0"
      class="pagination"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[12, 24, 36, 48]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Picture, Star, StarFilled, View, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import api from '@/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const templates = ref([])
const categories = ref([])
const favorites = ref([])
const selectedCategory = ref('')
const searchKeyword = ref('')
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const isLoggedIn = computed(() => userStore.isLoggedIn)

const isFavorited = (templateId) => {
  return favorites.value.some(f => f.template_id === templateId)
}

const getCategoryName = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category?.name || '未知分类'
}

const fetchCategories = async () => {
  try {
    const response = await api.get('/categories')
    categories.value = response.data
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchTemplates = async () => {
  loading.value = true
  try {
    const params = {
      limit: pageSize.value,
      offset: (currentPage.value - 1) * pageSize.value
    }
    
    if (selectedCategory.value) {
      params.category_id = parseInt(selectedCategory.value)
    }
    
    const response = await api.get('/templates', { params })
    templates.value = response.data
    total.value = response.data.length
    
    if (templates.value.length > 0) {
      templates.value.forEach(t => {
        api.post(`/templates/${t.id}/view`).catch(() => {})
      })
    }
  } catch (error) {
    console.error('获取模板失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchFavorites = async () => {
  if (!isLoggedIn.value) return
  try {
    const response = await api.get('/favorites')
    favorites.value = response.data
  } catch (error) {
    console.error('获取收藏失败:', error)
  }
}

const toggleFavorite = async (template) => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    if (isFavorited(template.id)) {
      await api.delete(`/favorites/${template.id}`)
      favorites.value = favorites.value.filter(f => f.template_id !== template.id)
      ElMessage.success('已取消收藏')
    } else {
      const response = await api.post('/favorites', { template_id: template.id })
      favorites.value.push(response.data)
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('操作收藏失败:', error)
  }
}

const goToEditor = (templateId) => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    return
  }
  router.push(`/editor/${templateId}`)
}

const handleCategoryChange = () => {
  currentPage.value = 1
  fetchTemplates()
}

const handleSearch = () => {
  currentPage.value = 1
  fetchTemplates()
}

const handleSizeChange = () => {
  currentPage.value = 1
  fetchTemplates()
}

const handleCurrentChange = () => {
  fetchTemplates()
}

watch(() => route.query.category, (newCategory) => {
  if (newCategory) {
    selectedCategory.value = String(newCategory)
  }
}, { immediate: true })

onMounted(() => {
  fetchCategories()
  fetchTemplates()
  fetchFavorites()
})
</script>

<style scoped>
.templates-page {
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-header h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
}

.page-header p {
  color: #909399;
  font-size: 16px;
}

.filter-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 20px;
}

.category-filter {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-label {
  font-weight: 500;
  color: #606266;
}

.templates-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 30px;
}

.template-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
}

.template-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.template-preview {
  position: relative;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  cursor: pointer;
}

.preview-image {
  width: 100%;
  height: 100%;
}

.placeholder-preview {
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.5);
}

.template-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.template-card:hover .template-overlay {
  opacity: 1;
}

.overlay-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.template-info {
  padding: 16px;
}

.template-info h4 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 8px;
  font-weight: 600;
}

.template-desc {
  color: #909399;
  font-size: 13px;
  margin-bottom: 12px;
  line-height: 1.4;
}

.template-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.category-tag {
  background: #ecf5ff;
  color: #409eff;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
}

.template-stats {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
  font-size: 13px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-state p {
  margin-top: 16px;
  color: #909399;
}

.pagination {
  display: flex;
  justify-content: center;
}
</style>
