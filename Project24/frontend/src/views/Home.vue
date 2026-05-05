<template>
  <div class="home">
    <div class="hero-section">
      <div class="hero-content">
        <h1>发现独特的住宿体验</h1>
        <p>在全球各地找到像家一样的民宿，让旅行更加难忘</p>
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索城市、地区或房源名称"
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>
    
    <div class="section">
      <h2 class="section-title">热门推荐</h2>
      <div class="properties-grid">
        <div
          v-for="property in featuredProperties"
          :key="property.id"
          class="property-card"
          @click="goToDetail(property.id)"
        >
          <div class="property-image">
            <img
              :src="property.main_image || 'https://picsum.photos/400/300'"
              :alt="property.title"
            />
            <div class="property-tag" v-if="property.is_featured">
              热门
            </div>
          </div>
          <div class="property-info">
            <div class="property-location">
              <el-icon><Location /></el-icon>
              {{ property.city }} · {{ property.location }}
            </div>
            <h3 class="property-title">{{ property.title }}</h3>
            <div class="property-meta">
              <span>{{ property.rooms }}室 · {{ property.bathrooms }}卫 · 可住{{ property.max_guests }}人</span>
            </div>
            <div class="property-footer">
              <div class="property-rating" v-if="property.avg_rating > 0">
                <el-icon><Star /></el-icon>
                {{ property.avg_rating }} ({{ property.review_count }}条评价)
              </div>
              <div class="property-price">
                <span class="price">¥{{ property.price_per_night }}</span>
                <span class="unit">/晚</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="more-link" @click="goToProperties">
        查看全部房源 <el-icon><ArrowRight /></el-icon>
      </div>
    </div>
    
    <div class="section section-cities">
      <h2 class="section-title">热门城市</h2>
      <div class="cities-grid">
        <div
          v-for="city in popularCities"
          :key="city.name"
          class="city-card"
          @click="searchByCity(city.name)"
        >
          <img :src="city.image" :alt="city.name" class="city-image" />
          <div class="city-overlay">
            <h3>{{ city.name }}</h3>
            <p>{{ city.count }} 套房源</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Location, Star, ArrowRight } from '@element-plus/icons-vue'
import propertiesApi from '../api/properties'

const router = useRouter()
const searchKeyword = ref('')
const featuredProperties = ref([])
const popularCities = ref([
  { name: '北京', image: 'https://picsum.photos/seed/beijing/300/200', count: 0 },
  { name: '上海', image: 'https://picsum.photos/seed/shanghai/300/200', count: 0 },
  { name: '杭州', image: 'https://picsum.photos/seed/hangzhou/300/200', count: 0 },
  { name: '三亚', image: 'https://picsum.photos/seed/sanya/300/200', count: 0 },
  { name: '丽江', image: 'https://picsum.photos/seed/lijiang/300/200', count: 0 }
])

const fetchFeaturedProperties = async () => {
  try {
    const response = await propertiesApi.getProperties({
      is_featured: true,
      per_page: 8
    })
    featuredProperties.value = response.data.properties
  } catch (error) {
    console.error('获取热门房源失败:', error)
  }
}

const goToDetail = (id) => {
  router.push(`/properties/${id}`)
}

const goToProperties = () => {
  router.push('/properties')
}

const handleSearch = () => {
  if (searchKeyword.value) {
    router.push({
      path: '/properties',
      query: { city: searchKeyword.value }
    })
  } else {
    router.push('/properties')
  }
}

const searchByCity = (city) => {
  router.push({
    path: '/properties',
    query: { city }
  })
}

onMounted(() => {
  fetchFeaturedProperties()
})
</script>

<style scoped>
.home {
  margin: -20px;
}

.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 80px 20px;
  text-align: center;
  color: white;
}

.hero-content h1 {
  font-size: 42px;
  margin-bottom: 16px;
}

.hero-content p {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 32px;
}

.search-box {
  max-width: 600px;
  margin: 0 auto;
}

.search-input {
  :deep(.el-input__wrapper) {
    border-radius: 8px 0 0 8px;
    box-shadow: none;
    padding: 16px 20px;
  }
  :deep(.el-input-group__append) {
    padding: 0;
    border: none;
  }
  :deep(.el-button) {
    border-radius: 0 8px 8px 0;
    height: 56px;
  }
}

.section {
  padding: 60px 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.section-title {
  font-size: 28px;
  margin-bottom: 32px;
  text-align: center;
  color: #303133;
}

.properties-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.property-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.property-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.property-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.property-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.property-tag {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #f56c6c, #e6a23c);
  color: white;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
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
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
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
  font-size: 20px;
  font-weight: 600;
  color: #409eff;
}

.property-price .unit {
  font-size: 13px;
  color: #909399;
}

.more-link {
  text-align: center;
  margin-top: 32px;
  font-size: 16px;
  color: #409eff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.more-link:hover {
  color: #66b1ff;
}

.section-cities {
  background: #fafafa;
  margin: 0 -20px;
}

.cities-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 24px;
}

.city-card {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  height: 180px;
}

.city-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.city-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
  padding: 20px;
  color: white;
}

.city-overlay h3 {
  font-size: 20px;
  margin-bottom: 4px;
}

.city-overlay p {
  font-size: 14px;
  opacity: 0.8;
}
</style>
