<template>
  <div>
    <Header />
    
    <div class="container">
      <div class="page-header">
        <el-button link @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回列表
        </el-button>
      </div>
      
      <el-empty v-if="loading" description="加载中..." />
      
      <div v-else>
        <el-card class="mb-20">
          <template #header>
            <div class="flex flex-between">
              <h3 style="margin: 0;">订单信息</h3>
              <span class="order-status" :class="order.status">{{ getStatusText(order.status) }}</span>
            </div>
          </template>
          
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单号">{{ order.order_no }}</el-descriptions-item>
            <el-descriptions-item label="订单状态">{{ getStatusText(order.status) }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ order.created_at }}</el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ order.paid_at || '未支付' }}</el-descriptions-item>
            <el-descriptions-item label="联系人">{{ order.contact_name }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ order.contact_phone }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">{{ order.remark || '无' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
        
        <el-card class="mb-20">
          <template #header>
            <h3 style="margin: 0;">订单明细</h3>
          </template>
          
          <el-table :data="order.items || []" border>
            <el-table-column label="商品类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.item_type === 'session' ? 'primary' : 'success'">
                  {{ row.item_type === 'session' ? '营地' : '装备' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="名称">
              <template #default="{ row }">
                <template v-if="row.item_type === 'session'">
                  {{ row.session_info?.campsite_name }}
                  <div style="font-size: 12px; color: #909399; margin-top: 5px;">
                    {{ row.session_info?.date }} {{ row.session_info?.time_slot }}
                  </div>
                </template>
                <template v-else>
                  {{ row.equipment_info?.name }}
                  <div style="font-size: 12px; color: #909399; margin-top: 5px;">
                    租赁 {{ row.rental_days }} 天
                  </div>
                </template>
              </template>
            </el-table-column>
            <el-table-column label="单价" prop="price" width="120">
              <template #default="{ row }">
                ¥{{ row.price }}
                <span v-if="row.item_type === 'equipment'">/天</span>
              </template>
            </el-table-column>
            <el-table-column label="数量" prop="quantity" width="80" />
            <el-table-column label="小计" width="120">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: 600;">¥{{ row.subtotal }}</span>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="text-right mt-20" style="font-size: 16px;">
            订单金额: <span style="font-size: 24px; color: #f56c6c; font-weight: 600;">¥{{ order.total_amount }}</span>
          </div>
        </el-card>
        
        <el-card>
          <template #header>
            <h3 style="margin: 0;">操作</h3>
          </template>
          
          <div class="flex gap-10">
            <el-button v-if="order.status === 'pending'" type="primary" @click="handlePay">去支付</el-button>
            <el-button v-if="order.status === 'pending'" @click="handleCancel">取消订单</el-button>
            <el-button v-if="order.status === 'paid'" type="success" @click="handleReview">去评价</el-button>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'
import Header from '@/components/Header.vue'
import { ArrowLeft } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const orderId = computed(() => parseInt(route.params.id))
const order = ref({})
const loading = ref(true)

const getStatusText = (status) => {
  const map = {
    pending: '待支付',
    paid: '已支付',
    completed: '已完成',
    cancelled: '已取消',
    refunded: '已退款'
  }
  return map[status] || status
}

const fetchOrder = async () => {
  loading.value = true
  try {
    const res = await api.orders.getDetail(orderId.value)
    if (res.success) {
      order.value = res.data
    }
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  try {
    await ElMessageBox.confirm(`确认支付订单 ${order.value.order_no}，金额 ¥${order.value.total_amount}？`, '支付确认', {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'info'
    })
    
    const res = await api.orders.pay(order.value.id, 'online')
    if (res.success) {
      ElMessage.success('支付成功')
      fetchOrder()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '支付失败')
    }
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确认取消该订单？', '取消确认', {
      confirmButtonText: '确认取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    
    const res = await api.orders.cancel(order.value.id)
    if (res.success) {
      ElMessage.success('订单已取消')
      fetchOrder()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '取消失败')
    }
  }
}

const handleReview = () => {
  const sessionItem = order.value.items?.find(item => item.item_type === 'session')
  if (sessionItem?.session_info?.campsite_id) {
    router.push(`/reviews/create?campsite_id=${sessionItem.session_info.campsite_id}&order_id=${order.value.id}`)
  } else {
    ElMessage.warning('该订单无可评价的营地')
  }
}

onMounted(() => {
  fetchOrder()
})
</script>
