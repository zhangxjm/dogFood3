<template>
  <div class="products-page">
    <div class="container">
      <div class="filter-section">
        <div class="filter-item">
          <span class="label">分类：</span>
          <el-select
            v-model="filters.category_id"
            placeholder="全部分类"
            clearable
            @change="handleFilterChange"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </div>
        
        <div class="filter-item">
          <span class="label">排序：</span>
          <el-radio-group v-model="sortBy" @change="handleSortChange">
            <el-radio-button value="">默认</el-radio-button>
            <el-radio-button value="sales">销量</el-radio-button>
            <el-radio-button value="price">价格</el-radio-button>
            <el-radio-button value="created_at">最新</el-radio-button>
          </el-radio-group>
        </div>
        
        <div class="filter-item">
          <span class="label">其他：</span>
          <el-checkbox v-model="filters.is_hot" @change="handleFilterChange">热销</el-checkbox>
          <el-checkbox v-model="filters.is_new" @change="handleFilterChange">新品</el-checkbox>
        </div>
      </div>
      
      <div v-if="keyword" class="search-result">
        <span>搜索 "{{ keyword }}" 的结果：</span>
      </div>
      
      <div class="products-grid">
        <div
          v-for="product in products"
          :key="product.id"
          class="product-card"
          @click="goToDetail(product.id)"
        >
          <div class="product-image">
            <img :src="product.image || '/placeholder.png'" :alt="product.name" />
            <el-tag v-if="product.is_hot" type="danger" size="small" class="hot-tag">热销</el-tag>
            <el-tag v-else-if="product.is_new" type="primary" size="small" class="new-tag">新品</el-tag>
          </div>
          <div class="product-info">
            <h4 class="product-name">{{ product.name }}</h4>
            <div class="product-price">
              <span class="current-price">¥{{ product.price }}</span>
              <span v-if="product.original_price" class="original-price">¥{{ product.original_price }}</span>
            </div>
            <div class="product-meta">
              <span>销量 {{ product.sales }}</span>
              <span>库存 {{ product.stock }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div v-if="products.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无商品" />
      </div>
      
      <div class="pagination-section mt-20">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.page_size"
          :page-sizes="[10, 20, 40, 80]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchProducts"
          @current-change="fetchProducts"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getProducts } from '@/api/product'
import { getCategories } from '@/api/category'

const route = useRoute()
const router = useRouter()

const products = ref([])
const categories = ref([])
const loading = ref(false)

const keyword = ref('')

const filters = reactive({
  category_id: undefined,
  is_hot: false,
  is_new: false
})

const sortBy = ref('')
const sortOrder = ref('desc')

const pagination = reactive({
  page: 1,
  page_size: 20,
  total: 0
})

const fetchCategories = async () => {
  try {
    const res = await getCategories({ is_active: true })
    categories.value = res.data
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchProducts = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      page_size: pagination.page_size,
      is_on_sale: true
    }
    
    if (filters.category_id) {
      params.category_id = filters.category_id
    }
    
    if (keyword.value) {
      params.keyword = keyword.value
    }
    
    if (filters.is_hot) {
      params.is_hot = true
    }
    
    if (filters.is_new) {
      params.is_new = true
    }
    
    if (sortBy.value) {
      params.sort_by = sortBy.value
      params.sort_order = sortOrder.value
    }
    
    const res = await getProducts(params)
    products.value = res.data.items
    pagination.total = res.data.total
  } catch (error) {
    console.error('获取商品列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  pagination.page = 1
  fetchProducts()
}

const handleSortChange = () => {
  pagination.page = 1
  fetchProducts()
}

const goToDetail = (id) => {
  router.push({ name: 'ProductDetail', params: { id } })
}

watch(
  () => route.query,
  (query) => {
    if (query.keyword) {
      keyword.value = query.keyword
    } else {
      keyword.value = ''
    }
    
    if (query.category_id) {
      filters.category_id = parseInt(query.category_id)
    } else {
      filters.category_id = undefined
    }
    
    pagination.page = 1
    fetchProducts()
  },
  { immediate: true }
)

onMounted(() => {
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.products-page {
  padding-bottom: 40px;
}

.filter-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  
  &:last-child {
    margin-bottom: 0;
  }
  
  .label {
    font-size: 14px;
    color: #666;
    width: 60px;
  }
}

.search-result {
  margin-bottom: 16px;
  font-size: 14px;
  color: #666;
  
  span {
    color: #ff6b35;
    font-weight: bold;
  }
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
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
  height: 220px;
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
  font-size: 20px;
  font-weight: bold;
  color: #ff6b35;
}

.original-price {
  font-size: 12px;
  color: #999;
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
}

.pagination-section {
  display: flex;
  justify-content: center;
}

.empty-state {
  padding: 60px 0;
}
</style>
