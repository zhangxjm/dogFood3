<template>
  <div class="fuel-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>油耗记录</span>
          <el-button type="primary" @click="handleAdd">新增油耗登记</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="车牌号">
          <el-input v-model="searchForm.plateNumber" placeholder="请输入车牌号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="fuelType" label="燃油类型" width="100" />
        <el-table-column prop="quantity" label="加油量(L)" width="120" />
        <el-table-column prop="unitPrice" label="单价(元)" width="100" />
        <el-table-column prop="totalAmount" label="总金额(元)" width="120" />
        <el-table-column prop="odometer" label="里程数(km)" width="120" />
        <el-table-column prop="fuelTime" label="加油时间" width="180" />
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleView(scope.row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
        class="pagination"
      />
    </el-card>
    
    <el-dialog v-model="formVisible" title="新增油耗登记" width="500px">
      <el-form :model="form" label-width="100px" ref="formRef">
        <el-form-item label="车辆" prop="vehicleId">
          <el-select v-model="form.vehicleId" placeholder="请选择车辆" style="width: 100%;">
            <el-option v-for="v in vehicleList" :key="v.id" :label="v.plateNumber + ' - ' + v.vehicleBrand" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="燃油类型" prop="fuelType">
          <el-select v-model="form.fuelType" placeholder="请选择燃油类型" style="width: 100%;">
            <el-option label="92号汽油" value="92" />
            <el-option label="95号汽油" value="95" />
            <el-option label="98号汽油" value="98" />
            <el-option label="0号柴油" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="加油量(L)" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="单价(元)" prop="unitPrice">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="里程数(km)" prop="odometer">
          <el-input-number v-model="form.odometer" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="加油时间" prop="fuelTime">
          <el-date-picker v-model="form.fuelTime" type="datetime" placeholder="选择加油时间" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="油耗详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="车牌号">{{ currentFuel.plateNumber }}</el-descriptions-item>
        <el-descriptions-item label="燃油类型">{{ getFuelTypeText(currentFuel.fuelType) }}</el-descriptions-item>
        <el-descriptions-item label="加油量">{{ currentFuel.quantity }} L</el-descriptions-item>
        <el-descriptions-item label="单价">{{ currentFuel.unitPrice }} 元</el-descriptions-item>
        <el-descriptions-item label="总金额">{{ currentFuel.totalAmount }} 元</el-descriptions-item>
        <el-descriptions-item label="里程数">{{ currentFuel.odometer }} km</el-descriptions-item>
        <el-descriptions-item label="加油时间">{{ currentFuel.fuelTime }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentFuel.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentFuel.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFuelRecords, createFuelRecord, getVehicles } from '@/api'

const loading = ref(false)
const formVisible = ref(false)
const detailVisible = ref(false)

const tableData = ref([])
const vehicleList = ref([])
const currentFuel = ref({})

const searchForm = reactive({
  plateNumber: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  vehicleId: null,
  fuelType: '',
  quantity: 0,
  unitPrice: 0,
  odometer: 0,
  fuelTime: '',
  remark: ''
})

const getFuelTypeText = (type) => {
  const map = { '92': '92号汽油', '95': '95号汽油', '98': '98号汽油', '0': '0号柴油' }
  return map[type] || type
}

const loadVehicles = async () => {
  try {
    const res = await getVehicles({ pageNum: 1, pageSize: 1000 })
    vehicleList.value = res.data.records || []
  } catch (error) {
    console.error('加载车辆列表失败:', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getFuelRecords(params)
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
}

const handleReset = () => {
  searchForm.plateNumber = ''
  handleSearch()
}

const handleAdd = () => {
  Object.assign(form, {
    vehicleId: null,
    fuelType: '',
    quantity: 0,
    unitPrice: 0,
    odometer: 0,
    fuelTime: '',
    remark: ''
  })
  formVisible.value = true
}

const handleView = (row) => {
  currentFuel.value = row
  detailVisible.value = true
}

const handleSubmit = async () => {
  if (!form.vehicleId) {
    ElMessage.warning('请选择车辆')
    return
  }
  if (!form.fuelType) {
    ElMessage.warning('请选择燃油类型')
    return
  }
  if (!form.quantity || form.quantity <= 0) {
    ElMessage.warning('请输入加油量')
    return
  }
  try {
    await createFuelRecord(form)
    ElMessage.success('登记成功')
    formVisible.value = false
    loadData()
  } catch (error) {
    console.error('登记失败:', error)
  }
}

onMounted(() => {
  loadData()
  loadVehicles()
})
</script>

<style scoped>
.search-form {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
