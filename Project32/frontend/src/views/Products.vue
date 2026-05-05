<template>
  <div class="products-page">
    <AppHeader />
    <el-main class="main-content">
      <div class="page-container">
        <el-row :gutter="20">
          <el-col :span="6" class="sidebar">
            <el-card>
              <template #header>
                <span class="sidebar-title">鲜花分类</span>
              </template>
              <el-menu
                :default-active="activeCategory"
                class="category-menu"
                @select="handleCategorySelect"
              >
                <el-menu-item index="">
                  <el-icon><FolderOpened /></el-icon>
                  全部
                </el-menu-item>
                <el-menu-item
                  v-for="category in categories"
                  :key="category.id"
                  :index="String(category.id)"
                >
                  <el-icon><Folder /></el-icon>
                  {{ category.name }}
                </el-menu-item>
              </el-menu>
            </el-card>
          </el-col>
          <el-col :span="18">
            <el-card class="filter-card">
              <div class="filter-row">
                <span class="filter-label">排序：</span>
                <el-radio-group v-model="sortBy" size="small" @change="fetchProducts">
                  <el-radio-button label="">默认</el-radio-button>
                  <el-radio-button label="sales">销量优先</el-radio-button>
                  <el-radio-button label="price_asc">价格从低到高</el-radio-button>
                  <el-radio-button label="price_desc">价格从高到低</el-radio-button>
                  <el-radio-button label="newest">最新上架</el-radio-button>
                </el-radio-group>
              </div>
            </el-card>

            <div class="product-list mt-20">
              <el-row :gutter="20">
                <el-col
                  :xs="12"
                  :sm="8"
                  :md="6"
                  v-for="product in products"
                  :key="product.id"
                >
                  <el-card class="product-card" shadow="hover" @click="goProduct(product.id)">
                    <div class="product-image">
                      <img
                        :src="product.image || 'https://picsum.photos/200/200?random=' + product.id"
                        :alt="product.name"
                      />
                    </div>
                    <div class="product-info">
                      <h4 class="product-name">{{ product.name }}</h4>
                      <div class="product-price">
                        <span class="current-price">¥{{ product.price }}</span>
                        <span v-if="product.original_price" class="original-price">¥{{ product.original_price }}</span>
                      </div>
                      <div class="product-meta">
                        <span class="product-sales">已售{{ product.sales }}件</span>
                        <span v-if="product.category_name" class="product-category">{{ product.category_name }}</span>
                      </div>
                    </div>
                  </el-card>
                </el-col>
              </el-row>
            </div>

            <div class="pagination-container" v-if="total > 0">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[12, 24, 48]"
                :total="total"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="fetchProducts"
                @current-change="fetchProducts"
              />
            </div>

            <el-empty v-if="products.length === 0 && loading === false" description="暂无商品" />
          </el-col>
        </el-row>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import { getCategories, getProducts } from '@/api/product'

const router = useRouter()
const route = useRoute()

const categories = ref([])
const products = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const sortBy = ref('')

const activeCategory = computed(() => {
  return route.query.category_id || ''
})

async function fetchCategories() {
  try {
    categories.value = await getCategories()
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

async function fetchProducts() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value
    }

    if (route.query.category_id) {
      params.category_id = route.query.category_id
    }
    if (route.query.keyword) {
      params.keyword = route.query.keyword
    }
    if (sortBy.value) {
      params.sort = sortBy.value
    }

    const result = await getProducts(params)
    if (Array.isArray(result)) {
      products.value = result
      total.value = result.length
    } else {
      products.value = result.results || []
      total.value = result.count || 0
    }
  } catch (error) {
    console.error('获取商品列表失败:', error)
  } finally {
    loading.value = false
  }
}

function handleCategorySelect(index) {
  if (index) {
    router.push({ query: { category_id: index } })
  } else {
    router.push({ query: {} })
  }
}

function goProduct(productId) {
  router.push(`/products/${productId}`)
}

watch(
  () => route.query,
  () => {
    currentPage.value = 1
    fetchProducts()
  },
  { immediate: true }
)

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.products-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main-content {
  flex: 1;
}

.sidebar-title {
  font-weight: bold;
}

.category-menu {
  border-right: none;
}

.category-menu .el-menu-item {
  border-radius: 4px;
  margin-bottom: 4px;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-label {
  color: #666;
}

.product-image {
  height: 180px;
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
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
