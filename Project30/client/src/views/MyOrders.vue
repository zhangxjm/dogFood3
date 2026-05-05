<template>
  <Layout>
    <div class="my-orders-container">
      <el-card class="filter-card">
        <el-tabs v-model="activeTab" @tab-click="handleTabChange">
          <el-tab-pane label="全部订单" name="all" />
          <el-tab-pane label="我发布的" name="published" />
          <el-tab-pane label="我接单的" name="accepted" />
          <el-tab-pane label="待接单" name="published_status" />
          <el-tab-pane label="进行中" name="accepted_status" />
          <el-tab-pane label="已完成" name="completed_status" />
        </el-tabs>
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
          <el-table-column label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="getRoleType(row)">
                {{ getRoleText(row) }}
              </el-tag>
            </template>
          </el-table-column>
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
          <el-table-column prop="created_at" label="时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.created_at) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="viewOrder(row.id)">查看</el-button>
              <el-button 
                v-if="row.status === 'published' && row.publisher_id !== userStore.user?.id" 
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
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orders = ref([])
const activeTab = ref('all')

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

const getRoleType = (row) => {
  if (row.publisher_id === userStore.user?.id) {
    return 'primary'
  } else if (row.runner_id === userStore.user?.id) {
    return 'success'
  }
  return 'info'
}

const getRoleText = (row) => {
  if (row.publisher_id === userStore.user?.id) {
    return '发布者'
  } else if (row.runner_id === userStore.user?.id) {
    return '接单者'
  }
  return '其他'
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const viewOrder = (id) => {
  router.push(`/order/${id}`)
}

const handleTabChange = () => {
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
    
    if (activeTab.value === 'published_status') {
      params.status = 'published'
    } else if (activeTab.value === 'accepted_status') {
      params.status = 'accepted'
    } else if (activeTab.value === 'completed_status') {
      params.status = 'confirmed'
    }
    
    const res = await getOrders(params)
    let allOrders = res.orders || []
    
    if (activeTab.value === 'published') {
      allOrders = allOrders.filter(o => o.publisher_id === userStore.user?.id)
    } else if (activeTab.value === 'accepted') {
      allOrders = allOrders.filter(o => o.runner_id === userStore.user?.id)
    }
    
    orders.value = allOrders
    pagination.total = res.pagination?.total || 0
    pagination.pages = res.pagination?.pages || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.my-orders-container {
  max-width: 1400px;
  margin: 0 auto;
}

.filter-card {
  margin-bottom: 20px;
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
