<template>
  <div class="my-cards-page">
    <div class="page-header">
      <h1>我的贺卡</h1>
      <p>查看和管理您创建的所有贺卡</p>
    </div>

    <div class="cards-grid">
      <div 
        v-for="card in cards" 
        :key="card.id"
        class="card-item"
      >
        <div class="card-preview" :style="{ backgroundColor: card.background_color || '#ffffff' }">
          <el-image 
            v-if="card.background_image"
            :src="card.background_image" 
            fit="cover"
            class="preview-image"
          />
          <div class="preview-text">
            <h4>{{ card.title }}</h4>
            <p>{{ card.custom_text?.substring(0, 50) }}{{ card.custom_text?.length > 50 ? '...' : '' }}</p>
          </div>
        </div>
        
        <div class="card-actions">
          <div class="action-left">
            <el-tag :type="card.is_public ? 'success' : 'info'">
              {{ card.is_public ? '已公开' : '私密' }}
            </el-tag>
            <span class="view-count">
              <el-icon><View /></el-icon> {{ card.view_count }}
            </span>
          </div>
          
          <el-dropdown @command="handleCommand(card, $event)">
            <el-button type="primary" size="small">
              操作 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="view">
                  <el-icon><View /></el-icon> 预览
                </el-dropdown-item>
                <el-dropdown-item command="edit">
                  <el-icon><Edit /></el-icon> 编辑
                </el-dropdown-item>
                <el-dropdown-item command="share" v-if="card.is_public">
                  <el-icon><Share /></el-icon> 复制链接
                </el-dropdown-item>
                <el-dropdown-item command="share" v-else>
                  <el-icon><Share /></el-icon> 分享贺卡
                </el-dropdown-item>
                <el-dropdown-item command="unshare" v-if="card.is_public">
                  <el-icon><Hide /></el-icon> 取消公开
                </el-dropdown-item>
                <el-dropdown-item divided command="delete" class="danger-item">
                  <el-icon><Delete /></el-icon> 删除
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        
        <div class="card-meta">
          <span>创建于: {{ formatDate(card.created_at) }}</span>
        </div>
      </div>
    </div>

    <div class="empty-state" v-if="cards.length === 0 && !loading">
      <el-icon size="64" color="#c0c4cc"><Document /></el-icon>
      <p>您还没有创建任何贺卡</p>
      <el-button type="primary" @click="goToTemplates">
        去制作贺卡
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

    <el-dialog v-model="showPreview" title="贺卡预览" width="500px">
      <div v-if="previewCard" class="preview-dialog-content">
        <div 
          class="preview-card"
          :style="{ backgroundColor: previewCard.background_color || '#ffffff' }"
        >
          <el-image 
            v-if="previewCard.background_image"
            :src="previewCard.background_image" 
            fit="cover"
            class="preview-image"
          />
          <div 
            class="preview-content"
            :style="{
              fontFamily: previewCard.font || 'Arial',
              fontSize: `${previewCard.font_size || 24}px`,
              color: previewCard.font_color || '#000000',
              textAlign: previewCard.text_align || 'center'
            }"
          >
            <h2 class="preview-title">{{ previewCard.title }}</h2>
            <p class="preview-text">{{ previewCard.custom_text }}</p>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  View, Edit, Share, Hide, Delete, ArrowDown, Document
} from '@element-plus/icons-vue'
import api from '@/api'

const router = useRouter()

const cards = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const showPreview = ref(false)
const previewCard = ref(null)

const fetchCards = async () => {
  loading.value = true
  try {
    const response = await api.get('/cards', {
      params: {
        limit: pageSize.value,
        offset: (currentPage.value - 1) * pageSize.value
      }
    })
    cards.value = response.data
    total.value = response.data.length
  } catch (error) {
    console.error('获取贺卡列表失败:', error)
  } finally {
    loading.value = false
  }
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const handleCommand = async (card, command) => {
  switch (command) {
    case 'view':
      previewCard.value = card
      showPreview.value = true
      break
    
    case 'edit':
      ElMessage.warning('编辑功能开发中')
      break
    
    case 'share':
      if (card.is_public && card.share_token) {
        const shareLink = `${window.location.origin}/shared/${card.share_token}`
        try {
          await navigator.clipboard.writeText(shareLink)
          ElMessage.success('分享链接已复制到剪贴板')
        } catch {
          ElMessage.warning('复制失败，请手动复制')
        }
      } else {
        try {
          const response = await api.post(`/cards/${card.id}/share`)
          card.is_public = true
          card.share_token = response.data.share_token
          ElMessage.success('贺卡已公开')
        } catch (error) {
          console.error('分享贺卡失败:', error)
        }
      }
      break
    
    case 'unshare':
      try {
        await api.post(`/cards/${card.id}/unshare`)
        card.is_public = false
        ElMessage.success('已取消公开')
      } catch (error) {
        console.error('取消公开失败:', error)
      }
      break
    
    case 'delete':
      try {
        await ElMessageBox.confirm('确定要删除这张贺卡吗？此操作不可恢复。', '提示', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await api.delete(`/cards/${card.id}`)
        cards.value = cards.value.filter(c => c.id !== card.id)
        ElMessage.success('删除成功')
      } catch {
        // 用户取消
      }
      break
  }
}

const goToTemplates = () => {
  router.push('/templates')
}

const handleSizeChange = () => {
  currentPage.value = 1
  fetchCards()
}

const handleCurrentChange = () => {
  fetchCards()
}

onMounted(() => {
  fetchCards()
})
</script>

<style scoped>
.my-cards-page {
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

.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 24px;
  margin-bottom: 30px;
}

.card-item {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
}

.card-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.card-preview {
  aspect-ratio: 3/4;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 20px;
}

.preview-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.preview-text {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #303133;
}

.preview-text h4 {
  font-size: 16px;
  margin-bottom: 10px;
}

.preview-text p {
  font-size: 12px;
  line-height: 1.5;
  opacity: 0.8;
}

.card-actions {
  padding: 12px 16px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.action-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #909399;
  font-size: 13px;
}

.card-meta {
  padding: 8px 16px 16px;
  color: #c0c4cc;
  font-size: 12px;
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

.preview-dialog-content {
  display: flex;
  justify-content: center;
}

.preview-card {
  aspect-ratio: 3/4;
  width: 100%;
  max-width: 300px;
  border-radius: 12px;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30px;
}

.preview-content {
  position: relative;
  z-index: 1;
  width: 100%;
}

.preview-title {
  margin-bottom: 20px;
  font-weight: 600;
}

.preview-text {
  line-height: 1.8;
  white-space: pre-wrap;
}

.danger-item {
  color: #f56c6c;
}
</style>
