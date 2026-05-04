<template>
  <div class="product-detail-page">
    <div class="container">
      <div v-if="loading" class="loading-state">
        <el-skeleton :rows="8" animated />
      </div>
      
      <div v-else-if="product" class="product-detail">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item>
            <router-link to="/">首页</router-link>
          </el-breadcrumb-item>
          <el-breadcrumb-item>
            <router-link :to="{ name: 'Products', query: { category_id: product.category_id } }">
              {{ categoryName }}
            </router-link>
          </el-breadcrumb-item>
          <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
        </el-breadcrumb>
        
        <div class="product-main">
          <div class="product-images">
            <div class="main-image">
              <img :src="product.image || '/placeholder.png'" :alt="product.name" />
            </div>
          </div>
          
          <div class="product-info">
            <h1 class="product-name">{{ product.name }}</h1>
            
            <div class="product-tags">
              <el-tag v-if="product.is_hot" type="danger">热销</el-tag>
              <el-tag v-if="product.is_new" type="primary">新品</el-tag>
              <el-tag v-if="!product.is_on_sale" type="info">已下架</el-tag>
            </div>
            
            <div class="price-section">
              <span class="current-price">¥{{ product.price }}</span>
              <span v-if="product.original_price" class="original-price">¥{{ product.original_price }}</span>
            </div>
            
            <div class="product-meta">
              <div class="meta-item">
                <span class="label">销量：</span>
                <span>{{ product.sales }}</span>
              </div>
              <div class="meta-item">
                <span class="label">库存：</span>
                <span :class="{ 'out-of-stock': product.stock === 0 }">
                  {{ product.stock }} {{ product.unit }}
                </span>
              </div>
            </div>
            
            <div class="description-section">
              <h4>商品描述</h4>
              <p>{{ product.description || '暂无描述' }}</p>
            </div>
            
            <div class="action-section">
              <div class="quantity-selector">
                <span class="label">数量：</span>
                <el-input-number
                  v-model="quantity"
                  :min="1"
                  :max="product.stock"
                  :disabled="product.stock === 0 || !product.is_on_sale"
                />
              </div>
              
              <div class="action-buttons">
                <el-button
                  type="primary"
                  size="large"
                  :disabled="product.stock === 0 || !product.is_on_sale"
                  @click="handleAddToCart"
                >
                  <el-icon><ShoppingCart /></el-icon>
                  加入购物车
                </el-button>
                <el-button
                  type="success"
                  size="large"
                  :disabled="product.stock === 0 || !product.is_on_sale"
                  @click="handleBuyNow"
                >
                  立即购买
                </el-button>
              </div>
            </div>
          </div>
        </div>
        
        <div class="product-detail-section">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="商品详情" name="detail">
              <div class="detail-content">
                <p>{{ product.detail || product.description || '暂无详情' }}</p>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
      
      <div v-else class="empty-state">
        <el-empty description="商品不存在" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProduct } from '@/api/product'
import { getCategories } from '@/api/category'
import { addToCart } from '@/api/cart'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const product = ref(null)
const quantity = ref(1)
const activeTab = ref('detail')
const categories = ref([])

const categoryName = computed(() => {
  if (!product.value || !categories.value.length) return ''
  const cat = categories.value.find(c => c.id === product.value.category_id)
  return cat ? cat.name : ''
})

const fetchProduct = async (id) => {
  loading.value = true
  try {
    const res = await getProduct(id)
    product.value = res.data
  } catch (error) {
    console.error('获取商品详情失败:', error)
    product.value = null
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const handleAddToCart = async () => {
  if (!userStore.isLoggedIn) {
    router.push({ name: 'Login', query: { redirect: route.fullPath } })
    return
  }
  
  try {
    await addToCart({
      product_id: product.value.id,
      quantity: quantity.value
    })
    ElMessage.success('已加入购物车')
  } catch (error) {
    console.error('加入购物车失败:', error)
  }
}

const handleBuyNow = async () => {
  if (!userStore.isLoggedIn) {
    router.push({ name: 'Login', query: { redirect: route.fullPath } })
    return
  }
  
  try {
    await addToCart({
      product_id: product.value.id,
      quantity: quantity.value
    })
    router.push('/cart')
  } catch (error) {
    console.error('加入购物车失败:', error)
  }
}

watch(
  () => route.params.id,
  (id) => {
    if (id) {
      quantity.value = 1
      fetchProduct(id)
    }
  },
  { immediate: true }
)

onMounted(() => {
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.product-detail-page {
  padding-bottom: 40px;
}

.el-breadcrumb {
  margin-bottom: 20px;
}

.product-main {
  display: grid;
  grid-template-columns: 400px 1fr;
  gap: 40px;
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.product-images {
  .main-image {
    width: 100%;
    height: 400px;
    background: #f5f5f5;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    
    img {
      max-width: 100%;
      max-height: 100%;
      object-fit: contain;
    }
  }
}

.product-info {
  .product-name {
    font-size: 24px;
    color: #333;
    margin: 0 0 12px 0;
  }
  
  .product-tags {
    margin-bottom: 20px;
    
    .el-tag {
      margin-right: 8px;
    }
  }
  
  .price-section {
    padding: 20px;
    background: #fff5f0;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .current-price {
      font-size: 32px;
      font-weight: bold;
      color: #ff6b35;
    }
    
    .original-price {
      font-size: 16px;
      color: #999;
      text-decoration: line-through;
      margin-left: 12px;
    }
  }
  
  .product-meta {
    display: flex;
    gap: 24px;
    margin-bottom: 20px;
    
    .meta-item {
      .label {
        color: #999;
      }
      
      .out-of-stock {
        color: #f56c6c;
      }
    }
  }
  
  .description-section {
    margin-bottom: 24px;
    
    h4 {
      margin: 0 0 8px 0;
      font-size: 14px;
      color: #666;
    }
    
    p {
      margin: 0;
      color: #333;
      line-height: 1.6;
    }
  }
  
  .action-section {
    .quantity-selector {
      display: flex;
      align-items: center;
      margin-bottom: 20px;
      
      .label {
        margin-right: 12px;
        color: #666;
      }
    }
    
    .action-buttons {
      display: flex;
      gap: 12px;
      
      .el-button {
        flex: 1;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 6px;
      }
    }
  }
}

.product-detail-section {
  margin-top: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  
  .detail-content {
    padding: 20px;
    
    p {
      margin: 0;
      line-height: 1.8;
      color: #333;
    }
  }
}

.loading-state {
  background: white;
  border-radius: 12px;
  padding: 24px;
}

.empty-state {
  padding: 60px 0;
}
</style>
