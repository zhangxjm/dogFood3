<template>
  <div class="all-page">
    <el-card>
      <template #header>
        <span>所有申请</span>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待提交" :value="0" />
            <el-option label="待审批" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已驳回" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请人">
          <el-input v-model="searchForm.applicantName" placeholder="请输入申请人" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      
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
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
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
          <el-tag :type="getStatusType(currentRequest.status)">{{ getStatusText(currentRequest.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="驳回原因" v-if="currentRequest.status === 3">{{ currentRequest.rejectReason }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAllDispatchRequests, getDispatchRequestById } from '@/api'

const loading = ref(false)
const detailVisible = ref(false)

const tableData = ref([])
const currentRequest = ref({})

const searchForm = reactive({
  status: null,
  applicantName: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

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
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const res = await getAllDispatchRequests(params)
    tableData.value = res.data.records
    pagination.total = res.data.total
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
  searchForm.status = null
  searchForm.applicantName = ''
  handleSearch()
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

onMounted(() => {
  loadData()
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
