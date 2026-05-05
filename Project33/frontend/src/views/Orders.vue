<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>订单查询</span>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" style="margin-bottom: 20px">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 150px" @change="fetchOrders">
            <el-option label="待支付" value="pending" />
            <el-option label="已支付" value="paid" />
            <el-option label="已取消" value="cancelled" />
            <el-option label="已退款" value="refunded" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchOrders">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-form-item>
      </el-form>

      <el-table :data="orders" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column label="用户" v-if="userStore.isStaff">
          <template #default="scope">
            {{ scope.row.user?.realName || scope.row.user?.username }}
          </template>
        </el-table-column>
        <el-table-column prop="title" label="订单标题" />
        <el-table-column prop="type" label="类型">
          <template #default="scope">
            <el-tag :type="orderTypeTagMap[scope.row.type]">
              {{ orderTypeMap[scope.row.type] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="baseAmount" label="基础金额">
          <template #default="scope">
            ¥{{ scope.row.baseAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="extraAmount" label="额外费用">
          <template #default="scope">
            ¥{{ scope.row.extraAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="discount" label="优惠">
          <template #default="scope">
            ¥{{ scope.row.discount }}
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="应付金额">
          <template #default="scope">
            <span style="font-weight: bold; color: #F56C6C">¥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="实付金额">
          <template #default="scope">
            ¥{{ scope.row.paidAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="orderStatusTagMap[scope.row.status]">
              {{ orderStatusMap[scope.row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式">
          <template #default="scope">
            {{ paymentMethodMap[scope.row.paymentMethod] || scope.row.paymentMethod }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleView(scope.row)">详情</el-button>
            <template v-if="scope.row.status === 'pending'">
              <el-button type="success" link @click="handlePay(scope.row)">支付</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchOrders"
        @current-change="fetchOrders"
        style="justify-content: flex-end; margin-top: 20px"
      />
    </el-card>

    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="orderStatusTagMap[currentOrder.status]">
            {{ orderStatusMap[currentOrder.status] }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单标题" :span="2">{{ currentOrder.title }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">{{ orderTypeMap[currentOrder.type] }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ paymentMethodMap[currentOrder.paymentMethod] || '未支付' }}</el-descriptions-item>
        <el-descriptions-item label="基础金额">¥{{ currentOrder.baseAmount }}</el-descriptions-item>
        <el-descriptions-item label="额外费用">¥{{ currentOrder.extraAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠">¥{{ currentOrder.discount }}</el-descriptions-item>
        <el-descriptions-item label="应付金额">
          <span style="font-weight: bold; color: #F56C6C; font-size: 16px">¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ currentOrder.paidAmount }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentOrder.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ currentOrder.paymentTime ? formatDateTime(currentOrder.paymentTime) : '未支付' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog
      v-model="payDialogVisible"
      title="订单支付"
      width="500px"
    >
      <el-form :model="payForm" label-width="100px">
        <el-form-item label="订单金额">
          <span style="font-size: 24px; font-weight: bold; color: #F56C6C">¥{{ currentOrder?.totalAmount }}</span>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-radio-group v-model="payForm.paymentMethod">
            <el-radio value="wechat">微信支付</el-radio>
            <el-radio value="alipay">支付宝</el-radio>
            <el-radio value="cash">现金</el-radio>
            <el-radio value="card">银行卡</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="payLoading" @click="handleConfirmPay">
          确认支付
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { orderApi } from '../api'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()

const loading = ref(false)
const payLoading = ref(false)
const detailDialogVisible = ref(false)
const payDialogVisible = ref(false)
const orders = ref([])
const currentOrder = ref(null)

const searchForm = reactive({
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const payForm = reactive({
  paymentMethod: 'wechat'
})

const orderTypeMap = {
  boarding: '寄养服务',
  service: '服务',
  product: '产品'
}

const orderTypeTagMap = {
  boarding: 'primary',
  service: 'success',
  product: 'warning'
}

const orderStatusMap = {
  pending: '待支付',
  paid: '已支付',
  cancelled: '已取消',
  refunded: '已退款'
}

const orderStatusTagMap = {
  pending: 'warning',
  paid: 'success',
  cancelled: 'info',
  refunded: 'danger'
}

const paymentMethodMap = {
  cash: '现金',
  wechat: '微信支付',
  alipay: '支付宝',
  card: '银行卡',
  other: '其他'
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : ''
}

const fetchOrders = async () => {
  loading.value = true
  try {
    let res
    if (userStore.isStaff) {
      res = await orderApi.getList({
        status: searchForm.status || undefined,
        page: pagination.page,
        pageSize: pagination.pageSize
      })
      orders.value = res.data.list
      pagination.total = res.data.total
    } else {
      res = await orderApi.getMyOrders({
        status: searchForm.status || undefined,
        page: pagination.page,
        pageSize: pagination.pageSize
      })
      orders.value = res.data.list
      pagination.total = res.data.total
    }
  } catch (error) {
    console.error('Fetch orders error:', error)
  } finally {
    loading.value = false
  }
}

const handleView = (row) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const handlePay = (row) => {
  currentOrder.value = row
  payForm.paymentMethod = 'wechat'
  payDialogVisible.value = true
}

const handleConfirmPay = async () => {
  payLoading.value = true
  try {
    await orderApi.pay(currentOrder.value.id, {
      paymentMethod: payForm.paymentMethod
    })
    ElMessage.success('支付成功')
    payDialogVisible.value = false
    fetchOrders()
  } catch (error) {
    console.error('Pay order error:', error)
  } finally {
    payLoading.value = false
  }
}

onMounted(() => {
  fetchOrders()
})
</script>
