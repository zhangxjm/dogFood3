<template>
  <Layout>
    <div class="orders-container">
      <el-card class="filter-card">
        <el-form :inline="true" :model="filters" class="filter-form">
          <el-form-item label="订单状态">
            <el-select v-model="filters.status" placeholder="全部状态" clearable @change="handleFilterChange">
              <el-option label="全部" value="" />
              <el-option label="待接单" value="published" />
              <el-option label="进行中" value="accepted" />
              <el-option label="待确认" value="completed" />
              <el-option label="已完成" value="confirmed" />
              <el-option label="已取消" value="cancelled" />
            </el-select>
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="filters.category_id" placeholder="全部分类" clearable @change="handleFilterChange">
              <el-option label="全部" value="" />
              <el-option 
                v-for="category in categories" 
                :key="category.id" 
                :label="category.name" 
                :value="category.id" 
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="fetchOrders">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="orders-card">
        <template #header>
          <span>订单列表</span>
        </template>
        
        <el-table :data="orders" v-loading="loading" stripe style="width: 100%">
          <el-table-column prop="id" label="订单号" width="100" />
          <el-table-column prop="title" label="订单标题" min-width="200">
            <template #default="{ row }">
              <div class="order-title" @click="viewOrder(row.id)">
                {{ row.title }}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="category_name" label="分类" width="100" />
          <el-table-column prop="publisher_name" label="发布者" width="120" />
          <el-table-column prop="reward" label="报酬" width="100">
            <template #default="{ row }">
              <span class="reward-text">¥{{ row.reward }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="created_at" label="发布时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.created_at) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="viewOrder(row.id)">查看</el-button>
              <el-button 
                v-if="row.status === 'published' && userStore.user?.id !== row.publisher_id" 
                type="success" 
                link 
                @click="handleTakeOrder(row)"
              >接单</el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="pagination.page"
            v-model:page-size="pagination.limit"
            :page-sizes="[10, 20, 50, 100]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchOrders"
            @current-change="fetchOrders"
          />
        </div>
      </el-card>
    </div>
  </Layout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import Layout from '@/components/Layout.vue'
import { getOrders, takeOrder } from '@/api/orders'
import { getCategories } from '@/api/categories'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orders = ref([])
const categories = ref([])

const filters = reactive({
  status: '',
  category_id: ''
})

const pagination = reactive({
  page: 1,
  limit: 10,
  total: 0,
  pages: 0
})

const getStatusType = (status) => {
  const types = {
    published: 'warning',
    accepted: 'primary',
    completed: 'success',
    confirmed: 'success',
    cancelled: 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    published: '待接单',
    accepted: '进行中',
    completed: '待确认',
    confirmed: '已完成',
    cancelled: '已取消'
  }
  return texts[status] || status
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const viewOrder = (id) => {
  router.push(`/order/${id}`)
}

const handleFilterChange = () => {
  pagination.page = 1
  fetchOrders()
}

const handleTakeOrder = async (order) => {
  try {
    await ElMessageBox.confirm(`确定要接这个订单吗？\n订单：${order.title}\n报酬：¥${order.reward}`, '确认接单', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    await takeOrder(order.id)
    ElMessage.success('接单成功')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('接单失败:', error)
    }
  }
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      limit: pagination.limit
    }
    
    if (filters.status) {
      params.status = filters.status
    }
    
    const res = await getOrders(params)
    orders.value = res.orders || []
    pagination.total = res.pagination?.total || 0
    pagination.pages = res.pagination?.pages || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.categories || []
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

onMounted(() => {
  fetchCategories()
  fetchOrders()
})
</script>

<style scoped>
.orders-container {
  max-width: 1400px;
  margin: 0 auto;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-form {
  display: flex;
  align-items: center;
}

.orders-card {
  margin-bottom: 20px;
}

.order-title {
  color: #409eff;
  cursor: pointer;
}

.order-title:hover {
  text-decoration: underline;
}

.reward-text {
  color: #f56c6c;
  font-weight: bold;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
