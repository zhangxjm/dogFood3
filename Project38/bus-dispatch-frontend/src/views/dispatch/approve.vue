<template>
  <div class="approve-page">
    <el-card>
      <template #header>
        <span>待我审批</span>
      </template>
      
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="requestNo" label="申请单号" width="180" />
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="department" label="部门" width="120" />
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="purpose" label="用车目的" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag type="warning">待审批</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button type="success" link size="small" @click="handleApprove(scope.row)">通过</el-button>
            <el-button type="danger" link size="small" @click="handleReject(scope.row)">驳回</el-button>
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
    
    <el-dialog v-model="detailVisible" title="申请详情" width="650px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="申请单号">{{ currentRequest.requestNo }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentRequest.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ currentRequest.department }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ currentRequest.plateNumber || '未选择' }}</el-descriptions-item>
        <el-descriptions-item label="用车目的" :span="2">{{ currentRequest.purpose }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentRequest.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentRequest.endTime }}</el-descriptions-item>
        <el-descriptions-item label="出发地点">{{ currentRequest.startPlace }}</el-descriptions-item>
        <el-descriptions-item label="目的地">{{ currentRequest.endPlace }}</el-descriptions-item>
        <el-descriptions-item label="乘车人数">{{ currentRequest.passengers }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="warning">待审批</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <div class="approve-action" v-if="currentRequest.status === 1">
        <el-divider content-position="left">审批操作</el-divider>
        <el-form :model="approveForm" label-width="100px">
          <el-form-item label="审批意见">
            <el-input v-model="approveForm.comment" type="textarea" :rows="3" placeholder="请输入审批意见" />
          </el-form-item>
          <el-form-item label="驳回原因" v-if="isReject">
            <el-input v-model="approveForm.rejectReason" type="textarea" :rows="2" placeholder="请输入驳回原因" />
          </el-form-item>
          <el-form-item>
            <el-button type="success" @click="confirmApprove">通过</el-button>
            <el-button type="danger" @click="showRejectInput">驳回</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingApprovals, getDispatchRequestById, approveDispatchRequest, rejectDispatchRequest } from '@/api'

const loading = ref(false)
const detailVisible = ref(false)
const isReject = ref(false)

const tableData = ref([])
const currentRequest = ref({})
const currentRequestId = ref(null)

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const approveForm = reactive({
  comment: '',
  rejectReason: ''
})

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    const res = await getPendingApprovals(params)
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleView = async (row) => {
  try {
    const res = await getDispatchRequestById(row.id)
    currentRequest.value = res.data
    currentRequestId.value = row.id
    approveForm.comment = ''
    approveForm.rejectReason = ''
    isReject.value = false
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

const handleApprove = (row) => {
  handleView(row)
}

const handleReject = (row) => {
  handleView(row)
}

const showRejectInput = () => {
  isReject.value = true
}

const confirmApprove = async () => {
  ElMessageBox.confirm('确定要通过该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await approveDispatchRequest(currentRequestId.value, {
        comment: approveForm.comment
      })
      ElMessage.success('审批通过')
      detailVisible.value = false
      loadData()
    } catch (error) {
      console.error('审批失败:', error)
    }
  }).catch(() => {})
}

const submitReject = async () => {
  if (!approveForm.rejectReason) {
    ElMessage.warning('请输入驳回原因')
    return
  }
  ElMessageBox.confirm('确定要驳回该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await rejectDispatchRequest(currentRequestId.value, {
        comment: approveForm.comment,
        rejectReason: approveForm.rejectReason
      })
      ElMessage.success('已驳回')
      detailVisible.value = false
      loadData()
    } catch (error) {
      console.error('驳回失败:', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.approve-action {
  margin-top: 20px;
}
</style>
