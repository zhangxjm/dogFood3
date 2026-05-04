<template>
  <div class="favorites-page">
    <div class="page-header">
      <h1>我的收藏</h1>
      <p>您收藏的贺卡模板</p>
    </div>

    <div class="templates-grid">
      <div 
        v-for="favorite in favorites" 
        :key="favorite.id"
        class="template-card"
      >
        <div 
          class="template-preview" 
          :style="{ backgroundColor: favorite.template?.background_color || '#ffffff' }"
          @click="goToEditor(favorite.template_id)"
        >
          <el-image 
            v-if="favorite.template?.thumbnail_url"
            :src="favorite.template.thumbnail_url" 
            fit="cover"
            :lazy="true"
            class="preview-image"
          />
          <div v-else class="placeholder-preview">
            <el-icon size="48"><Picture /></el-icon>
          </div>
          
          <div class="template-overlay">
            <div class="overlay-actions">
              <el-button type="primary" size="small">开始制作</el-button>
            </div>
          </div>
        </div>
        
        <div class="template-info">
          <div class="info-header">
            <h4>{{ favorite.template?.name || '模板已删除' }}</h4>
            <el-button 
              type="danger" 
              size="small" 
              text
              @click="removeFavorite(favorite)"
            >
              <el-icon><Delete /></el-icon> 取消收藏
            </el-button>
          </div>
          <p class="template-desc" v-if="favorite.template?.description">
            {{ favorite.template.description }}
          </p>
          <div class="template-stats" v-if="favorite.template">
            <span><el-icon><View /></el-icon> {{ favorite.template.view_count }}</span>
            <span><el-icon><Plus /></el-icon> {{ favorite.template.use_count }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="favorites.length === 0 && !loading">
      <el-icon size="64" color="#c0c4cc"><Star /></el-icon>
      <p>您还没有收藏任何模板</p>
      <el-button type="primary" @click="goToTemplates">
        去浏览模板
      </el-button>
    </div>

    <el-pagination
      v-if="total > 0"
      class="pagination"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[12, 24, 36]"
      :total="total"
      layout="total, sizes, prev, pager, next"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, Picture, View, Plus, Delete } from '@element-plus/icons-vue'
import api from '@/api'

const router = useRouter()

const favorites = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const fetchFavorites = async () => {
  loading.value = true
  try {
    const response = await api.get('/favorites', {
      params: {
        limit: pageSize.value,
        offset: (currentPage.value - 1) * pageSize.value
      }
    })
    favorites.value = response.data
    total.value = response.data.length
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  } finally {
    loading.value = false
  }
}

const removeFavorite = async (favorite) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏这个模板吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await api.delete(`/favorites/${favorite.template_id}`)
    favorites.value = favorites.value.filter(f => f.id !== favorite.id)
    ElMessage.success('已取消收藏')
  } catch {
    // 用户取消
  }
}

const goToEditor = (templateId) => {
  router.push(`/editor/${templateId}`)
}

const goToTemplates = () => {
  router.push('/templates')
}

const handleSizeChange = () => {
  currentPage.value = 1
  fetchFavorites()
}

const handleCurrentChange = () => {
  fetchFavorites()
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.favorites-page {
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

.templates-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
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

.info-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.info-header h4 {
  font-size: 16px;
  color: #303133;
  font-weight: 600;
  margin: 0;
}

.template-desc {
  color: #909399;
  font-size: 13px;
  margin-bottom: 12px;
  line-height: 1.4;
}

.template-stats {
  display: flex;
  gap: 16px;
  color: #909399;
  font-size: 13px;
}

.template-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-state p {
  margin-top: 16px;
  margin-bottom: 20px;
  color: #909399;
}

.pagination {
  display: flex;
  justify-content: center;
}
</style>
