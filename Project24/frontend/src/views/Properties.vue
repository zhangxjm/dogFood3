<template>
  <div class="properties-page">
    <div class="filter-section">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="城市">
          <el-select
            v-model="filterForm.city"
            placeholder="选择城市"
            clearable
            @change="handleFilter"
          >
            <el-option
              v-for="city in cities"
              :key="city"
              :label="city"
              :value="city"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房型">
          <el-select
            v-model="filterForm.property_type"
            placeholder="选择房型"
            clearable
            @change="handleFilter"
          >
            <el-option
              v-for="type in propertyTypes"
              :key="type"
              :label="type"
              :value="type"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-slider
            v-model="priceRange"
            range
            :min="0"
            :max="2000"
            :step="100"
            show-input
            @change="handlePriceFilter"
          />
        </el-form-item>
        <el-form-item label="人数">
          <el-input-number
            v-model="filterForm.guests"
            :min="1"
            :max="20"
            placeholder="入住人数"
            @change="handleFilter"
          />
        </el-form-item>
      </el-form>
    </div>
    
    <div class="results-section">
      <div class="results-header">
        <span class="results-count">共 {{ total }} 套房源</span>
        <el-select v-model="sortBy" placeholder="排序方式" @change="handleFilter">
          <el-option label="默认排序" value="" />
          <el-option label="价格从低到高" value="price_asc" />
          <el-option label="价格从高到低" value="price_desc" />
        </el-select>
      </div>
      
      <div class="properties-grid" v-loading="loading">
        <div
          v-for="property in properties"
          :key="property.id"
          class="property-card"
          @click="goToDetail(property.id)"
        >
          <div class="property-image">
            <img
              :src="property.main_image || 'https://picsum.photos/400/300'"
              :alt="property.title"
            />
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
                {{ property.avg_rating }} ({{ property.review_count }}条)
              </div>
              <div class="property-price">
                <span class="price">¥{{ property.price_per_night }}</span>
                <span class="unit">/晚</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="perPage"
          :total="total"
          layout="prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
      
      <el-empty v-if="!loading && properties.length === 0" description="暂无符合条件的房源" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Location, Star } from '@element-plus/icons-vue'
import propertiesApi from '../api/properties'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const properties = ref([])
const cities = ref([])
const propertyTypes = ref([])
const total = ref(0)
const currentPage = ref(1)
const perPage = ref(12)
const sortBy = ref('')

const priceRange = ref([0, 2000])

const filterForm = reactive({
  city: '',
  property_type: '',
  guests: null
})

const fetchProperties = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      per_page: perPage.value,
      ...filterForm
    }
    
    if (priceRange.value[0] > 0) {
      params.min_price = priceRange.value[0]
    }
    if (priceRange.value[1] < 2000) {
      params.max_price = priceRange.value[1]
    }
    
    const response = await propertiesApi.getProperties(params)
    properties.value = response.data.properties
    total.value = response.data.total
  } catch (error) {
    console.error('获取房源列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchCities = async () => {
  try {
    const response = await propertiesApi.getCities()
    cities.value = response.data.cities
  } catch (error) {
    console.error('获取城市列表失败:', error)
  }
}

const fetchPropertyTypes = async () => {
  try {
    const response = await propertiesApi.getPropertyTypes()
    propertyTypes.value = response.data.types
  } catch (error) {
    console.error('获取房型列表失败:', error)
  }
}

const handleFilter = () => {
  currentPage.value = 1
  fetchProperties()
}

const handlePriceFilter = () => {
  currentPage.value = 1
  fetchProperties()
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchProperties()
}

const goToDetail = (id) => {
  router.push(`/properties/${id}`)
}

onMounted(() => {
  if (route.query.city) {
    filterForm.city = route.query.city
  }
  fetchCities()
  fetchPropertyTypes()
  fetchProperties()
})
</script>

<style scoped>
.properties-page {
  background: #f5f5f5;
  margin: -20px;
  padding: 20px;
  min-height: calc(100vh - 104px);
}

.filter-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
}

.results-section {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.results-count {
  font-size: 16px;
  color: #303133;
  font-weight: 500;
}

.properties-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.property-card {
  border: 1px solid #ebeef5;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.property-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.property-image {
  height: 180px;
  overflow: hidden;
}

.property-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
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
  font-size: 18px;
  font-weight: 600;
  color: #409eff;
}

.property-price .unit {
  font-size: 13px;
  color: #909399;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}
</style>
