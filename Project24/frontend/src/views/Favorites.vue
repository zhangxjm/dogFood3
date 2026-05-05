<template>
  <div class="favorites">
    <h1 class="page-title">我的收藏</h1>
    
    <div class="favorites-grid" v-loading="loading">
      <div
        v-for="favorite in favorites"
        :key="favorite.id"
        class="property-card"
      >
        <div class="property-image" @click="goToDetail(favorite.property_id)">
          <img
            :src="favorite.property?.main_image || 'https://picsum.photos/400/300'"
            :alt="favorite.property?.title"
          />
          <el-button
            type="danger"
            circle
            class="remove-btn"
            @click.stop="removeFavorite(favorite)"
          >
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
        <div class="property-info" @click="goToDetail(favorite.property_id)">
          <div class="property-location">
            <el-icon><Location /></el-icon>
            {{ favorite.property?.city }} · {{ favorite.property?.location }}
          </div>
          <h3 class="property-title">{{ favorite.property?.title }}</h3>
          <div class="property-meta">
            <span>{{ favorite.property?.rooms }}室 · {{ favorite.property?.bathrooms }}卫 · 可住{{ favorite.property?.max_guests }}人</span>
          </div>
          <div class="property-footer">
            <div class="property-rating" v-if="favorite.property?.avg_rating > 0">
              <el-icon><Star /></el-icon>
              {{ favorite.property?.avg_rating }} ({{ favorite.property?.review_count }}条)
            </div>
            <div class="property-price">
              <span class="price">¥{{ favorite.property?.price_per_night }}</span>
              <span class="unit">/晚</span>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && favorites.length === 0" description="暂无收藏房源" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Location, Star, Close } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import favoritesApi from '../api/favorites'

const router = useRouter()

const loading = ref(false)
const favorites = ref([])

const fetchFavorites = async () => {
  loading.value = true
  try {
    const response = await favoritesApi.getFavorites()
    favorites.value = response.data.favorites
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/properties/${id}`)
}

const removeFavorite = async (favorite) => {
  try {
    await ElMessageBox.confirm(
      '确定要取消收藏该房源吗？',
      '取消收藏',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await favoritesApi.toggleFavorite(favorite.property_id)
    ElMessage.success('已取消收藏')
    fetchFavorites()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消收藏失败:', error)
    }
  }
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.favorites {
  max-width: 1200px;
  margin: 0 auto;
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 24px;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.property-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.property-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.property-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.property-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: 12px;
  right: 12px;
  opacity: 0;
  transition: opacity 0.3s;
}

.property-card:hover .remove-btn {
  opacity: 1;
}

.property-info {
  padding: 16px;
}

.property-location {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.property-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.property-meta {
  font-size: 13px;
  color: #606266;
  margin-bottom: 12px;
}

.property-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.property-rating {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #e6a23c;
}

.property-price {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.property-price .price {
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
}

.property-price .unit {
  font-size: 13px;
  color: #909399;
}
</style>
