<template>
  <div class="pending-products-container">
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
        
        <el-table-column prop="title" label="商品标题" min-width="250">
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
                <span class="product-seller">
                  卖家: {{ row.seller_nickname || row.seller_username }}
                </span>
              </div>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            <span class="price">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="city" label="城市" width="100" />
        
        <el-table-column prop="brand" label="品牌型号" width="150">
          <template #default="{ row }">
            {{ row.brand || '-' }} {{ row.model || '' }}
          </template>
        </el-table-column>
        
        <el-table-column prop="condition" label="成色" width="100">
          <template #default="{ row }">
            {{ getConditionText(row.condition) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="created_at" label="提交时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.created_at) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
            <el-button type="success" link @click="approve(row)">通过</el-button>
            <el-button type="danger" link @click="reject(row)">拒绝</el-button>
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
      title="商品详情审核"
      width="800px"
    >
      <el-descriptions v-if="currentProduct" :column="2" border>
        <el-descriptions-item label="商品标题" :span="2">
          {{ currentProduct.title }}
        </el-descriptions-item>
        <el-descriptions-item label="售价">
          <span class="price">¥{{ currentProduct.price }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="原价">
          {{ currentProduct.original_price ? '¥' + currentProduct.original_price : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="品牌">
          {{ currentProduct.brand || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="型号">
          {{ currentProduct.model || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="成色">
          {{ getConditionText(currentProduct.condition) }}
        </el-descriptions-item>
        <el-descriptions-item label="城市">
          {{ currentProduct.city || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="卖家">
          {{ currentProduct.seller_nickname || currentProduct.seller_username || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">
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
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailVisible = false">取消</el-button>
          <el-button type="danger" @click="handleRejectWithReason">拒绝</el-button>
          <el-button type="primary" @click="handleApprove">通过</el-button>
        </div>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="rejectVisible"
      title="拒绝原因"
      width="500px"
    >
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="拒绝原因">
          <el-select v-model="rejectForm.reason" placeholder="请选择或输入原因">
            <el-option label="图片不清晰" value="图片不清晰" />
            <el-option label="商品信息描述不符" value="商品信息描述不符" />
            <el-option label="涉及违规物品" value="涉及违规物品" />
            <el-option label="价格异常" value="价格异常" />
            <el-option label="其他原因" value="其他原因" />
          </el-select>
        </el-form-item>
        <el-form-item label="详细说明">
          <el-input
            v-model="rejectForm.detail"
            type="textarea"
            :rows="3"
            placeholder="请输入详细说明（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingProducts, approveProduct, rejectProduct } from '@/api'

const loading = ref(false)
const products = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

const detailVisible = ref(false)
const rejectVisible = ref(false)
const currentProduct = ref(null)

const searchForm = reactive({
  keyword: '',
  city: ''
})

const rejectForm = reactive({
  reason: '',
  detail: ''
})

const loadProducts = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      page_size: pageSize.value,
      ...searchForm
    }
    
    const res = await getPendingProducts(params)
    products.value = res.products || []
    total.value = res.total || 0
  } catch (e) {
    console.error('加载待审核商品列表失败', e)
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
  currentProduct.value = row
  detailVisible.value = true
}

const approve = async (row) => {
  try {
    await ElMessageBox.confirm('确定审核通过这个商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    
    await approveProduct(row.id)
    ElMessage.success('审核通过')
    loadProducts()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('审核失败', e)
    }
  }
}

const reject = (row) => {
  currentProduct.value = row
  rejectForm.reason = ''
  rejectForm.detail = ''
  rejectVisible.value = true
}

const handleApprove = async () => {
  if (!currentProduct.value) return
  
  try {
    await approveProduct(currentProduct.value.id)
    ElMessage.success('审核通过')
    detailVisible.value = false
    loadProducts()
  } catch (e) {
    console.error('审核失败', e)
  }
}

const handleRejectWithReason = () => {
  rejectVisible.value = true
}

const confirmReject = async () => {
  if (!currentProduct.value) return
  if (!rejectForm.reason) {
    ElMessage.warning('请选择拒绝原因')
    return
  }
  
  const reason = rejectForm.detail ? `${rejectForm.reason}: ${rejectForm.detail}` : rejectForm.reason
  
  try {
    await rejectProduct(currentProduct.value.id, reason)
    ElMessage.success('已拒绝')
    rejectVisible.value = false
    detailVisible.value = false
    loadProducts()
  } catch (e) {
    console.error('拒绝失败', e)
  }
}

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.pending-products-container {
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
    
    .product-seller {
      font-size: 12px;
      color: #999;
    }
  }
}

.price {
  font-size: 14px;
  color: #f56c6c;
  font-weight: bold;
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
      width: 120px;
      height: 120px;
      border-radius: 4px;
      cursor: pointer;
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
