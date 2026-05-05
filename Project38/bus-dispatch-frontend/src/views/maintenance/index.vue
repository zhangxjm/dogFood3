<template>
  <div class="maintenance-page">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>维保记录</span>
          <el-button type="primary" @click="handleAdd">新增维保记录</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="车牌号">
          <el-input v-model="searchForm.plateNumber" placeholder="请输入车牌号" clearable />
        </el-form-item>
        <el-form-item label="维保类型">
          <el-select v-model="searchForm.maintenanceType" placeholder="请选择类型" clearable>
            <el-option label="常规保养" value="1" />
            <el-option label="维修" value="2" />
            <el-option label="年检" value="3" />
            <el-option label="保险" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="maintenanceType" label="维保类型" width="100">
          <template #default="scope">
            {{ getMaintenanceTypeText(scope.row.maintenanceType) }}
          </template>
        </el-table-column>
        <el-table-column prop="description" label="维保内容" show-overflow-tooltip />
        <el-table-column prop="cost" label="费用(元)" width="120" />
        <el-table-column prop="maintenanceDate" label="维保日期" width="180" />
        <el-table-column prop="nextMaintenanceDate" label="下次维保日期" width="180" />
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
    
    <el-dialog v-model="formVisible" title="新增维保记录" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="车辆">
          <el-select v-model="form.vehicleId" placeholder="请选择车辆" style="width: 100%;">
            <el-option v-for="v in vehicleList" :key="v.id" :label="v.plateNumber + ' - ' + v.vehicleBrand" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="维保类型">
          <el-select v-model="form.maintenanceType" placeholder="请选择维保类型" style="width: 100%;">
            <el-option label="常规保养" value="1" />
            <el-option label="维修" value="2" />
            <el-option label="年检" value="3" />
            <el-option label="保险" value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="维保内容">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入维保内容" />
        </el-form-item>
        <el-form-item label="费用(元)">
          <el-input-number v-model="form.cost" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="维保日期">
          <el-date-picker v-model="form.maintenanceDate" type="date" placeholder="选择维保日期" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="下次维保日期">
          <el-date-picker v-model="form.nextMaintenanceDate" type="date" placeholder="选择下次维保日期" style="width: 100%;" />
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
    
    <el-dialog v-model="detailVisible" title="维保详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="车牌号">{{ currentMaintenance.plateNumber }}</el-descriptions-item>
        <el-descriptions-item label="维保类型">{{ getMaintenanceTypeText(currentMaintenance.maintenanceType) }}</el-descriptions-item>
        <el-descriptions-item label="维保内容" :span="2">{{ currentMaintenance.description }}</el-descriptions-item>
        <el-descriptions-item label="费用">{{ currentMaintenance.cost }} 元</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ currentMaintenance.operatorName }}</el-descriptions-item>
        <el-descriptions-item label="维保日期">{{ currentMaintenance.maintenanceDate }}</el-descriptions-item>
        <el-descriptions-item label="下次维保日期">{{ currentMaintenance.nextMaintenanceDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentMaintenance.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getMaintenanceRecords, createMaintenanceRecord, getVehicles } from '@/api'

const loading = ref(false)
const formVisible = ref(false)
const detailVisible = ref(false)

const tableData = ref([])
const vehicleList = ref([])
const currentMaintenance = ref({})

const searchForm = reactive({
  plateNumber: '',
  maintenanceType: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  vehicleId: null,
  maintenanceType: '',
  description: '',
  cost: 0,
  maintenanceDate: '',
  nextMaintenanceDate: '',
  remark: ''
})

const getMaintenanceTypeText = (type) => {
  const map = { '1': '常规保养', '2': '维修', '3': '年检', '4': '保险' }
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
    const res = await getMaintenanceRecords(params)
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
  searchForm.maintenanceType = ''
  handleSearch()
}

const handleAdd = () => {
  Object.assign(form, {
    vehicleId: null,
    maintenanceType: '',
    description: '',
    cost: 0,
    maintenanceDate: '',
    nextMaintenanceDate: '',
    remark: ''
  })
  formVisible.value = true
}

const handleView = (row) => {
  currentMaintenance.value = row
  detailVisible.value = true
}

const handleSubmit = async () => {
  if (!form.vehicleId) {
    ElMessage.warning('请选择车辆')
    return
  }
  if (!form.maintenanceType) {
    ElMessage.warning('请选择维保类型')
    return
  }
  if (!form.description) {
    ElMessage.warning('请输入维保内容')
    return
  }
  try {
    await createMaintenanceRecord(form)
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
