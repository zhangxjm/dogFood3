<template>
  <div class="favorites-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <h2 class="page-title">我的收藏</h2>
        <div class="favorites-list">
          <el-row :gutter="20">
            <el-col
              :xs="12"
              :sm="8"
              :md="6"
              :lg="4"
              v-for="item in favorites"
              :key="item.id"
            >
              <el-card class="product-card" shadow="hover">
                <div class="product-image" @click="goProduct(item.product.id)">
                  <img
                    :src="item.product.image || 'https://picsum.photos/200/200?random=' + item.product.id"
                    :alt="item.product.name"
                  />
                </div>
                <div class="product-info">
                  <h4 class="product-name" @click="goProduct(item.product.id)">
                    {{ item.product.name }}
                  </h4>
                  <div class="product-price">
                    <span class="current-price">¥{{ item.product.price }}</span>
                    <span v-if="item.product.original_price" class="original-price">
                      ¥{{ item.product.original_price }}
                    </span>
                  </div>
                  <div class="product-actions">
                    <el-button type="primary" size="small" @click="goProduct(item.product.id)">
                      立即查看
                    </el-button>
                    <el-button
                      type="text"
                      size="small"
                      class="remove-btn"
                      @click="handleRemoveFavorite(item)"
                    >
                      取消收藏
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
        <el-empty v-if="favorites.length === 0 && !loading" description="暂无收藏商品">
          <template #description>
            <p>您还没有收藏任何商品</p>
            <el-button type="primary" @click="goShopping">去逛逛</el-button>
          </template>
        </el-empty>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { getFavorites, removeFavorite } from '@/api/favorite'

const router = useRouter()

const favorites = ref([])
const loading = ref(false)

async function fetchFavorites() {
  loading.value = true
  try {
    favorites.value = await getFavorites()
  } catch (error) {
    console.error('获取收藏列表失败:', error)
  } finally {
    loading.value = false
  }
}

async function handleRemoveFavorite(item) {
  try {
    await ElMessageBox.confirm('确定要取消收藏该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await removeFavorite(item.id)
    favorites.value = favorites.value.filter(f => f.id !== item.id)
    ElMessage.success('已取消收藏')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消收藏失败:', error)
    }
  }
}

function goProduct(productId) {
  router.push(`/products/${productId}`)
}

function goShopping() {
  router.push('/products')
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.favorites-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
}

.product-image {
  height: 180px;
  overflow: hidden;
  border-radius: 4px;
  margin-bottom: 12px;
  cursor: pointer;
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
  cursor: pointer;
}

.product-name:hover {
  color: #409eff;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 12px;
}

.current-price {
  font-size: 18px;
  font-weight: bold;
  color: #ff6b6b;
}

.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.product-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.remove-btn {
  color: #ff6b6b;
}
</style>
