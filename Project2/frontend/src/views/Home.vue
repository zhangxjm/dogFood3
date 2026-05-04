<template>
  <div class="home-page">
    <div class="container">
      <div class="banner-section">
        <el-carousel :interval="4000" height="300px" indicator-position="none">
          <el-carousel-item v-for="(banner, index) in banners" :key="index">
            <div class="banner-item" :style="{ background: banner.bg }">
              <div class="banner-content">
                <h2>{{ banner.title }}</h2>
                <p>{{ banner.desc }}</p>
                <el-button type="primary" @click="banner.action">
                  立即查看
                </el-button>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
      
      <div class="categories-section mt-20">
        <h3 class="section-title">商品分类</h3>
        <div class="categories-grid">
          <router-link
            v-for="category in categories"
            :key="category.id"
            :to="{ name: 'Products', query: { category_id: category.id } }"
            class="category-item"
          >
            <div class="category-icon">
              <el-icon :size="36"><Goods /></el-icon>
            </div>
            <span class="category-name">{{ category.name }}</span>
          </router-link>
        </div>
      </div>
      
      <div class="hot-section mt-20">
        <div class="section-header">
          <h3 class="section-title">
            <el-icon><Fire /></el-icon>
            热销推荐
          </h3>
          <router-link to="/products" class="more-link">更多 ></router-link>
        </div>
        <div class="products-grid">
          <div
            v-for="product in hotProducts"
            :key="product.id"
            class="product-card"
            @click="goToDetail(product.id)"
          >
            <div class="product-image">
              <img :src="product.image || '/placeholder.png'" :alt="product.name" />
              <el-tag v-if="product.sales > 50" type="danger" size="small" class="hot-tag">热卖</el-tag>
            </div>
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <div class="product-price">
                <span class="current-price">¥{{ product.price }}</span>
                <span v-if="product.original_price" class="original-price">¥{{ product.original_price }}</span>
              </div>
              <div class="product-meta">
                <span>销量 {{ product.sales }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="new-section mt-20">
        <div class="section-header">
          <h3 class="section-title">
            <el-icon><Star /></el-icon>
            新品上市
          </h3>
          <router-link to="/products" class="more-link">更多 ></router-link>
        </div>
        <div class="products-grid">
          <div
            v-for="product in newProducts"
            :key="product.id"
            class="product-card"
            @click="goToDetail(product.id)"
          >
            <div class="product-image">
              <img :src="product.image || '/placeholder.png'" :alt="product.name" />
              <el-tag type="primary" size="small" class="new-tag">新品</el-tag>
            </div>
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <div class="product-price">
                <span class="current-price">¥{{ product.price }}</span>
                <span v-if="product.original_price" class="original-price">¥{{ product.original_price }}</span>
              </div>
              <div class="product-meta">
                <span>销量 {{ product.sales }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getHomeData } from '@/api/product'

const router = useRouter()

const categories = ref([])
const hotProducts = ref([])
const newProducts = ref([])

const banners = ref([
  {
    title: '精选零食大促销',
    desc: '全场8折起，满50包邮',
    bg: 'linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%)',
    action: () => router.push('/products')
  },
  {
    title: '热销零食推荐',
    desc: '人气爆款，限时特惠',
    bg: 'linear-gradient(135deg, #409eff 0%, #67c23a 100%)',
    action: () => router.push('/products')
  },
  {
    title: '新品上市',
    desc: '最新款零食，抢先体验',
    bg: 'linear-gradient(135deg, #e6a23c 0%, #f56c6c 100%)',
    action: () => router.push('/products')
  }
])

const fetchHomeData = async () => {
  try {
    const res = await getHomeData()
    categories.value = res.data.categories
    hotProducts.value = res.data.hot_products
    newProducts.value = res.data.new_products
  } catch (error) {
    console.error('获取首页数据失败:', error)
  }
}

const goToDetail = (id) => {
  router.push({ name: 'ProductDetail', params: { id } })
}

onMounted(() => {
  fetchHomeData()
})
</script>

<style lang="scss" scoped>
.home-page {
  padding-bottom: 40px;
}

.banner-section {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.banner-item {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  padding: 0 80px;
  color: white;
}

.banner-content {
  h2 {
    font-size: 36px;
    margin: 0 0 16px 0;
  }
  
  p {
    font-size: 18px;
    margin: 0 0 24px 0;
    opacity: 0.9;
  }
  
  .el-button {
    background: white;
    border: none;
    color: #ff6b35;
    font-weight: bold;
  }
}

.section-title {
  font-size: 20px;
  margin: 0 0 16px 0;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  
  .more-link {
    color: #999;
    font-size: 14px;
    text-decoration: none;
    
    &:hover {
      color: #ff6b35;
    }
  }
}

.categories-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 20px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  transition: all 0.3s;
  text-decoration: none;
  
  &:hover {
    background: #f5f5f5;
    transform: translateY(-2px);
  }
}

.category-icon {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #ff6b35 0%, #ff8c5a 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-bottom: 12px;
}

.category-name {
  font-size: 14px;
  color: #333;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.product-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
}

.product-image {
  position: relative;
  height: 200px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  
  img {
    max-width: 100%;
    max-height: 100%;
    object-fit: cover;
  }
  
  .hot-tag, .new-tag {
    position: absolute;
    top: 10px;
    left: 10px;
  }
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 14px;
  color: #333;
  margin: 0 0 8px 0;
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
  margin-bottom: 8px;
}

.current-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff6b35;
}

.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.product-meta {
  font-size: 12px;
  color: #999;
}
</style>
