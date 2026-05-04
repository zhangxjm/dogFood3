<template>
  <div class="profile-page">
    <div class="profile-card">
      <div class="profile-header">
        <el-avatar :size="80" icon="UserFilled" class="profile-avatar" />
        <div class="profile-info">
          <h2>{{ userInfo?.username }}</h2>
          <p class="role-tag">
            <el-tag :type="userInfo?.is_admin ? 'danger' : 'primary'">
              {{ userInfo?.is_admin ? '管理员' : '普通用户' }}
            </el-tag>
          </p>
          <p class="register-time">
            注册于: {{ formatDate(userInfo?.created_at) }}
          </p>
        </div>
      </div>
      
      <el-divider />
      
      <div class="profile-stats">
        <div class="stat-item">
          <span class="stat-value">{{ stats.cardsCount }}</span>
          <span class="stat-label">我的贺卡</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.favoritesCount }}</span>
          <span class="stat-label">收藏模板</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.totalViews }}</span>
          <span class="stat-label">总浏览量</span>
        </div>
      </div>
      
      <el-divider />
      
      <div class="profile-actions">
        <el-button type="primary" @click="goToTemplates">
          <el-icon><Edit /></el-icon> 去制作贺卡
        </el-button>
        <el-button @click="goToMyCards">
          <el-icon><Document /></el-icon> 我的贺卡
        </el-button>
        <el-button @click="goToFavorites">
          <el-icon><Star /></el-icon> 我的收藏
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import api from '@/api'
import { Edit, Document, Star } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo)

const stats = ref({
  cardsCount: 0,
  favoritesCount: 0,
  totalViews: 0
})

const formatDate = (dateString) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

const fetchStats = async () => {
  try {
    const [cardsResponse, favoritesResponse] = await Promise.all([
      api.get('/cards', { params: { limit: 100 } }),
      api.get('/favorites', { params: { limit: 100 } })
    ])
    
    const cards = cardsResponse.data
    const totalViews = cards.reduce((sum, card) => sum + (card.view_count || 0), 0)
    
    stats.value = {
      cardsCount: cards.length,
      favoritesCount: favoritesResponse.data.length,
      totalViews: totalViews
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const goToTemplates = () => {
  router.push('/templates')
}

const goToMyCards = () => {
  router.push('/my-cards')
}

const goToFavorites = () => {
  router.push('/favorites')
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.profile-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.profile-card {
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.profile-header {
  display: flex;
  align-items: center;
  gap: 30px;
}

.profile-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.profile-info h2 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 12px;
}

.role-tag {
  margin-bottom: 8px;
}

.register-time {
  color: #909399;
  font-size: 14px;
}

.profile-stats {
  display: flex;
  justify-content: space-around;
  text-align: center;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #667eea;
}

.stat-label {
  color: #909399;
  font-size: 14px;
}

.profile-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}
</style>
