<template>
  <div class="products-container">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="商品标题/描述"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="待审核" value="pending" />
            <el-option label="已上架" value="approved" />
            <el-option label="已拒绝" value="rejected" />
            <el-option label="已下架" value="offline" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="城市">
          <el-input
            v-model="searchForm.city"
            placeholder="城市"
            clearable
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card shadow="never" class="table-card">
      <el-table
        v-loading="loading"
        :data="products"
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        
        <el-table-column prop="title" label="商品标题" min-width="200">
          <template #default="{ row }">
            <div class="product-cell">
              <el-image
                :src="row.cover_image || '/static/default-product.png'"
                :preview-src-list="[row.cover_image]"
                fit="cover"
                class="product-thumb"
              />
              <div class="product-info">
                <span class="product-title">{{ row.title }}</span>
                <span class="product-brand" v-if="row.brand || row.model">
                  {{ row.brand }} {{ row.model }}
                </span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            <div class="price-column">
              <span class="current-price">¥{{ row.price }}</span>
              <span class="original-price" v-if="row.original_price">¥{{ row.original_price }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="city" label="城市" width="100" />
        
        <el-table-column prop="view_count" label="浏览数" width="80" />
        <el-table-column prop="favorite_count" label="收藏数" width="80" />
        
        <el-table-column prop="created_at" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.created_at) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 'approved'"
              type="warning"
              link
              @click="offlineProduct(row)"
            >下架</el-button>
            <el-button
              v-if="row.status === 'offline'"
              type="success"
              link
              @click="relistProduct(row)"
            >上架</el-button>
            <el-button type="danger" link @click="deleteProduct(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="detailVisible"
      title="商品详情"
      width="700px"
    >
      <el-descriptions v-if="currentProduct" :column="2" border>
        <el-descriptions-item label="商品标题" :span="2">
          {{ currentProduct.title }}
        </el-descriptions-item>
        <el-descriptions-item label="价格">
          ¥{{ currentProduct.price }}
        </el-descriptions-item>
        <el-descriptions-item label="原价">
          {{ currentProduct.original_price ? '¥' + currentProduct.original_price : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="品牌型号">
          {{ currentProduct.brand || '-' }} {{ currentProduct.model || '' }}
        </el-descriptions-item>
        <el-descriptions-item label="成色">
          {{ getConditionText(currentProduct.condition) }}
        </el-descriptions-item>
        <el-descriptions-item label="城市">
          {{ currentProduct.city || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentProduct.status)" size="small">
            {{ getStatusText(currentProduct.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="浏览数">
          {{ currentProduct.view_count || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="收藏数">
          {{ currentProduct.favorite_count || 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ formatDate(currentProduct.created_at) }}
        </el-descriptions-item>
        <el-descriptions-item label="商品描述" :span="2">
          {{ currentProduct.description || '-' }}
        </el-descriptions-item>
      </el-descriptions>
      
      <div class="product-images" v-if="currentProduct?.images?.length > 0">
        <h4>商品图片</h4>
        <div class="images-grid">
          <el-image
            v-for="(img, index) in currentProduct.images"
            :key="index"
            :src="img"
            :preview-src-list="currentProduct.images"
            fit="cover"
            class="preview-image"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getProducts, 
  offlineProduct as apiOfflineProduct, 
  approveProduct as apiApproveProduct, 
  deleteProduct as apiDeleteProduct,
  getProductDetail as apiGetProductDetail
} from '@/api'

const loading = ref(false)
const products = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

const detailVisible = ref(false)
const currentProduct = ref(null)

const searchForm = reactive({
  keyword: '',
  status: '',
  city: ''
})

const loadProducts = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
      ...searchForm
    }
    
    const res = await getProducts(params)
    products.value = res.products || []
    total.value = res.total || 0
  } catch (e) {
    console.error('加载商品列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadProducts()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.status = ''
  searchForm.city = ''
  currentPage.value = 1
  loadProducts()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadProducts()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadProducts()
}

const getStatusText = (status) => {
  const map = {
    'pending': '待审核',
    'approved': '已上架',
    'rejected': '已拒绝',
    'offline': '已下架',
    'sold': '已售出'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger',
    'offline': 'info',
    'sold': 'primary'
  }
  return map[status] || 'info'
}

const getConditionText = (condition) => {
  const map = {
    'brand_new': '全新',
    '99_new': '99新',
    '95_new': '95新',
    '90_new': '90新',
    '85_new': '85新',
    '80_new': '8成新及以下'
  }
  return map[condition] || condition
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const viewDetail = async (row) => {
  try {
    const res = await apiGetProductDetail(row.id)
    currentProduct.value = res || row
    detailVisible.value = true
  } catch (e) {
    currentProduct.value = row
    detailVisible.value = true
  }
}

const offlineProduct = async (row) => {
  try {
    await ElMessageBox.confirm('确定要下架这个商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiOfflineProduct(row.id, '管理员下架')
    ElMessage.success('已下架')
    loadProducts()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('下架失败', e)
    }
  }
}

const relistProduct = async (row) => {
  try {
    await ElMessageBox.confirm('确定要重新上架这个商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await apiApproveProduct(row.id)
    ElMessage.success('已上架')
    loadProducts()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('上架失败', e)
    }
  }
}

const deleteProduct = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？此操作不可恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiDeleteProduct(row.id)
    ElMessage.success('已删除')
    loadProducts()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.products-container {
  .search-card {
    margin-bottom: 20px;
  }
  
  .table-card {
    .el-table {
      margin-top: 10px;
    }
  }
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .product-thumb {
    width: 50px;
    height: 50px;
    border-radius: 4px;
    flex-shrink: 0;
  }
  
  .product-info {
    display: flex;
    flex-direction: column;
    gap: 4px;
    
    .product-title {
      font-size: 14px;
      color: #333;
      line-height: 1.4;
    }
    
    .product-brand {
      font-size: 12px;
      color: #999;
    }
  }
}

.price-column {
  display: flex;
  flex-direction: column;
  gap: 2px;
  
  .current-price {
    font-size: 14px;
    color: #f56c6c;
    font-weight: bold;
  }
  
  .original-price {
    font-size: 12px;
    color: #999;
    text-decoration: line-through;
  }
}

.product-images {
  margin-top: 20px;
  
  h4 {
    margin-bottom: 10px;
    color: #333;
  }
  
  .images-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    
    .preview-image {
      width: 100px;
      height: 100px;
      border-radius: 4px;
      cursor: pointer;
    }
  }
}
</style>
