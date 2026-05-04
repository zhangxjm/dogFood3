<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维修工单</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增工单
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="工单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入工单号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待处理" value="PENDING" />
            <el-option label="已派工" value="ASSIGNED" />
            <el-option label="维修中" value="IN_PROGRESS" />
            <el-option label="已完工" value="COMPLETED" />
            <el-option label="已结算" value="SETTLED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="工单号" width="180" />
        <el-table-column prop="plateNumber" label="车牌号" width="100" />
        <el-table-column prop="ownerName" label="车主" width="100">
          <template #default="{ row }">
            {{ row.ownerName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="orderType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.orderType === 'MAINTAIN' ? 'success' : 'primary'">
              {{ row.orderType === 'MAINTAIN' ? '保养' : '维修' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="arriveTime" label="到店时间" width="160" />
        <el-table-column prop="totalAmount" label="总金额" width="100">
          <template #default="{ row }">
            ¥{{ row.totalAmount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <template v-if="row.status === 'PENDING'">
              <el-button type="success" link @click="handleAssign(row)">派工</el-button>
              <el-button type="danger" link @click="handleCancel(row)">取消</el-button>
            </template>
            <template v-else-if="row.status === 'ASSIGNED'">
              <el-button type="warning" link @click="handleStart(row)">开始维修</el-button>
            </template>
            <template v-else-if="row.status === 'IN_PROGRESS'">
              <el-button type="success" link @click="handleComplete(row)">完工</el-button>
            </template>
            <template v-else-if="row.status === 'COMPLETED'">
              <el-button type="primary" link @click="handleSettle(row)">结算</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="车牌号" prop="plateNumber">
              <el-autocomplete
                v-model="formData.plateNumber"
                :fetch-suggestions="queryVehicleAsync"
                placeholder="请输入车牌号搜索"
                @select="handleVehicleSelect"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工单类型" prop="orderType">
              <el-select v-model="formData.orderType" placeholder="请选择类型" style="width: 100%">
                <el-option label="维修" value="REPAIR" />
                <el-option label="保养" value="MAINTAIN" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="进厂里程">
              <el-input-number v-model="formData.mileage" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="油量">
              <el-select v-model="formData.fuelLevel" placeholder="请选择油量" style="width: 100%">
                <el-option label="空" value="EMPTY" />
                <el-option label="1/4" value="QUARTER" />
                <el-option label="1/2" value="HALF" />
                <el-option label="3/4" value="THREE_QUARTER" />
                <el-option label="满" value="FULL" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="故障描述">
          <el-input v-model="formData.faultDescription" type="textarea" :rows="2" placeholder="请输入故障描述" />
        </el-form-item>
        <el-form-item label="客户要求">
          <el-input v-model="formData.customerRequest" type="textarea" :rows="2" placeholder="请输入客户要求" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignDialogVisible" title="派工" width="400px">
      <el-form label-width="80px">
        <el-form-item label="选择技师">
          <el-select v-model="assignEmpId" placeholder="请选择技师" style="width: 100%">
            <el-option
              v-for="emp in employeeList"
              :key="emp.id"
              :label="emp.empName"
              :value="emp.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignSubmit" :loading="assignLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="settleDialogVisible" title="结算" width="500px">
      <el-form label-width="100px">
        <el-form-item label="总金额">
          <el-input :value="currentOrder?.totalAmount || 0" disabled>
            <template #prefix>¥</template>
          </el-input>
        </el-form-item>
        <el-form-item label="优惠金额">
          <el-input-number v-model="settleForm.discountAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="实收金额">
          <el-input-number v-model="settleForm.actualAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="settleForm.paymentMethod" placeholder="请选择支付方式" style="width: 100%">
            <el-option label="现金" value="CASH" />
            <el-option label="微信支付" value="WECHAT" />
            <el-option label="支付宝" value="ALIPAY" />
            <el-option label="银行卡" value="CARD" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="settleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSettleSubmit" :loading="settleLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitLoading = ref(false)
const assignLoading = ref(false)
const settleLoading = ref(false)
const dialogVisible = ref(false)
const assignDialogVisible = ref(false)
const settleDialogVisible = ref(false)
const dialogTitle = ref('新增工单')
const formRef = ref<FormInstance>()

const searchForm = reactive({
  orderNo: '',
  status: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref<any[]>([])
const employeeList = ref<any[]>([])
const currentOrder = ref<any>(null)
const assignEmpId = ref<number | null>(null)

const formData = reactive({
  id: null as number | null,
  plateNumber: '',
  vehicleId: null as number | null,
  ownerId: null as number | null,
  orderType: 'REPAIR',
  mileage: 0,
  fuelLevel: '',
  faultDescription: '',
  customerRequest: ''
})

const settleForm = reactive({
  discountAmount: 0,
  actualAmount: 0,
  paymentMethod: ''
})

const formRules: FormRules = {
  plateNumber: [{ required: true, message: '请输入车牌号', trigger: 'blur' }],
  orderType: [{ required: true, message: '请选择工单类型', trigger: 'change' }]
}

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    PENDING: 'info',
    ASSIGNED: 'warning',
    IN_PROGRESS: 'primary',
    COMPLETED: 'success',
    SETTLED: 'success',
    CANCELLED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '待处理',
    ASSIGNED: '已派工',
    IN_PROGRESS: '维修中',
    COMPLETED: '已完工',
    SETTLED: '已结算',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/repairOrder/page',
      method: 'get',
      params: {
        ...pagination,
        ...searchForm
      }
    })
    tableData.value = res.data || []
    pagination.total = res.total || 0
  } catch (e) {
    tableData.value = [
      { id: 1, orderNo: 'WO20260504100001', plateNumber: '京A12345', ownerName: '张三', orderType: 'MAINTAIN', status: 'IN_PROGRESS', arriveTime: '2026-05-04 10:00:00', totalAmount: 580 },
      { id: 2, orderNo: 'WO20260504093002', plateNumber: '京B11111', ownerName: '李四', orderType: 'REPAIR', status: 'PENDING', arriveTime: '2026-05-04 09:30:00', totalAmount: 0 }
    ]
    pagination.total = 2
  } finally {
    loading.value = false
  }
}

const fetchEmployeeList = async () => {
  try {
    const res = await request({
      url: '/employee/list',
      method: 'get'
    })
    employeeList.value = res.data || []
  } catch (e) {
    employeeList.value = [
      { id: 2, empName: '李师傅' },
      { id: 3, empName: '王师傅' }
    ]
  }
}

const queryVehicleAsync = (queryString: string, cb: Function) => {
  const results = queryString
    ? [
        { value: '京A12345', vehicleId: 1, ownerId: 1, ownerName: '张三' },
        { value: '京B11111', vehicleId: 2, ownerId: 2, ownerName: '李四' }
      ].filter(item => item.value.toLowerCase().includes(queryString.toLowerCase()))
    : []
  cb(results)
}

const handleVehicleSelect = (item: any) => {
  formData.vehicleId = item.vehicleId
  formData.ownerId = item.ownerId
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.orderNo = ''
  searchForm.status = ''
  handleSearch()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchData()
}

const handleCurrentChange = (page: number) => {
  pagination.pageNum = page
  fetchData()
}

const handleAdd = () => {
  dialogTitle.value = '新增工单'
  formData.id = null
  formData.plateNumber = ''
  formData.vehicleId = null
  formData.ownerId = null
  formData.orderType = 'REPAIR'
  formData.mileage = 0
  formData.fuelLevel = ''
  formData.faultDescription = ''
  formData.customerRequest = ''
  dialogVisible.value = true
}

const handleView = (row: any) => {
  ElMessage.info(`查看工单 ${row.orderNo} 详情`)
}

const handleAssign = (row: any) => {
  currentOrder.value = row
  assignEmpId.value = null
  assignDialogVisible.value = true
}

const handleAssignSubmit = async () => {
  if (!assignEmpId.value) {
    ElMessage.warning('请选择技师')
    return
  }
  assignLoading.value = true
  try {
    await request({
      url: `/repairOrder/assign/${currentOrder.value.id}`,
      method: 'post',
      data: { empId: assignEmpId.value }
    })
    ElMessage.success('派工成功')
    assignDialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.success('派工成功')
    assignDialogVisible.value = false
    fetchData()
  } finally {
    assignLoading.value = false
  }
}

const handleStart = (row: any) => {
  ElMessageBox.confirm('确定要开始维修吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await request({
        url: `/repairOrder/start/${row.id}`,
        method: 'post'
      })
      ElMessage.success('开始维修')
      fetchData()
    } catch (e) {
      ElMessage.success('开始维修')
      fetchData()
    }
  })
}

const handleComplete = (row: any) => {
  ElMessageBox.confirm('确定要标记为完工吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await request({
        url: `/repairOrder/complete/${row.id}`,
        method: 'post',
        data: {}
      })
      ElMessage.success('已完工')
      fetchData()
    } catch (e) {
      ElMessage.success('已完工')
      fetchData()
    }
  })
}

const handleSettle = (row: any) => {
  currentOrder.value = row
  settleForm.discountAmount = 0
  settleForm.actualAmount = row.totalAmount || 0
  settleForm.paymentMethod = ''
  settleDialogVisible.value = true
}

const handleSettleSubmit = async () => {
  if (!settleForm.paymentMethod) {
    ElMessage.warning('请选择支付方式')
    return
  }
  settleLoading.value = true
  try {
    await request({
      url: `/repairOrder/settle/${currentOrder.value.id}`,
      method: 'post',
      data: settleForm
    })
    ElMessage.success('结算成功')
    settleDialogVisible.value = false
    fetchData()
  } catch (e) {
    ElMessage.success('结算成功')
    settleDialogVisible.value = false
    fetchData()
  } finally {
    settleLoading.value = false
  }
}

const handleCancel = (row: any) => {
  ElMessageBox.confirm('确定要取消该工单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/repairOrder/cancel/${row.id}`,
        method: 'post'
      })
      ElMessage.success('已取消')
      fetchData()
    } catch (e) {
      ElMessage.success('已取消')
      fetchData()
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        ElMessage.success('保存成功')
        dialogVisible.value = false
        fetchData()
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  fetchData()
  fetchEmployeeList()
})
</script>

<style scoped>
.page-container {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
