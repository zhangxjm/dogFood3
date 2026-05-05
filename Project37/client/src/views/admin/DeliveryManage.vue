<template>
  <div class="delivery-manage-container">
    <div class="page-header">
      <h2 class="page-title">配送管理</h2>
      <el-button type="primary" @click="handleAdd">新增配送</el-button>
    </div>

    <el-table :data="deliveries" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="order_no" label="订单号" width="180" />
      <el-table-column prop="username" label="用户" width="100" />
      <el-table-column prop="delivery_company" label="快递公司" />
      <el-table-column prop="tracking_no" label="物流单号" />
      <el-table-column prop="delivery_date" label="配送日期" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="地址" show-overflow-tooltip />
      <el-table-column prop="created_at" label="创建时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="handleEdit(row)">
            编辑
          </el-button>
          <el-button type="danger" size="small" @click="handleDelete(row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pagination"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next"
      @size-change="fetchDeliveries"
      @current-change="fetchDeliveries"
    />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑配送' : '新增配送'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="订单ID" prop="orderId">
          <el-input-number v-model="form.orderId" :min="1" placeholder="请输入订单ID" />
        </el-form-item>
        <el-form-item label="快递公司" prop="deliveryCompany">
          <el-input v-model="form.deliveryCompany" placeholder="请输入快递公司" />
        </el-form-item>
        <el-form-item label="物流单号" prop="trackingNo">
          <el-input v-model="form.trackingNo" placeholder="请输入物流单号" />
        </el-form-item>
        <el-form-item label="配送日期" prop="deliveryDate">
          <el-date-picker
            v-model="form.deliveryDate"
            type="date"
            placeholder="选择配送日期"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="待配送" value="pending" />
            <el-option label="已发货" value="shipped" />
            <el-option label="运输中" value="in_transit" />
            <el-option label="已送达" value="delivered" />
            <el-option label="配送失败" value="failed" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input
            v-model="form.address"
            type="textarea"
            :rows="2"
            placeholder="请输入配送地址"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getDeliveries, createDelivery, updateDelivery, deleteDelivery } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const deliveries = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  orderId: null,
  deliveryCompany: '',
  trackingNo: '',
  deliveryDate: '',
  status: 'pending',
  address: '',
  remark: ''
})

const rules = {
  orderId: [
    { required: true, message: '请输入订单ID', trigger: 'blur' }
  ]
}

const statusMap = {
  pending: { text: '待配送', type: 'warning' },
  shipped: { text: '已发货', type: 'primary' },
  in_transit: { text: '运输中', type: 'info' },
  delivered: { text: '已送达', type: 'success' },
  failed: { text: '配送失败', type: 'danger' }
}

const getStatusType = (status) => statusMap[status]?.type || 'info'
const getStatusText = (status) => statusMap[status]?.text || status

const fetchDeliveries = async () => {
  loading.value = true
  try {
    const res = await getDeliveries({
      page: currentPage.value,
      pageSize: pageSize.value
    })
    deliveries.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('获取配送列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  form.orderId = null
  form.deliveryCompany = ''
  form.trackingNo = ''
  form.deliveryDate = ''
  form.status = 'pending'
  form.address = ''
  form.remark = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.orderId = row.order_id
  form.deliveryCompany = row.delivery_company || ''
  form.trackingNo = row.tracking_no || ''
  form.deliveryDate = row.delivery_date || ''
  form.status = row.status
  form.address = row.address || ''
  form.remark = row.remark || ''
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该配送记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteDelivery(row.id)
    ElMessage.success('删除成功')
    fetchDeliveries()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除配送失败:', error)
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const submitData = {
          orderId: form.orderId,
          deliveryCompany: form.deliveryCompany || undefined,
          trackingNo: form.trackingNo || undefined,
          deliveryDate: form.deliveryDate || undefined,
          status: form.status,
          address: form.address || undefined,
          remark: form.remark || undefined
        }
        
        if (isEdit.value) {
          const id = deliveries.value.find(d => d.order_id === form.orderId)?.id
          await updateDelivery(id, submitData)
          ElMessage.success('编辑成功')
        } else {
          await createDelivery(submitData)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        fetchDeliveries()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchDeliveries()
})
</script>

<style scoped>
.delivery-manage-container {
  padding: 10px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  color: #303133;
  margin: 0;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
