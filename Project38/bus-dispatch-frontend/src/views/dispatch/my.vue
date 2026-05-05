<template>
  <div class="dispatch-page">
    <el-card>
      <template #header>
        <div class="header-toolbar">
          <span>我的申请</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            申请用车
          </el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="requestNo" label="申请单号" width="180" />
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="purpose" label="用车目的" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button type="primary" link size="small" @click="handleEdit(scope.row)" v-if="scope.row.status === 0">编辑</el-button>
            <el-button type="success" link size="small" @click="handleSubmit(scope.row)" v-if="scope.row.status === 0">提交</el-button>
            <el-button type="warning" link size="small" @click="handleCancel(scope.row)" v-if="scope.row.status === 0 || scope.row.status === 1">取消</el-button>
            <el-button type="success" link size="small" @click="handleComplete(scope.row)" v-if="scope.row.status === 2">完成</el-button>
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="车辆" prop="vehicleId">
          <el-select v-model="form.vehicleId" placeholder="请选择车辆" style="width: 100%" @change="handleVehicleChange">
            <el-option v-for="v in vehicleList" :key="v.id" :label="v.plateNumber + ' - ' + v.vehicleModel" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="用车时间" prop="startTime">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="用车目的" prop="purpose">
          <el-input v-model="form.purpose" type="textarea" :rows="3" placeholder="请输入用车目的" />
        </el-form-item>
        <el-form-item label="出发地点" prop="startPlace">
          <el-input v-model="form.startPlace" placeholder="请输入出发地点" />
        </el-form-item>
        <el-form-item label="目的地" prop="endPlace">
          <el-input v-model="form.endPlace" placeholder="请输入目的地" />
        </el-form-item>
        <el-form-item label="乘车人数" prop="passengers">
          <el-input-number v-model="form.passengers" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitForm">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="申请详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="申请单号">{{ currentRequest.requestNo }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentRequest.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ currentRequest.plateNumber || '未选择' }}</el-descriptions-item>
        <el-descriptions-item label="用车目的">{{ currentRequest.purpose }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentRequest.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentRequest.endTime }}</el-descriptions-item>
        <el-descriptions-item label="出发地点">{{ currentRequest.startPlace }}</el-descriptions-item>
        <el-descriptions-item label="目的地">{{ currentRequest.endPlace }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentRequest.status)">{{ getStatusText(currentRequest.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="驳回原因" v-if="currentRequest.status === 3">{{ currentRequest.rejectReason }}</el-descriptions-item>
      </el-descriptions>
      
      <div v-if="currentRequest.approvalRecords && currentRequest.approvalRecords.length > 0" class="approval-records">
        <h4>审批记录</h4>
        <el-timeline>
          <el-timeline-item
            v-for="record in currentRequest.approvalRecords"
            :key="record.id"
            :timestamp="record.approvalTime"
            placement="top"
          >
            <el-card>
              <h4>{{ record.approverName }}</h4>
              <p>
                <el-tag :type="record.approvalAction === 1 ? 'success' : 'danger'">
                  {{ record.approvalAction === 1 ? '通过' : '驳回' }}
                </el-tag>
              </p>
              <p v-if="record.approvalComment">审批意见：{{ record.approvalComment }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>
    
    <el-dialog v-model="completeVisible" title="完成使用" width="500px">
      <el-form ref="completeFormRef" :model="completeForm" label-width="100px">
        <el-form-item label="开始里程">
          <el-input-number v-model="completeForm.startMileage" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束里程">
          <el-input-number v-model="completeForm.endMileage" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="completeForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmComplete">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMyDispatchRequests, getDispatchRequestById, createDispatchRequest, updateDispatchRequest, submitDispatchRequest, cancelDispatchRequest, completeDispatchRequest, getVehicleList } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const completeVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

const tableData = ref([])
const formRef = ref(null)
const completeFormRef = ref(null)

const vehicleList = ref([])
const dateRange = ref([])
const currentRequest = ref({})
const currentRequestId = ref(null)

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  vehicleId: null,
  purpose: '',
  startTime: null,
  endTime: null,
  startPlace: '',
  endPlace: '',
  passengers: 1
})

const completeForm = reactive({
  startMileage: 0,
  endMileage: 0,
  remark: ''
})

const rules = {
  vehicleId: [{ required: true, message: '请选择车辆', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入用车目的', trigger: 'blur' }]
}

const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'warning', 2: 'success', 3: 'danger', 4: '', 5: 'info' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待提交', 1: '待审批', 2: '已通过', 3: '已驳回', 4: '已完成', 5: '已取消' }
  return texts[status] || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    const res = await getMyDispatchRequests(params)
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const loadVehicles = async () => {
  try {
    const res = await getVehicleList({ status: 1 })
    vehicleList.value = res.data
  } catch (error) {
    console.error('加载车辆失败:', error)
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '申请用车'
  resetForm()
  loadVehicles()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑申请'
  form.id = row.id
  form.vehicleId = row.vehicleId
  form.purpose = row.purpose
  form.startTime = row.startTime
  form.endTime = row.endTime
  form.startPlace = row.startPlace
  form.endPlace = row.endPlace
  form.passengers = row.passengers
  dateRange.value = [row.startTime, row.endTime]
  loadVehicles()
  dialogVisible.value = true
}

const handleView = async (row) => {
  try {
    const res = await getDispatchRequestById(row.id)
    currentRequest.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

const handleSubmit = (row) => {
  ElMessageBox.confirm('确定要提交该申请吗？提交后将进入审批流程。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await submitDispatchRequest(row.id)
      ElMessage.success('提交成功')
      loadData()
    } catch (error) {
      console.error('提交失败:', error)
    }
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelDispatchRequest(row.id)
      ElMessage.success('已取消')
      loadData()
    } catch (error) {
      console.error('取消失败:', error)
    }
  }).catch(() => {})
}

const handleComplete = (row) => {
  currentRequestId.value = row.id
  completeVisible.value = true
}

const handleConfirmComplete = async () => {
  try {
    await completeDispatchRequest(currentRequestId.value, completeForm)
    ElMessage.success('完成成功')
    completeVisible.value = false
    loadData()
  } catch (error) {
    console.error('完成失败:', error)
  }
}

const handleVehicleChange = (val) => {
  const vehicle = vehicleList.value.find(v => v.id === val)
  if (vehicle) {
    form.plateNumber = vehicle.plateNumber
  }
}

const resetForm = () => {
  form.id = null
  form.vehicleId = null
  form.purpose = ''
  form.startTime = null
  form.endTime = null
  form.startPlace = ''
  form.endPlace = ''
  form.passengers = 1
  dateRange.value = []
}

const handleSubmitForm = async () => {
  if (dateRange.value && dateRange.value.length === 2) {
    form.startTime = dateRange.value[0]
    form.endTime = dateRange.value[1]
  }
  
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (isEdit.value) {
          await updateDispatchRequest(form)
          ElMessage.success('更新成功')
        } else {
          await createDispatchRequest(form)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        loadData()
      } catch (error) {
        console.error('提交失败:', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.header-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.approval-records {
  margin-top: 20px;
}

.approval-records h4 {
  margin-bottom: 15px;
}
</style>
