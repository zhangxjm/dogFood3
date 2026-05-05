<template>
  <div class="home-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <el-carousel height="300px" class="banner">
          <el-carousel-item v-for="item in banners" :key="item.id">
            <div class="banner-item" :style="{ background: item.background }">
              <div class="banner-content">
                <h2>{{ item.title }}</h2>
                <p>{{ item.description }}</p>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>

        <div class="category-section mt-20">
          <h3 class="section-title">鲜花分类</h3>
          <div class="category-list">
            <div
              v-for="category in categories"
              :key="category.id"
              class="category-item"
              @click="goCategory(category.id)"
            >
              <div class="category-name">{{ category.name }}</div>
              <div class="category-desc">{{ category.description || '点击查看更多' }}</div>
            </div>
          </div>
        </div>

        <div class="hot-section mt-20">
          <h3 class="section-title">
            <el-icon><Fire /></el-icon>
            热门推荐
          </h3>
          <el-row :gutter="20">
            <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="product in hotProducts" :key="product.id">
              <el-card class="product-card" shadow="hover" @click="goProduct(product.id)">
                <div class="product-image">
                  <img :src="product.image || 'https://picsum.photos/200/200?random=' + product.id" :alt="product.name" />
                </div>
                <div class="product-info">
                  <h4 class="product-name">{{ product.name }}</h4>
                  <div class="product-price">
                    <span class="current-price">¥{{ product.price }}</span>
                    <span v-if="product.original_price" class="original-price">¥{{ product.original_price }}</span>
                  </div>
                  <div class="product-sales">已售{{ product.sales }}件</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>

        <div class="new-section mt-20">
          <h3 class="section-title">
            <el-icon><Star /></el-icon>
            新品上架
          </h3>
          <el-row :gutter="20">
            <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="product in newProducts" :key="product.id">
              <el-card class="product-card" shadow="hover" @click="goProduct(product.id)">
                <div class="product-image">
                  <img :src="product.image || 'https://picsum.photos/200/200?random=' + product.id + 100'" :alt="product.name" />
                </div>
                <div class="product-info">
                  <h4 class="product-name">{{ product.name }}</h4>
                  <div class="product-price">
                    <span class="current-price">¥{{ product.price }}</span>
                    <span v-if="product.original_price" class="original-price">¥{{ product.original_price }}</span>
                  </div>
                  <div class="product-sales">已售{{ product.sales }}件</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import { getCategories, getHotProducts, getNewProducts } from '@/api/product'

const router = useRouter()

const banners = ref([
  { id: 1, title: '浪漫情人节', description: '精选红玫瑰，表达你的爱', background: 'linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)' },
  { id: 2, title: '温馨母亲节', description: '感恩母爱，送她最美的花', background: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' },
  { id: 3, title: '生日祝福', description: '用鲜花传递最真挚的祝福', background: 'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)' }
])

const categories = ref([])
const hotProducts = ref([])
const newProducts = ref([])

async function fetchData() {
  try {
    categories.value = await getCategories()
    hotProducts.value = await getHotProducts()
    newProducts.value = await getNewProducts()
  } catch (error) {
    console.error('获取数据失败:', error)
  }
}

function goCategory(categoryId) {
  router.push(`/products?category_id=${categoryId}`)
}

function goProduct(productId) {
  router.push(`/products/${productId}`)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
  padding: 0;
}

.banner {
  border-radius: 8px;
  overflow: hidden;
}

.banner-item {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.banner-content {
  text-align: center;
  color: #fff;
}

.banner-content h2 {
  font-size: 36px;
  margin-bottom: 10px;
}

.banner-content p {
  font-size: 18px;
  opacity: 0.9;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.category-item {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 30px 20px;
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.category-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.category-name {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 8px;
}

.category-desc {
  font-size: 14px;
  opacity: 0.8;
}

.product-image {
  height: 200px;
  overflow: hidden;
  border-radius: 4px;
  margin-bottom: 12px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .product-image img {
  transform: scale(1.05);
}

.product-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 4px;
}

.current-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff6b6b;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.product-sales {
  font-size: 12px;
  color: #999;
}
</style>
