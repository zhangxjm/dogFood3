<template>
  <div class="product-detail-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <el-card v-loading="loading" class="product-detail-card">
          <el-row :gutter="40" v-if="product">
            <el-col :span="10">
              <div class="product-image">
                <el-image
                  :src="product.image || 'https://picsum.photos/400/400?random=' + product.id'"
                  :zoom-rate="1.2"
                  :preview-src-list="[product.image || 'https://picsum.photos/400/400?random=' + product.id']"
                  fit="cover"
                />
              </div>
            </el-col>
            <el-col :span="14">
              <div class="product-info">
                <h1 class="product-name">{{ product.name }}</h1>
                <div class="product-category">
                  <el-tag type="success">{{ product.category_name }}</el-tag>
                </div>
                <div class="price-section">
                  <span class="current-price">¥{{ product.price }}</span>
                  <span v-if="product.original_price" class="original-price">¥{{ product.original_price }}</span>
                </div>
                <div class="product-stats">
                  <span class="stat-item">已售 {{ product.sales }} 件</span>
                  <span class="stat-item">库存 {{ product.stock }} 件</span>
                </div>
                <div class="product-description" v-if="product.description">
                  <h4>商品描述</h4>
                  <p>{{ product.description }}</p>
                </div>
                <div class="action-section">
                  <div class="quantity-selector">
                    <span class="label">数量：</span>
                    <el-input-number
                      v-model="quantity"
                      :min="1"
                      :max="product.stock"
                      size="large"
                    />
                  </div>
                  <div class="action-buttons">
                    <el-button
                      type="primary"
                      size="large"
                      :loading="actionLoading"
                      @click="handleAddToCart"
                    >
                      <el-icon><ShoppingCart /></el-icon>
                      加入购物车
                    </el-button>
                    <el-button
                      type="danger"
                      size="large"
                      :loading="actionLoading"
                      @click="handleBuyNow"
                    >
                      立即购买
                    </el-button>
                    <el-button
                      :type="isFavorited ? 'danger' : 'default'"
                      size="large"
                      @click="handleToggleFavorite"
                    >
                      <el-icon><Heart :style="{ color: isFavorited ? '#f56c6c' : '' }" /></el-icon>
                      {{ isFavorited ? '已收藏' : '收藏' }}
                    </el-button>
                  </div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { getProductDetail } from '@/api/product'
import { addToCart } from '@/api/cart'
import { toggleFavorite, checkFavorite } from '@/api/favorite'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const product = ref(null)
const loading = ref(false)
const actionLoading = ref(false)
const quantity = ref(1)
const isFavorited = ref(false)

const productId = computed(() => route.params.id)

async function fetchProduct() {
  loading.value = true
  try {
    product.value = await getProductDetail(productId.value)
    if (userStore.isLoggedIn) {
      checkIsFavorited()
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
  } finally {
    loading.value = false
  }
}

async function checkIsFavorited() {
  try {
    const result = await checkFavorite({ product_id: productId.value })
    isFavorited.value = result.is_favorited
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

async function handleAddToCart() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  actionLoading.value = true
  try {
    await addToCart({ product_id: productId.value, quantity: quantity.value })
    await cartStore.fetchCart()
    ElMessage.success('已加入购物车')
  } catch (error) {
    console.error('加入购物车失败:', error)
  } finally {
    actionLoading.value = false
  }
}

async function handleBuyNow() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  actionLoading.value = true
  try {
    await addToCart({ product_id: productId.value, quantity: quantity.value })
    await cartStore.fetchCart()
    router.push('/cart')
  } catch (error) {
    console.error('加入购物车失败:', error)
  } finally {
    actionLoading.value = false
  }
}

async function handleToggleFavorite() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const result = await toggleFavorite({ product_id: productId.value })
    isFavorited.value = result.is_favorited
    ElMessage.success(isFavorited.value ? '已收藏' : '已取消收藏')
  } catch (error) {
    console.error('切换收藏状态失败:', error)
  }
}

onMounted(() => {
  fetchProduct()
})
</script>

<style scoped>
.product-detail-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

.product-detail-card {
  padding: 20px;
}

.product-image {
  width: 100%;
  height: 400px;
  overflow: hidden;
  border-radius: 8px;
}

.product-image .el-image {
  width: 100%;
  height: 100%;
}

.product-info {
  padding: 20px 0;
}

.product-name {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #333;
}

.product-category {
  margin-bottom: 20px;
}

.price-section {
  background-color: #fff5f5;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.current-price {
  font-size: 32px;
  font-weight: bold;
  color: #ff6b6b;
}

.original-price {
  font-size: 18px;
  color: #999;
  text-decoration: line-through;
  margin-left: 15px;
}

.product-stats {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
  color: #666;
}

.stat-item {
  font-size: 14px;
}

.product-description {
  margin-bottom: 20px;
  padding: 20px 0;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
}

.product-description h4 {
  font-size: 16px;
  margin-bottom: 10px;
  color: #333;
}

.product-description p {
  color: #666;
  line-height: 1.8;
}

.action-section {
  margin-top: 30px;
}

.quantity-selector {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.quantity-selector .label {
  margin-right: 15px;
  color: #666;
}

.action-buttons {
  display: flex;
  gap: 15px;
}
</style>
