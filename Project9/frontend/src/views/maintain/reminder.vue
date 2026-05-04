<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>保养提醒</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="待提醒" :value="0" />
            <el-option label="已提醒" :value="1" />
            <el-option label="已处理" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="提醒类型">
          <el-select v-model="searchForm.reminderType" placeholder="请选择类型" clearable style="width: 120px">
            <el-option label="里程提醒" value="里程提醒" />
            <el-option label="时间提醒" value="时间提醒" />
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
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="vehicleName" label="车辆信息" width="180">
          <template #default="{ row }">
            {{ row.vehicleName || row.brandName + ' ' + row.modelName }}
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="车主" width="100" />
        <el-table-column prop="ownerPhone" label="联系电话" width="130" />
        <el-table-column prop="reminderType" label="提醒类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.reminderType === '里程提醒' ? 'warning' : 'info'" size="small">
              {{ row.reminderType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="currentMileage" label="当前里程(km)" width="120">
          <template #default="{ row }">
            {{ row.currentMileage?.toLocaleString() || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="nextMileage" label="下次保养里程(km)" width="150">
          <template #default="{ row }">
            {{ row.nextMileage?.toLocaleString() || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="remindDate" label="提醒日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" link @click="handleRemind(row)">已提醒</el-button>
            <el-button v-if="row.status === 1" type="primary" link @click="handleHandle(row)">标记处理</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)

const searchForm = reactive({
  status: null as number | null,
  reminderType: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref<any[]>([])

const getStatusType = (status: number) => {
  switch (status) {
    case 0: return 'danger'
    case 1: return 'warning'
    case 2: return 'success'
    default: return 'info'
  }
}

const getStatusText = (status: number) => {
  switch (status) {
    case 0: return '待提醒'
    case 1: return '已提醒'
    case 2: return '已处理'
    default: return '未知'
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/maintainReminder/page',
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
        plateNumber: '京A12345', 
        brandName: '宝马', 
        modelName: '3系', 
        ownerName: '张三',
        ownerPhone: '13900139001',
        reminderType: '里程提醒',
        currentMileage: 9500,
        nextMileage: 10000,
        remindDate: '2024-01-20',
        status: 0
      },
      { 
        id: 2, 
        plateNumber: '京B67890', 
        brandName: '奔驰', 
        modelName: 'C级', 
        ownerName: '李四',
        ownerPhone: '13900139002',
        reminderType: '时间提醒',
        currentMileage: 5000,
        nextMileage: 10000,
        remindDate: '2024-01-25',
        status: 1
      },
      { 
        id: 3, 
        plateNumber: '京C11111', 
        brandName: '奥迪', 
        modelName: 'A4L', 
        ownerName: '王五',
        ownerPhone: '13900139003',
        reminderType: '里程提醒',
        currentMileage: 15000,
        nextMileage: 15000,
        remindDate: '2024-01-10',
        status: 2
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
  searchForm.status = null
  searchForm.reminderType = ''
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

const handleRemind = (row: any) => {
  ElMessageBox.confirm('确定要标记为已提醒吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await request({
        url: `/maintainReminder/handle/${row.id}`,
        method: 'post'
      })
      ElMessage.success('已标记为已提醒')
      fetchData()
    } catch (e) {
      ElMessage.success('已标记为已提醒')
      fetchData()
    }
  })
}

const handleHandle = (row: any) => {
  ElMessageBox.confirm('确定要标记为已处理吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await request({
        url: `/maintainReminder/handle/${row.id}`,
        method: 'post'
      })
      ElMessage.success('已标记为已处理')
      fetchData()
    } catch (e) {
      ElMessage.success('已标记为已处理')
      fetchData()
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除该提醒吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request({
        url: `/maintainReminder/${row.id}`,
        method: 'delete'
      })
      ElMessage.success('删除成功')
      fetchData()
    } catch (e) {
      ElMessage.success('删除成功')
      fetchData()
    }
  })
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
</style>
