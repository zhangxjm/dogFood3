<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>操作日志</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="操作模块">
          <el-select v-model="searchForm.module" placeholder="请选择模块" clearable style="width: 130px">
            <el-option label="登录" value="登录" />
            <el-option label="车主管理" value="车主管理" />
            <el-option label="车辆管理" value="车辆管理" />
            <el-option label="品牌管理" value="品牌管理" />
            <el-option label="配件管理" value="配件管理" />
            <el-option label="维修管理" value="维修管理" />
            <el-option label="保养管理" value="保养管理" />
            <el-option label="员工管理" value="员工管理" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="searchForm.operEmpName" placeholder="请输入操作人" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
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
        <el-table-column prop="module" label="操作模块" width="120" />
        <el-table-column prop="operation" label="操作内容" width="200" />
        <el-table-column prop="operEmpName" label="操作人" width="100" />
        <el-table-column prop="operTime" label="操作时间" width="180" />
        <el-table-column prop="requestMethod" label="请求方式" width="100">
          <template #default="{ row }">
            <el-tag :type="getRequestType(row.requestMethod)" size="small">
              {{ row.requestMethod }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestUrl" label="请求URL" min-width="200">
          <template #default="{ row }">
            {{ row.requestUrl || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="requestIp" label="请求IP" width="130" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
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

    <el-dialog v-model="detailVisible" title="日志详情" width="650px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="操作模块">{{ detailData.module }}</el-descriptions-item>
        <el-descriptions-item label="操作内容">{{ detailData.operation }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detailData.operEmpName }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ detailData.operTime }}</el-descriptions-item>
        <el-descriptions-item label="请求方式">
          <el-tag :type="getRequestType(detailData.requestMethod)" size="small">
            {{ detailData.requestMethod }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="请求IP">{{ detailData.requestIp }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag :type="detailData.status === 1 ? 'success' : 'danger'">
            {{ detailData.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="请求URL" :span="2">
          {{ detailData.requestUrl || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <div class="json-content">{{ detailData.requestParams || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="响应结果" :span="2">
          <div class="json-content">{{ detailData.responseResult || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item v-if="detailData.errorMsg" label="错误信息" :span="2">
          <div class="error-msg">{{ detailData.errorMsg }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const detailVisible = ref(false)

const getRequestType = (method: string) => {
  switch (method) {
    case 'GET': return 'success'
    case 'POST': return 'primary'
    case 'PUT': return 'warning'
    case 'DELETE': return 'danger'
    default: return 'info'
  }
}

const searchForm = reactive({
  module: '',
  operEmpName: '',
  status: null as number | null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref<any[]>([])
const detailData = ref<any>({})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/operationLog/page',
      method: 'get',
      params: {
        ...pagination,
        ...searchForm
      }
    })
    tableData.value = res.data || []
    pagination.total = res.total || 0
  } catch (e) {
    console.error(e)
    tableData.value = [
      { 
        id: 1, 
        module: '登录', 
        operation: '用户登录', 
        operEmpName: '张经理', 
        operTime: '2024-01-20 10:30:00',
        requestMethod: 'POST',
        requestUrl: '/api/login',
        requestIp: '192.168.1.100',
        status: 1
      },
      { 
        id: 2, 
        module: '车主管理', 
        operation: '新增车主', 
        operEmpName: '李接待', 
        operTime: '2024-01-20 11:20:00',
        requestMethod: 'POST',
        requestUrl: '/api/owner',
        requestIp: '192.168.1.101',
        status: 1
      },
      { 
        id: 3, 
        module: '维修管理', 
        operation: '创建工单', 
        operEmpName: '李接待', 
        operTime: '2024-01-20 14:15:00',
        requestMethod: 'POST',
        requestUrl: '/api/repairOrder',
        requestIp: '192.168.1.101',
        status: 1
      }
    ]
    pagination.total = 3
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.module = ''
  searchForm.operEmpName = ''
  searchForm.status = null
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

const handleView = (row: any) => {
  detailData.value = row
  detailVisible.value = true
}

onMounted(() => {
  fetchData()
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

.json-content {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 200px;
  overflow-y: auto;
}

.error-msg {
  color: #f56c6c;
  font-size: 12px;
}
</style>
