<template>
  <div class="order-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
          <el-form :inline="true">
            <el-form-item label="选择日期">
              <el-date-picker
                v-model="selectDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                :clearable="false"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadOrders">查询</el-button>
            </el-form-item>
          </el-form>
        </div>
      </template>
      
      <el-table :data="orderList" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单编号" width="220"></el-table-column>
        <el-table-column prop="totalAmount" label="商品金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.totalAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠金额" width="100">
          <template #default="scope">
            ¥{{ scope.row.discountAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="支付金额" width="100">
          <template #default="scope">
            <span class="pay-amount">¥{{ scope.row.payAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="100">
          <template #default="scope">
            {{ getPaymentMethodText(scope.row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
              {{ scope.row.status === 1 ? '已支付' : '待支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ scope.row.createTime }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" text size="small" @click="handleView(scope.row)">详情</el-button>
            <el-button
              v-if="scope.row.status === 1"
              type="success"
              text
              size="small"
              @click="handlePrint(scope.row)"
            >
              打印
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; text-align: right"
      />
    </el-card>
    
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="currentOrder.status === 1 ? 'success' : 'warning'">
            {{ currentOrder.status === 1 ? '已支付' : '待支付' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="会员名称">{{ currentOrder.memberName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="会员电话">{{ currentOrder.memberPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品金额">¥{{ currentOrder.order?.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ currentOrder.order?.discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="支付金额">
          <span class="pay-amount">¥{{ currentOrder.order?.payAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          {{ getPaymentMethodText(currentOrder.order?.paymentMethod) }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ currentOrder.order?.createTime }}
        </el-descriptions-item>
        <el-descriptions-item label="支付时间" :span="2">
          {{ currentOrder.order?.payTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentOrder.order?.remark || '-' }}
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">商品明细</el-divider>
      
      <el-table :data="currentOrder?.items" style="width: 100%">
        <el-table-column prop="productName" label="商品名称"></el-table-column>
        <el-table-column prop="price" label="单价" width="100">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="100"></el-table-column>
        <el-table-column prop="amount" label="小计" width="120">
          <template #default="scope">
            ¥{{ scope.row.amount }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTodayOrders, getOrdersByDate, getOrderDetail, printReceipt } from '@/api'

const loading = ref(false)
const orderList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const currentOrder = ref(null)
const selectDate = ref(new Date().toISOString().split('T')[0])

const getPaymentMethodText = (method) => {
  const methods = {
    cash: '现金',
    wechat: '微信支付',
    alipay: '支付宝',
    member: '会员余额'
  }
  return methods[method] || '-'
}

const loadOrders = async () => {
  loading.value = true
  try {
    const today = new Date().toISOString().split('T')[0]
    let res
    if (selectDate.value === today) {
      res = await getTodayOrders()
    } else {
      res = await getOrdersByDate(selectDate.value)
    }
    const list = res.data || []
    total.value = list.length
    const start = (currentPage.value - 1) * pageSize.value
    const end = start + pageSize.value
    orderList.value = list.slice(start, end)
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    loading.value = false
  }
}

const handleView = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取订单详情失败:', error)
  }
}

const handlePrint = async (row) => {
  try {
    await printReceipt(row.id)
    ElMessage.success('小票打印成功')
  } catch (error) {
    console.error('打印小票失败:', error)
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pay-amount {
  color: #f56c6c;
  font-weight: bold;
}
</style>