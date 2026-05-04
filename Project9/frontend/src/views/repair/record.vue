<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维修记录</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="车牌号">
          <el-input v-model="searchForm.plateNumber" placeholder="请输入车牌号" clearable />
        </el-form-item>
        <el-form-item label="工单类型">
          <el-select v-model="searchForm.orderType" placeholder="请选择类型" clearable style="width: 120px">
            <el-option label="维修" value="维修" />
            <el-option label="保养" value="保养" />
            <el-option label="事故修复" value="事故修复" />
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
        <el-table-column prop="recordNo" label="记录编号" width="150" />
        <el-table-column prop="plateNumber" label="车牌号" width="120" />
        <el-table-column prop="vehicleName" label="车辆信息" width="180">
          <template #default="{ row }">
            {{ row.vehicleName || row.brandName + ' ' + row.modelName }}
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="车主" width="100" />
        <el-table-column prop="orderType" label="工单类型" width="100" />
        <el-table-column prop="repairDate" label="维修日期" width="120" />
        <el-table-column prop="totalAmount" label="总金额" width="100">
          <template #default="{ row }">
            ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="empName" label="维修技师" width="100" />
        <el-table-column prop="remark" label="备注" min-width="150">
          <template #default="{ row }">
            {{ row.remark || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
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

    <el-dialog v-model="detailVisible" title="维修记录详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="记录编号">{{ detailData.recordNo }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ detailData.plateNumber }}</el-descriptions-item>
        <el-descriptions-item label="车主">{{ detailData.ownerName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.ownerPhone }}</el-descriptions-item>
        <el-descriptions-item label="工单类型">{{ detailData.orderType }}</el-descriptions-item>
        <el-descriptions-item label="维修日期">{{ detailData.repairDate }}</el-descriptions-item>
        <el-descriptions-item label="维修技师">{{ detailData.empName }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ detailData.totalAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="故障描述" :span="2">
          {{ detailData.faultDescription || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="维修内容" :span="2">
          {{ detailData.repairContent || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ detailData.remark || '-' }}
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

const searchForm = reactive({
  plateNumber: '',
  orderType: ''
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
      url: '/repairRecord/page',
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
        recordNo: 'REC202401001', 
        plateNumber: '京A12345', 
        brandName: '宝马', 
        modelName: '3系', 
        ownerName: '张三',
        orderType: '保养',
        repairDate: '2024-01-15',
        totalAmount: 1280.00,
        empName: '王技师',
        remark: '常规保养'
      },
      { 
        id: 2, 
        recordNo: 'REC202401002', 
        plateNumber: '京B67890', 
        brandName: '奔驰', 
        modelName: 'C级', 
        ownerName: '李四',
        orderType: '维修',
        repairDate: '2024-01-18',
        totalAmount: 3560.00,
        empName: '李技师',
        remark: '更换前刹车片'
      }
    ]
    pagination.total = 2
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  searchForm.plateNumber = ''
  searchForm.orderType = ''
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
</style>
